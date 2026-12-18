import type { Qualifier, QualifierTypeName } from '@/shared/types/domain';
import { CloseIcon } from '@/shared/ui';
import { useQualifierPicker } from './useQualifierPicker';
import styles from './QualifierPicker.module.css';

export interface QualifierPickerProps {
  label: string;
  type: QualifierTypeName;
  options: Qualifier[];
  selectedIds: number[];
  placeholder?: string;
  formatLabel?: (name: string) => string;
  onToggle: (id: number) => void;
}

export function QualifierPicker({
  label,
  type,
  options,
  selectedIds,
  placeholder = 'Wybierz lub wpisz…',
  formatLabel = (name) => name,
  onToggle,
}: QualifierPickerProps) {
  const { containerRef, open, setOpen, query, setQuery, selected, filtered, canCreate, isCreating, handleCreate } =
    useQualifierPicker(type, options, selectedIds, onToggle);

  return (
    <div ref={containerRef} className={styles.field}>
      <label className={styles.label}>{label}</label>
      <div className={`${styles.box} ${open ? styles.focused : ''}`} onClick={() => setOpen(true)}>
        {selected.map((item) => (
          <span key={item.id} className={styles.token}>
            {formatLabel(item.name)}
            <button
              type="button"
              className={styles.remove}
              aria-label={`Usuń ${item.name}`}
              onClick={(e) => {
                e.stopPropagation();
                onToggle(item.id);
              }}
            >
              <CloseIcon />
            </button>
          </span>
        ))}
        <input
          type="text"
          className={styles.input}
          placeholder={selected.length === 0 ? placeholder : ''}
          value={query}
          onFocus={() => setOpen(true)}
          onChange={(e) => setQuery(e.target.value)}
        />
      </div>

      {open && (filtered.length > 0 || canCreate) && (
        <div className={styles.menu} role="listbox" aria-label={label}>
          {filtered.map((item) => (
            <button
              key={item.id}
              type="button"
              className={styles.option}
              onClick={() => {
                onToggle(item.id);
                setQuery('');
              }}
            >
              {formatLabel(item.name)}
            </button>
          ))}
          {canCreate && (
            <button
              type="button"
              className={styles.createOption}
              disabled={isCreating}
              onClick={handleCreate}
            >
              Dodaj „{query.trim()}”
            </button>
          )}
        </div>
      )}
    </div>
  );
}
