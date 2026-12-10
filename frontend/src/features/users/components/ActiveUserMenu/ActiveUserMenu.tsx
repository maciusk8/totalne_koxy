import { Avatar, CheckIcon, ChevronDownIcon } from '@/shared/ui';
import { buildQualifierMap, useQualifiersQuery } from '@/features/qualifiers';
import { formatSemesterShort, getFullName, getInitials } from '@/shared/utils/formatters';
import { useActiveUserMenu } from './useActiveUserMenu';
import styles from './ActiveUserMenu.module.css';

export function ActiveUserMenu() {
  const { containerRef, open, toggleOpen, activeUser, users, handleSelectUser, handleOpenProfile } =
    useActiveUserMenu();
  const { data: qualifiers = [] } = useQualifiersQuery();
  const qMap = buildQualifierMap(qualifiers);

  if (!activeUser) return null;

  return (
    <div ref={containerRef} className={styles.root}>
      <button
        type="button"
        className={`${styles.trigger} ${open ? styles.triggerOpen : ''}`}
        aria-haspopup="menu"
        aria-expanded={open}
        onClick={toggleOpen}
      >
        <Avatar initials={getInitials(activeUser.firstName, activeUser.lastName)} toneIndex={activeUser.id - 1} />
        <span className={styles.name}>{getFullName(activeUser.firstName, activeUser.lastName)}</span>
        <ChevronDownIcon />
      </button>

      {open && (
        <div className={styles.popover} role="menu">
          <div className={styles.heading}>Przeglądasz jako</div>
          {users.map((user) => {
            const edition = user.editionId ? qMap.get(user.editionId)?.name : null;
            const semester = user.currentSemesterId ? qMap.get(user.currentSemesterId)?.name : null;
            const meta = [edition ? `Rocznik ${edition}` : null, semester ? formatSemesterShort(semester) : null]
              .filter(Boolean)
              .join(', ');
            const isSelected = user.id === activeUser.id;
            return (
              <button
                key={user.id}
                type="button"
                role="menuitemradio"
                aria-checked={isSelected}
                className={`${styles.option} ${isSelected ? styles.optionSelected : ''}`}
                onClick={() => handleSelectUser(user.id)}
              >
                <Avatar initials={getInitials(user.firstName, user.lastName)} toneIndex={user.id - 1} />
                <span className={styles.person}>
                  <span>{getFullName(user.firstName, user.lastName)}</span>
                  <small>{meta}</small>
                </span>
                {isSelected && (
                  <span className={styles.check}>
                    <CheckIcon />
                  </span>
                )}
              </button>
            );
          })}
          <div className={styles.footer}>
            <button type="button" role="menuitem" className={styles.option} onClick={handleOpenProfile}>
              Mój profil
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
