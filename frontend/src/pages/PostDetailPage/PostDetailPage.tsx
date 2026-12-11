import { useMemo } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Avatar, Button, EmptyState, ProseContent } from '@/shared/ui';
import { buildQualifierMap, resolvePostQualifiers, useQualifiersQuery } from '@/features/qualifiers';
import {
  AnswerComposer,
  AnswerItem,
  PostFactsAside,
  usePostAnswersQuery,
  usePostDetailQuery,
  usePostsQuery,
} from '@/features/posts';
import { useUsersQuery } from '@/features/users';
import {
  formatAnswersLabel,
  formatRelativeTime,
  formatSemesterShort,
  getFullName,
  getInitials,
} from '@/shared/utils/formatters';
import layout from '@/shared/styles/pageLayout.module.css';
import styles from './PostDetailPage.module.css';

export function PostDetailPage() {
  const { postId } = useParams();
  const numericId = Number(postId);

  const { data: post, isLoading } = usePostDetailQuery(numericId);
  const { data: answers = [] } = usePostAnswersQuery(numericId);
  const { data: allPosts = [] } = usePostsQuery();
  const { data: qualifiers = [] } = useQualifiersQuery();
  const { data: users = [] } = useUsersQuery();

  const qualifierMap = useMemo(() => buildQualifierMap(qualifiers), [qualifiers]);
  const userMap = useMemo(() => new Map(users.map((u) => [u.id, u])), [users]);

  const relatedPosts = useMemo(() => {
    if (!post) return [];
    const { subjects } = resolvePostQualifiers(post, qualifierMap);
    const subjectIds = new Set(subjects.map((s) => s.id));
    if (subjectIds.size === 0) return [];
    return allPosts
      .filter((p) => p.id !== post.id && p.qualifierIds.some((id) => subjectIds.has(id)))
      .slice(0, 4);
  }, [post, allPosts, qualifierMap]);

  if (isLoading) return null;

  if (!post) {
    return (
      <main className={layout.page}>
        <EmptyState
          title="Nie znaleziono pytania"
          description="Ten wątek nie istnieje albo został usunięty."
          action={
            <Link to="/">
              <Button variant="outline">Wróć do pytań</Button>
            </Link>
          }
        />
      </main>
    );
  }

  const author = userMap.get(post.userId);
  const { subjects } = resolvePostQualifiers(post, qualifierMap);
  const authorEdition = author?.editionId ? qualifierMap.get(author.editionId)?.name : null;
  const authorSemester =
    author?.currentSemesterId ? qualifierMap.get(author.currentSemesterId)?.name : null;

  return (
    <main className={`${layout.page} ${layout.narrow}`}>
      <article>
        {subjects.length > 0 && (
          <div className={styles.kicker}>{subjects.map((s) => s.name).join(' · ')}</div>
        )}
        <h1 className={styles.title}>{post.title}</h1>

        {author && (
          <div className={styles.byline}>
            <Avatar initials={getInitials(author.firstName, author.lastName)} size="xs" toneIndex={author.id - 1} />
            <Link to={`/users/${author.id}`} className={styles.author}>
              {getFullName(author.firstName, author.lastName)}
            </Link>
            <span>zapytał {formatRelativeTime(post.createdAt)}</span>
            {(authorEdition || authorSemester) && (
              <>
                <span className={styles.sep}>·</span>
                <span>
                  {[authorEdition ? `rocznik ${authorEdition}` : null, authorSemester ? formatSemesterShort(authorSemester) : null]
                    .filter(Boolean)
                    .join(', ')}
                </span>
              </>
            )}
          </div>
        )}

        <div className={styles.body}>
          <ProseContent text={post.data} />
        </div>

        <div className={styles.answersHead}>
          <h2>
            {answers.length === 0
              ? 'Brak odpowiedzi'
              : `${answers.length} ${formatAnswersLabel(answers.length)}`}
          </h2>
        </div>

        <section aria-label="Odpowiedzi">
          {answers.map((answer) => {
            const answerAuthor = userMap.get(answer.userId);
            const edition = answerAuthor?.editionId ? qualifierMap.get(answerAuthor.editionId) : undefined;
            return (
              <AnswerItem
                key={answer.id}
                answer={answer}
                author={answerAuthor}
                edition={edition}
              />
            );
          })}
        </section>

        <AnswerComposer postId={post.id} />
      </article>

      <PostFactsAside post={post} qualifierMap={qualifierMap} relatedPosts={relatedPosts} />
    </main>
  );
}
