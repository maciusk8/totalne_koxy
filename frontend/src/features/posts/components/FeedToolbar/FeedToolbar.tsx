import type { PostFilters, PostSortOption, Qualifier } from '@/shared/types/domain';
import { FilterDropdown } from '@/features/qualifiers';
import { formatSemesterShort } from '@/shared/utils/formatters';
import styles from './FeedToolbar.module.css';

export interface FeedToolbarProps {
  filters: PostFilters;
  lecturers: Qualifier[];
  editions: Qualifier[];
  semesters: Qualifier[];
  counts: Map<number, number>;
  onToggleLecturer: (id: number) => void;
  onToggleEdition: (id: number) => void;
  onToggleSemester: (id: number) => void;
  onClearLecturers: () => void;
  onClearEditions: () => void;
  onClearSemesters: () => void;
  onSortChange: (sort: PostSortOption) => void;
}

export function FeedToolbar({
  filters,
  lecturers,
  editions,
  semesters,
  counts,
  onToggleLecturer,
  onToggleEdition,
  onToggleSemester,
  onClearLecturers,
  onClearEditions,
  onClearSemesters,
  onSortChange,
}: FeedToolbarProps) {
  return (
    <div className={styles.toolbar}>
      <div className={styles.filters}>
        <FilterDropdown
          label="Prowadzący"
          options={lecturers}
          selectedIds={filters.lecturerIds}
          counts={counts}
          onToggle={onToggleLecturer}
          onClear={onClearLecturers}
        />
        <FilterDropdown
          label="Edycja"
          options={editions}
          selectedIds={filters.editionIds}
          counts={counts}
          onToggle={onToggleEdition}
          onClear={onClearEditions}
        />
        <FilterDropdown
          label="Semestr"
          options={semesters}
          selectedIds={filters.semesterIds}
          counts={counts}
          formatOption={formatSemesterShort}
          onToggle={onToggleSemester}
          onClear={onClearSemesters}
        />
      </div>

      <label className={styles.sort}>
        <span>Sortuj:</span>
        <select
          className={styles.sortSelect}
          value={filters.sort}
          onChange={(e) => onSortChange(e.target.value as PostSortOption)}
        >
          <option value="newest">najnowsze</option>
          <option value="most_answers">najwięcej odpowiedzi</option>
          <option value="unanswered">bez odpowiedzi</option>
        </select>
      </label>
    </div>
  );
}
