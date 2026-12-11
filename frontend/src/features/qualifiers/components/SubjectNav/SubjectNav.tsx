import type { Qualifier } from '@/shared/types/domain';
import type { SemesterSubjectGroup } from '../../utils/qualifierHelpers';
import { formatSemesterShort } from '@/shared/utils/formatters';
import styles from './SubjectNav.module.css';

export interface SubjectNavProps {
  groups: SemesterSubjectGroup[];
  unassignedSubjects: Array<{ subject: Qualifier; count: number }>;
  totalPosts: number;
  selectedSemesterIds: number[];
  selectedSubjectId: number | null;
  onSelectAll: () => void;
  onSelectSemester: (semesterId: number) => void;
  onSelectSubjectInSemester: (semesterId: number | null, subjectId: number) => void;
}

export function SubjectNav({
  groups,
  unassignedSubjects,
  totalPosts,
  selectedSemesterIds,
  selectedSubjectId,
  onSelectAll,
  onSelectSemester,
  onSelectSubjectInSemester,
}: SubjectNavProps) {
  const isAllActive = selectedSemesterIds.length === 0 && selectedSubjectId === null;

  return (
    <section aria-label="Semestry i przedmioty">
      <h2 className={styles.title}>Semestry i przedmioty</h2>
      <ul className={styles.list}>
        <li>
          <button
            type="button"
            className={`${styles.item} ${isAllActive ? styles.active : ''}`}
            onClick={onSelectAll}
          >
            <span>Wszystkie</span>
            <span className={styles.count}>{totalPosts}</span>
          </button>
        </li>

        {groups.map(({ semester, totalPosts: semCount, subjects }) => {
          const isSemesterSelected = selectedSemesterIds.includes(semester.id);
          return (
            <li key={semester.id}>
              <button
                type="button"
                className={`${styles.item} ${isSemesterSelected && selectedSubjectId === null ? styles.active : ''}`}
                aria-expanded={isSemesterSelected}
                onClick={() => onSelectSemester(semester.id)}
              >
                <span>{formatSemesterShort(semester.name)}</span>
                <span className={styles.count}>{semCount}</span>
              </button>

              {isSemesterSelected && subjects.length > 0 && (
                <ul className={styles.subList} aria-label={`Przedmioty: ${semester.name}`}>
                  {subjects.map(({ subject, count }) => {
                    const isSubjectActive = selectedSubjectId === subject.id;
                    return (
                      <li key={subject.id}>
                        <button
                          type="button"
                          className={`${styles.subItem} ${isSubjectActive ? styles.subActive : ''}`}
                          onClick={() => onSelectSubjectInSemester(semester.id, subject.id)}
                        >
                          <span>{subject.name}</span>
                          <span className={styles.count}>{count}</span>
                        </button>
                      </li>
                    );
                  })}
                </ul>
              )}
            </li>
          );
        })}

        {unassignedSubjects.length > 0 && (
          <li className={styles.otherGroup}>
            <span className={styles.otherLabel}>Bez przypisanego semestru</span>
            <ul className={styles.subList}>
              {unassignedSubjects.map(({ subject, count }) => {
                const isActive = selectedSemesterIds.length === 0 && selectedSubjectId === subject.id;
                return (
                  <li key={subject.id}>
                    <button
                      type="button"
                      className={`${styles.subItem} ${isActive ? styles.subActive : ''}`}
                      onClick={() => onSelectSubjectInSemester(null, subject.id)}
                    >
                      <span>{subject.name}</span>
                      <span className={styles.count}>{count}</span>
                    </button>
                  </li>
                );
              })}
            </ul>
          </li>
        )}
      </ul>
    </section>
  );
}
