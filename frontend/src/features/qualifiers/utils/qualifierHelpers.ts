import type { Post, Qualifier, QualifierTypeName } from '@/shared/types/domain';
import { formatSemesterShort } from '@/shared/utils/formatters';

export function buildQualifierMap(qualifiers: Qualifier[]): Map<number, Qualifier> {
  return new Map(qualifiers.map((q) => [q.id, q]));
}

export function getQualifiersByType(qualifiers: Qualifier[], type: QualifierTypeName): Qualifier[] {
  return qualifiers.filter((q) => q.type === type);
}

export function resolvePostQualifiers(post: Post, map: Map<number, Qualifier>) {
  const resolved = post.qualifierIds.map((id) => map.get(id)).filter((q): q is Qualifier => Boolean(q));
  return {
    subjects: resolved.filter((q) => q.type === 'SUBJECT'),
    lecturers: resolved.filter((q) => q.type === 'LECTURER'),
    editions: resolved.filter((q) => q.type === 'EDITION'),
    semesters: resolved.filter((q) => q.type === 'SEMESTER'),
  };
}

export function formatPostMetaLine(post: Post, map: Map<number, Qualifier>): string {
  const { lecturers, editions, semesters } = resolvePostQualifiers(post, map);
  const parts: string[] = [
    ...lecturers.map((l) => l.name),
    ...editions.map((e) => `edycja ${e.name}`),
    ...semesters.map((s) => formatSemesterShort(s.name)),
  ];
  return parts.join(', ');
}

export function countPostsPerQualifier(posts: Post[]): Map<number, number> {
  const counts = new Map<number, number>();
  for (const post of posts) {
    for (const qId of post.qualifierIds) {
      counts.set(qId, (counts.get(qId) ?? 0) + 1);
    }
  }
  return counts;
}

export interface SemesterSubjectGroup {
  semester: Qualifier;
  totalPosts: number;
  subjects: Array<{ subject: Qualifier; count: number }>;
}

/**
 * Derives Semester -> Subjects grouping from N:M post_qualifier links.
 * Works on the existing schema.sql without a dedicated semester->subject join table.
 */
export function getSubjectsGroupedBySemester(
  posts: Post[],
  semesters: Qualifier[],
  subjects: Qualifier[],
): {
  groups: SemesterSubjectGroup[];
  unassignedSubjects: Array<{ subject: Qualifier; count: number }>;
} {
  const orderedSemesters = [...semesters].sort((a, b) =>
    a.name.localeCompare(b.name, 'pl', { numeric: true }),
  );
  const semesterIds = new Set(orderedSemesters.map((s) => s.id));

  const groups: SemesterSubjectGroup[] = orderedSemesters
    .map((semester) => {
      const semPosts = posts.filter((p) => p.qualifierIds.includes(semester.id));
      const counts = countPostsPerQualifier(semPosts);
      const semSubjects = subjects
        .map((subject) => ({ subject, count: counts.get(subject.id) ?? 0 }))
        .filter((entry) => entry.count > 0);
      return { semester, totalPosts: semPosts.length, subjects: semSubjects };
    })
    .filter((group) => group.totalPosts > 0);

  const postsWithoutSemester = posts.filter((p) => !p.qualifierIds.some((id) => semesterIds.has(id)));
  const unassignedCounts = countPostsPerQualifier(postsWithoutSemester);
  const unassignedSubjects = subjects
    .map((subject) => ({ subject, count: unassignedCounts.get(subject.id) ?? 0 }))
    .filter((entry) => entry.count > 0);

  return { groups, unassignedSubjects };
}

const QUALIFIER_TYPE_LABELS: Record<string, string> = {
  SUBJECT: 'Przedmiot (SUBJECT)',
  LECTURER: 'Prowadzący (LECTURER)',
  EDITION: 'Edycja (EDITION)',
  SEMESTER: 'Semestr (SEMESTER)',
};

const QUALIFIER_PLACEHOLDERS: Record<string, string> = {
  SUBJECT: 'Np. Technologie Obiektowe',
  LECTURER: 'Np. Michał Idzik',
  EDITION: 'Np. 2026',
  SEMESTER: 'Np. Semestr 8',
};

export function formatQualifierTypeLabel(typeName: string): string {
  return QUALIFIER_TYPE_LABELS[typeName] ?? typeName;
}

export function getQualifierPlaceholder(typeName: string): string {
  return QUALIFIER_PLACEHOLDERS[typeName] ?? 'Wpisz nazwę tagu…';
}

export function formatTagsCountLabel(count: number): string {
  if (count === 1) return '1 tag';
  const mod10 = count % 10;
  const mod100 = count % 100;
  if (mod10 >= 2 && mod10 <= 4 && (mod100 < 12 || mod100 > 14)) {
    return `${count} tagi`;
  }
  return `${count} tagów`;
}
