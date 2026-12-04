# Student Overflow — Project & Anti-AI-Slop Guidelines

> **PRIORITY ZERO FOR ALL AI AGENTS (Claude Code, Codex, Cursor, Copilot, Antigravity):**
> Every mockup in `ux_slop/` and every React view in `frontend/` MUST follow the Anti-AI-Slop Manifesto below. Generic "vibecoded SaaS" output is strictly rejected.

---

## 1. Anti-AI-Slop Manifesto (Zero Tolerance)

### Explicitly Banned AI Clichés
1. **Banned default AI fonts:** Never use `Inter`, `Roboto`, `Open Sans`, `Poppins`, `Arial`, or bare unstyled `system-ui`. Always choose intentional, high-craft typography pairings (e.g. `IBM Plex Sans` + `JetBrains Mono`, `Space Grotesk` + `IBM Plex Mono`).
2. **Banned generic dark SaaS gradients & neon slop:**
   - Zero purple/indigo/pink mesh blobs or generic linear rainbow gradients.
   - Zero neon-glowing status pills (`box-shadow: 0 0 12px #22c55e` or fluorescent emerald badges).
   - Zero muddy dark glassmorphism unless designing deliberate optical Apple Liquid Glass / PS3 XMB shaders.
3. **Banned bento/card monotony:** Do NOT wrap every trivial text item in `rounded-2xl` floating cards with heavy drop shadows and circular pastel icon badges. Use borders, hairlines, whitespace, or real structural layout geometry.
4. **Banned SaaS marketing clutter & fake dashboards:**
   - Never add useless promotional hero banners or fake KPI stat tiles (`1,240 Questions`, `98% Solved`, `Active Today +12%`).
   - Never use `Lorem ipsum`, `John Doe`, `Jane Smith`, `Course A`, or emoji clutter (`🚀🔥✨💡`).
5. **Banned rainbow tag explosions:** Limit palette accents aggressively. Distinguish qualifiers (`SUBJECT`, `LECTURER`, `EDITION`, `SEMESTER`) with calm, restrained, typographically consistent treatments.

### Visual Quality Gate (Mandatory Before Finishing Any UI/Mockup)
Before declaring any UI or mockup change done:
1. Render and inspect it in a real browser (or headless Chrome screenshot at `1440×900`) — verify zero text clipping, zero overlapping elements, zero horizontal overflow, and high contrast.
2. Check **2-second scannability**: can a student immediately see the question title, subject/code, answer count (or waiting status), and author?
3. Check **restraint**: does one clear primary accent guide the eye cleanly to primary actions?

---

## 2. Domain Model (`schema.sql`) — Stay Strictly Faithful
Student Overflow is a peer-learning Q&A app for computer science students (Spring Boot + PostgreSQL + React/TypeScript):

- **`app_user`**: `id`, `first_name`, `last_name`, `edition_id` (immutable cohort, `EDITION`), `current_semester_id` (mutable `SEMESTER`), `created_at`.
  - **No auth / login / password UI** — switching students happens directly via an active-user selector.
- **`qualifier_type`**: `SUBJECT`, `LECTURER`, `EDITION`, `SEMESTER`.
- **`qualifier`**: `id`, `name`, `qualifier_type_id`. Composable N:M tags via `post_qualifier`.
- **`post`**: `id`, `user_id`, `title`, `data`, `created_at`, `updated_at`, `answer_count`.
- **`answer`**: `id`, `post_id`, `user_id`, `data`, `created_at`, `updated_at`.
  - **Flat answer list** (no nested threads, no upvote/karma/reputation widgets unless explicitly designed in a future change).
- **Content language & realism:** Use realistic Polish CS student threads (e.g. *Technologie Obiektowe*, *Sieci komputerowe*, *Systemy operacyjne*, *Bazy danych*, *Algorytmy i Struktury Danych*) with real code snippets (`Java 21`, `C/POSIX`, `IPv4`, `PostgreSQL`).

---

## 3. UX & Aesthetic Exploration (`ux_slop/`)
When creating or editing HTML mockups in `ux_slop/`:
- Read [`ux_slop/AGENTS.md`](ux_slop/AGENTS.md) first.
- Every mockup must live in a self-contained `ux_slop/<kebab-name>.html` and be registered in `ux_slop/mockups.json` so `ux_slop/index.html` picks it up automatically.
- Feel free to experiment boldly with aesthetic directions AND non-feed UX paradigms (spatial canvas, Miller columns, XMB cross-bar, hardware deck, study board, TUI), as long as the output obeys Section 1 and Section 2 above.
- **Never commit `.png` screenshots** inside `ux_slop/`.

---

## 4. Production Frontend Architecture (`frontend/`)
- **Stack:** React, TypeScript (strict), Vite, TanStack Query, React Router, CSS Modules (`*.module.css`) + CSS custom properties (`tokens.css`).
- **Structure:** `src/app`, `src/pages`, `src/features/<domain>`, `src/shared/ui`, `src/shared/api`, `src/shared/styles`.
- **Separation of concerns:**
  - `*.tsx` — declarative JSX only (no data fetching, no complex logic, no inline style objects).
  - `use*.ts` — state, handlers, derived computations, and TanStack Query hooks.
  - `*.module.css` — component styles using tokens from `tokens.css`.
