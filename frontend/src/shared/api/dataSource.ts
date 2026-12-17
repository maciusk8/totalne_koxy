import { httpRequest } from './httpClient';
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

interface QualifierDTO {
  id: number;
  name: string;
  type: { id: number; name: QualifierTypeName };
}

interface AppUserDTO {
  id: number;
  firstName: string;
  lastName: string;
  editionId: number | null;
  edition: string | null;
  currentSemesterId: number | null;
  currentSemester: string | null;
}

interface PostDTO {
  id: number;
  user: AppUserDTO;
  title: string;
  body: string;
  createdAt: string;
  updatedAt: string | null;
  answerCount: number;
  qualifiers: QualifierDTO[];
}

interface AnswerDTO {
  id: number;
  postId?: number;
  userId: number;
  data: string;
  createdAt: string;
  updatedAt: string | null;
}

interface PostDetailsDTO {
  post: PostDTO;
  answers: AnswerDTO[];
}

interface QualifierTypeItemDTO {
  id: number;
  name: string;
}

interface QualifierTypeWithItemsDTO {
  id: number;
  name: string;
  qualifiers: QualifierTypeItemDTO[];
}

interface AllQualifierTypesDTO {
  types: QualifierTypeWithItemsDTO[];
}

function mapQualifier(dto: QualifierDTO): Qualifier {
  return { id: dto.id, name: dto.name, type: dto.type.name };
}

function mapUser(dto: AppUserDTO): AppUser {
  return {
    id: dto.id,
    firstName: dto.firstName,
    lastName: dto.lastName,
    editionId: dto.editionId,
    currentSemesterId: dto.currentSemesterId,
    createdAt: '',
  };
}

function mapPost(dto: PostDTO): Post {
  return {
    id: dto.id,
    userId: dto.user.id,
    title: dto.title,
    data: dto.body,
    qualifierIds: dto.qualifiers ? dto.qualifiers.map((q) => q.id) : [],
    answerCount: dto.answerCount,
    createdAt: dto.createdAt,
    updatedAt: dto.updatedAt,
  };
}

function mapAnswer(dto: AnswerDTO, fallbackPostId: number): Answer {
  return {
    id: dto.id,
    postId: dto.postId ?? fallbackPostId,
    userId: dto.userId,
    data: dto.data,
    createdAt: dto.createdAt,
    updatedAt: dto.updatedAt,
  };
}

export const dataSource = {
  getQualifiers: async (): Promise<Qualifier[]> => {
    const dtos = await httpRequest<QualifierDTO[]>('/qualifiers');
    return dtos.map(mapQualifier);
  },

  createQualifier: async (payload: CreateQualifierPayload): Promise<Qualifier> => {
    const dto = await httpRequest<QualifierDTO>('/qualifiers', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
    return mapQualifier(dto);
  },

  getQualifierTypes: async (): Promise<QualifierTypeGroup[]> => {
    const dto = await httpRequest<AllQualifierTypesDTO>('/qualifier-types');
    return dto.types ?? [];
  },

  addQualifierToType: async (payload: AddQualifierToTypePayload): Promise<QualifierTypeGroup> => {
    return httpRequest<QualifierTypeWithItemsDTO>(`/qualifier-types/${payload.typeId}/qualifiers`, {
      method: 'POST',
      body: JSON.stringify({ name: payload.name }),
    });
  },

  getUsers: async (): Promise<AppUser[]> => {
    const dtos = await httpRequest<AppUserDTO[]>('/users');
    return dtos.map(mapUser);
  },

  createUser: async (payload: CreateUserPayload): Promise<AppUser> => {
    const dto = await httpRequest<AppUserDTO>('/users', {
      method: 'POST',
      body: JSON.stringify(payload),
    });
    return mapUser(dto);
  },

  updateUserSemester: async (userId: number, semesterId: number | null): Promise<AppUser> => {
    const dto = await httpRequest<AppUserDTO>(`/users/${userId}/semester`, {
      method: 'PATCH',
      body: JSON.stringify({ currentSemesterId: semesterId }),
    });
    return mapUser(dto);
  },

  getPosts: async (): Promise<Post[]> => {
    const dtos = await httpRequest<PostDTO[]>('/posts');
    return dtos.map(mapPost);
  },

  getPostById: async (postId: number): Promise<Post | null> => {
    const dto = await httpRequest<PostDetailsDTO>(`/posts/${postId}`);
    return mapPost(dto.post);
  },

  createPost: async (payload: CreatePostPayload): Promise<Post> => {
    const dto = await httpRequest<PostDTO>('/posts', {
      method: 'POST',
      headers: { 'X-User-Id': String(payload.userId) },
      body: JSON.stringify({
        title: payload.title,
        body: payload.data,
        qualifierIds: payload.qualifierIds,
      }),
    });
    return mapPost(dto);
  },

  getAnswersByPostId: async (postId: number): Promise<Answer[]> => {
    const dto = await httpRequest<PostDetailsDTO>(`/posts/${postId}`);
    return (dto.answers ?? []).map((answer) => mapAnswer(answer, postId));
  },

  getAnswersByUserId: (userId: number): Promise<Answer[]> =>
    httpRequest<Answer[]>(`/users/${userId}/answers`),

  createAnswer: async (payload: CreateAnswerPayload): Promise<Answer> => {
    const dto = await httpRequest<AnswerDTO>(`/posts/${payload.postId}/answers`, {
      method: 'POST',
      body: JSON.stringify({ userId: payload.userId, data: payload.data }),
    });
    return mapAnswer(dto, payload.postId);
  },
};
