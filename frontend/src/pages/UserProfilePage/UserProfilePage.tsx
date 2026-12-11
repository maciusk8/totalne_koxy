import { useMemo, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, EmptyState, ProseContent } from '@/shared/ui';
import { buildQualifierMap, getQualifiersByType, useQualifiersQuery } from '@/features/qualifiers';
import { QuestionRow, usePostsQuery, useUserAnswersQuery } from '@/features/posts';
import { ProfileHeader, useActiveUser, useUsersQuery } from '@/features/users';
import { formatRelativeTime, getFullName } from '@/shared/utils/formatters';
import layout from '@/shared/styles/pageLayout.module.css';
import styles from './UserProfilePage.module.css';

type ProfileTab = 'posts' | 'answers';

export function UserProfilePage() {
  const { userId } = useParams();
  const numericId = Number(userId);
  const [tab, setTab] = useState<ProfileTab>('posts');

  const { data: users = [] } = useUsersQuery();
  const { data: posts = [] } = usePostsQuery();
  const { data: qualifiers = [] } = useQualifiersQuery();
  const { data: userAnswers = [] } = useUserAnswersQuery(numericId);
  const { activeUser, setActiveUserId } = useActiveUser();

  const qualifierMap = useMemo(() => buildQualifierMap(qualifiers), [qualifiers]);
  const allSemesters = useMemo(() => getQualifiersByType(qualifiers, 'SEMESTER'), [qualifiers]);
  const postMap = useMemo(() => new Map(posts.map((p) => [p.id, p])), [posts]);

  const profileUser = users.find((u) => u.id === numericId);
  const userPosts = useMemo(
    () =>
      posts
        .filter((p) => p.userId === numericId)
        .sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()),
    [posts, numericId],
  );

  if (!profileUser) {
    return (
      <main className={layout.page}>
        <EmptyState
          title="Nie znaleziono studenta"
          description="Wybrany profil nie istnieje."
          action={
            <Link to="/">
              <Button variant="outline">Wróć do pytań</Button>
            </Link>
          }
        />
      </main>
    );
  }

  const editionName = profileUser.editionId ? qualifierMap.get(profileUser.editionId)?.name : undefined;
  const semesterName = profileUser.currentSemesterId
    ? qualifierMap.get(profileUser.currentSemesterId)?.name
    : undefined;

  return (
    <main className={layout.page}>
      <section>
        <ProfileHeader
          user={profileUser}
          editionName={editionName}
          semesterName={semesterName}
          allSemesters={allSemesters}
          postsCount={userPosts.length}
          answersCount={userAnswers.length}
          canEditSemester={activeUser?.id === profileUser.id}
        />

        <div className={styles.tabs} role="tablist">
          <button
            type="button"
            role="tab"
            aria-selected={tab === 'posts'}
            className={`${styles.tab} ${tab === 'posts' ? styles.tabActive : ''}`}
            onClick={() => setTab('posts')}
          >
            Pytania <span>{userPosts.length}</span>
          </button>
          <button
            type="button"
            role="tab"
            aria-selected={tab === 'answers'}
            className={`${styles.tab} ${tab === 'answers' ? styles.tabActive : ''}`}
            onClick={() => setTab('answers')}
          >
            Odpowiedzi <span>{userAnswers.length}</span>
          </button>
        </div>

        {tab === 'posts' ? (
          userPosts.length === 0 ? (
            <EmptyState title="Brak pytań" description="Ten student nie zadał jeszcze żadnego pytania." />
          ) : (
            <ol className={styles.list}>
              {userPosts.map((post) => (
                <QuestionRow
                  key={post.id}
                  post={post}
                  author={profileUser}
                  qualifierMap={qualifierMap}
                  hideAuthor
                />
              ))}
            </ol>
          )
        ) : userAnswers.length === 0 ? (
          <EmptyState title="Brak odpowiedzi" description="Ten student nie dodał jeszcze żadnej odpowiedzi." />
        ) : (
          <div className={styles.answersList}>
            {userAnswers.map((answer) => {
              const parentPost = postMap.get(answer.postId);
              return (
                <article key={answer.id} className={styles.answerRow}>
                  <div className={styles.answerMeta}>
                    {parentPost && (
                      <Link to={`/posts/${parentPost.id}`} className={styles.answerPostTitle}>
                        {parentPost.title}
                      </Link>
                    )}
                    <span>{formatRelativeTime(answer.createdAt)}</span>
                  </div>
                  <ProseContent text={answer.data} compact />
                </article>
              );
            })}
          </div>
        )}
      </section>

      <aside className={layout.aside} aria-label="Inni studenci">
        <section>
          <h2 className={layout.asideTitle}>Przeglądaj jako</h2>
          <ul className={styles.studentList}>
            {users.map((student) => {
              const isCurrentProfile = student.id === profileUser.id;
              const isActive = student.id === activeUser?.id;
              const ed = student.editionId ? qualifierMap.get(student.editionId)?.name : undefined;
              return (
                <li key={student.id}>
                  <Link
                    to={`/users/${student.id}`}
                    className={`${styles.studentItem} ${isCurrentProfile ? styles.studentActive : ''}`}
                    onClick={() => setActiveUserId(student.id)}
                  >
                    <span>{getFullName(student.firstName, student.lastName)}</span>
                    <span className={styles.studentMeta}>{isActive ? 'aktywny' : ed}</span>
                  </Link>
                </li>
              );
            })}
          </ul>
        </section>
        <p className={layout.asideNote}>
          Aplikacja działa bez logowania — kliknięcie studenta przełącza aktywny profil.
        </p>
      </aside>
    </main>
  );
}
