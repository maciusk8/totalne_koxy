import { Link } from 'react-router-dom';
import { Button, EmptyState } from '@/shared/ui';
import {
  formatQualifierTypeLabel,
  formatTagsCountLabel,
  getQualifierPlaceholder,
  QualifierTypeListAside,
  useAddQualifierForm,
} from '@/features/qualifiers';
import layout from '@/shared/styles/pageLayout.module.css';
import styles from './QualifierTypePage.module.css';

export function QualifierTypePage() {
  const {
    types,
    selectedTypeId,
    selectedType,
    name,
    feedback,
    canSubmit,
    isLoading,
    isError,
    isSubmitting,
    refetch,
    handleTypeChange,
    handleNameChange,
    handleSubmit,
  } = useAddQualifierForm();

  if (isLoading) {
    return (
      <main className={`${layout.page} ${layout.narrow}`}>
        <section className={styles.skeleton} aria-busy="true" aria-label="Ładowanie kategorii">
          <div className={styles.skeletonTitle} />
          <div className={styles.skeletonField} />
          <div className={styles.skeletonField} />
        </section>
      </main>
    );
  }

  if (isError) {
    return (
      <main className={layout.page}>
        <EmptyState
          title="Nie udało się pobrać kategorii"
          description="Sprawdź połączenie z serwerem i spróbuj ponownie."
          action={
            <Button variant="outline" onClick={() => refetch()}>
              Spróbuj ponownie
            </Button>
          }
        />
      </main>
    );
  }

  if (types.length === 0) {
    return (
      <main className={layout.page}>
        <EmptyState
          title="Brak kategorii kwalifikatorów"
          description="W systemie nie zdefiniowano jeszcze żadnego typu kwalifikatora."
          action={
            <Link to="/">
              <Button variant="outline">Wróć do pytań</Button>
            </Link>
          }
        />
      </main>
    );
  }

  return (
    <main className={`${layout.page} ${layout.narrow}`}>
      <section aria-labelledby="qualifier-type-title">
        <div className={styles.head}>
          <h1 className={styles.title} id="qualifier-type-title">
            Dodaj tag
          </h1>
          <p className={styles.lede}>
            Wybierz kategorię z listy i dopisz nowy kwalifikator, aby oznaczać nim pytania.
          </p>
        </div>

        <form className={styles.form} onSubmit={handleSubmit}>
          <div className={styles.field}>
            <label className={styles.label} htmlFor="qualifier-type-select">
              Kategoria
            </label>
            <select
              id="qualifier-type-select"
              className={styles.select}
              value={selectedTypeId ?? ''}
              onChange={(e) => handleTypeChange(Number(e.target.value))}
              disabled={isSubmitting}
            >
              {types.map((type) => (
                <option key={type.id} value={type.id}>
                  {formatQualifierTypeLabel(type.name)}
                </option>
              ))}
            </select>
            <span className={styles.hint}>
              Po prawej stronie widzisz wszystkie tagi przypisane już do tej kategorii.
            </span>
          </div>

          <div className={styles.field}>
            <label className={styles.label} htmlFor="qualifier-name">
              Nazwa tagu
            </label>
            <input
              id="qualifier-name"
              type="text"
              className={styles.input}
              placeholder={getQualifierPlaceholder(selectedType?.name ?? '')}
              value={name}
              onChange={(e) => handleNameChange(e.target.value)}
              disabled={isSubmitting}
              required
            />
          </div>

          {feedback && (
            <p
              className={feedback.kind === 'error' ? styles.error : styles.success}
              role={feedback.kind === 'error' ? 'alert' : 'status'}
              aria-live="polite"
            >
              {feedback.message}
            </p>
          )}

          <div className={styles.foot}>
            <span className={styles.metaCount}>
              {selectedType ? formatTagsCountLabel(selectedType.qualifiers.length) : ''}
            </span>
            <div className={styles.actions}>
              <Link to="/">
                <Button variant="quiet">Wróć do pytań</Button>
              </Link>
              <Button type="submit" disabled={!canSubmit || isSubmitting}>
                Dodaj tag
              </Button>
            </div>
          </div>
        </form>
      </section>

      <QualifierTypeListAside selectedType={selectedType} />
    </main>
  );
}
