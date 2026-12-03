# MIRA Android Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** สร้างแอป Android ชื่อ MIRA ที่นำเข้าและค้นข้อมูลจาก PDF เก็บโน้ตส่วนตัว ตอบผ่านหน้าแชตโดยไม่เดาข้อมูล และรองรับ AI แบบเลือกเปิดภายหลัง

**Architecture:** แอป single-activity ด้วย Jetpack Compose ใช้ MVVM, repository interfaces และ manual dependency injection ผ่าน `AppContainer` ข้อมูลทั้งหมดอยู่ใน Room; การค้นรวม exact match, substring/FTS4 และ fuzzy match เฉพาะฟิลด์สั้น ส่วน AI อยู่หลัง `AiClient` และได้รับเฉพาะข้อความที่ local search คัดเลือกแล้ว

**Tech Stack:** Kotlin, Android SDK (minSdk 26), Jetpack Compose Material 3, Compose BOM `2026.11.01`, Room + FTS4, Kotlin Coroutines/Flow, kotlinx.serialization, OkHttp/MockWebServer, Android Keystore, PdfBox-Android `2.0.27.0`, JUnit, AndroidX Test, Compose UI Test

**Spec:** `outputs/MIRA-Android-Design.md` ระหว่างวางแผน; เมื่อสร้าง repository ให้คัดลอกไป `docs/superpowers/specs/2026-12-03-mira-android-design.md`

## Global Constraints

- Application name is `MIRA`; repository name is `mira-android`; application ID is `com.mira.android`; create the GitHub repository as private by default.
- Native Android only, Kotlin + Jetpack Compose, single user, minSdk 26.
- Main UI font is Kanit; code-like identifiers use monospace; accent color is exactly `#FF0034`.
- Text-based PDF only in v1; no OCR.
- PDF knowledge and free-form notes are separate data types.
- Local search must work without an API key.
- Never invent table names, field codes, IP addresses, locations, or troubleshooting steps.
- Unknown structured values display `ยังไม่ได้ระบุ`; no page-number citation is required.
- Notes can contain dates/times but v1 creates no Android notification or alarm.
- PDF, indexed knowledge, chat history, and notes stay on-device; AI receives only selected relevant excerpts.
- API keys are excluded from logs, Git, backups, and Room; store them using Android Keystore-backed encryption.
- Backup restore previews the operation before replacing or merging data.
- Use fixed dependency versions in `gradle/libs.versions.toml`; never use `+` or other dynamic versions.

## Review Focus

- Importing the same PDF twice must not silently duplicate knowledge; Task 5 tests content fingerprint detection and the replace/keep-both decision.
- A malformed, password-protected, scanned, or empty-text PDF must produce a recoverable warning and no partial database write; Task 5 owns these tests.
- Exact codes/IP-like strings must rank above fuzzy prose matches, while a typo must never turn into a claimed fact; Task 6 owns these ranking and confidence tests.
- A note containing “วันนี้ตอนบ่าย” or `10.20 น.` must remain searchable without scheduling any notification; Tasks 3 and 7 own these tests.
- A corrupted or future-version backup must not alter current data, and backups must never contain API keys; Task 10 owns these tests.

---

## File Structure

```text
mira-android/
├── .github/workflows/android.yml
├── .gitignore
├── README.md
├── LICENSES/OFL-Kanit.txt
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/libs.versions.toml
├── docs/superpowers/specs/2026-12-03-mira-android-design.md
├── docs/superpowers/plans/2026-12-03-mira-android.md
└── app/
    ├── build.gradle.kts
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── java/com/mira/android/
        │   │   ├── MiraApplication.kt
        │   │   ├── MainActivity.kt
        │   │   ├── AppContainer.kt
        │   │   ├── core/design/MiraTheme.kt
        │   │   ├── core/design/MiraTokens.kt
        │   │   ├── core/navigation/MiraDestination.kt
        │   │   ├── core/navigation/MiraNavHost.kt
        │   │   ├── data/local/MiraDatabase.kt
        │   │   ├── data/local/Migrations.kt
        │   │   ├── data/local/entity/*.kt
        │   │   ├── data/local/dao/*.kt
        │   │   ├── data/notes/RoomNoteRepository.kt
        │   │   ├── data/knowledge/RoomKnowledgeRepository.kt
        │   │   ├── data/search/RoomSearchRepository.kt
        │   │   ├── domain/model/*.kt
        │   │   ├── domain/repository/*.kt
        │   │   ├── feature/notes/*.kt
        │   │   ├── feature/pdf/*.kt
        │   │   ├── feature/search/*.kt
        │   │   ├── feature/chat/*.kt
        │   │   ├── feature/knowledge/*.kt
        │   │   ├── feature/ai/*.kt
        │   │   ├── feature/backup/*.kt
        │   │   └── feature/settings/*.kt
        │   └── res/font/kanit_*.ttf
        ├── test/java/com/mira/android/**
        └── androidTest/
            ├── assets/pdf/*.pdf
            └── java/com/mira/android/**
```

Each file owns one entity, DAO, interface, screen, ViewModel, parser, or serializer. Do not combine unrelated features into `Utils.kt`, a god repository, or a single navigation/ViewModel file.

---

### Task 1: Bootstrap the Android app and visual system

**Files:**
- Create: `settings.gradle.kts`, `build.gradle.kts`, `gradle/libs.versions.toml`
- Create: `.gitignore`
- Create: `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`
- Create: `app/src/main/java/com/mira/android/{MiraApplication.kt,MainActivity.kt,AppContainer.kt}`
- Create: `app/src/main/java/com/mira/android/core/design/{MiraTheme.kt,MiraTokens.kt}`
- Create: `app/src/main/java/com/mira/android/core/navigation/{MiraDestination.kt,MiraNavHost.kt}`
- Create: `app/src/main/res/font/kanit_{regular,medium,semibold}.ttf`
- Create: `LICENSES/OFL-Kanit.txt`
- Copy: approved spec and this plan into their `docs/superpowers/` repository paths
- Test: `app/src/test/java/com/mira/android/core/design/MiraTokensTest.kt`
- Test: `app/src/androidTest/java/com/mira/android/AppLaunchTest.kt`

**Interfaces:**
- Produces: `object MiraTokens`, `sealed interface MiraDestination`, `class AppContainer(context: Context)`, `@Composable fun MiraApp(container: AppContainer)`
- Consumes: none

- [ ] **Step 1: Write the failing token and launch tests**

`MiraTokensTest.accent_is_ff0034()` asserts `MiraTokens.Accent == Color(0xFFFF0034)`; `AppLaunchTest.launches_chat_destination_with_mira_title()` asserts the first screen contains `MIRA` and a text input with content description `ข้อความ`.

```kotlin
@Test fun accent_is_ff0034() {
    assertEquals(Color(0xFFFF0034), MiraTokens.Accent)
}
```

- [ ] **Step 2: Run tests to verify the project is not yet buildable**

Run: `./gradlew testDebugUnitTest connectedDebugAndroidTest` (Windows: `.\gradlew.bat ...`)  
Expected: FAIL because Gradle/app classes do not exist.

- [ ] **Step 3: Initialize the local and GitHub repositories**

Initialize Git on the project root with default branch `main`, add an Android `.gitignore`, then create a private GitHub repository named `mira-android` and add it as `origin`. Do not push credentials, `local.properties`, keystores, APKs, databases, backups, or `.superpowers/` mockups.

- [ ] **Step 4: Create the Gradle project and version catalog**

Pin a compatible stable Android Gradle Plugin/Kotlin pair, Compose BOM `2026.11.01`, Room, Navigation Compose, Lifecycle, Coroutines, serialization, OkHttp, PdfBox-Android `2.0.27.0`, and test dependencies. Set `namespace` and `applicationId` to `com.mira.android`, `minSdk = 26`, Compose enabled, and Java/Kotlin target 17.

- [ ] **Step 5: Implement the app shell, theme, fonts, and empty chat route**

`MiraTokens` defines `Accent = Color(0xFFFF0034)`, neutral surfaces, spacing, and rounded shapes. `MiraTheme` loads Kanit for UI text and exposes a separate monospace style for identifiers. `MiraApplication` creates one `AppContainer`; `MainActivity` calls `MiraApp`.

- [ ] **Step 6: Run the bootstrap tests**

Run: `.\gradlew.bat testDebugUnitTest connectedDebugAndroidTest`  
Expected: PASS; app opens the MIRA shell on API 26+ emulator/device.

- [ ] **Step 7: Commit and push the bootstrap branch**

```bash
git add .
git commit -m "build: bootstrap MIRA Android app"
git push -u origin main
```

---

### Task 2: Define Room storage, FTS index, and repository boundaries

**Files:**
- Create: `app/src/main/java/com/mira/android/domain/model/{KnowledgeDocument.kt,KnowledgeChunk.kt,KnowledgeEntry.kt,Note.kt,ChatMessage.kt,SearchHit.kt}.kt`
- Create: `app/src/main/java/com/mira/android/domain/repository/{KnowledgeRepository.kt,NoteRepository.kt,ChatHistoryRepository.kt,SearchRepository.kt}.kt`
- Create: `app/src/main/java/com/mira/android/data/local/entity/{KnowledgeDocumentEntity.kt,KnowledgeChunkEntity.kt,KnowledgeChunkFtsEntity.kt,KnowledgeEntryEntity.kt,NoteEntity.kt,ChatMessageEntity.kt}.kt`
- Create: `app/src/main/java/com/mira/android/data/local/dao/{KnowledgeDao.kt,NoteDao.kt,ChatMessageDao.kt,SearchDao.kt}.kt`
- Create: `app/src/main/java/com/mira/android/data/local/{MiraDatabase.kt,Migrations.kt}`
- Test: `app/src/androidTest/java/com/mira/android/data/local/MiraDatabaseTest.kt`

**Interfaces:**
- Produces:
  - `interface NoteRepository { fun observeNotes(): Flow<List<Note>>; suspend fun get(id: Long): Note?; suspend fun create(draft: NoteDraft): Long; suspend fun update(note: Note); suspend fun delete(id: Long); suspend fun setPinned(id: Long, pinned: Boolean) }`
  - `interface KnowledgeRepository { fun observeDocuments(): Flow<List<KnowledgeDocument>>; suspend fun commitImport(draft: PdfImportDraft, duplicatePolicy: DuplicatePolicy): Long; suspend fun deleteDocument(id: Long); suspend fun upsertEntry(entry: KnowledgeEntry): Long }`
  - `interface SearchRepository { suspend fun search(query: String, limit: Int = 10): List<SearchHit> }`
- Consumes: `AppContainer` from Task 1

- [ ] **Step 1: Write failing in-memory Room tests**

Tests assert cascade deletion of a document and its chunks/FTS rows, note pin ordering, preservation of `sourceType`, and migration from schema 1 fixture to the current schema without data loss.

```kotlin
@Test fun deleting_document_cascades_to_chunks_and_fts() = runTest {
    val documentId = seedDocumentWithChunks(2)
    database.knowledgeDao().deleteDocument(documentId)
    assertEquals(0, database.knowledgeDao().chunkCount(documentId))
    assertEquals(0, database.searchDao().ftsCountForDocument(documentId))
}
```

- [ ] **Step 2: Run the database tests**

Run: `.\gradlew.bat connectedDebugAndroidTest`  
Expected: FAIL because schema and DAOs do not exist.

- [ ] **Step 3: Implement entities, FTS4 external-content table, DAOs, and mappings**

Use `@Fts4(contentEntity = KnowledgeChunkEntity::class)` with a `rowid` primary key. Store normalized searchable text alongside display text. Keep notes in their own table and use an explicit `SourceType` enum (`PDF_CHUNK`, `KNOWLEDGE_ENTRY`, `NOTE`).

- [ ] **Step 4: Implement `MiraDatabase` and exported Room schemas**

Enable `exportSchema = true`; add destructive migration only to debug builds. Release code must use explicit migrations.

- [ ] **Step 5: Run database tests and schema verification**

Run: `.\gradlew.bat connectedDebugAndroidTest`  
Expected: PASS and Room schema JSON appears under `app/schemas/`.

- [ ] **Step 6: Commit**

```bash
git add app/src app/schemas app/build.gradle.kts gradle/libs.versions.toml
git commit -m "feat: add local knowledge database"
```

---

### Task 3: Implement free-form notes and “จำไว้ว่า…” confirmation

**Files:**
- Create: `app/src/main/java/com/mira/android/domain/model/NoteDraft.kt`
- Create: `app/src/main/java/com/mira/android/data/notes/RoomNoteRepository.kt`
- Create: `app/src/main/java/com/mira/android/feature/notes/{RememberNoteParser.kt,NoteEditorViewModel.kt,NoteListViewModel.kt}`
- Test: `app/src/test/java/com/mira/android/feature/notes/{RememberNoteParserTest.kt,NoteListViewModelTest.kt}`
- Test: `app/src/androidTest/java/com/mira/android/data/notes/RoomNoteRepositoryTest.kt`

**Interfaces:**
- Consumes: `NoteRepository` and `Note` from Task 2
- Produces: `sealed interface RememberParseResult { data object NotANote; data class Confirmation(val draft: NoteDraft) }`, `fun RememberNoteParser.parse(message: String, now: Instant): RememberParseResult`

- [ ] **Step 1: Write parser and repository tests**

Cover `จำไว้ว่า วันนี้ตอนบ่ายมีประชุม`, `จำว่า HR แจ้งคอมเสียเวลา 10.20 น.`, ordinary questions, blank note bodies, pinned-first ordering, and preservation of date/time phrases as searchable text. Assert that no alarm/notification API is called or represented in the domain model.

```kotlin
@Test fun remember_command_returns_confirmation_without_persisting() = runTest {
    val result = parser.parse("จำไว้ว่า วันนี้ตอนบ่ายมีประชุม", fixedNow)
    assertEquals("วันนี้ตอนบ่ายมีประชุม", (result as Confirmation).draft.content)
    assertEquals(0, noteRepository.count())
}
```

- [ ] **Step 2: Run the note tests**

Run: `.\gradlew.bat testDebugUnitTest --tests "*RememberNoteParserTest" --tests "*NoteListViewModelTest"`  
Expected: FAIL because parser and ViewModels do not exist.

- [ ] **Step 3: Implement the parser and Room repository**

Recognize only explicit prefixes `จำไว้ว่า`, `จำว่า`, and `โน้ตว่า` offline. Return a confirmation draft; never persist inside the parser. Keep vague time text in `content`; optional structured date/time remains null unless the user explicitly edits it.

- [ ] **Step 4: Implement note ViewModels**

Expose immutable `StateFlow` states and one-shot events for save/delete confirmation. A confirmed chat draft calls `NoteRepository.create`; cancellation performs no write.

- [ ] **Step 5: Run note tests**

Run: `.\gradlew.bat testDebugUnitTest connectedDebugAndroidTest`  
Expected: PASS.

- [ ] **Step 6: Commit**

```bash
git add app/src/main app/src/test app/src/androidTest
git commit -m "feat: add local notes and remember command"
```

---

### Task 4: Build the approved note-card list and editor UI

**Files:**
- Create: `app/src/main/java/com/mira/android/feature/notes/{NoteListScreen.kt,NoteCard.kt,NoteEditorScreen.kt,NoteConfirmationSheet.kt}`
- Modify: `app/src/main/java/com/mira/android/core/navigation/{MiraDestination.kt,MiraNavHost.kt}`
- Test: `app/src/androidTest/java/com/mira/android/feature/notes/{NoteListScreenTest.kt,NoteEditorScreenTest.kt}`

**Interfaces:**
- Consumes: `NoteListViewModel`, `NoteEditorViewModel`, `NoteDraft` from Task 3
- Produces: `@Composable fun NoteListRoute(onBack: () -> Unit, onAdd: () -> Unit, onEdit: (Long) -> Unit)`, `@Composable fun NoteCard(note: Note, onPin: (Boolean) -> Unit, onEdit: () -> Unit)`

- [ ] **Step 1: Write failing Compose UI tests**

Assert the list renders free-form examples `ประชุมช่วงบ่าย` and `HR แจ้งคอมเสีย`, shows content/time/category, pins a card, opens edit, deletes only after confirmation, and contains no `unitprice`/database-field layout assumption.

```kotlin
@Test fun renders_free_form_note_cards() {
    launchNoteList(notes = listOf(meetingNote, hrRepairNote))
    composeRule.onNodeWithText("ประชุมช่วงบ่าย").assertIsDisplayed()
    composeRule.onNodeWithText("HR แจ้งคอมเสีย").assertIsDisplayed()
    composeRule.onNodeWithText("unitprice").assertDoesNotExist()
}
```

- [ ] **Step 2: Run note UI tests**

Run: `.\gradlew.bat connectedDebugAndroidTest`  
Expected: FAIL because screens do not exist.

- [ ] **Step 3: Implement the reference-driven card UI**

Use white 25dp-rounded cards, soft elevation, pale gray background, accent category mark, pin control, main title/content/tags, divider, time/status footer, and black `แก้ไข` button. Use Kanit and preserve accessibility labels.

- [ ] **Step 4: Implement add/edit/delete and confirmation sheet**

Fields: title, content, optional date/time, category, tags, status, pinned. Blank title falls back to the first meaningful line of content; blank content is rejected.

- [ ] **Step 5: Run UI tests and capture manual screenshots at phone widths**

Run: `.\gradlew.bat connectedDebugAndroidTest`  
Expected: PASS at 360dp and 412dp width emulator profiles; no clipped Thai text at font scale 1.3.

- [ ] **Step 6: Commit**

```bash
git add app/src/main app/src/androidTest
git commit -m "feat: add MIRA note cards and editor"
```

---

### Task 5: Extract, preview, deduplicate, and commit text-based PDFs

**Files:**
- Create: `app/src/main/java/com/mira/android/feature/pdf/{PdfTextExtractor.kt,PdfBoxTextExtractor.kt,PdfSectionSegmenter.kt,PdfFingerprint.kt,PdfImportDraft.kt,PdfImportCoordinator.kt,PdfImportViewModel.kt,PdfImportScreen.kt}`
- Create: `app/src/main/java/com/mira/android/data/knowledge/RoomKnowledgeRepository.kt`
- Create: `app/src/androidTest/assets/pdf/{thai-text.pdf,two-headings.pdf,empty-scan.pdf,malformed.pdf}`
- Test: `app/src/test/java/com/mira/android/feature/pdf/{PdfSectionSegmenterTest.kt,PdfFingerprintTest.kt,PdfImportCoordinatorTest.kt}`
- Test: `app/src/androidTest/java/com/mira/android/feature/pdf/PdfBoxTextExtractorTest.kt`

**Interfaces:**
- Consumes: `KnowledgeRepository` and entities from Task 2
- Produces:
  - `interface PdfTextExtractor { suspend fun extract(input: InputStream, displayName: String): PdfExtractionResult }`
  - `data class PdfExtractionResult(val pages: List<PdfPageText>, val warnings: List<PdfWarning>)`
  - `fun PdfSectionSegmenter.segment(pages: List<PdfPageText>): List<KnowledgeChunkDraft>`
  - `suspend fun PdfImportCoordinator.prepare(uri: Uri): PdfImportDraft`

- [ ] **Step 1: Add legal test fixtures and failing extraction/segmentation tests**

Assert Thai selectable text is extracted, heading breaks create chunks, table-like `code meaning` rows remain together, empty/scanned PDF returns `NO_TEXT_LAYER`, malformed/password-protected input returns a warning, and no database row is written during `prepare`.

```kotlin
@Test fun scanned_pdf_warns_and_never_partially_commits() = runTest {
    val draft = coordinator.prepare(assetUri("empty-scan.pdf"))
    assertTrue(draft.warnings.contains(PdfWarning.NO_TEXT_LAYER))
    assertEquals(0, knowledgeRepository.documentCount())
}
```

- [ ] **Step 2: Run PDF tests**

Run: `.\gradlew.bat testDebugUnitTest connectedDebugAndroidTest`  
Expected: FAIL because importer does not exist.

- [ ] **Step 3: Implement PdfBox extraction and deterministic SHA-256 fingerprinting**

Initialize `PDFBoxResourceLoader` in `MiraApplication`. Use `PDFTextStripper` per page and close documents/streams in `use` blocks. Fingerprint the source bytes; never use display filename alone for deduplication.

- [ ] **Step 4: Implement segmentation and raw-text fallback**

Detect headings conservatively by line length, surrounding whitespace, numbering, and repeated table rows. When confidence is low, create bounded raw-text chunks with a warning instead of rejecting the import.

- [ ] **Step 5: Implement preview and duplicate policies**

`DuplicatePolicy` values: `CANCEL`, `REPLACE_EXISTING`, `KEEP_BOTH`. The preview shows file name, chunk count, warnings, missing metadata, and requires explicit confirmation before `commitImport`.

- [ ] **Step 6: Run PDF tests**

Run: `.\gradlew.bat testDebugUnitTest connectedDebugAndroidTest`  
Expected: PASS; duplicate `CANCEL` creates zero new rows; failure creates no partial rows.

- [ ] **Step 7: Commit**

```bash
git add app/src/main app/src/test app/src/androidTest gradle/libs.versions.toml app/build.gradle.kts
git commit -m "feat: import searchable PDF knowledge"
```

---

### Task 6: Implement deterministic local search and confidence rules

**Files:**
- Create: `app/src/main/java/com/mira/android/feature/search/{SearchNormalizer.kt,SearchRanker.kt,Levenshtein.kt}`
- Create: `app/src/main/java/com/mira/android/data/search/RoomSearchRepository.kt`
- Modify: `app/src/main/java/com/mira/android/data/local/dao/SearchDao.kt`
- Test: `app/src/test/java/com/mira/android/feature/search/{SearchNormalizerTest.kt,SearchRankerTest.kt,LevenshteinTest.kt}`
- Test: `app/src/androidTest/java/com/mira/android/data/search/RoomSearchRepositoryTest.kt`

**Interfaces:**
- Consumes: `SearchRepository`, `SearchHit`, Room DAOs from Task 2
- Produces: `fun SearchNormalizer.normalize(input: String): NormalizedQuery`, `fun SearchRanker.rank(query: NormalizedQuery, candidates: List<SearchCandidate>, limit: Int): List<SearchHit>`

- [ ] **Step 1: Write failing normalization and ranking tests**

Cover Thai spacing, Latin case, `unitprice`, IP-like strings, exact-vs-fuzzy priority, one-character typo, empty query, and multiple equally plausible hits. Assert a fuzzy candidate is labeled suggestion-only and cannot be formatted as a confirmed fact.

```kotlin
@Test fun exact_code_ranks_before_fuzzy_prose() = runTest {
    val hits = repository.search("UNITPRICE")
    assertEquals("unitprice", hits.first().matchedText)
    assertEquals(SearchConfidence.EXACT, hits.first().confidence)
}
```

- [ ] **Step 2: Run search tests**

Run: `.\gradlew.bat testDebugUnitTest --tests "*Search*" --tests "*LevenshteinTest"`  
Expected: FAIL because search implementation does not exist.

- [ ] **Step 3: Implement normalization and DAO candidate retrieval**

Use exact equality for codes/identifiers first, normalized `LIKE` for Thai substring search, FTS4 `MATCH` for tokenized text, then bounded fuzzy distance only for short titles/codes. Limit DAO candidate sets before fuzzy scoring.

- [ ] **Step 4: Implement rank and confidence**

`SearchConfidence` values: `EXACT`, `STRONG`, `SUGGESTION`. Only `EXACT` and `STRONG` may support a declarative answer; `SUGGESTION` must be presented as a choice.

- [ ] **Step 5: Run search tests and an indexed-data benchmark**

Run: `.\gradlew.bat testDebugUnitTest connectedDebugAndroidTest`  
Expected: PASS; representative 10,000-chunk search completes under 500 ms on the target/emulator profile and records no full-document payload in logs.

- [ ] **Step 6: Commit**

```bash
git add app/src/main app/src/test app/src/androidTest
git commit -m "feat: add safe local knowledge search"
```

---

### Task 7: Orchestrate local answers and the chat experience

**Files:**
- Create: `app/src/main/java/com/mira/android/data/chat/RoomChatHistoryRepository.kt`
- Create: `app/src/main/java/com/mira/android/feature/chat/{ChatIntent.kt,ChatOrchestrator.kt,LocalAnswerFormatter.kt,ChatViewModel.kt,ChatScreen.kt,KnowledgeResultCard.kt}`
- Modify: `app/src/main/java/com/mira/android/core/navigation/MiraNavHost.kt`
- Test: `app/src/test/java/com/mira/android/feature/chat/{ChatOrchestratorTest.kt,LocalAnswerFormatterTest.kt,ChatViewModelTest.kt}`
- Test: `app/src/androidTest/java/com/mira/android/feature/chat/ChatScreenTest.kt`

**Interfaces:**
- Consumes: `SearchRepository` from Task 6, `RememberNoteParser` and `NoteRepository` from Task 3, `ChatHistoryRepository` from Task 2
- Produces: `suspend fun ChatOrchestrator.handle(message: String): ChatOutcome`, where outcome is `Answer`, `NoteConfirmation`, `Suggestions`, or `NotFound`

- [ ] **Step 1: Write failing orchestration tests**

Assert `ราคาขายใช้ฟิลด์ไหน` returns an answer containing `unitprice`; an unknown table returns `ไม่พบข้อมูล`; suggestion-only hits ask the user to choose; `จำไว้ว่า...` returns confirmation without searching; and date text creates no reminder.

```kotlin
@Test fun unknown_fact_returns_not_found_instead_of_guessing() = runTest {
    val outcome = orchestrator.handle("ตารางที่ไม่มีอยู่ชื่ออะไร")
    assertEquals(ChatOutcome.NotFound("ไม่พบข้อมูล"), outcome)
}
```

- [ ] **Step 2: Run chat tests**

Run: `.\gradlew.bat testDebugUnitTest --tests "*Chat*" --tests "*LocalAnswerFormatterTest"`  
Expected: FAIL because orchestrator/UI do not exist.

- [ ] **Step 3: Implement local formatter and orchestrator**

Format the direct answer first, then relevant known fields. Render unknown structured fields as `ยังไม่ได้ระบุ`. Do not show PDF page numbers. Persist the user message and final outcome only after handling succeeds.

- [ ] **Step 4: Implement the approved full-screen chat UI**

Top bar: two-line knowledge menu, centered `MIRA`, settings gear. Bottom: rounded input with placeholder `ถาม หรือบอกให้ MIRA จำ...` and `#FF0034` send button. Use a pink monospace pill for codes such as `unitprice`.

- [ ] **Step 5: Run chat tests and manual accessibility checks**

Run: `.\gradlew.bat testDebugUnitTest connectedDebugAndroidTest`  
Expected: PASS; TalkBack labels exist for menu, settings, send, confirmation, and result actions.

- [ ] **Step 6: Commit**

```bash
git add app/src/main app/src/test app/src/androidTest
git commit -m "feat: add safe local chat answers"
```

---

### Task 8: Add knowledge drawer, document management, and manual metadata

**Files:**
- Create: `app/src/main/java/com/mira/android/feature/knowledge/{KnowledgeDrawer.kt,DocumentListScreen.kt,KnowledgeEntryEditorScreen.kt,KnowledgeViewModel.kt}`
- Modify: `app/src/main/java/com/mira/android/core/navigation/{MiraDestination.kt,MiraNavHost.kt}`
- Test: `app/src/test/java/com/mira/android/feature/knowledge/KnowledgeViewModelTest.kt`
- Test: `app/src/androidTest/java/com/mira/android/feature/knowledge/KnowledgeNavigationTest.kt`

**Interfaces:**
- Consumes: `KnowledgeRepository` from Tasks 2/5 and note destinations from Task 4
- Produces: navigation actions for `AddPdf`, `AddNote`, `Documents`, `SavedNotes`, `BackupRestore`; manual `KnowledgeEntry` editor

- [ ] **Step 1: Write failing navigation and metadata tests**

Assert each drawer item opens the correct destination, deleting a PDF previews affected chunks before confirmation, and missing program/table values remain `ยังไม่ได้ระบุ` until explicitly edited.

```kotlin
@Test fun saved_notes_item_opens_note_cards() {
    launchChat()
    composeRule.onNodeWithContentDescription("เปิดเมนู").performClick()
    composeRule.onNodeWithText("โน้ตที่บันทึกไว้").performClick()
    composeRule.onNodeWithText("โน้ตที่บันทึกไว้").assertIsDisplayed()
}
```

- [ ] **Step 2: Run knowledge UI tests**

Run: `.\gradlew.bat testDebugUnitTest connectedDebugAndroidTest`  
Expected: FAIL because drawer and screens do not exist.

- [ ] **Step 3: Implement the left drawer and document list**

Match approved order: `เพิ่มไฟล์ PDF`, `เพิ่มโน้ต`, `ไฟล์ PDF ที่เพิ่มไว้`, `โน้ตที่บันทึกไว้`, `สำรองและกู้คืน`. Do not place help/storage copy in this drawer.

- [ ] **Step 4: Implement manual structured-entry editing**

Fields: category, code, meaning, program/system, table, location, notes. Preserve provenance and user-edited flags so a reimport cannot overwrite manual values silently.

- [ ] **Step 5: Run tests**

Run: `.\gradlew.bat testDebugUnitTest connectedDebugAndroidTest`  
Expected: PASS.

- [ ] **Step 6: Commit**

```bash
git add app/src/main app/src/test app/src/androidTest
git commit -m "feat: add knowledge management screens"
```

---

### Task 9: Add optional AI adapter, secure key storage, and settings

**Files:**
- Create: `app/src/main/java/com/mira/android/feature/ai/{AiClient.kt,AiRequest.kt,AiResponse.kt,OpenAiCompatibleClient.kt,AiPromptBuilder.kt}`
- Create: `app/src/main/java/com/mira/android/feature/settings/{ApiKeyStore.kt,KeystoreApiKeyStore.kt,SettingsRepository.kt,SettingsViewModel.kt,SettingsScreen.kt,HelpScreen.kt,AboutScreen.kt}`
- Modify: `app/src/main/java/com/mira/android/feature/chat/ChatOrchestrator.kt`
- Test: `app/src/test/java/com/mira/android/feature/ai/{AiPromptBuilderTest.kt,OpenAiCompatibleClientTest.kt}`
- Test: `app/src/androidTest/java/com/mira/android/feature/settings/KeystoreApiKeyStoreTest.kt`

**Interfaces:**
- Consumes: ranked `SearchHit` results from Task 6 and local answer fallback from Task 7
- Produces: `interface AiClient { suspend fun answer(question: String, evidence: List<SearchHit>): AiResult }`, `interface ApiKeyStore { suspend fun save(value: CharArray); suspend fun read(): CharArray?; suspend fun clear() }`

- [ ] **Step 1: Write failing prompt, HTTP, and key-store tests**

Assert prompts include only selected evidence, instruct the model to say not found rather than infer, omit original PDFs/chat history, redact keys from exceptions, handle 401/rate limit/offline, and encrypt/decrypt/clear the key without Room or backup involvement.

```kotlin
@Test fun prompt_contains_only_selected_evidence() {
    val prompt = builder.build("ราคาขายใช้ฟิลด์ไหน", listOf(unitPriceHit))
    assertTrue(prompt.contains("unitprice"))
    assertFalse(prompt.contains("raw pdf bytes"))
    assertFalse(prompt.contains("previous chat"))
}
```

- [ ] **Step 2: Run AI/settings tests**

Run: `.\gradlew.bat testDebugUnitTest connectedDebugAndroidTest`  
Expected: FAIL because adapter and store do not exist.

- [ ] **Step 3: Implement the OpenAI-compatible client behind `AiClient`**

Use a configurable HTTPS base URL and model name. Reject cleartext HTTP outside debug tests. Apply request timeout and bounded evidence size. Return typed errors; never fall back to a fabricated AI answer.

- [ ] **Step 4: Implement Android Keystore-backed API key encryption**

Generate a non-exportable AES/GCM key alias `mira_api_key_v1`; store only ciphertext, IV, and provider settings in private app storage/DataStore. Zero temporary `CharArray` buffers where practical.

- [ ] **Step 5: Implement settings/help/about screens and AI fallback**

Settings order: AI, วิธีใช้, เกี่ยวกับ MIRA, then storage explanation `ข้อมูลจะถูกเก็บไว้ในมือถือ และใช้ค้นคำตอบในหน้าแชตนี้`. Chat uses AI only when enabled and configured; any AI failure returns the deterministic local answer plus a non-blocking status.

- [ ] **Step 6: Run tests**

Run: `.\gradlew.bat testDebugUnitTest connectedDebugAndroidTest`  
Expected: PASS; no key text appears in test logs or Room inspection.

- [ ] **Step 7: Commit**

```bash
git add app/src/main app/src/test app/src/androidTest gradle/libs.versions.toml app/build.gradle.kts
git commit -m "feat: add optional private AI integration"
```

---

### Task 10: Implement versioned backup and transactional restore

**Files:**
- Create: `app/src/main/java/com/mira/android/feature/backup/{BackupEnvelope.kt,BackupCodec.kt,BackupRepository.kt,BackupPreview.kt,BackupViewModel.kt,BackupRestoreScreen.kt}`
- Test: `app/src/test/java/com/mira/android/feature/backup/{BackupCodecTest.kt,BackupRepositoryTest.kt}`
- Test: `app/src/androidTest/java/com/mira/android/feature/backup/BackupRestoreTest.kt`

**Interfaces:**
- Consumes: Room DAOs from Task 2; excludes `ApiKeyStore` from Task 9 by design
- Produces: `suspend fun BackupRepository.export(output: OutputStream): BackupSummary`, `suspend fun preview(input: InputStream): BackupPreview`, `suspend fun restore(input: InputStream, mode: RestoreMode): RestoreSummary`

- [ ] **Step 1: Write failing codec and restore tests**

Cover round-trip of documents/chunks/entries/notes/chat, deterministic schema `version = 1`, exclusion of API key/settings ciphertext, corrupted JSON, unsupported future version, duplicate merge, and replace mode rollback when an insert fails.

```kotlin
@Test fun corrupted_backup_never_mutates_database() = runTest {
    seedExistingData()
    assertFailsWith<InvalidBackup> { repository.restore("{broken".byteInputStream(), MERGE) }
    assertEquals(existingSnapshot, database.snapshot())
}
```

- [ ] **Step 2: Run backup tests**

Run: `.\gradlew.bat testDebugUnitTest connectedDebugAndroidTest`  
Expected: FAIL because backup components do not exist.

- [ ] **Step 3: Implement streaming versioned serialization**

Use kotlinx.serialization with a top-level `BackupEnvelope(version, exportedAt, payload, checksum)`. Do not include original PDF bytes or API credentials. Validate checksum before preview.

- [ ] **Step 4: Implement preview and transactional merge/replace restore**

Preview counts creates, updates, duplicates, and deletes. Require a second confirmation for replace. Execute restore in one Room transaction and rebuild the FTS index after success.

- [ ] **Step 5: Implement Storage Access Framework UI**

Export through `ACTION_CREATE_DOCUMENT`; import through `ACTION_OPEN_DOCUMENT`. Display success/failure summaries in Thai and leave current data unchanged on cancel/error.

- [ ] **Step 6: Run backup tests**

Run: `.\gradlew.bat testDebugUnitTest connectedDebugAndroidTest`  
Expected: PASS; corrupted/future backup produces zero database mutations.

- [ ] **Step 7: Commit**

```bash
git add app/src/main app/src/test app/src/androidTest
git commit -m "feat: add safe local backup and restore"
```

---

### Task 11: Integrate flows, accessibility, migrations, and release behavior

**Files:**
- Modify: `app/src/main/java/com/mira/android/{AppContainer.kt,MainActivity.kt}`
- Modify: `app/src/main/java/com/mira/android/core/navigation/MiraNavHost.kt`
- Modify: all feature routes only as required for integration
- Create: `app/src/androidTest/java/com/mira/android/MiraEndToEndTest.kt`
- Create: `app/src/test/java/com/mira/android/NoSecretLoggingTest.kt`

**Interfaces:**
- Consumes: all prior feature interfaces
- Produces: one runnable MIRA application with no test-only dependencies in production wiring

- [ ] **Step 1: Write the end-to-end test before final wiring**

The test imports `thai-text.pdf`, confirms import, asks a known question, verifies a factual local answer, creates and confirms a free-form note, finds it in saved-note cards, exports a backup, clears a test database, restores, and finds both knowledge and note again. Also assert no notification permission request appears.

```kotlin
@Test fun core_workflow_survives_backup_restore() {
    importFixture("thai-text.pdf")
    ask("ราคาขายใช้ฟิลด์ไหน").assertContains("unitprice")
    remember("วันนี้ตอนบ่ายมีประชุม").confirm()
    exportClearAndRestore()
    openSavedNotes().assertContains("วันนี้ตอนบ่ายมีประชุม")
}
```

- [ ] **Step 2: Run the end-to-end test**

Run: `.\gradlew.bat connectedDebugAndroidTest`  
Expected: FAIL at the first unwired navigation/dependency boundary.

- [ ] **Step 3: Wire `AppContainer`, navigation, and lifecycle-safe state collection**

Inject interfaces, not concrete classes, into ViewModels. Use `collectAsStateWithLifecycle`. Ensure PDF work runs off the main thread and cancellation closes resources.

- [ ] **Step 4: Add accessibility and release safeguards**

Add content descriptions, 48dp minimum touch targets, font-scale checks, no cleartext traffic in release, no destructive Room migration, R8 rules for PdfBox/serialization, and a strict logger that redacts authorization headers.

- [ ] **Step 5: Run all tests and lint**

Run: `.\gradlew.bat testDebugUnitTest connectedDebugAndroidTest lintDebug assembleDebug`  
Expected: all PASS; `app/build/outputs/apk/debug/app-debug.apk` exists; lint has zero errors.

- [ ] **Step 6: Commit**

```bash
git add app/src app/proguard-rules.pro
git commit -m "feat: integrate MIRA v1 workflows"
```

---

### Task 12: Add GitHub CI, Thai documentation, and APK handoff

**Files:**
- Create: `.github/workflows/android.yml`
- Create: `README.md`
- Create: `docs/INSTALL-TH.md`, `docs/PRIVACY-TH.md`, `docs/BACKUP-TH.md`
- Modify: `app/build.gradle.kts` only if artifact naming is needed

**Interfaces:**
- Consumes: complete app from Task 11
- Produces: repeatable GitHub build and installable debug APK artifact

- [ ] **Step 1: Write the CI workflow and documentation acceptance checklist**

CI triggers on pull request/push, installs pinned JDK 17, runs unit tests/lint/assembleDebug, uploads test reports and `MIRA-debug.apk`, and never references secrets for debug builds. Documentation covers Android 8+, unknown-sources install warning, local storage, PDF limitations, backup before updates, and optional API key behavior.

```powershell
$workflow = Get-Content -Raw '.github/workflows/android.yml'
if ($workflow -notmatch 'contents:\s*read') { throw 'least-privilege permissions missing' }
if ($workflow -notmatch 'assembleDebug') { throw 'APK build missing' }
```

- [ ] **Step 2: Validate CI locally and parse the workflow**

Run: `.\gradlew.bat clean testDebugUnitTest lintDebug assembleDebug` and validate `.github/workflows/android.yml` with an available YAML parser/action linter.  
Expected: PASS; APK exists and workflow has least-privilege `contents: read`.

- [ ] **Step 3: Perform a clean-device installation smoke test**

Install with `adb install -r app/build/outputs/apk/debug/app-debug.apk`, launch `com.mira.android`, import the fixture PDF, add a note, restart, and verify persistence. Uninstall/reinstall only after exporting a backup, then verify restore.

- [ ] **Step 4: Verify repository hygiene**

Run: `git grep -n -E "(sk-[A-Za-z0-9]|Authorization: Bearer|api[_-]?key\s*=)" -- ':!outputs'` and `git status --short`.  
Expected: no secrets; only intended tracked files; no generated APK, keystore, local properties, or database files committed.

- [ ] **Step 5: Commit**

```bash
git add .github README.md docs app/build.gradle.kts
git commit -m "ci: build and document MIRA APK"
```

- [ ] **Step 6: Final verification**

Run: `.\gradlew.bat clean testDebugUnitTest connectedDebugAndroidTest lintDebug assembleDebug`  
Expected: exit 0, all tests PASS, lint zero errors, and the APK artifact is ready for GitHub upload.

---

## Self-Review Record

- **Spec coverage:** Every approved spec section maps to Tasks 1–12: Android/UI, Room/FTS, notes, PDF import, safe search, chat, knowledge management, optional AI, backup, privacy, CI, APK, and Thai docs.
- **Step scan:** Each step has one test, implementation, verification, or commit outcome; library choices explicitly left to the builder by the spec remain configurable behind interfaces.
- **Type consistency:** `NoteRepository`, `KnowledgeRepository`, `SearchRepository`, `AiClient`, `ApiKeyStore`, and backup interfaces are defined once and consumed under the same names.
- **Review Focus:** Duplicate PDF, bad PDF, exact/fuzzy safety, no note notification, and corrupt/secret-bearing backup each have an owning test task.
- **Proportion:** The plan fixes interfaces, tests, and exact product values without transcribing full implementations.

## Technical References Verified on 3 December 2026

- Android recommends the Compose BOM to keep Compose library versions compatible: https://developer.android.com/develop/ui/compose/bom
- Room exposes FTS4 entities through `androidx.room.Fts4`: https://developer.android.com/reference/androidx/room/Fts4
- PdfBox-Android publishes `com.tom-roush.pdfbox-android:2.0.27.0` and provides `PDFTextStripper`: https://github.com/TomRoush/PdfBox-Android/releases

