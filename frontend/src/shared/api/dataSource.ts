import { apiClient, unwrapResponse } from './apiClient';
import { httpRequest } from './httpClient';
import type { components } from './generated/schema';
import type {
  AddQualifierToTypePayload,
  Answer,
  AppUser,
  CreateAnswerPayload,
  CreatePostPayload,
  CreateQualifierPayload,
  CreateUserPayload,
  Post,
  Qualifier,
  QualifierTypeGroup,
  QualifierTypeName,
} from '@/shared/types/domain';

type QualifierDTO = components['schemas']['QualifierDTO'];
type AppUserDTO = components['schemas']['AppUserDTO'];
type PostDTO = components['schemas']['PostDTO'];
type AnswerDTO = components['schemas']['AnswerDTO'];

function mapQualifier(dto: QualifierDTO): Qualifier {
  return { id: dto.id, name: dto.name, type: dto.type.name as QualifierTypeName };
}

function mapUser(dto: AppUserDTO): AppUser {
  return {
    id: dto.id,
    firstName: dto.firstName,
    lastName: dto.lastName,
    editionId: dto.editionId ?? null,
    currentSemesterId: dto.currentSemesterId ?? null,
    createdAt: '',
  };
}

function mapPost(dto: PostDTO): Post {
  return {
    id: dto.id,
    userId: dto.user.id,
    title: dto.title,
    data: dto.body,
    qualifierIds: dto.qualifiers.map((q) => q.id),
    answerCount: dto.answerCount,
    createdAt: dto.createdAt,
    updatedAt: dto.updatedAt ?? null,
  };
}

function mapAnswer(dto: AnswerDTO, fallbackPostId: number): Answer {
  return {
    id: dto.id,
    postId: fallbackPostId,
    userId: dto.userId,
    data: dto.data,
    createdAt: dto.createdAt,
    updatedAt: dto.updatedAt ?? null,
  };
}

export const dataSource = {
  getQualifiers: async (): Promise<Qualifier[]> => {
    const dtos = unwrapResponse(await apiClient.GET('/qualifiers'));
    return dtos.map(mapQualifier);
  },

  // TODO(openapi): endpoint not yet implemented on backend
  createQualifier: async (payload: CreateQualifierPayload): Promise<Qualifier> => {
    const dto = await httpRequest<QualifierDTO>('/qualifiers', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
    return mapQualifier(dto);
  },

  getQualifierTypes: async (): Promise<QualifierTypeGroup[]> => {
    const dto = unwrapResponse(await apiClient.GET('/qualifier-types'));
    return dto.types;
  },

  addQualifierToType: async (payload: AddQualifierToTypePayload): Promise<QualifierTypeGroup> => {
    return unwrapResponse(
      await apiClient.POST('/qualifier-types/{typeId}/qualifiers', {
        params: { path: { typeId: payload.typeId } },
        body: { name: payload.name },
      }),
    );
  },

  getUsers: async (): Promise<AppUser[]> => {
    const dtos = unwrapResponse(await apiClient.GET('/users'));
    return dtos.map(mapUser);
  },

  createUser: async (payload: CreateUserPayload): Promise<AppUser> => {
    const dto = unwrapResponse(
      await apiClient.POST('/users', {
        body: payload,
      }),
    );
    return mapUser(dto);
  },

  // TODO(openapi): endpoint not yet implemented on backend
  updateUserSemester: async (userId: number, semesterId: number | null): Promise<AppUser> => {
    const dto = await httpRequest<AppUserDTO>(`/users/${userId}/semester`, {
      method: 'PATCH',
      body: JSON.stringify({ currentSemesterId: semesterId }),
    });
    return mapUser(dto);
  },

  getPosts: async (): Promise<Post[]> => {
    const dtos = unwrapResponse(await apiClient.GET('/posts'));
    return dtos.map(mapPost);
  },

  getPostById: async (postId: number): Promise<Post | null> => {
    const dto = unwrapResponse(
      await apiClient.GET('/posts/{id}', {
        params: { path: { id: postId } },
      }),
    );
    return mapPost(dto.post);
  },

  createPost: async (payload: CreatePostPayload): Promise<Post> => {
    const dto = unwrapResponse(
      await apiClient.POST('/posts', {
        params: { header: { 'X-User-Id': payload.userId } },
        body: {
          title: payload.title,
          body: payload.data,
          qualifierIds: payload.qualifierIds,
        },
      }),
    );
    return mapPost(dto);
  },

  getAnswersByPostId: async (postId: number): Promise<Answer[]> => {
    const dto = unwrapResponse(
      await apiClient.GET('/posts/{id}', {
        params: { path: { id: postId } },
      }),
    );
    return dto.answers.map((answer) => mapAnswer(answer, postId));
  },

  // TODO(openapi): endpoint not yet implemented on backend
  getAnswersByUserId: (userId: number): Promise<Answer[]> =>
    httpRequest<Answer[]>(`/users/${userId}/answers`),

  createAnswer: async (payload: CreateAnswerPayload): Promise<Answer> => {
    const dto = unwrapResponse(
      await apiClient.POST('/posts/{postId}/answers', {
        params: { path: { postId: payload.postId } },
        body: { userId: payload.userId, data: payload.data },
      }),
    );
    return mapAnswer(dto, payload.postId);
  },
};
