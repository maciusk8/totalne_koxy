import { useCallback, useMemo, useRef, useState } from 'react';
import { useClickOutside } from '@/shared/hooks/useClickOutside';
import type { Qualifier } from '@/shared/types/domain';

export function useFilterDropdown(options: Qualifier[], selectedIds: number[]) {
  const [open, setOpen] = useState(false);
  const [search, setSearch] = useState('');
  const containerRef = useRef<HTMLDivElement>(null);

  const close = useCallback(() => {
    setOpen(false);
    setSearch('');
  }, []);

  useClickOutside(containerRef, close, open);

  const filteredOptions = useMemo(() => {
    const query = search.trim().toLowerCase();
    if (!query) return options;
    return options.filter((o) => o.name.toLowerCase().includes(query));
  }, [options, search]);

  const selectedNames = useMemo(() => {
    return options.filter((o) => selectedIds.includes(o.id)).map((o) => o.name);
  }, [options, selectedIds]);

  const toggleOpen = useCallback(() => setOpen((prev) => !prev), []);

  return {
    containerRef,
    open,
    search,
    setSearch,
    filteredOptions,
    selectedNames,
    toggleOpen,
    close,
  };
}
