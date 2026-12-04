# MIRA Fixed Viewport Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** ล็อกหน้าหลัก MIRA ไว้เต็มจอและให้เลื่อนได้เฉพาะรายการข้อความ โดยช่องพิมพ์ไม่ถูกคีย์บอร์ด iPhone บัง

**Architecture:** ใช้ CSS grid สามแถวใน app shell และ CSS variable `--app-height` สำหรับความสูงที่ JavaScript คำนวณจาก Visual Viewport API พร้อม fallback โมดูล viewport pure UMD เพื่อทดสอบด้วย Node

**Tech Stack:** Vanilla JavaScript UMD, CSS Grid, Visual Viewport API, Node assertions

**Spec:** `docs/superpowers/specs/2026-12-04-mira-fixed-viewport-design.md`

## Global Constraints

- หน้า body/app shell ห้ามเลื่อน; `.messages` เป็นพื้นที่เลื่อนหลักเพียงส่วนเดียว
- composer ห้ามใช้ `position: fixed`
- เคารพ `env(safe-area-inset-top)` และ `env(safe-area-inset-bottom)`
- dialog และ drawer ต้องยังเลื่อนเนื้อหาภายในได้
- ไม่เปลี่ยนข้อมูล สี หรือพฤติกรรมค้นหา

## Review Focus

- iPhone เปิดคีย์บอร์ดแล้ว composer ต้องอยู่เหนือคีย์บอร์ด
- Safari ที่ไม่มี Visual Viewport ต้องใช้ innerHeight
- แชตยาวต้องเลื่อนได้ แต่ body ต้องไม่กระดอน
- dialog/drawer ยาวต้องไม่ถูกล็อกตาม body
- orientation change ต้องคำนวณความสูงใหม่

---

### Task 1: Fixed app viewport

**Files:**
- Create: `web/viewport-core.js`
- Create: `web/viewport-core.test.js`
- Modify: `web/index.html`
- Modify: `web/sw.js`
- Modify: `web/app.js`
- Modify: `web/styles.css`
- Modify: `web/composer.css`
- Modify: `web/app-smoke.test.js`

**Interfaces:**
- Produces: `viewportHeight(windowLike): number` and `bindViewportHeight(windowLike,root): () => void`

- [ ] **Step 1: Write failing viewport and smoke tests**

Assert visual viewport height wins over innerHeight, fallback uses innerHeight, the root variable updates on resize, body/app-shell are locked, messages use vertical auto scrolling, and composer is not fixed.

- [ ] **Step 2: Run tests and verify RED**

Run: `node web/viewport-core.test.js; node web/app-smoke.test.js`
Expected: FAIL because the viewport module and fixed layout do not exist.

- [ ] **Step 3: Implement viewport helper**

Create UMD exports `viewportHeight(windowLike)` and `bindViewportHeight(windowLike,root)`. Bind both `visualViewport.resize` and window `resize`, update `--app-height`, and return an unsubscribe function.

- [ ] **Step 4: Implement three-row CSS layout**

Lock html/body overflow, set app shell height to `var(--app-height, 100dvh)`, grid rows `auto minmax(0,1fr) auto`, set messages `overflow-y:auto; overscroll-behavior:contain; -webkit-overflow-scrolling:touch`, and preserve internal dialog/drawer scrolling.

- [ ] **Step 5: Register helper and offline cache**

Load viewport-core before app.js, bind it at app startup, add it to service worker shell, and increment cache version.

- [ ] **Step 6: Run full verification**

Run: `Get-ChildItem web -Filter *.test.js | Sort-Object Name | ForEach-Object { node $_.FullName; if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE } }`
Expected: all tests pass.

- [ ] **Step 7: Commit**

```bash
git add web/viewport-core.js web/viewport-core.test.js web/index.html web/sw.js web/app.js web/styles.css web/composer.css web/app-smoke.test.js
git commit -m "fix: lock MIRA to the iPhone viewport"
```

- [ ] **Step 8: Review, push, and verify deployment**

Request one fresh whole-change review, fix Critical/Important findings with RED→GREEN tests, push main as previously authorized, and verify the new cache version plus `viewport-core.js` on live GitHub Pages.
