# `frontend/` — Student Overflow Anti-AI-Slop & React Guidelines

> **PRIORITY ZERO FOR ALL AI AGENTS (Claude Code, Codex, Cursor, Copilot, Antigravity):**
> Every React view and CSS module in `frontend/` MUST follow the Anti-AI-Slop rules and clean architecture conventions below. Generic "vibecoded SaaS" UI is strictly rejected.

---

## 1. Anti-AI-Slop Manifesto (Zero Tolerance)

1. **Banned default AI fonts:** NEVER use `Inter`, `Roboto`, `Open Sans`, `Poppins`, `Arial`, or bare unstyled `system-ui`. Use intentional typography pairings (e.g. `IBM Plex Sans` + `JetBrains Mono`).
2. **Banned generic SaaS gradients & neon slop:**
   - Zero purple/indigo/pink mesh blobs or generic linear rainbow gradients.
   - Zero neon-glowing status pills (`box-shadow: 0 0 12px #22c55e` or fluorescent emerald badges).
   - Zero muddy dark glassmorphism unless explicitly implementing an approved Apple Liquid Glass or XMB design system.
3. **Banned bento/card monotony:** Do NOT wrap every trivial element in `rounded-2xl` floating cards with heavy shadows and circular pastel icon badges. Prefer crisp hairlines, structural whitespace, and clear visual hierarchy.
4. **Banned SaaS marketing clutter & fake dashboards:**
   - Never add useless promotional hero banners or fake KPI tiles (`1,240 Questions`, `98% Solved`).
   - Never hardcode `Lorem ipsum`, `John Doe`, `Course A`, or emoji spam (`🚀🔥✨💡`).
5. **Banned rainbow tag explosions:** Keep qualifier tags (`SUBJECT`, `LECTURER`, `EDITION`, `SEMESTER`) restrained and typographically consistent.

### Visual Quality Gate (Mandatory Before Finishing Any UI Task)
1. Inspect rendered views in a real browser / headless screenshot at `1440×900` — verify zero clipping, zero overlapping elements, zero horizontal overflow, and strong contrast.
2. Check **2-second scannability**: title, subject/code, answer count (or waiting status), and author must be readable immediately.
3. Check **restraint**: one clear primary accent guides the eye to primary actions (`Zadaj pytanie`, `Dodaj odpowiedź`).

---

## 2. Domain Model (`../schema.sql`) — Stay Strictly Faithful

- **`app_user`**: `id`, `first_name`, `last_name`, `edition_id` (immutable cohort), `current_semester_id` (mutable), `created_at`.
  - **No auth / login / password UI** — switching students happens directly via the active-user selector.
- **`qualifier_type`**: `SUBJECT`, `LECTURER`, `EDITION`, `SEMESTER`.
- **`post`** & **`answer`**: **flat answer list** (no nested reply threads, no upvote/karma/reputation widgets unless explicitly designed in a future change).
- **Content realism:** Polish CS student threads and real code snippets (`Java 21`, `C/POSIX`, `IPv4`, `PostgreSQL`).

---

## 3. Clean React + TypeScript Architecture

- **Stack:** React, strict TypeScript (`bun run typecheck`), Vite, TanStack Query, React Router, CSS Modules (`*.module.css`) + CSS custom properties (`src/shared/styles/tokens.css`).
- **Folder structure:** `src/app`, `src/pages`, `src/features/<domain>`, `src/shared/ui`, `src/shared/api`, `src/shared/styles`.
- **Separation of concerns:**
  - `*.tsx` — declarative JSX only (no direct `fetch`, no complex state choreography, no inline style objects).
  - `use*.ts` — state, event handlers, derived data, and TanStack Query hooks.
  - `*.module.css` — styling via design tokens from `tokens.css`.
- **No mock data in production code:** fetch from the backend API via `src/shared/api/` (keep mockup exploration isolated in `../ux_slop/`).
