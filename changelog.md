# Changelog

## M1

### Tydzień 1 (2026-11-27 – 2026-12-04)

**Baza danych**
- Schemat PostgreSQL w `schema.sql`: tabele `app_user`, `qualifier_type`, `qualifier`, `post`, `post_qualifier`, `answer`, indeksy i klucze obce.
- Dane startowe w `seed.sql` oraz konfiguracja lokalnego kontenera PostgreSQL 16 (`docker-compose.yml`, `Baza.md`).

**Backend (Java 25, Spring Boot, Gradle)**
- Inicjalizacja projektu Spring Boot z Gradle Wrapperem (`backend/`).
- Encje JPA (`AppUser`, `Post`, `Answer`, `Qualifier`, `QualifierType`), repozytoria Spring Data oraz audyt dat (`@EnableJpaAuditing`).
- Endpointy odczytu i DTO: `GET /posts`, `GET /posts/{id}` (z listą odpowiedzi), `GET /users`, `GET /users/{id}`.
- Dokumentacja API przez Springdoc / Swagger UI.

**Frontend i UI**
- Aplikacja React + TypeScript + Vite + TanStack Query (`frontend/`): feed pytań z filtrami kwalifikatorów, szczegóły posta z odpowiedziami, formularz dodawania posta, profil użytkownika, warstwa API (`dataSource.ts`).
- Zestaw makiet HTML (`ux_slop/`), dokumentacja uruchomienia w `README.md` i wytyczne UI (`frontend/AGENTS.md`, `ux_slop/AGENTS.md`).

### Tydzień 2 (od 2026-12-10)

**Repozytorium i CI**
- Utworzenie i wypchnięcie brancha `M1` z pierwszego commita (`b46c87e`).
- Workflow GitHub Actions w `.github/workflows/ci.yml`: typecheck i build frontendu (Bun), uruchomienie PostgreSQL 16 z weryfikacją `schema.sql` i `seed.sql`, build oraz testy backendu na JDK 25 (`./gradlew build`), nadanie `+x` dla `backend/gradlew`.

**Baza danych**
- Dodanie tabeli `courses` (`semester_id`, `subject_id`, `lecturer_id`, opcjonalnie `edition_id`) z unikalnym indeksem (`NULLS NOT DISTINCT`) i kluczami obcymi w `schema.sql` oraz wpisów testowych w `seed.sql`.

**Backend — dodawanie odpowiedzi (`feature/odpowiedzi`)**
- Zamiana `AnswerDTO` na Java `record`.
- Zmiana strategii generowania klucza głównego w `Answer` na `GenerationType.IDENTITY`.
- Dodanie `AnswerController` (`POST /posts/{postId}/answer`), logiki zapisu w `AnswerService` (`@Transactional`, `404` przy braku posta/użytkownika) i konstruktora `Answer(AppUser, Post, String)`.
- Dodanie `AnswerRq` (record) oraz walidacji żądań (`spring-boot-starter-validation`, `@Valid`, `@Positive`, `@NotBlank`).
