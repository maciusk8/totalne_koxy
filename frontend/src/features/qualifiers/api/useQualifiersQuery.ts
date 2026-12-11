import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { dataSource } from '@/shared/api/dataSource';
import type {
  AddQualifierToTypePayload,
  CreateQualifierPayload,
  QualifierTypeGroup,
} from '@/shared/types/domain';

export const QUALIFIERS_QUERY_KEY = ['qualifiers'] as const;
export const QUALIFIER_TYPES_QUERY_KEY = ['qualifier-types'] as const;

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

export function useQualifierTypesQuery() {
  return useQuery({
    queryKey: QUALIFIER_TYPES_QUERY_KEY,
    queryFn: dataSource.getQualifierTypes,
  });
}

export function useAddQualifierToTypeMutation() {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (payload: AddQualifierToTypePayload) => dataSource.addQualifierToType(payload),
    onSuccess: (updatedType) => {
      queryClient.setQueryData<QualifierTypeGroup[]>(QUALIFIER_TYPES_QUERY_KEY, (prev) =>
        prev ? prev.map((t) => (t.id === updatedType.id ? updatedType : t)) : [updatedType],
      );
      queryClient.invalidateQueries({ queryKey: QUALIFIER_TYPES_QUERY_KEY });
      queryClient.invalidateQueries({ queryKey: QUALIFIERS_QUERY_KEY });
    },
  });
}
