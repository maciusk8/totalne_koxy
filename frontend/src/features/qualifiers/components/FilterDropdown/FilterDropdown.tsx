import type { Qualifier } from '@/shared/types/domain';
import { CheckIcon, ChevronDownIcon, CloseIcon } from '@/shared/ui';
import { useFilterDropdown } from './useFilterDropdown';
import styles from './FilterDropdown.module.css';

export interface FilterDropdownProps {
  label: string;
  searchPlaceholder?: string;
  options: Qualifier[];
  selectedIds: number[];
  counts?: Map<number, number>;
  formatOption?: (name: string) => string;
  onToggle: (id: number) => void;
  onClear: () => void;
}

export function FilterDropdown({
  label,
  searchPlaceholder,
  options,
  selectedIds,
  counts,
  formatOption = (name) => name,
  onToggle,
  onClear,
}: FilterDropdownProps) {
  const { containerRef, open, search, setSearch, filteredOptions, selectedNames, toggleOpen } =
    useFilterDropdown(options, selectedIds);

  const hasSelection = selectedIds.length > 0;
  const summaryText =
    selectedNames.length === 1 ? formatOption(selectedNames[0]) : `${selectedNames.length}`;

  return (
    <div ref={containerRef} className={styles.root}>
      <div className={`${styles.triggerGroup} ${hasSelection ? styles.set : ''} ${open ? styles.open : ''}`}>
        <button
          type="button"
          className={styles.trigger}
          aria-expanded={open}
          aria-haspopup="listbox"
          onClick={toggleOpen}
        >
          <span>{label}</span>
          {hasSelection && <span className={styles.value}>{summaryText}</span>}
          {!hasSelection && <ChevronDownIcon />}
        </button>
        {hasSelection && (
          <button
            type="button"
            className={styles.clearBtn}
            aria-label={`Wyczyść filtr ${label}`}
            onClick={onClear}
          >
            <CloseIcon />
          </button>
        )}
      </div>

      {open && (
        <div className={styles.popover} role="listbox" aria-label={label}>
          {options.length > 5 && (
            <input
              type="search"
              className={styles.searchInput}
              placeholder={searchPlaceholder ?? `Szukaj: ${label.toLowerCase()}…`}
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              autoFocus
            />
          )}
          {filteredOptions.length === 0 ? (
            <div className={styles.empty}>Brak wyników</div>
          ) : (
            filteredOptions.map((option) => {
              const selected = selectedIds.includes(option.id);
              const count = counts?.get(option.id);
              return (
                <button
                  key={option.id}
                  type="button"
                  role="option"
                  aria-selected={selected}
                  className={`${styles.option} ${selected ? styles.optionSelected : ''}`}
                  onClick={() => onToggle(option.id)}
                >
                  <span className={styles.check}>{selected ? <CheckIcon /> : null}</span>
                  <span>{formatOption(option.name)}</span>
                  {count !== undefined && <span className={styles.meta}>{count}</span>}
                </button>
              );
            })
          )}
        </div>
      )}
    </div>
  );
}
