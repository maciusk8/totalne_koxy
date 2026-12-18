import { useState, type FormEvent } from 'react';
import { HttpError } from '@/shared/api/httpClient';
import {
  useAddQualifierToTypeMutation,
  useQualifierTypesQuery,
} from '../api/useQualifiersQuery';
import { formatQualifierTypeLabel } from '../utils/qualifierHelpers';

export interface AddQualifierFeedback {
  kind: 'success' | 'error';
  message: string;
}

export function useAddQualifierForm() {
  const { data: types = [], isLoading, isError, refetch } = useQualifierTypesQuery();
  const addQualifier = useAddQualifierToTypeMutation();

  const [manualTypeId, setManualTypeId] = useState<number | null>(null);
  const [name, setName] = useState('');
  const [feedback, setFeedback] = useState<AddQualifierFeedback | null>(null);

  const selectedTypeId = manualTypeId ?? types[0]?.id ?? null;
  const selectedType = types.find((t) => t.id === selectedTypeId) ?? null;
  const canSubmit = selectedType !== null && name.trim().length > 0;

  function handleTypeChange(nextId: number) {
    setManualTypeId(nextId);
    setFeedback(null);
  }

  function handleNameChange(nextName: string) {
    setName(nextName);
    setFeedback(null);
  }

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    const trimmed = name.trim();
    if (!selectedType || !trimmed) return;

    setFeedback(null);
    try {
      await addQualifier.mutateAsync({ typeId: selectedType.id, name: trimmed });
      setName('');
      setFeedback({
        kind: 'success',
        message: `Dodano „${trimmed}” do kategorii ${formatQualifierTypeLabel(selectedType.name)}.`,
      });
    } catch (error) {
      if (error instanceof HttpError && error.status === 409) {
        setFeedback({ kind: 'error', message: 'Taki tag już istnieje w wybranej kategorii.' });
      } else if (error instanceof HttpError && error.status === 400) {
        setFeedback({ kind: 'error', message: 'Nazwa tagu nie może być pusta.' });
      } else {
        setFeedback({ kind: 'error', message: 'Nie udało się dodać tagu. Spróbuj ponownie.' });
      }
    }
  }

  return {
    types,
    selectedTypeId,
    selectedType,
    name,
    feedback,
    canSubmit,
    isLoading,
    isError,
    isSubmitting: addQualifier.isPending,
    refetch,
    handleTypeChange,
    handleNameChange,
    handleSubmit,
  };
}
