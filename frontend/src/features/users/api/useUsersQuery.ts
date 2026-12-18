import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { dataSource } from '@/shared/api/dataSource';
import type { CreateUserPayload } from '@/shared/types/domain';

export const USERS_QUERY_KEY = ['users'] as const;

export function useUsersQuery() {
  return useQuery({
    queryKey: USERS_QUERY_KEY,
    queryFn: dataSource.getUsers,
  });
}

export function useCreateUserMutation() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (payload: CreateUserPayload) => dataSource.createUser(payload),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: USERS_QUERY_KEY });
    },
  });
}

export function useUpdateUserSemesterMutation() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ userId, semesterId }: { userId: number; semesterId: number | null }) =>
      dataSource.updateUserSemester(userId, semesterId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: USERS_QUERY_KEY });
    },
  });
}
