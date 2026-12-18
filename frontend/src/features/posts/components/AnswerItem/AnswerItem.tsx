import { Link } from 'react-router-dom';
import type { Answer, AppUser, Qualifier } from '@/shared/types/domain';
import { Avatar, ProseContent } from '@/shared/ui';
import { formatRelativeTime, getFullName, getInitials } from '@/shared/utils/formatters';
import styles from './AnswerItem.module.css';

export interface AnswerItemProps {
  answer: Answer;
  author?: AppUser;
  edition?: Qualifier;
}

export function AnswerItem({ answer, author, edition }: AnswerItemProps) {
  return (
    <article className={styles.answer}>
      <header className={styles.head}>
        {author && (
          <>
            <Avatar initials={getInitials(author.firstName, author.lastName)} size="xs" toneIndex={author.id - 1} />
            <Link to={`/users/${author.id}`} className={styles.author}>
              {getFullName(author.firstName, author.lastName)}
            </Link>
          </>
        )}
        <span>{formatRelativeTime(answer.createdAt)}</span>
        {edition && (
          <>
            <span className={styles.sep}>·</span>
            <span>rocznik {edition.name}</span>
          </>
        )}
      </header>
      <div className={styles.body}>
        <ProseContent text={answer.data} compact />
      </div>
    </article>
  );
}
