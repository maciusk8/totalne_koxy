# `ux_slop/` — Rules for AI-Generated UX & UI Mockups

> **Read root `../AGENTS.md` first.** This directory is a shared sandbox where anyone on the team can prototype bold visual styles and non-standard UX flows using AI — **without producing AI slop**.

---

## Strict Non-Negotiables (Every Mockup Must Pass These)

1. **Banned Fonts:** NEVER use `Inter`, `Roboto`, `Open Sans`, `Poppins`, `Arial`, or bare `system-ui`.
   - Load real characterful pairings via Google Fonts, e.g. `IBM Plex Sans` + `JetBrains Mono` or `Space Grotesk` + `IBM Plex Mono`.
2. **Banned Visual Slop:**
   - NO default purple/blue gradient backgrounds, NO neon glowing borders/pills (`box-shadow: 0 0 12px #22c55e`), NO rainbow gradient buttons, NO decorative floating spheres over generic dark cards, NO emoji spam (`🚀🔥✨`).
   - If you do Glass / Retro / Brutalist / Hardware / TUI / PS3 XMB, commit 100% to the authentic craft of that medium — not a diluted Tailwind template.
3. **Banned Placeholder Garbage:**
   - NO `Lorem ipsum`, `John Doe`, `Subject 1`, or fake KPI metric cards (`+24% this week`).
   - Use realistic Polish CS content matching `schema.sql` (`5. semestr`, *Technologie Obiektowe*, *Sieci komputerowe*, *Systemy operacyjne*, *Bazy danych*, Java/C/SQL snippets, `Jan Kowalski · 2023`, `Anna Nowak`, `dr hab. Adam Kowalczyk`).
4. **Domain Accuracy (`schema.sql`):**
   - No login/register forms — active student switcher only.
   - No upvotes/karma/points badges.
   - Flat answers (no nested comment trees).
5. **Scope Isolation:**
   - Do **NOT** edit files in `frontend/` or `backend/` while exploring mockups in `ux_slop/`.
   - Do **NOT** commit `.png` screenshots into `ux_slop/` (keep screenshots outside the repository if testing visually).

---

## How to Add a New Mockup (2 Steps)

1. **Create one self-contained file:** `ux_slop/<kebab-name>.html` (all CSS + optional vanilla JS inline in that file; CDN Google Fonts allowed).
2. **Register it in `ux_slop/mockups.json`:** append one JSON object:
   ```json
   {
     "id": "<kebab-name>",
     "label": "<Short Name in Top Bar>",
     "sub": "<2-4 words explaining style/UX>",
     "url": "./<kebab-name>.html"
   }
   ```
3. **Visual Self-Check:** Serve `ux_slop/` locally (`python3 -m http.server 4177 --bind 127.0.0.1 --directory ux_slop`) and inspect your mockup at `1440×900` (and verify its `?theme=dark` / interactive toggles if present) for contrast, clipping, code overflow, and alignment before finishing.
