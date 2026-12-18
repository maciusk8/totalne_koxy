export type QualifierTypeName = 'SUBJECT' | 'LECTURER' | 'EDITION' | 'SEMESTER';

export interface Qualifier {
  id: number;
  name: string;
  type: QualifierTypeName;
}

export interface AppUser {
  id: number;
  firstName: string;
  lastName: string;
  editionId: number | null;
  currentSemesterId: number | null;
  createdAt: string;
}

export interface Post {
  id: number;
  userId: number;
  title: string;
  data: string;
  qualifierIds: number[];
  answerCount: number;
  createdAt: string;
  updatedAt: string | null;
}

export interface Answer {
  id: number;
  postId: number;
  userId: number;
  data: string;
  createdAt: string;
  updatedAt: string | null;
}

export type PostSortOption = 'newest' | 'most_answers' | 'unanswered';

export interface PostFilters {
  subjectId: number | null;
  lecturerIds: number[];
  editionIds: number[];
  semesterIds: number[];
  search: string;
  sort: PostSortOption;
}

export interface CreatePostPayload {
  userId: number;
  title: string;
  data: string;
  qualifierIds: number[];
}

export interface CreateAnswerPayload {
  postId: number;
  userId: number;
  data: string;
}

export interface CreateUserPayload {
  firstName: string;
  lastName: string;
  editionId: number;
  currentSemesterId: number | null;
}

export interface CreateQualifierPayload {
  name: string;
  type: QualifierTypeName;
}

export interface QualifierItem {
  id: number;
  name: string;
}

export interface QualifierTypeGroup {
  id: number;
  name: string;
  qualifiers: QualifierItem[];
}

export interface AddQualifierToTypePayload {
  typeId: number;
  name: string;
}
