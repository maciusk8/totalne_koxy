import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { dataSource } from '@/shared/api/dataSource';
import type { CreateAnswerPayload, CreatePostPayload } from '@/shared/types/domain';

export const POSTS_QUERY_KEY = ['posts'] as const;
export const postDetailKey = (postId: number) => ['posts', postId] as const;
export const postAnswersKey = (postId: number) => ['posts', postId, 'answers'] as const;
export const userAnswersKey = (userId: number) => ['users', userId, 'answers'] as const;

export function usePostsQuery() {
  return useQuery({
    queryKey: POSTS_QUERY_KEY,
    queryFn: dataSource.getPosts,
  });
}

export function usePostDetailQuery(postId: number) {
  return useQuery({
    queryKey: postDetailKey(postId),
    queryFn: () => dataSource.getPostById(postId),
    enabled: Number.isFinite(postId),
  });
}

export function usePostAnswersQuery(postId: number) {
  return useQuery({
    queryKey: postAnswersKey(postId),
    queryFn: () => dataSource.getAnswersByPostId(postId),
    enabled: Number.isFinite(postId),
  });
}

export function useUserAnswersQuery(userId: number) {
  return useQuery({
    queryKey: userAnswersKey(userId),
    queryFn: () => dataSource.getAnswersByUserId(userId),
    enabled: Number.isFinite(userId),
  });
}

export function useCreatePostMutation() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (payload: CreatePostPayload) => dataSource.createPost(payload),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: POSTS_QUERY_KEY });
    },
  });
}

export function useCreateAnswerMutation() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (payload: CreateAnswerPayload) => dataSource.createAnswer(payload),
    onSuccess: (_answer, variables) => {
      queryClient.invalidateQueries({ queryKey: postAnswersKey(variables.postId) });
      queryClient.invalidateQueries({ queryKey: postDetailKey(variables.postId) });
      queryClient.invalidateQueries({ queryKey: POSTS_QUERY_KEY });
      queryClient.invalidateQueries({ queryKey: userAnswersKey(variables.userId) });
    },
  });
}
