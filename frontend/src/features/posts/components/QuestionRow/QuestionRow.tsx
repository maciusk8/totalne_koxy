import { Link } from 'react-router-dom';
import type { AppUser, Post, Qualifier } from '@/shared/types/domain';
import { Avatar } from '@/shared/ui';
import { formatPostMetaLine, resolvePostQualifiers } from '@/features/qualifiers';
import {
  formatAnswersLabel,
  formatRelativeTime,
  getFullName,
  getInitials,
} from '@/shared/utils/formatters';
import styles from './QuestionRow.module.css';

export interface QuestionRowProps {
  post: Post;
  author?: AppUser;
  qualifierMap: Map<number, Qualifier>;
  hideAuthor?: boolean;
}

export function QuestionRow({ post, author, qualifierMap, hideAuthor = false }: QuestionRowProps) {
  const { subjects } = resolvePostQualifiers(post, qualifierMap);
  const metaLine = formatPostMetaLine(post, qualifierMap);
  const excerpt = post.data.replace(/```[\s\S]*?```/g, '').replace(/`/g, '').trim();

  return (
    <li className={styles.row}>
      <div className={styles.body}>
        {subjects.length > 0 && (
          <div className={styles.kicker}>{subjects.map((s) => s.name).join(' · ')}</div>
        )}
        <Link to={`/posts/${post.id}`} className={styles.title}>
          {post.title}
        </Link>
        <p className={styles.excerpt}>{excerpt}</p>
        <div className={styles.byline}>
          {!hideAuthor && author && (
            <>
              <Avatar initials={getInitials(author.firstName, author.lastName)} size="xs" toneIndex={author.id - 1} />
              <Link to={`/users/${author.id}`} className={styles.author}>
                {getFullName(author.firstName, author.lastName)}
              </Link>
            </>
          )}
          <span>{formatRelativeTime(post.createdAt)}</span>
          {metaLine && (
            <>
              <span className={styles.sep}>·</span>
              <span>{metaLine}</span>
            </>
          )}
        </div>
      </div>

      <Link
        to={`/posts/${post.id}`}
        className={`${styles.answers} ${post.answerCount === 0 ? styles.unanswered : ''}`}
      >
        {post.answerCount === 0 ? (
          <span>Bez odpowiedzi</span>
        ) : (
          <>
            <strong>{post.answerCount}</strong>
            <span>{formatAnswersLabel(post.answerCount)}</span>
          </>
        )}
      </Link>
    </li>
  );
}
