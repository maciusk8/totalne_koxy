import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { dataSource } from '@/shared/api/dataSource';
import type { CreateQualifierPayload } from '@/shared/types/domain';

export const QUALIFIERS_QUERY_KEY = ['qualifiers'] as const;

export function useQualifiersQuery() {
  return useQuery({
    queryKey: QUALIFIERS_QUERY_KEY,
    queryFn: dataSource.getQualifiers,
  });
}

export function useCreateQualifierMutation() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (payload: CreateQualifierPayload) => dataSource.createQualifier(payload),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: QUALIFIERS_QUERY_KEY });
    },
  });
}
