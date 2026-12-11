import { useCallback, useMemo, useRef, useState } from 'react';
import { useClickOutside } from '@/shared/hooks/useClickOutside';
import type { Qualifier, QualifierTypeName } from '@/shared/types/domain';
import { useCreateQualifierMutation } from '../../api/useQualifiersQuery';

export function useQualifierPicker(
  type: QualifierTypeName,
  options: Qualifier[],
  selectedIds: number[],
  onToggle: (id: number) => void,
) {
  const [open, setOpen] = useState(false);
  const [query, setQuery] = useState('');
  const containerRef = useRef<HTMLDivElement>(null);
  const createMutation = useCreateQualifierMutation();

  const close = useCallback(() => {
    setOpen(false);
    setQuery('');
  }, []);

  useClickOutside(containerRef, close, open);

  const selected = useMemo(
    () => options.filter((o) => selectedIds.includes(o.id)),
    [options, selectedIds],
  );

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    return options.filter((o) => !selectedIds.includes(o.id) && (!q || o.name.toLowerCase().includes(q)));
  }, [options, selectedIds, query]);

  const canCreate = useMemo(() => {
    const trimmed = query.trim();
    if (trimmed.length < 2) return false;
    return !options.some((o) => o.name.toLowerCase() === trimmed.toLowerCase());
  }, [options, query]);

  const handleCreate = useCallback(async () => {
    const trimmed = query.trim();
    if (!trimmed) return;
    const created = await createMutation.mutateAsync({ name: trimmed, type });
    onToggle(created.id);
    setQuery('');
  }, [createMutation, onToggle, query, type]);

  return {
    containerRef,
    open,
    setOpen,
    query,
    setQuery,
    selected,
    filtered,
    canCreate,
    isCreating: createMutation.isPending,
    handleCreate,
  };
}
