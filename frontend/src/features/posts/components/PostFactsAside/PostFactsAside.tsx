import { Link } from 'react-router-dom';
import type { Post, Qualifier } from '@/shared/types/domain';
import { resolvePostQualifiers } from '@/features/qualifiers';
import { formatAnswersLabel, formatRelativeTime, formatSemesterShort } from '@/shared/utils/formatters';
import styles from './PostFactsAside.module.css';

export interface PostFactsAsideProps {
  post: Post;
  qualifierMap: Map<number, Qualifier>;
  relatedPosts: Post[];
}

export function PostFactsAside({ post, qualifierMap, relatedPosts }: PostFactsAsideProps) {
  const { subjects, lecturers, editions, semesters } = resolvePostQualifiers(post, qualifierMap);

  return (
    <aside className={styles.aside} aria-label="Szczegóły pytania">
      <section>
        <h2 className={styles.title}>Kontekst zajęć</h2>
        <dl className={styles.facts}>
          <div className={styles.row}>
            <dt>Przedmiot</dt>
            <dd className={subjects.length === 0 ? styles.empty : ''}>
              {subjects.length > 0 ? subjects.map((s) => s.name).join(', ') : 'Nie podano'}
            </dd>
          </div>
          <div className={styles.row}>
            <dt>Prowadzący</dt>
            <dd className={lecturers.length === 0 ? styles.empty : ''}>
              {lecturers.length > 0 ? lecturers.map((l) => l.name).join(', ') : 'Nie podano'}
            </dd>
          </div>
          <div className={styles.row}>
            <dt>Edycja</dt>
            <dd className={editions.length === 0 ? styles.empty : ''}>
              {editions.length > 0 ? editions.map((e) => e.name).join(', ') : 'Nie podano'}
            </dd>
          </div>
          <div className={styles.row}>
            <dt>Semestr</dt>
            <dd className={semesters.length === 0 ? styles.empty : ''}>
              {semesters.length > 0 ? semesters.map((s) => formatSemesterShort(s.name)).join(', ') : 'Nie podano'}
            </dd>
          </div>
        </dl>
      </section>

      {relatedPosts.length > 0 && (
        <section>
          <h2 className={styles.title}>Więcej z tego przedmiotu</h2>
          <ul className={styles.related}>
            {relatedPosts.map((item) => (
              <li key={item.id}>
                <Link to={`/posts/${item.id}`} className={styles.relatedLink}>
                  {item.title}
                </Link>
                <small className={styles.relatedMeta}>
                  {item.answerCount === 0
                    ? 'Bez odpowiedzi'
                    : `${item.answerCount} ${formatAnswersLabel(item.answerCount)}`}
                  {' · '}
                  {formatRelativeTime(item.createdAt)}
                </small>
              </li>
            ))}
          </ul>
        </section>
      )}
    </aside>
  );
}
