# `ux_slop/` — Anti-AI-Slop Rules for UX & UI Mockups

> **PRIORITY ZERO FOR ALL AI AGENTS (Claude Code, Codex, Cursor, Copilot, Antigravity):**
> This directory is a shared sandbox for experimenting with bold visual directions and non-feed UX paradigms. Every mockup MUST obey the Anti-AI-Slop rules below — generic "vibecoded SaaS" output is strictly rejected.

---

## 1. Anti-AI-Slop Manifesto (Zero Tolerance)

1. **Banned default AI fonts:** NEVER use `Inter`, `Roboto`, `Open Sans`, `Poppins`, `Arial`, or bare unstyled `system-ui`. Always choose intentional, high-craft pairings (e.g. `IBM Plex Sans` + `JetBrains Mono`, `Space Grotesk` + `IBM Plex Mono`).
2. **Banned generic SaaS gradients & neon slop:**
   - Zero purple/indigo/pink mesh blobs or generic linear rainbow gradients.
   - Zero neon-glowing status pills (`box-shadow: 0 0 12px #22c55e` or fluorescent emerald badges).
   - Zero muddy generic glassmorphism (if designing Liquid Glass or PS3 XMB shaders, commit 100% to crisp optical specular edges and restraint).
3. **Banned bento/card monotony:** Do NOT wrap every trivial text item in `rounded-2xl` floating cards with heavy drop shadows and circular pastel icon badges. Use borders, hairlines, whitespace, or authentic layout geometry.
4. **Banned SaaS marketing clutter & fake dashboards:**
   - Never add useless promotional hero banners or fake KPI stat tiles (`1,240 Questions`, `98% Solved`, `+24% this week`).
   - Never use `Lorem ipsum`, `John Doe`, `Jane Smith`, `Course A`, or emoji clutter (`🚀🔥✨💡`).
5. **Banned rainbow tag explosions:** Distinguish qualifiers (`SUBJECT`, `LECTURER`, `EDITION`, `SEMESTER`) with calm, restrained, typographically consistent treatments.

---

## 2. Domain Rules (`../schema.sql`) — Stay Strictly Faithful

- **`app_user`**: active-user selector only (**no auth, login, register, or password UI**).
- **`qualifier_type`**: `SUBJECT`, `LECTURER`, `EDITION`, `SEMESTER`.
- **Flat answers:** no nested comment trees, no upvotes/karma/points widgets.
- **Realistic Polish CS content:** e.g. *Technologie Obiektowe*, *Sieci komputerowe*, *Systemy operacyjne*, *Bazy danych*, *Algorytmy i Struktury Danych* with real code snippets (`Java 21`, `C/POSIX`, `IPv4`, `PostgreSQL`) and realistic Polish student/lecturer names.

---

## 3. Workflow (How to Add a Mockup Without Touching Prod Code)

1. Create one self-contained HTML file: `ux_slop/<kebab-name>.html` (CSS + optional vanilla JS inline; Google Fonts via CDN allowed).
2. Register it in `ux_slop/mockups.json`:
   ```json
   {
     "id": "<kebab-name>",
     "label": "<Short Name in Top Bar>",
     "sub": "<2-4 words explaining style/UX>",
     "url": "./<kebab-name>.html"
   }
   ```
3. **Scope isolation & visual gate:**
   - Do **NOT** edit `../frontend/` or `../backend/` when prototyping in `ux_slop/`.
   - **Never commit `.png` screenshots** into `ux_slop/`.
   - Before finishing, serve locally (`python3 -m http.server 4177 --bind 127.0.0.1 --directory ux_slop`) and inspect at `1440×900` (check high contrast, zero clipping, zero overlap, <2s scannability, single clear accent).
