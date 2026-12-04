# MIRA Quick Tools Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** เพิ่มการค้นคำใกล้เคียง ปุ่มคัดลอก/ปักหมุด/ดูต้นฉบับ รายการปักหมุด และคำถามล่าสุดให้ MIRA โดยข้อมูลยังอยู่ในมือถือ

**Architecture:** แยกตรรกะค้นหา รายการปักหมุด/ล่าสุด และ UI actions เป็นโมดูล pure UMD ที่ทดสอบด้วย Node ได้ แล้วให้ `app.js` ทำหน้าที่ประสาน IndexedDB กับ DOM เท่านั้น อัปเกรด IndexedDB เป็นเวอร์ชัน 3 และเพิ่ม stores แบบไม่แตะข้อมูลเดิม

**Tech Stack:** Vanilla JavaScript UMD, IndexedDB, HTML/CSS PWA, Node built-in assertions, GitHub Pages

**Spec:** `docs/superpowers/specs/2026-12-04-mira-quick-tools-design.md`

## Global Constraints

- เก็บข้อมูลทั้งหมดในอุปกรณ์ ไม่เพิ่มบัญชี เซิร์ฟเวอร์ หรือ AI API
- รองรับ Android PWA ผ่าน GitHub Pages และใช้งานหลักแบบออฟไลน์
- ใช้สี accent `#FF0034` และรักษาธีมบอลลูนเดิม
- จำกัด pins 100 รายการและ recent questions 20 รายการ
- คำค้นแบบ prefix ต้องยาวอย่างน้อย 3 ตัวอักษรและระบุว่าเป็นผลใกล้เคียง
- การเขียน IndexedDB ต้องสำเร็จระดับ transaction commit ก่อนแจ้งผล

## Review Focus

- คำสั้น 1–2 ตัวอักษรต้องไม่สร้างผลใกล้เคียงผิด ๆ — ทดสอบใน Task 1
- การปักรายการที่ 101 ต้องตัดรายการเก่าที่สุดโดยไม่แตะรายการใหม่ — ทดสอบใน Task 2
- คำถามซ้ำต่างรูปแบบ เช่น `IP VM`/`ip-vm` ต้องเหลือรายการเดียวและย้ายขึ้นบน — ทดสอบใน Task 2
- Clipboard API ถูกปฏิเสธต้องใช้ fallback และยังแจ้งสำเร็จเฉพาะเมื่อคัดลอกได้ — ทดสอบใน Task 3
- เปิดแอปใหม่ต้องสร้าง actions/sources จาก chat metadata ได้ และ clear ระหว่างค้นต้องไม่คืนคำตอบเก่า — ทดสอบใน Task 4

---

### Task 1: Exact and nearby search ranking

**Files:**
- Modify: `web/search-core.js`
- Modify: `web/answer-core.js`
- Test: `web/search-core.test.js`
- Test: `web/answer-core.test.js`

**Interfaces:**
- Consumes: knowledge items `{id,type,title,text,pageNumber?}`
- Produces: `rankKnowledge(items, query)` entries with `{item,score,index,matchType:'exact'|'nearby'}` and `buildAnswerModel(items,query)` carrying `matchType`

- [ ] **Step 1: Write failing ranking tests**

Assert `ipvm`, `IP VM`, and `ip-vm` select the same exact record; a complete phrase in body outranks partial title/body matches; a 1–2 character prefix produces no nearby result; a valid 3+ character prefix returns `matchType: 'nearby'`.

- [ ] **Step 2: Run tests and verify RED**

Run: `node web/search-core.test.js; node web/answer-core.test.js`
Expected: FAIL on match type, phrase priority, or nearby boundary.

- [ ] **Step 3: Implement normalized exact and nearby scoring**

Add `phraseMatch(text,query): boolean` and preserve the existing `normalize`/`compact` API. Rank exact compact phrase matches above all token/prefix matches, and allow prefix matching only for normalized tokens with length at least 3.

- [ ] **Step 4: Prefer the best matching excerpt line**

Update `matchingSnippet(item,query)` so the exact phrase line outranks an earlier partial line, and return `matchType` from the top ranked result.

- [ ] **Step 5: Run tests and verify GREEN**

Run: `node web/search-core.test.js; node web/answer-core.test.js`
Expected: both print their passed messages.

- [ ] **Step 6: Commit**

```bash
git add web/search-core.js web/answer-core.js web/search-core.test.js web/answer-core.test.js
git commit -m "feat: improve exact and nearby search"
```

### Task 2: Pin and recent-question domain/storage

**Files:**
- Create: `web/quick-tools-core.js`
- Create: `web/quick-tools-core.test.js`
- Create: `web/storage-core.js`
- Create: `web/storage-core.test.js`
- Modify: `web/storage.js`
- Modify: `web/index.html`
- Modify: `web/sw.js`

**Interfaces:**
- Consumes: `normalize(query)` from `MiraSearch`
- Produces: `upsertRecent(records,query,createdAt,limit=20)`, `prunePins(records,limit=100)`, and storage methods `listPins()`, `putPin(pin)`, `deletePin(id)`, `listRecentQuestions()`, `putRecentQuestion(record)`, `clearRecentQuestions()`

- [ ] **Step 1: Write failing pure-domain and transaction tests**

Assert normalized duplicate questions move to the top, recent records cap at 20, pins cap at 100 by removing the oldest, and `waitForTransaction(tx)` settles only on `oncomplete` while rejecting `onabort`/`onerror`.

- [ ] **Step 2: Run tests and verify RED**

Run: `node web/quick-tools-core.test.js; node web/storage-core.test.js`
Expected: FAIL because modules/APIs do not exist.

- [ ] **Step 3: Implement pure domain helpers**

Create UMD exports `upsertRecent(records,query,createdAt,limit)` and `oldestIdsToPrune(records,limit)` with deterministic `createdAt` ordering.

- [ ] **Step 4: Upgrade IndexedDB safely**

Open version 3; create `pins` and `recentQuestions` in `onupgradeneeded`; add `onblocked` rejection and close the connection on `versionchange`; make all writes/clears wait for transaction completion.

- [ ] **Step 5: Implement capped storage operations**

Use single readwrite transactions per pin/recent mutation. Pin IDs are UUIDs; recent questions deduplicate by normalized query and cap at 20; pins cap at 100.

- [ ] **Step 6: Register scripts and cache entries**

Load `storage-core.js` and `quick-tools-core.js` before `storage.js`, add both to the service-worker shell, and increment the cache version.

- [ ] **Step 7: Run tests and verify GREEN**

Run: `node web/quick-tools-core.test.js; node web/storage-core.test.js; node web/app-smoke.test.js`
Expected: all pass.

- [ ] **Step 8: Commit**

```bash
git add web/quick-tools-core.js web/quick-tools-core.test.js web/storage-core.js web/storage-core.test.js web/storage.js web/index.html web/sw.js web/app-smoke.test.js
git commit -m "feat: store pins and recent questions"
```

### Task 3: Answer actions, toast, and clipboard fallback

**Files:**
- Modify: `web/chat-ui.js`
- Modify: `web/chat-ui.test.js`
- Modify: `web/index.html`
- Modify: `web/composer.css`

**Interfaces:**
- Consumes: assistant record metadata `{query,sources,pinId?,matchType?}`
- Produces: `renderAnswerActions(metadata,doc)`, `showToast(text,doc)`, and `copyText(text,navigator,doc): Promise<boolean>`

- [ ] **Step 1: Write failing UI helper tests**

Assert Copy/Pin/Source buttons have explicit `data-action`; Source is omitted without sources; `showToast` creates `role=status` and `aria-live=polite`; copy uses Clipboard API first and hidden-textarea fallback after rejection.

- [ ] **Step 2: Run test and verify RED**

Run: `node web/chat-ui.test.js`
Expected: FAIL because new helpers do not exist.

- [ ] **Step 3: Implement structured actions and clipboard helper**

Add `renderAnswerActions(metadata,doc)`, `showToast(text,doc)`, and `copyText(text,navigatorLike,doc)` without copying button labels into the composer.

- [ ] **Step 4: Add mobile visual behavior**

Style action chips with white background, `#FF0034` border, pressed animation, 44px minimum touch target, and an unobtrusive toast above the composer that respects reduced motion.

- [ ] **Step 5: Run test and verify GREEN**

Run: `node web/chat-ui.test.js`
Expected: `chat-ui tests passed`.

- [ ] **Step 6: Commit**

```bash
git add web/chat-ui.js web/chat-ui.test.js web/index.html web/composer.css
git commit -m "feat: add answer quick actions"
```

### Task 4: App orchestration, pins, and recent screens

**Files:**
- Modify: `web/app.js`
- Modify: `web/index.html`
- Modify: `web/styles.css`
- Modify: `web/app-smoke.test.js`
- Create: `web/app-state-core.js`
- Create: `web/app-state-core.test.js`

**Interfaces:**
- Consumes: Task 1 answer model, Task 2 storage API, Task 3 UI helpers
- Produces: persisted structured assistant messages, pin/recent dialogs, and generation-token helpers `beginGeneration(state)` / `isCurrentGeneration(state,token)`

- [ ] **Step 1: Write failing state and integration smoke tests**

Assert stale generation tokens are rejected after clear; assistant records preserve query/sources/actions across reload; pin/recent menu/dialog IDs and handlers are wired; recent excludes save-mode and “จำไว้ว่า” messages.

- [ ] **Step 2: Run tests and verify RED**

Run: `node web/app-state-core.test.js; node web/app-smoke.test.js`
Expected: FAIL on missing state API/UI wiring.

- [ ] **Step 3: Persist and restore structured assistant messages**

Store `{query,sources,matchType,pinId}` in chat metadata and use one `renderChatRecord(record)` path for new and restored messages, including source cards and answer actions.

- [ ] **Step 4: Wire explicit answer actions**

Copy the answer text and toast only on success; create/delete pin then update button state; open saved source cards without placing action labels into the composer.

- [ ] **Step 5: Build pin and recent dialogs**

Add menu counters and card lists. Tapping a pin reconstructs its saved answer without rerunning search; tapping a recent question reruns it; clearing recent leaves chat, pins, notes, and PDFs untouched.

- [ ] **Step 6: Capture valid recent questions**

Record ask-mode submissions only after validation; exclude save mode and prefix-save commands; use storage deduplication.

- [ ] **Step 7: Guard pending answers and storage failures**

Capture composer mode before awaits, invalidate the generation on clear, hide typing in `finally`, and update pin UI only after committed storage success.

- [ ] **Step 8: Run tests and verify GREEN**

Run: `node web/app-state-core.test.js; node web/app-smoke.test.js; node web/chat-ui.test.js`
Expected: all pass.

- [ ] **Step 9: Commit**

```bash
git add web/app.js web/index.html web/styles.css web/app-smoke.test.js web/app-state-core.js web/app-state-core.test.js
git commit -m "feat: integrate pins and recent questions"
```

### Task 5: Backup compatibility and release verification

**Files:**
- Modify: `web/backup-core.js`
- Modify: `web/backup-core.test.js`
- Modify: `web/app.js`
- Modify: `web/storage.js`
- Modify: `web/README.md`
- Modify: `web/sw.js`

**Interfaces:**
- Consumes: pins and knowledge stores
- Produces: backup schema v3 `{version:3,exportedAt,items,pins}` while accepting v1/v2 backups with `pins:[]`

- [ ] **Step 1: Write failing backup compatibility tests**

Assert v3 round-trips items and pins; v1/v2 restore yields empty pins; recent questions never appear; malformed pins reject before any database mutation.

- [ ] **Step 2: Run test and verify RED**

Run: `node web/backup-core.test.js`
Expected: FAIL because schema v3 is unsupported.

- [ ] **Step 3: Implement schema v3 validation**

Export and validate items/pins with required stable fields, convert v1/v2 to `{items,pins:[]}`, and keep recent questions excluded.

- [ ] **Step 4: Restore atomically**

Add `restoreBackup(items,pins)` using one IndexedDB transaction across both stores; distinguish malformed files from transaction/storage failures in user messages.

- [ ] **Step 5: Document and refresh offline shell**

Update the README for nearby search, actions, pins, recents, backup behavior, and installation refresh; increment service-worker cache.

- [ ] **Step 6: Run the full verification suite**

Run: `Get-ChildItem web -Filter *.test.js | Sort-Object Name | ForEach-Object { node $_.FullName; if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE } }`
Expected: every test prints passed and exit code 0.

- [ ] **Step 7: Run repository checks**

Run: `git diff --check; git status --short`
Expected: no whitespace errors; only planned files changed.

- [ ] **Step 8: Commit**

```bash
git add web/backup-core.js web/backup-core.test.js web/app.js web/storage.js web/README.md web/sw.js
git commit -m "feat: back up MIRA pins"
```

- [ ] **Step 9: Deploy and verify HTTPS assets**

Push `main`, wait for GitHub Pages, then verify the live `sw.js` reports the new cache version and the live HTML includes new local scripts. Handset-specific installation verification remains explicit if no connected Android device is available.

