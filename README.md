# Student Overflow (`totalne_koxy`)

Platforma Q&A do wzajemnej nauki dla studentów informatyki (**Spring Boot + PostgreSQL + React/TypeScript**), bez logowania (przełączanie aktywnego studenta w UI) i z elastycznym systemem kwalifikatorów (`SUBJECT`, `LECTURER`, `EDITION`, `SEMESTER`).

> **Pracujesz z AI (Claude Code, Codex, Cursor, Antigravity)?**
> Przeczytaj najpierw [`AGENTS.md`](AGENTS.md) oraz [`ux_slop/AGENTS.md`](ux_slop/AGENTS.md) — w repo obowiązują twarde reguły anty-AI-slop (zakaz domyślnych fontów `Inter`/`Roboto`, fioletowo-neonowych gradientów, fejk KPI i placeholderów).

---

## Wymagania

- **Docker** + **Docker Compose** (PostgreSQL 16)
- **Java 21** (backend Spring Boot — w `backend/` jest wrapper `./gradlew`)
- **Bun** (zalecany) lub **Node.js 20+ z npm** (frontend React/Vite)
- **Python 3** (lokalny podgląd makiet z `ux_slop/`)

---

## 1. Baza danych (PostgreSQL 16 + Docker)

Konfiguracja znajduje się w [`docker-compose.yml`](docker-compose.yml). Przy pierwszym starcie automatycznie ładuje schemat [`schema.sql`](schema.sql) i dane startowe [`seed.sql`](seed.sql).

```bash
docker compose up -d
```

Dane połączenia:
- **Host / port:** `localhost:5432`
- **Baza:** `peerlearning`
- **Użytkownik:** `postgres`
- **Hasło:** `haslo`

Pełny reset bazy i przeładowanie `schema.sql` + `seed.sql` od zera:

```bash
docker compose down -v && docker compose up -d
```

Sprawdzenie logów / czy baza wstała:

```bash
docker compose logs -f db
```

---

## 2. Backend (Spring Boot)

Aplikacja serwerowa znajduje się w katalogu [`backend/`](backend).

```bash
cd backend
./gradlew bootRun
```

Po uruchomieniu:
- **API:** `http://localhost:8080`
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`

Testy backendowe:

```bash
cd backend
./gradlew test
```

> **Uwaga o branchach:** aktualne poprawki backendu pod frontend (dodatkowe endpointy i rozszerzony `seed.sql`) znajdują się na branchu `feature/backend_adjustments`.

---

## 3. Frontend (React + TypeScript + Vite)

Aplikacja React znajduje się w katalogu [`frontend/`](frontend) bezpośrednio na `master` *(opcjonalne rozszerzone endpointy backendu i bogatszy `seed.sql` czekają jeszcze na branchu `feature/backend_adjustments`)*.

```bash
cd frontend
bun install
bun run dev
```

*(Alternatywnie z `npm`: `npm install && npm run dev`.)*

Po uruchomieniu:
- **Frontend:** `http://localhost:5173` (Vite automatycznie proxy'uje `/api/*` → `http://localhost:8080/*`)

Sprawdzenie typów i build produkcyjny:

```bash
cd frontend
bun run typecheck && bun run build
```

---

## 4. Galeria makiet UX (`ux_slop/`)

W katalogu [`ux_slop/`](ux_slop) znajdują się niezależne makiety HTML/CSS (Liquid Glass, PS3 XMB, Win98 / .NET, Modern 2026, Frutiger Aero, Neo-Brutalist, TUI, Hardware Lab, Spatial Canvas, Miller Columns, Study Board) wraz z wspólną przeglądarką [`ux_slop/index.html`](ux_slop/index.html).

### Uruchomienie przeglądarki makiet

Nie otwieraj `index.html` przez `file://` (przeglądarka blokuje wtedy `fetch('./mockups.json')`). Odpal z katalogu głównego repozytorium:

```bash
python3 -m http.server 4177 --bind 127.0.0.1 --directory ux_slop
```

Otwórz w przeglądarce:
- **Galeria wszystkich makiet:** `http://127.0.0.1:4177/`
- Konkretna makieta przez hash, np. `http://127.0.0.1:4177/#liquid-glass`, `#xmb-v2`, `#slop-4`.

### Jak dodać własną makietę z AI

1. Stwórz pojedynczy, samowystarczalny plik `ux_slop/<twoja-nazwa>.html`.
2. Dopisz go do [`ux_slop/mockups.json`](ux_slop/mockups.json) (`id`, `label`, `sub`, `url`).
3. Trzymaj się twardych reguł z [`ux_slop/AGENTS.md`](ux_slop/AGENTS.md) i [`AGENTS.md`](AGENTS.md), żeby modele nie generowały generycznego AI slopu.
4. Nie commituj zrzutów ekranu `.png` do `ux_slop/`.
