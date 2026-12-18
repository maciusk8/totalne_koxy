import { useState } from 'react';
import type { AppUser, Qualifier } from '@/shared/types/domain';
import { Avatar } from '@/shared/ui';
import { formatSemesterShort, getFullName, getInitials } from '@/shared/utils/formatters';
import { useUpdateUserSemesterMutation } from '../../api/useUsersQuery';
import styles from './ProfileHeader.module.css';

export interface ProfileHeaderProps {
  user: AppUser;
  editionName?: string;
  semesterName?: string;
  allSemesters: Qualifier[];
  postsCount: number;
  answersCount: number;
  canEditSemester: boolean;
}

export function ProfileHeader({
  user,
  editionName,
  semesterName,
  allSemesters,
  postsCount,
  answersCount,
  canEditSemester,
}: ProfileHeaderProps) {
  const [editing, setEditing] = useState(false);
  const updateSemester = useUpdateUserSemesterMutation();

  async function handleSemesterChange(value: string) {
    const nextId = value ? Number(value) : null;
    await updateSemester.mutateAsync({ userId: user.id, semesterId: nextId });
    setEditing(false);
  }

  return (
    <header className={styles.header}>
      <Avatar initials={getInitials(user.firstName, user.lastName)} size="xl" toneIndex={user.id - 1} />
      <div>
        <h1 className={styles.name}>{getFullName(user.firstName, user.lastName)}</h1>
        <p className={styles.meta}>
          {editionName ? `Rocznik ${editionName}` : 'Student'}
          {' · '}
          {editing ? (
            <select
              className={styles.select}
              value={user.currentSemesterId ?? ''}
              aria-label="Wybierz semestr"
              onChange={(e) => handleSemesterChange(e.target.value)}
              onBlur={() => setEditing(false)}
              autoFocus
            >
              <option value="">Brak</option>
              {allSemesters.map((sem) => (
                <option key={sem.id} value={sem.id}>
                  {formatSemesterShort(sem.name)}
                </option>
              ))}
            </select>
          ) : (
            <>
              <span>{semesterName ? formatSemesterShort(semesterName) : 'Nie podano semestru'}</span>
              {canEditSemester && (
                <>
                  {' · '}
                  <button type="button" className={styles.editLink} onClick={() => setEditing(true)}>
                    Zmień semestr
                  </button>
                </>
              )}
            </>
          )}
        </p>
        <p className={styles.stats}>
          <b>{postsCount}</b> {postsCount === 1 ? 'pytanie' : 'pytań'}
          {' · '}
          <b>{answersCount}</b> {answersCount === 1 ? 'odpowiedź' : 'odpowiedzi'}
        </p>
      </div>
    </header>
  );
}
