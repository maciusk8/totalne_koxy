import { useMemo } from 'react';
import { Link } from 'react-router-dom';
import { Button } from '@/shared/ui';
import { getQualifiersByType, QualifierPicker, useQualifiersQuery } from '@/features/qualifiers';
import { useNewPostForm } from '@/features/posts';
import { formatSemesterShort, getFullName } from '@/shared/utils/formatters';
import layout from '@/shared/styles/pageLayout.module.css';
import styles from './NewPostPage.module.css';

export function NewPostPage() {
  const { data: qualifiers = [] } = useQualifiersQuery();
  const {
    activeUser,
    title,
    setTitle,
    body,
    setBody,
    qualifierIds,
    toggleQualifier,
    canSubmit,
    isSubmitting,
    handleSubmit,
  } = useNewPostForm();

  const subjects = useMemo(() => getQualifiersByType(qualifiers, 'SUBJECT'), [qualifiers]);
  const lecturers = useMemo(() => getQualifiersByType(qualifiers, 'LECTURER'), [qualifiers]);
  const editions = useMemo(() => getQualifiersByType(qualifiers, 'EDITION'), [qualifiers]);
  const semesters = useMemo(() => getQualifiersByType(qualifiers, 'SEMESTER'), [qualifiers]);

  return (
    <main className={`${layout.page} ${layout.narrow}`}>
      <section aria-labelledby="ask-title">
        <div className={styles.head}>
          <h1 className={styles.title} id="ask-title">
            Zadaj pytanie
          </h1>
          <p className={styles.lede}>
            Opisz, na czym utknąłeś, i dopnij kontekst zajęć — dzięki temu szybciej trafi do
            właściwych osób.
          </p>
        </div>

        <form className={styles.form} onSubmit={handleSubmit}>
          <div className={styles.field}>
            <label className={styles.label} htmlFor="post-title">
              Tytuł
            </label>
            <input
              id="post-title"
              type="text"
              className={styles.input}
              placeholder="Np. Jak poprawnie zmapować relację @ManyToMany w Spring Data JPA?"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              required
            />
            <span className={styles.hint}>
              Jedno konkretne zdanie — tak, żeby samo mówiło, czego dotyczy problem.
            </span>
          </div>

          <div className={styles.field}>
            <label className={styles.label} htmlFor="post-body">
              Treść pytania
            </label>
            <textarea
              id="post-body"
              className={styles.textarea}
              placeholder="Opisz problem, wklej fragment kodu lub komunikat błędu…"
              value={body}
              onChange={(e) => setBody(e.target.value)}
              rows={8}
              required
            />
          </div>

          <div className={styles.field}>
            <span className={styles.label}>Kontekst zajęć</span>
            <span className={styles.hint}>
              Wszystkie pola są opcjonalne. Możesz wybrać istniejący tag albo dopisać nowy.
            </span>

            <div className={styles.classify}>
              <QualifierPicker
                label="Przedmiot"
                type="SUBJECT"
                options={subjects}
                selectedIds={qualifierIds}
                onToggle={toggleQualifier}
              />
              <QualifierPicker
                label="Prowadzący"
                type="LECTURER"
                options={lecturers}
                selectedIds={qualifierIds}
                onToggle={toggleQualifier}
              />
              <QualifierPicker
                label="Edycja kursu"
                type="EDITION"
                options={editions}
                selectedIds={qualifierIds}
                onToggle={toggleQualifier}
              />
              <QualifierPicker
                label="Semestr"
                type="SEMESTER"
                options={semesters}
                selectedIds={qualifierIds}
                formatLabel={formatSemesterShort}
                onToggle={toggleQualifier}
              />
            </div>
          </div>

          <div className={styles.foot}>
            <span>
              {activeUser ? (
                <>
                  Publikujesz jako <b>{getFullName(activeUser.firstName, activeUser.lastName)}</b>
                </>
              ) : null}
            </span>
            <div className={styles.actions}>
              <Link to="/">
                <Button variant="quiet">Anuluj</Button>
              </Link>
              <Button type="submit" disabled={!canSubmit || isSubmitting}>
                Opublikuj pytanie
              </Button>
            </div>
          </div>
        </form>
      </section>

      <aside className={`${layout.aside} ${styles.tips}`} aria-label="Wskazówki">
        <section>
          <h2 className={layout.asideTitle}>Dobre pytanie</h2>
          <p>
            Wklej minimalny fragment kodu lub dokładny komunikat błędu — bez nich trudno zgadnąć, co
            się dzieje.
          </p>
          <p>
            Napisz w jednym zdaniu, co już sprawdziłeś. Oszczędzisz czas sobie i osobie, która
            odpowiada.
          </p>
        </section>
      </aside>
    </main>
  );
}
