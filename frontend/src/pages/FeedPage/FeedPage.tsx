import { useMemo } from 'react';
import { Button, EmptyState } from '@/shared/ui';
import {
  buildQualifierMap,
  countPostsPerQualifier,
  getQualifiersByType,
  getSubjectsGroupedBySemester,
  SubjectNav,
  useQualifiersQuery,
} from '@/features/qualifiers';
import { FeedToolbar, QuestionRow, useFeedFilters, usePostsQuery } from '@/features/posts';
import { useActiveUser, useUsersQuery } from '@/features/users';
import { formatSemesterShort, getFullName } from '@/shared/utils/formatters';
import layout from '@/shared/styles/pageLayout.module.css';
import styles from './FeedPage.module.css';

export function FeedPage() {
  const { data: posts = [] } = usePostsQuery();
  const { data: qualifiers = [] } = useQualifiersQuery();
  const { data: users = [] } = useUsersQuery();
  const { activeUser } = useActiveUser();

  const {
    filters,
    filteredPosts,
    hasActiveFilters,
    selectSemesterBranch,
    toggleLecturer,
    toggleEdition,
    toggleSemester,
    clearLecturers,
    clearEditions,
    clearSemesters,
    setSort,
    resetAll,
  } = useFeedFilters(posts, qualifiers);

  const qualifierMap = useMemo(() => buildQualifierMap(qualifiers), [qualifiers]);
  const userMap = useMemo(() => new Map(users.map((u) => [u.id, u])), [users]);
  const counts = useMemo(() => countPostsPerQualifier(posts), [posts]);

  const subjects = useMemo(() => getQualifiersByType(qualifiers, 'SUBJECT'), [qualifiers]);
  const lecturers = useMemo(() => getQualifiersByType(qualifiers, 'LECTURER'), [qualifiers]);
  const editions = useMemo(() => getQualifiersByType(qualifiers, 'EDITION'), [qualifiers]);
  const semesters = useMemo(() => getQualifiersByType(qualifiers, 'SEMESTER'), [qualifiers]);

  const { groups: semesterGroups, unassignedSubjects } = useMemo(
    () => getSubjectsGroupedBySemester(posts, semesters, subjects),
    [posts, semesters, subjects],
  );

  const activeSubjectName = filters.subjectId ? qualifierMap.get(filters.subjectId)?.name : null;
  const activeSemesterName =
    filters.semesterIds.length === 1 ? qualifierMap.get(filters.semesterIds[0])?.name : null;
  const pageHeading = activeSubjectName
    ? activeSubjectName
    : activeSemesterName
      ? formatSemesterShort(activeSemesterName)
      : 'Wszystkie pytania';
  const activeUserEdition = activeUser?.editionId ? qualifierMap.get(activeUser.editionId)?.name : null;

  return (
    <main className={layout.page}>
      <section aria-labelledby="feed-title">
        <div className={styles.head}>
          <h1 className={styles.title} id="feed-title">
            {pageHeading}
          </h1>
          <p className={styles.lede}>
            Utknąłeś na laborkach? Ktoś z wyższego roku pewnie już to przerabiał.
          </p>
        </div>

        <FeedToolbar
          filters={filters}
          lecturers={lecturers}
          editions={editions}
          semesters={semesters}
          counts={counts}
          onToggleLecturer={toggleLecturer}
          onToggleEdition={toggleEdition}
          onToggleSemester={toggleSemester}
          onClearLecturers={clearLecturers}
          onClearEditions={clearEditions}
          onClearSemesters={clearSemesters}
          onSortChange={setSort}
        />

        {filteredPosts.length === 0 ? (
          <EmptyState
            title="Brak pasujących pytań"
            description="Żaden wątek nie spełnia wybranych filtrów. Możesz wyczyścić filtry albo zadać nowe pytanie."
            action={
              hasActiveFilters ? (
                <Button variant="outline" onClick={resetAll}>
                  Wyczyść filtry
                </Button>
              ) : undefined
            }
          />
        ) : (
          <ol className={styles.list}>
            {filteredPosts.map((post) => (
              <QuestionRow
                key={post.id}
                post={post}
                author={userMap.get(post.userId)}
                qualifierMap={qualifierMap}
              />
            ))}
          </ol>
        )}
      </section>

      <aside className={layout.aside}>
        <SubjectNav
          groups={semesterGroups}
          unassignedSubjects={unassignedSubjects}
          totalPosts={posts.length}
          selectedSemesterIds={filters.semesterIds}
          selectedSubjectId={filters.subjectId}
          onSelectAll={() => selectSemesterBranch(null, null)}
          onSelectSemester={(semId) => {
            const alreadyOnlyThisSemester =
              filters.semesterIds.length === 1 &&
              filters.semesterIds[0] === semId &&
              filters.subjectId === null;
            selectSemesterBranch(alreadyOnlyThisSemester ? null : semId, null);
          }}
          onSelectSubjectInSemester={(semId, subId) => {
            const nextSubject = filters.subjectId === subId ? null : subId;
            selectSemesterBranch(semId, nextSubject);
          }}
        />
        {activeUser && (
          <p className={layout.asideNote}>
            Przeglądasz jako {getFullName(activeUser.firstName, activeUser.lastName)}
            {activeUserEdition ? ` (rocznik ${activeUserEdition})` : ''}. Nowe pytania domyślnie
            dostaną Twoją edycję i semestr.
          </p>
        )}
      </aside>
    </main>
  );
}
