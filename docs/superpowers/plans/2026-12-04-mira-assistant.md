# MIRA Assistant Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** เปลี่ยน MIRA PWA จากช่องค้นหาพื้นฐานให้เป็นผู้ช่วยสนทนาในเครื่องที่เก็บประวัติ ตอบพร้อมแหล่งข้อมูล คำถามต่อยอด สถานะกำลังค้นหา และสีบอลลูนที่ปรับได้

**Architecture:** แยกตรรกะที่ทดสอบได้ออกจาก `web/app.js` เป็นโมดูล UMD แบบเดียวกับ `search-core.js`: answer model, chat history, color theme และ backup policy ส่วน `app.js` ทำ orchestration ระหว่าง IndexedDB กับ DOM เท่านั้น หน้าเว็บยังเป็น static PWA และไม่เพิ่ม backend หรือ generative AI

**Tech Stack:** HTML/CSS/JavaScript, IndexedDB, localStorage, Node built-in test/assert, GitHub Pages PWA

**Spec:** `docs/superpowers/specs/2026-12-04-mira-assistant-design.md`

## Global Constraints

- Static PWA บน GitHub Pages; ไม่มีบัญชี backend หรือ API key
- PDF/โน้ตและประวัติแชตอยู่ใน IndexedDB; สีบอลลูนอยู่ใน localStorage
- ไฟล์สำรองรวม PDF/โน้ตเท่านั้น ไม่รวมประวัติแชตหรือสี
- MIRA ลงท้ายคำตอบด้วย “ค่ะ” เพียงครั้งเดียว และห้ามแต่งข้อเท็จจริงที่ไม่มีในข้อมูล
- ฟอนต์ Kanit; สี MIRA เริ่มต้น `#FF0034`; สีผู้ใช้เริ่มต้น `#E9E9EC`
- ห้ามล็อกทั้งหน้าด้วย `position: fixed` หรือ `overflow: hidden`
- animation 150–250 ms และต้องเคารพ `prefers-reduced-motion`

## Review Focus

- IndexedDB ถูกปฏิเสธ/เต็ม: ต้องแจ้งว่าบันทึกไม่สำเร็จและไม่เพิ่มข้อความยืนยันปลอม — Task 2
- คำถามสั้นหรือมีช่องว่าง/ขีดต่างกัน เช่น `ipvm`/`ip vm`: ต้องจัดอันดับแหล่งที่ตรงจริงก่อน — Task 1
- หลายแหล่งมีคำคล้ายกัน: ห้ามผสมข้อความเป็นข้อเท็จจริงเดียวและแสดงสูงสุด 3 การ์ด — Task 1
- สีบอลลูนอ่อน/เข้มทุก preset: ตัวอักษรต้องผ่านเกณฑ์ contrast ที่กำหนด — Task 4
- backup/restore หลังมีแชตและสี: ต้องไม่ส่งออกหรือลบข้อมูลสองชนิดนี้ — Task 5

---

### Task 1: Structured local answer engine

**Files:**
- Create: `web/answer-core.js`
- Create: `web/answer-core.test.js`
- Modify: `web/search-core.js`
- Modify: `web/search-core.test.js`

**Interfaces:**
- Consumes: `{id,type,title,text,pageNumber?}` knowledge items and `query: string`
- Produces: `buildAnswerModel(items, query): {status:'found'|'empty', answer:string, sources:SourceCard[], suggestions:string[]}`; `SourceCard` has `itemId,type,title,snippet,pageNumber?`

- [ ] **Step 1: Write failing tests for phrase ranking, `ipvm`/`ip vm`, no-result, no cross-source text mixing, maximum three sources, and suggestions derived only from result metadata**

Run: `node web/answer-core.test.js && node web/search-core.test.js`
Expected: FAIL because `answer-core.js`/new ranking APIs do not exist

- [ ] **Step 2: Implement `rankKnowledge(items, query)` in `search-core.js` and `buildAnswerModel(items, query)` in `answer-core.js`**

Full compact phrase match scores above token matches; every snippet stays attached to its own item; return at most 3 sources and deterministic suggestions such as `ดูรายละเอียด`, `ดูแหล่งข้อมูลทั้งหมด`, `ค้นคำใกล้เคียง`

- [ ] **Step 3: Run answer/search tests**

Run: `node web/answer-core.test.js && node web/search-core.test.js`
Expected: both print passed and exit 0

- [ ] **Step 4: Commit**

Run: `git add web/answer-core.js web/answer-core.test.js web/search-core.js web/search-core.test.js && git commit -m "feat: build structured local answers"`

### Task 2: Persistent chat history

**Files:**
- Create: `web/chat-core.js`
- Create: `web/chat-core.test.js`
- Create: `web/storage.js`
- Modify: `web/app.js`
- Modify: `web/index.html`

**Interfaces:**
- Consumes: answer models from Task 1
- Produces: `createChatMessage(role,text,metadata,now)`, `trimHistory(messages,limit=200)`, `storage.listChat()`, `storage.appendChat(message)`, `storage.clearChat()`

- [ ] **Step 1: Write failing tests for role validation, timestamp/source preservation, “ค่ะ” exactly once, stable ordering, and trimming to the newest 200 messages**

Run: `node web/chat-core.test.js`
Expected: FAIL because `chat-core.js` does not exist

- [ ] **Step 2: Implement pure chat record functions in `chat-core.js`**

Use roles `user|mira`; store answer source IDs and suggestions as metadata; append “ค่ะ” only for MIRA text that does not already end with it

- [ ] **Step 3: Implement IndexedDB chat store in `storage.js` and migrate the current `items` database without deleting existing knowledge**

On storage failure reject with an error for the UI; never report a successful save before the transaction completes

- [ ] **Step 4: Integrate history load/append/clear in `app.js` and add “ล้างประวัติแชต” to the menu**

- [ ] **Step 5: Run tests and browser smoke check**

Run: `node web/chat-core.test.js && node --check web/storage.js && node --check web/app.js`
Expected: tests pass and syntax checks exit 0; reload retains messages; clear removes only chat

- [ ] **Step 6: Commit**

Run: `git add web/chat-core.js web/chat-core.test.js web/storage.js web/app.js web/index.html && git commit -m "feat: persist MIRA chat history"`

### Task 3: Assistant conversation UI

**Files:**
- Create: `web/chat-ui.js`
- Create: `web/chat-ui.test.js`
- Modify: `web/index.html`
- Modify: `web/composer.css`
- Modify: `web/styles.css`
- Modify: `web/app.js`

**Interfaces:**
- Consumes: chat records and answer models from Tasks 1–2
- Produces: `renderMessage(record)`, `renderSources(cards,query)`, `renderSuggestions(labels)`, `showTyping()`, `hideTyping()`

- [ ] **Step 1: Write failing markup tests for user-right/MIRA-left roles, source-card item IDs, suggestion actions, typing semantics, and escaped untrusted text**

Run: `node web/chat-ui.test.js`
Expected: FAIL because `chat-ui.js` does not exist

- [ ] **Step 2: Implement safe DOM rendering in `chat-ui.js` using `textContent` and created elements, never knowledge-derived `innerHTML`**

- [ ] **Step 3: Implement the approved mobile layout and interactions**

Header: M avatar/name left and three-dot menu right. Chat: user gray right, MIRA red left, source cards, maximum 3 suggestion chips, 3-dot typing bubble. Composer: note/save left, input center, send right. Source card opens a dialog and highlights query with DOM spans

- [ ] **Step 4: Add 150–250 ms transitions and `@media (prefers-reduced-motion: reduce)` fallback**

- [ ] **Step 5: Run UI tests and static syntax checks**

Run: `node web/chat-ui.test.js && node --check web/chat-ui.js && node --check web/app.js`
Expected: pass; manual mobile-width check shows readable bubbles and tappable source cards

- [ ] **Step 6: Commit**

Run: `git add web/chat-ui.js web/chat-ui.test.js web/index.html web/composer.css web/styles.css web/app.js && git commit -m "feat: add MIRA assistant conversation UI"`

### Task 4: Preset chat colors

**Files:**
- Create: `web/theme-core.js`
- Create: `web/theme-core.test.js`
- Modify: `web/index.html`
- Modify: `web/composer.css`
- Modify: `web/app.js`

**Interfaces:**
- Produces: `CHAT_PRESETS`, `readableTextColor(hex): '#000000'|'#FFFFFF'`, `loadTheme(storage)`, `saveTheme(storage,theme)`, `applyTheme(root,theme)`

- [ ] **Step 1: Write failing tests for the exact 6+6 preset values, defaults, invalid-storage fallback, reset, and readable text on every preset**

Run: `node web/theme-core.test.js`
Expected: FAIL because `theme-core.js` does not exist

- [ ] **Step 2: Implement preset/contrast/persistence functions in `theme-core.js`**

Use WCAG relative luminance and select the higher-contrast black/white text; reject colors outside the preset lists when loading

- [ ] **Step 3: Add “สีของแชต” settings dialog with two swatch groups, live preview, and reset**

- [ ] **Step 4: Run theme tests and syntax checks**

Run: `node web/theme-core.test.js && node --check web/app.js`
Expected: pass; changing each group updates only its matching bubble

- [ ] **Step 5: Commit**

Run: `git add web/theme-core.js web/theme-core.test.js web/index.html web/composer.css web/app.js && git commit -m "feat: add preset chat colors"`

### Task 5: Backup policy and PWA integration

**Files:**
- Create: `web/backup-core.js`
- Create: `web/backup-core.test.js`
- Create: `web/app-smoke.test.js`
- Modify: `web/app.js`
- Modify: `web/index.html`
- Modify: `web/sw.js`

**Interfaces:**
- Consumes: knowledge items from storage
- Produces: `createKnowledgeBackup(items): {version:2,items}`, `validateKnowledgeBackup(payload)`

- [ ] **Step 1: Write failing tests proving backup exports PDF/notes but excludes chat/theme, restore validation rejects malformed records, and restore leaves unrelated state untouched**

Run: `node web/backup-core.test.js`
Expected: FAIL because `backup-core.js` does not exist

- [ ] **Step 2: Implement version-2 knowledge-only backup/validation and integrate export/restore**

Keep compatibility with version 1 knowledge backups; restore only the knowledge store

- [ ] **Step 3: Add static smoke tests for required scripts, manifest, service-worker shell entries, no viewport-lock CSS, and accessible labels for menu/composer/dialog actions**

Run: `node web/app-smoke.test.js`
Expected: FAIL until all new modules/assets are wired

- [ ] **Step 4: Update `index.html` script order and increment the service-worker cache**

Load core modules before `app.js`; include every runtime local asset in `SHELL`; delete old caches on activate

- [ ] **Step 5: Run the full suite**

Run: `node web/search-core.test.js && node web/answer-core.test.js && node web/chat-core.test.js && node web/chat-ui.test.js && node web/theme-core.test.js && node web/backup-core.test.js && node web/app-smoke.test.js && node --check web/app.js && node --check web/sw.js`
Expected: all tests pass with no syntax errors

- [ ] **Step 6: Commit**

Run: `git add web docs && git commit -m "test: verify MIRA Assistant PWA integration"`

### Task 6: Publish and handset acceptance

**Files:**
- Modify: `README.md`
- Modify: `.github/workflows/pages.yml` only if deployment verification reveals a workflow defect

**Interfaces:**
- Consumes: completed PWA and tests from Tasks 1–5
- Produces: deployed `https://xserdevper-lab.github.io/MIRA/`

- [ ] **Step 1: Update README with MIRA Assistant features, local-data behavior, chat-history retention, and backup exclusions**

- [ ] **Step 2: Run the full Task 5 suite from a clean working tree**

Expected: every test exits 0 and `git diff --check` is clean

- [ ] **Step 3: Push `main`, wait for the Pages workflow, and verify the deployed revision/assets over HTTPS**

- [ ] **Step 4: Perform handset acceptance**

Verify: add/reload chat history; `ipvm` finds `ip vm`; source card opens; suggestions do not invent content; both color groups persist; backup excludes chat/theme; reduced-motion mode remains usable

- [ ] **Step 5: Commit any documentation-only acceptance notes**

Run: `git add README.md && git commit -m "docs: document MIRA Assistant usage"`
