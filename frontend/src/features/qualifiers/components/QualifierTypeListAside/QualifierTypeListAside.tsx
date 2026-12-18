import type { QualifierTypeGroup } from '@/shared/types/domain';
import layout from '@/shared/styles/pageLayout.module.css';
import { formatQualifierTypeLabel, formatTagsCountLabel } from '../../utils/qualifierHelpers';
import styles from './QualifierTypeListAside.module.css';

export interface QualifierTypeListAsideProps {
  selectedType: QualifierTypeGroup | null;
}

export function QualifierTypeListAside({ selectedType }: QualifierTypeListAsideProps) {
  if (!selectedType) return null;

  return (
    <aside className={layout.aside} aria-label="Istniejące tagi w kategorii">
      <section>
        <div className={styles.header}>
          <h2 className={layout.asideTitle}>Istniejące tagi</h2>
          <span className={styles.count}>{formatTagsCountLabel(selectedType.qualifiers.length)}</span>
        </div>
        <p className={styles.category}>{formatQualifierTypeLabel(selectedType.name)}</p>

        {selectedType.qualifiers.length === 0 ? (
          <p className={layout.asideNote}>Brak tagów w tej kategorii.</p>
        ) : (
          <ul className={styles.list}>
            {selectedType.qualifiers.map((item) => (
              <li key={item.id} className={styles.item}>
                <span className={styles.itemName}>{item.name}</span>
                <span className={styles.itemId}>#{item.id}</span>
              </li>
            ))}
          </ul>
        )}
      </section>
    </aside>
  );
}
