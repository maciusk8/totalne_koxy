import { useState, type FormEvent } from 'react';
import { Button } from '@/shared/ui';
import { useActiveUser } from '@/features/users';
import { getFullName } from '@/shared/utils/formatters';
import { useCreateAnswerMutation } from '../../api/usePostsQuery';
import styles from './AnswerComposer.module.css';

export interface AnswerComposerProps {
  postId: number;
}

export function AnswerComposer({ postId }: AnswerComposerProps) {
  const [text, setText] = useState('');
  const { activeUser } = useActiveUser();
  const createAnswer = useCreateAnswerMutation();

  async function handleSubmit(event: FormEvent) {
    event.preventDefault();
    if (!activeUser || !text.trim()) return;
    await createAnswer.mutateAsync({ postId, userId: activeUser.id, data: text });
    setText('');
  }

  return (
    <section className={styles.reply} aria-label="Twoja odpowiedź">
      <h3 className={styles.heading}>Twoja odpowiedź</h3>
      <form onSubmit={handleSubmit}>
        <textarea
          className={styles.textarea}
          placeholder="Napisz, jak byś to rozwiązał…"
          value={text}
          onChange={(e) => setText(e.target.value)}
          rows={5}
        />
        <div className={styles.foot}>
          <span>
            {activeUser ? (
              <>
                Odpowiadasz jako <b>{getFullName(activeUser.firstName, activeUser.lastName)}</b>
              </>
            ) : null}
          </span>
          <Button type="submit" disabled={!text.trim() || createAnswer.isPending}>
            Dodaj odpowiedź
          </Button>
        </div>
      </form>
    </section>
  );
}
