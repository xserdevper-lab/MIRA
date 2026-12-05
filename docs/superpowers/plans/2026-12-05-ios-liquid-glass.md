# MIRA iOS Liquid Glass Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Restyle the MIRA PWA to feel native to current iOS while preserving every existing local-knowledge feature and normal page scrolling.

**Architecture:** Keep the existing static PWA, IndexedDB modules, and page-state code. Introduce one iOS system-token layer in CSS, then apply it consistently to static markup and dynamically generated dashboard/navigation markup. Use progressive enhancement for glass and opaque accessible fallbacks.

**Tech Stack:** HTML, CSS custom properties/media queries, vanilla JavaScript, Node-based unit/smoke tests, GitHub Pages

**Spec:** `docs/superpowers/specs/2026-12-05-ios-liquid-glass-design.md`

## Global Constraints

- Preserve PDF/OCR, notes with images, search, chat history, pins, backup/restore, and local-only storage.
- Use `-apple-system, BlinkMacSystemFont, "SF Pro Text", "Helvetica Neue", system-ui, sans-serif`; remove Kanit and Google Fonts.
- Body text defaults to 17px and interactive targets are at least 44x44px.
- Do not lock `body`, force an iPhone model size, or prevent normal page scrolling.
- Glass belongs only to navigation and controls; content surfaces stay opaque.
- Support Light/Dark Mode, Reduce Motion, Reduce Transparency fallback, safe areas, and non-WebKit browsers.
- Keep MIRA red `#FF0034` as tint; saved bubble colors affect bubbles only.

## Review Focus

- iPhone Safari without `backdrop-filter` must show legible opaque controls.
- Dark Mode must cover dialogs, source cards, dashboard controls, attached images, and custom bubbles.
- Large Thai text must not clip composer controls, tabs, sheets, or dashboard actions.
- Opening the keyboard must not hide the composer or lock the page.
- Dashboard and chat navigation state must remain stable after restyling.

---

### Task 1: iOS system tokens and typography

**Files:**
- Modify: `web/index.html`
- Modify: `web/styles.css`
- Modify: `web/composer.css`
- Modify: `web/app-smoke.test.js`

**Interfaces:**
- Produces: CSS variables for system canvas, labels, separators, tint, solid materials, glass materials, radii, and motion.
- Consumes: existing HTML class names and `--user-bubble` / `--mira-bubble` theme variables.

- [ ] **Step 1: Add failing smoke assertions** for no Google Fonts/Kanit, approved system font stack, system color-scheme, dark mode, reduced motion, reduced transparency fallback, and no `body` scroll lock.
- [ ] **Step 2: Run `node web/app-smoke.test.js`** and verify the new assertions fail.
- [ ] **Step 3: Implement the token layer** and remove external font loading and explicit Kanit declarations.
- [ ] **Step 4: Run `node web/app-smoke.test.js`** and verify it passes.
- [ ] **Step 5: Commit** with `feat: add iOS system visual tokens`.

### Task 2: Navigation bars and dashboard

**Files:**
- Modify: `web/index.html`
- Modify: `web/mira2.js`
- Modify: `web/composer.css`
- Modify: `web/app-smoke.test.js`

**Interfaces:**
- Consumes: Task 1 tokens.
- Produces: centered Chat navigation title, large Dashboard title, Thai bottom navigation labels, glass navigation controls, and safe-area spacing.

- [ ] **Step 1: Add failing smoke assertions** for Thai tab labels, page-specific titles, navigation landmarks, and absence of device-frame/status-bar markup.
- [ ] **Step 2: Run the smoke test** and confirm failure.
- [ ] **Step 3: Update static and generated markup** in `index.html` and `mira2.js` without changing page-state event contracts.
- [ ] **Step 4: Add glass navigation styling** with `@supports` enhancement and opaque fallback.
- [ ] **Step 5: Run all `web/*.test.js` files** and verify they pass.
- [ ] **Step 6: Commit** with `feat: restyle MIRA navigation for iOS`.

### Task 3: Chat, bubbles, and composer

**Files:**
- Modify: `web/composer.css`
- Modify: `web/chat-ui.js`
- Modify: `web/chat-ui.test.js`
- Modify: `web/app-smoke.test.js`

**Interfaces:**
- Consumes: existing message roles, source cards, answer actions, note mode, and Task 1 tokens.
- Produces: iOS bubble hierarchy, Liquid Glass composer, 44px controls, and responsive Thai text behavior.

- [ ] **Step 1: Add failing tests** that preserve message/source/action semantics and assert composer labels and SVG controls remain available.
- [ ] **Step 2: Run targeted tests** and confirm failure for the new visual-contract assertions.
- [ ] **Step 3: Implement bubble, source-card, action-chip, typing, and composer styling** without moving search or storage logic.
- [ ] **Step 4: Add keyboard/safe-area and long-text CSS** without `position: fixed` on the page shell.
- [ ] **Step 5: Run all JavaScript tests** and verify green.
- [ ] **Step 6: Commit** with `feat: apply iOS chat and composer styling`.

### Task 4: Sheets, menus, images, and accessibility fallbacks

**Files:**
- Modify: `web/index.html`
- Modify: `web/composer.css`
- Modify: `web/app-smoke.test.js`

**Interfaces:**
- Consumes: existing drawer/dialog IDs and note image classes.
- Produces: mobile bottom sheets with grabbers, desktop centered-dialog fallback, dark-safe image surfaces, and accessible focus states.

- [ ] **Step 1: Add failing smoke assertions** for sheet grabbers, dialog accessibility, image containment, focus-visible, dark mode, reduced transparency, and minimum control height.
- [ ] **Step 2: Run the smoke test** and confirm failure.
- [ ] **Step 3: Restyle drawer and dialogs as iOS sheets** while preserving their current IDs and event handlers.
- [ ] **Step 4: Style note image picker/preview and library/message images** for both color schemes.
- [ ] **Step 5: Run all JavaScript tests** and verify green.
- [ ] **Step 6: Commit** with `feat: add iOS sheets and accessibility fallbacks`.

### Task 5: PWA theme integration and release verification

**Files:**
- Modify: `web/index.html`
- Modify: `web/manifest.webmanifest`
- Modify: `web/app.js`
- Modify: `web/sw.js`
- Modify: `web/app-smoke.test.js`

**Interfaces:**
- Consumes: final Light/Dark tokens and existing service-worker shell.
- Produces: dynamic browser chrome theme color, refreshed cache version, deployable PWA.

- [ ] **Step 1: Add failing tests** for Light/Dark theme-color meta entries, manifest system-safe colors, and the updated shell files.
- [ ] **Step 2: Run the smoke test** and confirm failure.
- [ ] **Step 3: Implement theme-color integration** and bump the service-worker cache without removing current shell modules.
- [ ] **Step 4: Run `node --check` on changed scripts and every `web/*.test.js` test**; all must pass.
- [ ] **Step 5: Verify `git diff --check`**, deploy to GitHub Pages, and confirm the workflow succeeds.
- [ ] **Step 6: Record the real-iPhone smoke checklist** for later approval; do not claim native-app readiness yet.
- [ ] **Step 7: Commit** with `release: publish MIRA iOS visual prototype`.

## Self-review

- Spec coverage: typography, Liquid Glass scope, navigation hierarchy, chat, sheets, Dark Mode, safe areas, reduced effects, natural scrolling, and PWA deployment are assigned.
- Type consistency: no storage or search interface changes are introduced.
- Proportion: visual contracts are tested in the existing smoke suite; browser-only rendering remains in the later real-iPhone checklist.
