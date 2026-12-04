# `frontend/` — Student Overflow React UI & Architecture Playbook

> **PRIORITY ZERO FOR ALL AI AGENTS (Claude Code, Codex, Cursor, Copilot, Antigravity):**
> Every component, hook, page, and stylesheet in `frontend/` MUST satisfy both the **Anti-AI-Slop Manifesto** and the **Clean React UI Architecture** rules below. Generic "vibecoded SaaS" output is strictly rejected.

---

## 1. Anti-AI-Slop Manifesto (Zero Tolerance)

### Explicitly Banned UI Clichés
1. **Banned default AI fonts:** NEVER use `Inter`, `Roboto`, `Open Sans`, `Poppins`, `Arial`, or bare unstyled `system-ui`. Always use intentional typography pairings loaded in `index.html` and mapped via tokens (e.g. `IBM Plex Sans` + `JetBrains Mono`).
2. **Banned generic SaaS gradients & neon slop:**
   - Zero purple/indigo/pink mesh blobs or generic linear rainbow gradients.
   - Zero neon-glowing status pills (`box-shadow: 0 0 12px #22c55e` or fluorescent green tags).
   - Zero muddy dark glassmorphism unless intentionally implementing an approved optical Liquid Glass or PS3 XMB design system.
3. **Banned bento/card monotony:** Do NOT wrap every trivial text item in `rounded-2xl` floating cards with heavy drop shadows and circular pastel icon badges. Prefer crisp `1px` structural hairlines, disciplined whitespace, and clear visual hierarchy.
4. **Banned marketing fluff & fake dashboards:**
   - Never add decorative hero banners on application feeds or fake KPI stat tiles (`1,240 Questions`, `98% Solved`, `+12% Today`).
   - Never hardcode `Lorem ipsum`, `John Doe`, `Course A`, or emoji clutter (`🚀🔥✨💡`) in UI chrome.
5. **Banned rainbow tag explosions:** Keep qualifiers (`SUBJECT`, `LECTURER`, `EDITION`, `SEMESTER`) calm, scannable, and typographically restrained.

### Visual Discipline
- **Single Primary Accent:** Only ONE primary accent color guides the eye to main actions (`Zadaj pytanie`, `Dodaj odpowiedź`, active selection).
- **Consistent Spacing Rhythm:** Strict `4px / 8px` scale (`4`, `8`, `12`, `16`, `20`, `24`, `32px`). Never invent arbitrary pixel gaps like `13px` or `19px`.
- **Tabular Numerals:** Always apply `font-variant-numeric: tabular-nums` and monospace fonts to reply counts, thread IDs (`#005`), editions (`2023`), timestamps, and shortcuts.
- **2-Second Scannability:** On every feed row, a student must immediately parse: title → subject/code → answer count (or waiting status) → author/lecturer.

---

## 2. Feature-First Architecture & Strict Decomposition

### Folder Structure
```text
frontend/src/
├── app/                   # App shell, Router, QueryClientProvider, ActiveUserProvider
├── pages/                 # Thin route-level compositions (FeedPage, PostDetailPage, UserProfilePage, NewPostPage)
├── features/
│   ├── posts/             # Feed, QuestionRow, PostDetail, AnswerItem, AnswerComposer, NewPostForm
│   ├── qualifiers/        # SubjectNav, FilterDropdown, QualifierPicker, qualifierHelpers
│   └── users/             # ActiveUserMenu, ProfileHeader, ActiveUserContext
└── shared/
    ├── api/               # Typed HTTP client & endpoint adapters
    ├── hooks/             # Domain-agnostic hooks (useClickOutside, useDebounce, etc.)
    ├── styles/            # tokens.css, reset.css, pageLayout.module.css
    ├── types/             # Strict TypeScript interfaces matching backend DTOs
    └── ui/                # Pure design-system primitives (Button, Avatar, EmptyState, ProseContent, Icons)
```

- **Barrel Import Boundary:** Each feature (`posts`, `qualifiers`, `users`) and `shared/ui` exposes ONLY its public API through `index.ts`. Cross-feature imports MUST import from `@/features/<name>`, never deep internal paths.

### Per-Component Decomposition Pattern
Every non-trivial UI piece lives in its own directory separating markup, behavior, and styling cleanly:

```text
QuestionRow/
├── QuestionRow.tsx          # Pure declarative JSX (~40–90 lines max)
├── QuestionRow.module.css   # Scoped CSS Modules using var(--*) tokens only
├── useQuestionRow.ts        # Optional: local UI state, handlers, derived values
└── index.ts                 # Re-export component & public prop types
```

For feature containers & pages (`FeedPage`, `PostDetailPage`, `NewPostPage`):
- Server state (`useQuery` / `useMutation` / `invalidateQueries`) lives strictly in `features/<domain>/api/use*Query.ts`.
- UI state, filter synchronization, form state, and derived selectors live in `features/<domain>/hooks/use*.ts`.
- `.tsx` files receive props or call one view-model hook and render semantic JSX — **no inline `fetch()`, no multi-step `.filter().sort().map()` pipelines inside JSX**.

### Hard Code Rules
1. **Zero CSS in JSX:** Never write `style={{ ... }}` (except genuinely dynamic runtime coordinates or CSS custom properties) and never dump Tailwind utility soup into JSX. All component styling lives in `*.module.css`.
2. **Small, Single-Purpose Components:** If a `.tsx` file grows past ~100 lines or owns multiple visual regions, split out cohesive sub-components.
3. **Zero `any` & Strict Contracts:** Explicit TypeScript interfaces aligned with Spring Boot DTOs and `../schema.sql`.
4. **No Production Mock Data:** Never re-introduce `mockStore` or hardcoded fake feeds inside `frontend/src/`. Use `src/shared/api/` against the backend (`http://localhost:8080` via Vite `/api` proxy). Experimental mockups belong in `../ux_slop/`.

---

## 3. Design Tokens & CSS Modules Craft

- **Single Source of Truth (`src/shared/styles/tokens.css`):** Define all palette roles (`--bg-*`, `--surface-*`, `--border-*`, `--ink-*`, `--accent-*`), font families, spacing, radii, and z-index layers in `tokens.css`.
- **No Magic Colors in Feature CSS:** `*.module.css` files must consume `var(--token)` rather than scattering raw hex colors across 20 files.
- **Full Interactive State Coverage:** Every button, link, tab, row, input, and menu item must deliberately style `:hover`, `:focus-visible`, `[aria-current]` / active, and `:disabled`.
- **Restrained Motion:** Crisp, fast state transitions (`120ms–180ms ease`) for hover/open/close. Never add bouncy spring animations, pulsing status badges, or distracting parallax.

---

## 4. React UI States & Interaction Craft

Real production React UI handles every state deliberately — never design only the "happy populated array" path:

1. **Four Required Async States (Loading / Empty / Error / Success):**
   - **Loading:** Reserve container geometry or show a calm, layout-matched skeleton so the page does not jump (`CLS`) when data arrives. Avoid spinning full-page loaders for small refreshes (`isFetching` vs initial `isLoading`).
   - **Empty:** Render a purposeful `<EmptyState />` explaining *why* it's empty (e.g., active qualifier filters vs no questions yet) with a clear recovery action (*Wyczyść filtry* or *Zadaj pierwsze pytanie*).
   - **Error:** Show a calm inline notice with a working **Spróbuj ponownie** retry button calling `refetch()`. Never fail silently (`catch {}`) or crash with an unhandled promise.
   - **Success:** Immediate cache invalidation after mutations (`queryClient.invalidateQueries`) so created posts, new answers, or semester switches appear immediately without manual reloads.

2. **Forms, Composers & Mutations:**
   - Disable or lock submit controls while `mutation.isPending` is true (prevents duplicate submissions).
   - **Never clear user input on a failed request** — preserve the draft and show clear validation/error text right next to the field.
   - Support keyboard power-user flow inside composers (`⌘+Enter` / `Ctrl+Enter` to submit) alongside explicit buttons.

3. **Technical & Code Content Rendering:**
   - Wrap text-heavy flex/grid children in `min-width: 0` so long titles, package names, or URLs never blow out container widths.
   - Render fenced code blocks and inline code tokens in `JetBrains Mono` with bounded horizontal scrolling (`overflow-x: auto`) or safe wrapping, keeping the surrounding layout intact on all widths.

---

## 5. Accessibility, Semantics & Keyboard UX

- Use native semantic HTML: `<button type="button">` for actions, `<a href>` / `<Link to>` for navigation, `<nav>`, `<main>`, `<aside>`, `<article>`, and `<label htmlFor>` paired with inputs. **Never** attach `onClick` to a `<div>` or `<span>`.
- Provide crisp visible `:focus-visible` outlines (`2px solid var(--accent-primary)`, `offset: 2px`).
- Support `Escape` to dismiss dropdowns/popovers/modals and restore focus cleanly; use shared `useClickOutside` for menus (`ActiveUserMenu`, `FilterDropdown`, `QualifierPicker`).
- Use `aria-expanded`, `aria-haspopup`, and `aria-live="polite"` where dynamic menus or feedback banners appear.

---

## 6. Domain Fidelity (`../schema.sql`)

- **No auth / login / password screens:** Student switching happens directly through `ActiveUserMenu` backed by `app_user`.
- **4 Qualifier Types Only:** `SUBJECT`, `LECTURER`, `EDITION`, `SEMESTER` (plus cohort/semester auto-defaults when creating a post as an active user).
- **Flat Answers:** Keep `<AnswerItem />` in a flat chronological list on `<PostDetailPage />` — do not invent nested reply trees or upvote/karma counters.
- **Language:** All visible UI labels, validation messages, and sample/seed references are in natural technical Polish.

---

## 7. Mandatory Verification Gate Before Completing Work

Before considering any `frontend/` task done:
1. Run `bun run typecheck && bun run build` (must exit with 0 TypeScript and Vite errors).
2. Verify the live UI in a browser (and check screenshots at `1440×900` desktop plus narrow viewports):
   - Confirm zero horizontal overflow, zero clipped text/badges, zero overlapping panels.
   - Confirm loading, empty, and error states render cleanly.
   - Re-check against Section 1: zero `Inter`/`Roboto`, zero neon glows, zero generic AI slop.
