import styles from './Avatar.module.css';

export interface AvatarProps {
  initials: string;
  size?: 'xs' | 'sm' | 'xl';
  toneIndex?: number;
}

const TONE_CLASSES = [styles.tone0, styles.tone1, styles.tone2, styles.tone3];

export function Avatar({ initials, size = 'sm', toneIndex = 0 }: AvatarProps) {
  const toneClass = TONE_CLASSES[Math.abs(toneIndex) % TONE_CLASSES.length];
  return (
    <span className={`${styles.avatar} ${styles[size]} ${toneClass}`} aria-hidden="true">
      {initials}
    </span>
  );
}
