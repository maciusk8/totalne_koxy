import { useCallback, useMemo } from 'react';
import { useSearchParams } from 'react-router-dom';
import type { Post, PostFilters, PostSortOption, Qualifier } from '@/shared/types/domain';

function parseIdList(raw: string | null): number[] {
  if (!raw) return [];
  return raw
    .split(',')
    .map((v) => Number(v))
    .filter((n) => Number.isFinite(n) && n > 0);
}

function toggleInList(list: number[], id: number): number[] {
  return list.includes(id) ? list.filter((item) => item !== id) : [...list, id];
}

export function useFeedFilters(posts: Post[], qualifiers: Qualifier[]) {
  const [searchParams, setSearchParams] = useSearchParams();

  const filters: PostFilters = useMemo(() => {
    const subjectRaw = searchParams.get('subject');
    const sortRaw = searchParams.get('sort');
    const sort: PostSortOption =
      sortRaw === 'most_answers' || sortRaw === 'unanswered' ? sortRaw : 'newest';

    return {
      subjectId: subjectRaw ? Number(subjectRaw) : null,
      lecturerIds: parseIdList(searchParams.get('lecturer')),
      editionIds: parseIdList(searchParams.get('edition')),
      semesterIds: parseIdList(searchParams.get('semester')),
      search: searchParams.get('q') ?? '',
      sort,
    };
  }, [searchParams]);

  const updateParam = useCallback(
    (key: string, value: string | null) => {
      setSearchParams(
        (prev) => {
          const next = new URLSearchParams(prev);
          if (!value) next.delete(key);
          else next.set(key, value);
          return next;
        },
        { replace: true },
      );
    },
    [setSearchParams],
  );

  const setSubjectId = useCallback(
    (id: number | null) => updateParam('subject', id ? String(id) : null),
    [updateParam],
  );

  const selectSemesterBranch = useCallback(
    (semesterId: number | null, subjectId: number | null = null) => {
      setSearchParams(
        (prev) => {
          const next = new URLSearchParams(prev);
          if (semesterId) next.set('semester', String(semesterId));
          else next.delete('semester');

          if (subjectId) next.set('subject', String(subjectId));
          else next.delete('subject');
          return next;
        },
        { replace: true },
      );
    },
    [setSearchParams],
  );

  const toggleFilterId = useCallback(
    (key: 'lecturer' | 'edition' | 'semester', current: number[], id: number) => {
      const next = toggleInList(current, id);
      updateParam(key, next.length > 0 ? next.join(',') : null);
    },
    [updateParam],
  );

  const clearFilterKey = useCallback(
    (key: 'lecturer' | 'edition' | 'semester') => updateParam(key, null),
    [updateParam],
  );

  const setSort = useCallback(
    (sort: PostSortOption) => updateParam('sort', sort === 'newest' ? null : sort),
    [updateParam],
  );

  const resetAll = useCallback(() => setSearchParams({}, { replace: true }), [setSearchParams]);

  const filteredPosts = useMemo(() => {
    const qMap = new Map(qualifiers.map((q) => [q.id, q]));
    const query = filters.search.trim().toLowerCase();

    const matched = posts.filter((post) => {
      if (filters.subjectId && !post.qualifierIds.includes(filters.subjectId)) return false;
      if (filters.lecturerIds.length > 0 && !filters.lecturerIds.some((id) => post.qualifierIds.includes(id))) {
        return false;
      }
      if (filters.editionIds.length > 0 && !filters.editionIds.some((id) => post.qualifierIds.includes(id))) {
        return false;
      }
      if (filters.semesterIds.length > 0 && !filters.semesterIds.some((id) => post.qualifierIds.includes(id))) {
        return false;
      }
      if (filters.sort === 'unanswered' && post.answerCount > 0) return false;

      if (query) {
        const tagText = post.qualifierIds
          .map((id) => qMap.get(id)?.name ?? '')
          .join(' ')
          .toLowerCase();
        const haystack = `${post.title} ${post.data} ${tagText}`.toLowerCase();
        if (!haystack.includes(query)) return false;
      }
      return true;
    });

    return [...matched].sort((a, b) => {
      if (filters.sort === 'most_answers' && b.answerCount !== a.answerCount) {
        return b.answerCount - a.answerCount;
      }
      return new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime();
    });
  }, [posts, qualifiers, filters]);

  const hasActiveFilters =
    filters.subjectId !== null ||
    filters.lecturerIds.length > 0 ||
    filters.editionIds.length > 0 ||
    filters.semesterIds.length > 0 ||
    filters.search.trim().length > 0;

  return {
    filters,
    filteredPosts,
    hasActiveFilters,
    setSubjectId,
    selectSemesterBranch,
    toggleLecturer: (id: number) => toggleFilterId('lecturer', filters.lecturerIds, id),
    toggleEdition: (id: number) => toggleFilterId('edition', filters.editionIds, id),
    toggleSemester: (id: number) => toggleFilterId('semester', filters.semesterIds, id),
    clearLecturers: () => clearFilterKey('lecturer'),
    clearEditions: () => clearFilterKey('edition'),
    clearSemesters: () => clearFilterKey('semester'),
    setSort,
    resetAll,
  };
}
