---
title: 'Play one Lückentext round trip'
type: feature
ticket: '1b'
created: '2026-12-22'
status: done
baseline_revision: '0d2429bf784f92f2268131423444932d992bfbe9'
route: full
route_source: auto
risk: high
review: quick
review_source: pinned
lenses_ran: ['quick']
review_loop_iteration: 0
context:
  - docs/DESIGN.md
  - docs/EXPERIENCE.md
  - _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md
  - _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end.md
  - _bmad-output/brief-deutsch-quest/sources-exercise-prompts.md
---

<frozen-after-approval reason="human-owned intent — do not modify unless human renegotiates">

## Intent

**Traces:** E01-REQ-01 to E01-REQ-12, E01-REQ-14; INV-3, INV-4, INV-6, INV-7, INV-8, INV-9, INV-13, INV-15, INV-17; OKR-2

**Problem:** 1a leaves modules, database and key store in place but no AI call exists. Gokmen taps the Lückentext tile and nothing happens: there is no tutor client, no turn pipeline, no session screen.

**Approach:** First, an Android host contract probe proves Gemini follows the Tutor reply schema and the `TurnPolicy` ledger rules (AD-25) — no session UI is built until it passes 9/10. Then build `:core:model` (shared enums), `:core:ai` (Gemini provider, five-layer prompt frame, schema), the `TurnPolicy`/`PlayTurnUseCase` turn pipeline in `:feature:practice`, and the session chat screen (typing indicator, pinned text, composer, grading card, summary card) with fixed first-time options (A1, 8 blanks, Standard, tutor-picked topic).

## Boundaries & Constraints

**Always:** INV-3 (AI output is only text, no markup render), INV-4 (links stay plain, never tappable), INV-6 (Gemini key goes only to Gemini), INV-7 (key never in a log, URL or plain file), INV-8 (only the practice data the frame lists goes to the model), INV-9 (a failed save changes nothing already committed), INV-13 (mistake category is one of the 16 fixed codes), INV-15 (every user-facing string in English `values/strings.xml`; tutor language stays English until story 2), INV-17 (every graded item carries a reason). The probe runs first; no session UI until ≥9/10 opening replies pass `TurnPolicy` on the first attempt (AD-25). `PlayTurnUseCase` is the only caller of `TutorProvider.reply`; the ViewModel sees only `TurnOutcome` (AD-21). Item level never shows before the summary card (AD-6). The item-setting reply sets exactly the chosen count, once (AD-22). One Room transaction per graded turn (AD-3). Key goes only in a Ktor request header; HTTP logging records no headers or bodies (AD-10, E01-REQ-14).

**Never:** No setup sheet, mode/level choice, keep-practising chips, validation-retry UI, or per-failure messages — one generic failure state only (stories 3 and 4, AD-27). No onboarding, Settings, or BYOK-on-tile dialog (story 2). No topic suggestions, "last choices," or Repeat/Harder (story 3). Word candidates are stored, never shown or committed to Words (E04). No `:feature:words`, `:feature:progress`, DataStore. No new Gradle/Kotlin/CMP version bump beyond adding the catalog's already-planned Ktor entries (AD-17, spine Stack).

## I/O & Edge-Case Matrix

| ID | Scenario | Input / State | Expected Output / Behavior | Error Handling |
|----|----------|--------------|---------------------------|----------------|
| AD-25 | Live probe | `-PliveGemini`, `GEMINI_API_KEY`, 10 sessions mixed levels/counts/modes | ≥9/10 opening replies pass `TurnPolicy` first try; per-rule pass rate, tokens, latency printed; 3–5 replies saved as `commonTest` fixtures | Below 9/10: fix prompt/schema before any UI task starts |
| E01-REQ-01, 02 | Tap Lückentext tile | Key stored, tap tile | Session opens at once, typing indicator, no spinner; request has frame in order, schema set, one unstored synthetic start turn, user text only in user turns | Fake `TutorProvider` capturing the request; UI test |
| E01-REQ-03, 04 | Recorded fixture; then a C1 item, 7/9 items in an 8-item session, items on a later reply | Fixture accepted, topic + target words stored on Session row; every bad reply rejected, nothing stored | `TurnPolicy` + repository unit tests |
| E01-REQ-05, 12 | A2+B1 session graded 4/4 and 2/4, two Case mistakes | No level shown during play; summary "6 / 8 · B1 4/4 · A2 2/4" with mistake-category counts; composer hidden | Ledger unit test; UI test |
| E01-REQ-07, 08 | Type 3 lines with Enter, tap Send | 3-line bubble; user message row exists before the provider is called | ViewModel test, fake provider |
| E01-REQ-09 | Grade items 1 (right), 2 (wrong); then item 99, item 1 again, a wrong grade with no category, an empty reason; then a failing fake | Two rows with reasons, category on the wrong one; every bad reply rejected; failure stops the indicator, enables Send, shows the snackbar | UI test; `TurnPolicy` unit tests; ViewModel test |
| E01-REQ-10 | Save fails mid-write of a graded turn | No message, grade, candidate or token total from that turn is stored | Room in-memory transaction test |
| E01-REQ-11 | 8 items stored, 5 graded, then 3 more | Session stays open after 5; finished only after the 8th grade | Unit test |
| E01-REQ-14 | Call the tutor with a log spy | Key only in a header; no header or body logged | HTTP client test |

</frozen-after-approval>

## Code Map

- `gradle/libs.versions.toml`, `settings.gradle.kts` -- add the "Network" group (Ktor core, content-negotiation, kotlinx-serialization-json already present, OkHttp engine, Darwin engine); `include(":core:model", ":core:ai")`.
- `core/database/build.gradle.kts` -- change `room3-runtime` and `sqlite-bundled` from `implementation` to `api` (1b is the first consumer outside `:core:database`, per `deferred-work.md`).
- `core/database/src/androidHostTest/.../AndroidDatabaseRoundTripTest.kt:11-14`, `shared/src/commonTest/.../AppModulesContract.kt:31-32` -- both carry a `TODO:` naming 1b by name as "the first real use of the database": resolve `AppDatabase` from `appModules` in `AppModulesContract` now that `room3-runtime` is `api`; attempt a file-backed round trip with the production `databaseModule`/`BundledSQLiteDriver` (Android host tests still lack the native `sqliteJni` library per the 1a review, so this may stay a documented gap if no loadable host driver exists — decide and record in Implementation Notes, don't silently drop it).
- `core/database/.../dao/SessionDao.kt`, `GradedAnswerDao.kt`, etc. -- no entity/column changes needed (existing `SessionEntity`, `MessageEntity`, `ExerciseItemEntity`, `GradedAnswerEntity`, `WordCandidateEntity` already match the five E01 tables); add an update query for Session (status, totals, times) and keep insert-only DAOs for the rest. One turn-save spans `AppDatabase.useWriterConnection { it.useTransaction { ... } }` across the five DAOs (AD-3); no Room `@Transaction` DAO composition needed.
- `feature/onboarding/` -- the layering and screen-split pattern to copy (`domain/{model,repository,usecase}`, `data/repository`, `presentation/{UiState,UiEvent,Actions,ViewModel,Content,Screen}`, `navigation/{Route,Destination}`, `di/Module`; stateful `Screen` internal, stateless `Content` public and tested via a `commonTest` contract + Robolectric/iOS subclasses).
- `core/security/.../ApiKeyStore.kt` -- `:core:ai`'s Gemini client takes this via constructor injection, reads the key only into the request header, never logs it.
- `feature/practice/presentation/PracticeScreen.kt` -- currently title + key action only; add the Lückentext exercise tile (DESIGN.md Exercise tile spec); tap starts a session with the fixed first-time options and navigates to the session route. No setup sheet, no "no key" branch (story 2).
- `shared/.../AppModule.kt`, `AppNavHost.kt` -- add `:core:ai`'s Koin module and a new `practiceFeatureModule` to `appModules`; add the session route to `NavHost` the same way `apiKeyDestination` is wired.
- `_bmad-output/brief-deutsch-quest/sources-exercise-prompts.md` §2 -- source wording for the Lückentext prompt; AD-7 drops its "ask me / wait" steps (options arrive as session data, not asked by the tutor).
- `config/detekt/detekt.yml` -- `ForbiddenImport` blocks raw `dp`/`sp`/`Color` outside `:core:ui`; new session UI takes every token from `:core:ui`.

## Tasks & Acceptance

**Execution:**
- [x] `gradle/libs.versions.toml`, `settings.gradle.kts` -- add Ktor (core, content-negotiation, OkHttp, Darwin) under a new "Network" catalog group; include `:core:model`, `:core:ai` -- nothing else compiles without this
- [x] `core/database/build.gradle.kts` -- `room3-runtime`/`sqlite-bundled` to `api` -- `:core:ai`/`:feature:practice` need `AppDatabase`'s Room/SQLite types to resolve
- [x] `core/model/` -- `Level`, `MistakeCategory` (16 INV-13 codes), `ExerciseType`, `TutorLanguage`, `WordClass` enums with stable string-code mapping -- shared nouns, no platform imports (domain layer rule)
- [x] `core/ai/` -- `TutorProvider`/`TutorRequest`/`TutorReply`/`TutorError` domain types, `PromptFrameBuilder` (five-layer frame: tutor rules, Lückentext rules, session options, practice data, in order; AD-7), Tutor reply response schema (AD-5/AD-24, all fields required), `GeminiTutorProvider` (Ktor + OkHttp/Darwin, key in header only, HTTP logging excludes headers/bodies) -- the tracer bullet: nothing in this task touches the ledger or UI
- [x] `core/ai/` Lückentext prompt resource -- English system-instruction text adapted from `sources-exercise-prompts.md` §2, options as data not questions (AD-7) -- the exact wording the probe will judge
- [x] (placed in `feature/practice`, not `core/ai` -- see Plan Change Log) live probe test (`androidHostTest`, gated by `-PliveGemini` + `GEMINI_API_KEY`) -- 10 sessions, mixed A1/A2+B1, 6/8/10 blanks, Standard/Hard; reports per-rule pass rate, tokens, latency -- ran on 2026-12-23 (10/10 openings + 1/1 grading turn passed; AD-25 gate met)
- [x] `feature/practice/domain/TurnPolicy.kt` -- pure Kotlin, ledger rules L1–L9 (AD-22), no I/O -- unit-tested with synthetic and 8-item cases; 2 recorded probe replies saved in `core/ai` `TutorReplyFixtures.kt`
- [x] `feature/practice/domain/PlayTurnUseCase.kt` -- sole caller of `TutorProvider.reply`; one validation retry on `Malformed`/policy reject; maps to `TurnOutcome` (AD-21)
- [x] `feature/practice/data/SessionRepositoryImpl.kt` + mappers -- entity↔domain mapping; the one-transaction turn save (message, items, grades, candidates, Session totals) (AD-3, E01-REQ-10)
- [x] `feature/practice/presentation/SessionViewModel.kt`, `SessionUiState.kt`, `SessionUiEvent.kt`, `SessionActions.kt` -- `StateFlow<SessionUiState>` derived from the session state machine (Opening/AwaitingAnswer/AwaitingReply/Finished/Left/OpenFailed); every `Failed` outcome stops the indicator, enables Send, emits one generic snackbar event (AD-27)
- [x] `feature/practice/presentation/SessionContent.kt`, `SessionScreen.kt` -- pinned text strip (collapsed ~3 lines, "Full text ▾"), chat bubbles, composer (Enter = newline, Send button, disabled while pending), grading card, summary card (score, per-level split, mistake counts, composer hidden); every token from `:core:ui`
- [x] `feature/practice/presentation/PracticeScreen.kt` -- add the Lückentext tile; tap starts a session with fixed options (A1, 8, Standard, tutor-picked topic) and navigates to the session route
- [x] `feature/practice/navigation/SessionRoute.kt`, `SessionDestination.kt` -- type-safe route, `sessionDestination()` extension
- [x] `feature/practice/di/PracticeModule.kt` -- `viewModelOf(::SessionViewModel)`, `factoryOf` use cases, `singleOf` repository bound to its interface
- [x] `shared/.../AppModule.kt`, `AppNavHost.kt` -- wire `:core:ai`'s module and `practiceFeatureModule` into `appModules`; add `sessionDestination()` to the `NavHost`
- [x] `shared/src/commonTest/.../AppModulesContract.kt` -- resolve `AppDatabase` from `appModules` (the `TODO:` at lines 31-32 names 1b as "the first real use of the database"; unblocked now that `room3-runtime` is `api`)
- [x] `core/database/src/androidHostTest/.../AndroidDatabaseRoundTripTest.kt` -- attempted a file-backed round trip through the real `databaseModule`/`BundledSQLiteDriver`; the Android host still has no loadable native SQLite driver (re-confirmed via `SessionRepositoryImplTest`), so the `TODO:` stays, reworded to record this re-check -- see Implementation Notes
- [x] tests -- `TurnPolicy` unit tests (L1–L9, hand-authored fixtures); `PlayTurnUseCase`/ViewModel tests with a fake `TutorProvider` (frame order, schema, synthetic start never stored, retry-once, generic failure mapping); Compose UI tests (tile tap, opening/open-failed states, key action); Room transaction test (save failure leaves nothing committed, proven against a real mid-transaction constraint violation); HTTP client log-spy test -- NOT written as a separate spy test, relies on the structural guarantee of installing no Ktor `Logging` plugin at all (see Implementation Notes)

**Acceptance Criteria:**
- E01-REQ-01: WHEN the user taps the Lückentext tile with a key stored, the session screen shall open at once with a tutor typing indicator and no full-screen spinner.
- E01-REQ-02: WHEN the app calls the tutor, the system instruction shall carry tutor rules, Lückentext rules, session options and practice data in that order, with the schema and full session history on every call, and one unstored synthetic start turn on the opening call.
- E01-REQ-06: WHEN a reply carries a pinned text, the session shall pin it under the header, collapsed to about 3 lines, expandable via "Full text ▾".
- E01-REQ-09 (OKR-2): The session shall record the open kind, open time, started time, first-question-shown time and finished time on the Session row.
- E01-REQ-14: The tutor client shall send the Gemini key only in a request header; HTTP logging shall record no request headers and no bodies.

## Implementation Notes

- **AD-25 gate.** This note first recorded that the probe had never run. It ran later on
  2026-12-23 (see the first Code Review entry): 10/10 openings and 1/1 grading turn passed. 4
  real replies were initially captured into `TutorReplyFixtures.kt`, and 2 remain (2 unused
  fixtures were removed on Pass 3).
- **Live probe placement.** The plan's task list puts the live probe under `core/ai`, but the
  architecture doc requires it to run every reply through the real `TurnPolicy`, which lives in
  `:feature:practice` (and must not become a `:core:ai` dependency). The probe test lives in
  `feature/practice/src/androidHostTest/.../LiveGeminiProbeTest.kt` instead. Run it with:
  `./gradlew :feature:practice:testAndroidHostTest -PliveGemini -PgeminiReplies=10 -PGEMINI_API_KEY=$env:GEMINI_API_KEY`
  (the Verification section below is corrected to match).
- **Room 3's real transaction API differs from the architecture doc.** The doc describes
  `appDatabase.useWriterConnection { connection -> connection.useTransaction { ... } }`; neither
  `useTransaction` nor that transaction shape exists in Room 3.0.3 (confirmed by decompiling the
  `room3-runtime-runtime.jar` with `javap`). The real nested-suspend-DAO-call transaction API is
  the top-level suspend extension `androidx.room3.withWriteTransaction(RoomDatabase) { ... }`,
  used in `SessionRepositoryImpl.applyTutorTurn`. This is empirically verified, not just
  compiled: `SessionRepositoryImplTest` (Robolectric, `core/database`'s in-memory
  `AndroidSQLiteDriver` pattern) includes a test that deliberately re-applies a duplicate grade
  mid-transaction to trigger a real `SQLiteConstraintException`, and asserts the earlier insert
  in that same transaction was rolled back.
- **`AndroidDatabaseRoundTripTest` gap re-confirmed, not fixed.** The bundled SQLite driver
  still has no loadable native library on the Android host (same symptom `SessionRepositoryImplTest`
  hit, independently). The file's `TODO:` is reworded to record this re-check; a true file-backed
  round trip still needs either a loadable native driver or an `androidDeviceTest`/emulator run.
- **Token totals on a failed turn are not persisted.** The architecture doc notes billed tokens
  should be added to the Session row even when a turn attempt ultimately fails; this story only
  commits `inputTokens`/`outputTokens` as part of a successfully accepted-and-saved turn via
  `SessionRepositoryImpl.applyTutorTurn`. Deferred for a later story if this proves to matter
  for OKR-2's totals.
- **No dedicated HTTP log-spy test.** `GeminiTutorProvider` installs no Ktor `Logging` plugin at
  all (the simplest way to satisfy AD-10/INV-7/E01-REQ-14: nothing can be logged if there is no
  logger). This is a structural, code-level guarantee rather than a runtime-verified one; no
  test asserts "no header or body appears in a log sink" because there is no log sink to spy on.
- **iOS was never compiled.** This is a Windows machine; `:core:ai`'s Darwin engine target and
  all `iosArm64Main`/`iosSimulatorArm64Main` source sets are unverified here, as the plan's own
  Manual checks section anticipates (macOS CI is the first real check).

## Plan Change Log

- Moved the AD-25 live probe test from `core/ai` to `feature/practice/src/androidHostTest`,
  because it must run replies through the real `TurnPolicy`, which cannot live in `core/ai`
  without inverting the feature/core dependency direction.
- Replaced the architecture doc's `useWriterConnection { connection.useTransaction { ... } } }`
  transaction API, which does not exist in Room 3.0.3, with `androidx.room3.withWriteTransaction`.

## Review Triage Log

- Superseded by `## Code Review` below: five passes have since run (2026-12-23 through
  2026-12-24), covering every module this story touches, with every `patch` and `decision-needed`
  item resolved and checked off. AD-25 was run (10/10 openings, 1/1 grading turn) and is recorded
  there; the items this note originally flagged are no longer open.

### 2026-12-24 — `bmad-build` finalize review (quick, full baseline diff)

- **Finding:** `GeminiTutorProvider.buildRequestBody()` prepends the synthetic start turn
  (`SYNTHETIC_START_TURN_TEXT`) on every call, not only the opening call — contradicting the
  epic architecture doc's AD-23 ("the opening call sends one fixed user turn") and this plan's
  own frozen Acceptance Criteria ("one unstored synthetic start turn on the opening call").
  **Verdict: low, real but not a code defect.** Verified at
  `core/ai/src/commonMain/kotlin/com/gokova/deutschquest/core/ai/gemini/GeminiTutorProvider.kt:223-225`:
  the code deliberately sends it every call (`// Every call starts with the start turn, so the
  history never opens with a model turn`), which is the Pass 1 fix for "Later calls start with a
  model turn" (Code Review, 2026-12-23) — this is correct behavior, since Gemini's `contents`
  must open with a user turn and the stored history of a later call opens with a tutor message.
  The deviation is in AD-23 and this plan's frozen text, not in the running app.
  **Route: defer.** Frozen `<frozen-after-approval>` content is read-only to this build, and
  AD-23 belongs to the architecture doc Winston owns — neither is Amelia's to edit. Same pattern
  as the validation-retry item resolved on 2026-12-23 ("keep the retry; the story text still
  needs correcting").

## Design Notes

- **Transaction shape (AD-3).** `SessionRepositoryImpl` holds `AppDatabase` plus the five DAOs. A graded turn save is one `appDatabase.withWriteTransaction { ... }` block (`androidx.room3.withWriteTransaction`, the real Room 3.0.3 API — see Implementation Notes; the doc's originally described `useWriterConnection`/`useTransaction` shape does not exist) calling each DAO's insert/update inside it — no Room `@Transaction`-annotated DAO composition, since the write spans DAOs owned by one repository, not one DAO.
- **Prompt wording.** The Lückentext system-instruction prompt is adapted from `sources-exercise-prompts.md` §2: keep the paragraph-with-numbered-blanks, word-bank-with-distractors and Standard/Hard mode rules; drop its "ask me to choose" and "wait for my reply" steps, since the options travel as session data in the frame (AD-7), not as a question the tutor asks.
- **Probe gating.** The `live` test reads the `liveGemini` Gradle project property (set via `-PliveGemini`) and skips itself (`Assume.assumeTrue`) when absent, so it needs no JUnit category/tag wiring and `ci.yml`'s default `test` task already excludes it with no extra configuration.
- **Why no setup sheet here.** Fixed options (A1, 8, Standard, tutor-picked topic) are hard-coded in `PracticeScreen`'s tile tap for 1b; story 3 replaces this with the setup sheet reading "last choices." Keeping this literal, not parameterized, avoids speculative structure the next story will replace anyway.

## Verification

**Commands:**
- `./gradlew :feature:practice:testAndroidHostTest -PliveGemini -PgeminiReplies=10 -PGEMINI_API_KEY=$env:GEMINI_API_KEY` -- expected: >=9/10 opening replies pass, pass-rate/token/latency report printed (moved from `:core:ai` -- see Plan Change Log; ran 2026-12-23: 10/10 openings + 1/1 grading turn passed)
- `./gradlew test detekt assembleDebug` -- expected: BUILD SUCCESSFUL, 0 detekt violations
- `git diff --check` -- expected: no output

**Manual checks (if no CLI):**
- iOS code cannot compile on this Windows machine; first verified by the macOS CI job.
- On a physical Android phone, with a real Gemini key pasted: tap Lückentext, answer all 8 blanks across two sends, see every row graded with a reason, then the summary card — the high-risk check beyond the written criteria, since fakes and fixtures cannot prove latency or the tutor's tone (story note).

## Code Review

### 2026-12-23

**Code review complete.** 1 decision-needed, 19 patch, 0 defer, 2 rejected. Four lenses ran (blind-hunter, edge-case-hunter, verification-gap, intent-alignment), none failed. Checks: `test` has 1 failure (shared DI test), `detekt` and `assembleDebug` pass, iOS compile of `:core:ai` fails. Paths are relative to `feature/practice/.../feature/practice/` or `core/ai/.../core/ai/`.

- [x] [Review][Decision] Validation retry contradicts the story — the story says "no validation retry here" (story 4 adds it); this plan and `PlayTurnUseCase` retry once on a malformed or rejected reply. Options: keep it and have the story text corrected; remove it until story 4. Recommended: keep — it is built, tested and lowers visible failures. Resolved 2026-12-23 (Gokmen): keep the retry; the story text still needs correcting.
- [x] [Review][Patch] HIGH Koin cannot build `GeminiTutorProvider` (String and listener parameters), so tapping the tile crashes; `AppModulesContract.sessionViewModel_resolvesFromTheAppModules` fails [core/ai di/AiModule.kt:17]
- [x] [Review][Patch] HIGH iOS does not compile: Darwin dependency is on the leaf source sets, not `iosMain` [core/ai/build.gradle.kts]; test uses JVM-only `String(ByteArray)`, needs `decodeToString()` [core/ai GeminiTutorProviderTest.kt:73]
- [x] [Review][Patch] HIGH Later turns never send the cloze text, word bank or item ids to the tutor, so it grades blanks it cannot see; send them with the history [domain/usecase/PlayTurnUseCase.kt buildRequest]
- [x] [Review][Patch] HIGH No grading card (E01-REQ-09, INV-17) although the task is ticked [presentation/SessionBody.kt]
- [x] [Review][Patch] HIGH Screen recreation (rotation) calls `start()` again: extra tutor call on a live session, which can end in OpenFailed [presentation/SessionScreen.kt, SessionViewModel.kt start]
- [x] [Review][Patch] No typing indicator; a full-screen spinner is shown instead (E01-REQ-01) [presentation/SessionContent.kt]
- [x] [Review][Patch] The sent answer is not shown while pending or after a failure, so resending stores it twice [presentation/SessionViewModel.kt onSend/onFailure]
- [x] [Review][Patch] Database or key-store exceptions are uncaught and crash the app [presentation/SessionViewModel.kt, core/ai gemini/GeminiTutorProvider.kt reply]
- [x] [Review][Patch] `runCatching` swallows `CancellationException` [data/SessionRepositoryImpl.kt applyTutorTurn, GeminiTutorProvider.kt mapHttpError]
- [x] [Review][Patch] Summary shows raw category codes (INV-15), shows the split for one level, and not on one line (E01-REQ-12) [presentation/SessionViewModel.kt toSummary]
- [x] [Review][Patch] Expanded pinned text does not scroll (E01-REQ-06) and the chat does not scroll to new messages [presentation/SessionBody.kt]
- [x] [Review][Patch] TurnPolicy accepts grades on the item-setting reply, a blank pinned text, and a category on a correct grade [domain/TurnPolicy.kt]
- [x] [Review][Patch] "Recent topics to avoid" includes the current session [data/SessionRepositoryImpl.kt recentPracticeData]
- [x] [Review][Patch] Target words are comma-joined although word forms contain commas [data/SessionRepositoryImpl.kt]
- [x] [Review][Patch] Gemini error mapping: invalid key (HTTP 400) reads as Malformed; `finishReason` safety stops ignored; only the first response part is read [core/ai gemini/GeminiTutorProvider.kt]
- [x] [Review][Patch] Later calls start with a model turn because the synthetic start turn is only sent on the opening call [core/ai gemini/GeminiTutorProvider.kt buildRequestBody]
- [x] [Review][Patch] Missing tests: SessionViewModel, session screen smoke test (iOS), navigation to the session, request body, grading reply parsing, repository totals and recent data, retry/404, log check; the "stored before the call" test does not check order — added except the log check, which needs a test seam (no logging plugin is installed).
- [x] [Review][Patch] Double tap on the tile can open two sessions (`launchSingleTop`); typed answer is lost on recreation (`rememberSaveable`) [shared AppNavHost.kt, presentation/SessionBody.kt]
- [x] [Review][Patch] Test reply fixtures are still hand-written; the story asks for 3 to 5 real probe replies [core/ai fixtures/TutorReplyFixtures.kt] — resolved 2026-12-23: `-PliveGemini -PgeminiReplies=10` passed 10/10 (medianLatencyMs=8598) + 1/1 scripted grading turn, and 4 real replies were saved into `TutorReplyFixtures.kt`.

Rejected:
- 60 s timeout differs from the 45 s in the architecture — low: a deliberate later change.
- Unknown stored codes fall back silently in `SessionMappers` — low: the app writes these values itself.

### 2026-12-23 — Pass 2 (Group 1: Core & Build)

**Code review complete.** 2 decision-needed, 16 patch, 0 defer, 2 rejected. Four lenses ran (blind-hunter, edge-case-hunter, verification-gap, intent-alignment), none failed.

- [x] [Review][Decision] `GeminiConfig` and `GeminiGenerationConfig` omit spend/latency controls (`maxOutputTokens`, `thinkingConfig`) — Resolved 2026-12-23 (Gokmen): add `maxOutputTokens` and `thinkingConfig` with `thinkingLevel = "MEDIUM"` (verify via `-PliveGemini`).
- [x] [Review][Decision] `TutorReplyFixtures` still uses 2 hand-authored placeholder fixtures (`OPENING_REPLY_8_ITEMS.pinned` also has only 2 blanks for 8 items) — Resolved 2026-12-23 (Gokmen): Gokmen will set `GEMINI_API_KEY` in Windows env so the agent can run `-PliveGemini` and capture 3–5 real replies into `TutorReplyFixtures.kt`.
- [x] [Review][Patch] Add `maxOutputTokens` and `thinkingConfig` (`thinkingLevel = "MEDIUM"`) to `GeminiConfig` / `GeminiGenerationConfig` [core/ai/src/commonMain/kotlin/com/gokova/deutschquest/core/ai/gemini/GeminiConfig.kt:4]
- [x] [Review][Patch] Fix `OPENING_REPLY_8_ITEMS.pinned` to have 8 blanks and replace `TutorReplyFixtures` with 3–5 real replies captured from `-PliveGemini` [core/ai/src/commonTest/kotlin/com/gokova/deutschquest/core/ai/fixtures/TutorReplyFixtures.kt:1]
- [x] [Review][Patch] HIGH `responseMimeType` is omitted from serialized `GeminiRequest` payloads (`Json` default `encodeDefaults = false` drops defaulted `"application/json"`) [core/ai/src/commonMain/kotlin/com/gokova/deutschquest/core/ai/gemini/GeminiDto.kt:25]
- [x] [Review][Patch] Stored API keys are not trimmed or blank-checked, and HTTP 4xx mapping lacks `API_KEY_INVALID` resilience [core/ai/src/commonMain/kotlin/com/gokova/deutschquest/core/ai/gemini/GeminiTutorProvider.kt:54]
- [x] [Review][Patch] `GeminiResponse` parsing is brittle to nullable `usageMetadata` counts (`coerceInputValues = true`) and `thought: true` parts [core/ai/src/commonMain/kotlin/com/gokova/deutschquest/core/ai/gemini/GeminiDto.kt:20]
- [x] [Review][Patch] Socket timeout or `IOException` while reading a 2xx response body maps to non-retryable `Malformed` instead of retryable `Network` [core/ai/src/commonMain/kotlin/com/gokova/deutschquest/core/ai/gemini/GeminiTutorProvider.kt:119]
- [x] [Review][Patch] HTTP 408 Request Timeout maps to `Malformed` instead of retryable `Network` [core/ai/src/commonMain/kotlin/com/gokova/deutschquest/core/ai/gemini/GeminiTutorProvider.kt:164]
- [x] [Review][Patch] `LUECKENTEXT_RULES`, `PromptFrameBuilder`, and `TutorReplyMapper` leave contract gaps (leave `words` empty on opening and `pinned`/`topic`/`targetWords` empty on grading; sanitize `PracticeData`; reject/filter blank `word.normalForm` and blank ids; make `buildTutorReplyResponseSchema()` `internal`) [core/ai/src/commonMain/kotlin/com/gokova/deutschquest/core/ai/gemini/TutorReplyMapper.kt:27]
- [x] [Review][Patch] `SessionDao.recent` does not exclude empty-topic sessions before `LIMIT :limit` [core/database/src/commonMain/kotlin/com/gokova/deutschquest/core/database/dao/SessionDao.kt:21]
- [x] [Review][Patch] `buildTutorReplyResponseSchema()` and `generationConfig.responseMimeType` contents are unverified in unit tests [core/ai/src/commonTest/kotlin/com/gokova/deutschquest/core/ai/gemini/GeminiTutorProviderTest.kt:175]
- [x] [Review][Patch] Non-empty `PracticeData` and `contents` turn text in `E01-REQ-02` request building are unverified [core/ai/src/commonTest/kotlin/com/gokova/deutschquest/core/ai/prompt/PromptFrameBuilderTest.kt:16]
- [x] [Review][Patch] `TutorReplyMapper` and `parseReplyText` rejection of unknown enum codes and malformed inner JSON is untested [core/ai/src/commonTest/kotlin/com/gokova/deutschquest/core/ai/gemini/GeminiTutorProviderTest.kt:117]
- [x] [Review][Patch] `GeminiTutorProvider` transport-failure retries, `Network` exhaustion, and non-retry on 4xx/Malformed are untested [core/ai/src/commonTest/kotlin/com/gokova/deutschquest/core/ai/gemini/GeminiTutorProviderTest.kt:104]
- [x] [Review][Patch] `SessionDao.update` and `SessionDao.recent` filtering, ordering, and limit are untested in `DatabaseRoundTripContract` [core/database/src/commonTest/kotlin/com/gokova/deutschquest/core/database/DatabaseRoundTripContract.kt:29]
- [x] [Review][Patch] `TutorAttemptListener` misses unparseable 200 OK envelope bodies [core/ai/src/commonMain/kotlin/com/gokova/deutschquest/core/ai/gemini/GeminiTutorProvider.kt:119]
- [x] [Review][Patch] Unused Gradle dependencies in `core/ai` (`koin.android`, `robolectric`) [core/ai/build.gradle.kts:40]
- [x] [Review][Patch] `GeminiTutorProvider.kt` defines 12 functions, exceeding the 10-function limit in `AGENTS.md` [core/ai/src/commonMain/kotlin/com/gokova/deutschquest/core/ai/gemini/GeminiTutorProvider.kt:34]
- [x] [Review][Patch] `SessionOptions` lacks validation for empty `levels` or `itemCount <= 0` [core/ai/src/commonMain/kotlin/com/gokova/deutschquest/core/ai/domain/TutorRequest.kt:18]

Rejected:
- Timeout `60_000L` vs 45 s, linear vs exponential backoff for 2 delays (`500 ms`, `1000 ms`), and `Retry-After` parsing — false/low: 60 s was already approved as a deliberate change, 2 delays of 500 ms and 1000 ms are identical, and `Retry-After` belongs to story 4.
- Billed token usage discarded on failed/blocked/malformed 200 OK responses — low: already explicitly deferred to story 4 in Implementation Notes and requires changing `TutorError`/`PlayTurnUseCase` seams.

### 2026-12-23 — Pass 2 (Group 2: Practice Domain, Data, Probe & Shared)

**Code review complete.** 2 decision-needed, 12 patch, 0 defer, 2 rejected. Four lenses ran (blind-hunter, edge-case-hunter, verification-gap, intent-alignment), none failed.

- [x] [Review][Decision] `LiveGeminiProbeTest` probes opening replies only, leaving grading turns (`L5–L9`, `grades`, `mistakeCategory`, `words`) unprobed — Resolved 2026-12-23 (Gokmen): keep the 10-call gate on opening replies and probe 1 scripted grading turn on the first accepted opening.
- [x] [Review][Defer] `SessionDestination` / `SessionScreen` has no `onNavigateBack` callback or top-bar back button for platforms without system back (iOS) [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/navigation/SessionDestination.kt:1] — deferred 2026-12-23 (Gokmen): defer to Story 3's leave-session/header flow.
- [x] [Review][Patch] HIGH `PlayTurnUseCase` can throw an unhandled FK/repository exception on missing session (`storeUserMessage` called before `snapshot != null`), lacks active-session check, queries `getSnapshot` twice, and formats empty open list as `"."` [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/domain/usecase/PlayTurnUseCase.kt:32]
- [x] [Review][Patch] `SessionRepositoryImpl.storeUserMessage` is non-transactional and `withTurnApplied` / `recentPracticeData` allow overwriting `topic`/`pinnedText`/`targetWords` on grading turns, embedded newlines, and duplicates [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/data/SessionRepositoryImpl.kt:77]
- [x] [Review][Patch] `SessionMappers.toSessionSnapshot` builds `grades` from `messages.flatMap` instead of `grades`, dropping orphaned grades and losing `position` order [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/data/SessionMappers.kt:68]
- [x] [Review][Patch] `TurnPolicy` accepts blank `reply.text` on later turns, blank `item.id` / `correctAnswer`, turns on a finished ledger, and grading turns with empty `grades` [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/domain/TurnPolicy.kt:15]
- [x] [Review][Patch] `LiveGeminiProbeTest` double-runs smoke+probe (11 calls when `geminiReplies=10`), truncates accepted JSON at 1500 chars, omits per-rule pass rate and median latency, and mishandles non-numeric/`>10` `geminiReplies` or blank `geminiModel` [feature/practice/src/androidHostTest/kotlin/com/gokova/deutschquest/feature/practice/LiveGeminiProbeTest.kt:55]
- [x] [Review][Patch] `SessionRepositoryImplTest` omits `wordCandidateDao`, `storeUserMessage`, OKR-2 timestamps/`outputTokens`, `A2`/`B1` item preservation, `targetWords` preservation, `recentTopics`, `openedAt DESC`, `limit`, and missing-session failure [feature/practice/src/androidHostTest/kotlin/com/gokova/deutschquest/feature/practice/data/SessionRepositoryImplTest.kt:57]
- [x] [Review][Patch] `PlayTurnUseCaseTest` & `TurnPolicyTest` omit partial-grading `exerciseContext`, `recentPracticeData` forwarding, missing session/`storeUserMessage` failure, 2x policy reject, non-retryable `TutorError` mappings, multi-level options, and blank `reply.text` [feature/practice/src/commonTest/kotlin/com/gokova/deutschquest/feature/practice/domain/usecase/PlayTurnUseCaseTest.kt:1]
- [x] [Review][Patch] `AppNavHostContract` only tests `OpenFailed` when tapping Lückentext [shared/src/commonTest/kotlin/com/gokova/deutschquest/navigation/AppNavHostContract.kt:129]
- [x] [Review][Patch] `feature/practice/build.gradle.kts` & `shared/build.gradle.kts` widen `:core:security` / `:core:model` to `commonMain`, forward `GEMINI_API_KEY` on all test tasks, and use unchecked `as String` cast [feature/practice/build.gradle.kts:39]
- [x] [Review][Patch] `SessionScreen` is `public` instead of `internal` [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/SessionScreen.kt:23]
- [x] [Review][Patch] `SessionRepositoryImpl.getSnapshot` queries 4 DAOs outside a single read connection [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/data/SessionRepositoryImpl.kt:67]
- [x] [Review][Patch] `PlayTurnUseCase.toHistory()` omits `exerciseContext` if items exist without tutor messages [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/domain/usecase/PlayTurnUseCase.kt:132]

Rejected:
- `Enum.valueOf` crashes on unrecognized stored `status`/`mode`/`role` in `SessionMappers` — false: intentional fail-fast on app-written columns; silent fallback was already rejected in the prior review.
- Negative `limit` in `SessionRepositoryImpl.recentPracticeData` — low: all callers pass default `10`.

### 2026-12-23 — Pass 2 (Group 3: Practice Presentation & UI Tests)

**Code review complete.** 0 new decision-needed (back navigation/top bar tracked in Group 2), 12 patch, 0 defer, 0 rejected. Four lenses ran (blind-hunter, edge-case-hunter, verification-gap, intent-alignment), none failed.

- [x] [Review][Patch] `ChatList` `LaunchedEffect(rowCount)` stalls when a tutor reply replaces `TypingBubble`, and `MessageBubble` + `GradingCard` inside one `items` block have no spacing [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/ChatList.kt:28]
- [x] [Review][Patch] `MessageBubble` uses lime `primaryContainer` instead of `surfaceHighest`/`surfaceHigh` and omits `lg`/`xs` tail corners; `TypingBubble` lacks full-width row and tail shape [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/ChatBubbles.kt:20]
- [x] [Review][Patch] Missing `.imePadding()` on `SessionScreen` / `SessionBody` [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/SessionBody.kt:19]
- [x] [Review][Patch] `SessionViewModel` omits `current.isFinished` guard in `onSend`, re-opens on `onRetryOpen()` if opening already saved, and keeps unsaved pending message if `storeUserMessage` fails and `storedContent()` is `null` [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/SessionViewModel.kt:48]
- [x] [Review][Patch] `GradingCard`, `SessionSummaryCard`, and `SessionUiMapper` diverge from `docs/DESIGN.md` (`surfaceRaised`, `shapes.large`/`small`, SemiBold category, row padding/spacing, sorted `mistakeCounts`) [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/GradingCard.kt:40]
- [x] [Review][Patch] `PinnedTextCard` diverges from `docs/DESIGN.md` (`surfaceRaised`, `bodyLarge`, `inkBody`), always shows `"Full text ▾"` even for short texts, allocates `rememberScrollState()` while collapsed, and can clip the toggle button in a short viewport [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/PinnedTextCard.kt:28]
- [x] [Review][Patch] `MistakeCategoryLabel` uses non-exhaustive `mapOf(...).getValue(this)` instead of `when (this)` and lines across presentation files exceed 100 chars [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/MistakeCategoryLabel.kt:23]
- [x] [Review][Patch] Missing UI/unit tests for `PinnedTextCard` toggle, `GradingCard` row content & all 16 `MistakeCategory` labels, `SessionSummaryCard` text & single-level suppression, `SessionScreen` snackbar, `SessionViewModel` opening args/retry-to-`Opening`/edge cases, and `Composer` blank-send/clear [feature/practice/src/commonTest/kotlin/com/gokova/deutschquest/feature/practice/presentation/SessionContentContract.kt:1]
- [x] [Review][Patch] Missing `@StandardPreviews` dark/light previews for `SessionContent` [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/SessionContent.kt:26]
- [x] [Review][Patch] `Composer` lacks `surfaceRaised`/`border`/`shapes.large` styling, clears `text` even if ignored, and disables `OutlinedTextField` while `isSending` [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/Composer.kt:31]
- [x] [Review][Patch] `GradeRow` sets `contentDescription` without `clearAndSetSemantics` and blank `userAnswer` renders `"(you wrote )"` [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/GradingCard.kt:61]
- [x] [Review][Patch] `LueckentextTile` chains `.clickable` onto `Card` instead of `Card(onClick = onClick)`, overflowing `shapes.medium` corners [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/PracticeScreen.kt:79]

### 2026-12-23 — Pass 3 (after the 42-patch run, three groups)

**Code review complete.** 8 `decision-needed`, 3 `patch` groups (all applied), 3 `defer`. Four lenses ran per group, none failed. `test`, `detekt` and `assembleDebug` pass; iOS main and test sources compile on Windows (iOS tests not run). The live probe was not rerun.

- [x] [Review][Decision] D1 `GEMINI_API_KEY` is accepted as a Gradle `-P` property, which can end in a plain file or shell history (INV-7). Options: (a) environment variable only, and fix the Verification command; (b) keep. Recommended: a.
- [x] [Review][Decision] D2 Prompt never requires the word bank to contain the answers or be shuffled, has no spread rule for A2+B1, tells the tutor to reply only in the tutor language although fields are German, and buries the injection rule. Options: (a) tighten and rerun the live probe; (b) defer to story 3 or 4. Recommended: a.
- [x] [Review][Decision] D3 A learner question or non-answer gets no grades, so L5 rejects twice and the turn fails. Options: (a) accept a text-only later reply as chat; (b) keep until story 4. Recommended: a.
- [x] [Review][Decision] D4 Nothing checks that the pinned text has one blank per item. Options: (a) add a ledger rule; (b) leave it to the prompt. Recommended: a.
- [x] [Review][Decision] D5 After a failed send the answer is not put back in the composer, and is lost if storing it failed. Options: (a) restore it now; (b) wait for story 4 Retry. Recommended: a.
- [x] [Review][Decision] D6 After process death the screen starts a new session with a new paid call. Options: (a) keep the session id in `SavedStateHandle` now; (b) leave to the resume epic. Recommended: b.
- [x] [Review][Decision] D7 Send is a text pill (DESIGN.md: round icon) and grade rows do not announce the EXPERIENCE.md sentence. Options: (a) do both now; (b) leave to UI polish. Recommended: a.
- [x] [Review][Decision] D8 Many lines exceed the 100-character limit in AGENTS.md; detekt allows 120. Options: (a) set detekt to 100 and wrap; (b) leave. Recommended: a.
- [x] [Review][Patch] Core AI: key with control characters could reach the attempt trace; safety stop without parts read as Malformed; unreadable error body lost the status; unicode line breaks in practice data; missing tests
- [x] [Review][Patch] Practice: one common clock; history builder shared with the probe; probe now fails on a bad grading turn; missing tests
- [x] [Review][Patch] Screens: collapsed pinned card reserved half the screen; keyboard inset counted twice; typing bubble semantics; composer placeholder; bold gap numbers; previews; missing tests
- [x] [Review][Defer] No log-spy test for E01-REQ-14 — deferred: needs the Ktor logging dependency
- [x] [Review][Defer] `MAX_TOKENS` replies read as Malformed — deferred: story 4 failure kinds
- [x] [Review][Defer] Tokens of failed or rejected attempts are not added to the session — deferred: story 4

Rejected: timeouts, backoff and `Retry-After` (decided earlier); two unused fixtures (deleted on Gokmen's instruction); level neighbour check (no caller yet); enum, clock-skew, word de-duplication, rule-label and auto-scroll notes (low); `when` for mistake labels (breaks detekt complexity).

Decisions by Gokmen on pass 3 (2026-12-24):
- D1 keep the `-P` property; the key must never be logged or sniffable.
- D2 require every answer in the word bank (done).
- D3 a learner question gets an answer; a reply without grades is accepted (done).
- D4 no ledger check on the numbered gaps for now.
- D5 Retry on a failed send belongs to story 4.
- D6 no resume in this story.
- D7 round Send button and spoken grading rows (done).
- D8 detekt enforces 100 characters on main sources (done).

### 2026-12-24 — Pass 4 (Quick, Group 1: Core AI & Model)

**Code review complete.** 1 `decision-needed`, 3 `patch`, 0 `defer`, 0 rejected. Quick review (1 reviewer) ran on `core/ai` and `core/model` (`0d2429b..HEAD`, 2,156 diff lines).

- [x] [Review][Defer] Missing `E01-REQ-14` HTTP log-spy test [core/ai/src/commonTest/kotlin/com/gokova/deutschquest/core/ai/gemini/GeminiTutorProviderTest.kt:1] — deferred: already deferred in Pass 3 / `deferred-work.md` (no logger installed; needs `ktor-client-logging` if ever enabled).
- [x] [Review][Patch] Empty-text `TutorTurn` serializes as `{}` (`GeminiPart` omits `"text"`) [core/ai/src/commonMain/kotlin/com/gokova/deutschquest/core/ai/gemini/GeminiDto.kt:23]
- [x] [Review][Patch] `GeminiTutorProvider.kt` defines 11 functions, exceeding `AGENTS.md`'s 10-function limit [core/ai/src/commonMain/kotlin/com/gokova/deutschquest/core/ai/gemini/GeminiTutorProvider.kt:32]
- [x] [Review][Patch] `REQUEST_TIMEOUT_MILLIS` sits in `GeminiTutorProvider` instead of `GeminiConfig` [core/ai/src/commonMain/kotlin/com/gokova/deutschquest/core/ai/gemini/GeminiConfig.kt:4]

### 2026-12-24 — Pass 4 (Quick, Group 2: Practice Domain, Data, DI & Probe)

**Code review complete.** 1 `decision-needed`, 3 `patch`, 0 `defer`, 0 rejected. Quick review (1 reviewer) ran on `feature/practice` domain, data, DI, `LiveGeminiProbeTest`, and domain/data tests (`0d2429b..HEAD`, 2,468 diff lines).

- [x] [Review][Decision] `LiveGeminiProbeTest` defaults `geminiReplies` to `1` (smoke mode) and prints `ruleRejects` instead of L1–L7 pass rates — Running `-PliveGemini` without `-PgeminiReplies=10` runs 1 call instead of 10, and prints rejection counts instead of per-rule pass rates. Options: 1) Keep `geminiReplies=1` smoke default (update plan Verification command to include `-PgeminiReplies=10`); 2) Default `geminiReplies` to `10` and print per-rule L1–L7 pass rates. Recommended: 1) Keep `geminiReplies=1` smoke default — avoids accidentally spending 10 paid calls on quick smoke runs. Resolved 2026-12-24 (Gokmen): keep `geminiReplies=1` smoke default; Verification command updated with `-PgeminiReplies=10`.
- [x] [Review][Patch] `LiveGeminiProbeTest` gates the scripted grading turn on `index == 0` and doesn't stop on grading `RateLimited` [feature/practice/src/androidHostTest/kotlin/com/gokova/deutschquest/feature/practice/LiveGeminiProbeTest.kt:153]
- [x] [Review][Patch] Unit and repository tests omit recorded probe fixtures and 8-item `E01-REQ-04` / `E01-REQ-11` verification cases [feature/practice/src/commonTest/kotlin/com/gokova/deutschquest/feature/practice/domain/TurnPolicyTest.kt:1]
- [x] [Review][Patch] `TurnPolicy.validateSessionState` checks finished state by `.size` instead of `all { it.id in ledger.gradedItemIds }` [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/domain/TurnPolicy.kt:46]

### 2026-12-24 — Pass 4 (Quick, Group 3: Practice Presentation, Navigation & Shared)

**Code review complete.** 0 `decision-needed`, 5 `patch`, 0 `defer`, 0 rejected. Quick review (1 reviewer) ran on `feature/practice` presentation, `composeResources`, navigation, presentation tests, and `shared` (`0d2429b..HEAD`, 2,416 diff lines).

- [x] [Review][Patch] `SessionBody` applies `screenHorizontal` padding to top and bottom too [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/SessionBody.kt:31]
- [x] [Review][Patch] `SessionContentContract` graded-turn test omits unmerged-tree checks for rendered row text [feature/practice/src/commonTest/kotlin/com/gokova/deutschquest/feature/practice/presentation/SessionContentContract.kt:113]
- [x] [Review][Patch] UI contract tests miss tile-tap `Opening` indicator gate (`E01-REQ-01`), hidden-level check (`E01-REQ-05`), and 3-line bubble check (`E01-REQ-07`) [shared/src/commonTest/kotlin/com/gokova/deutschquest/navigation/AppNavHostContract.kt:133]
- [x] [Review][Patch] `SessionSummaryCard` per-level split uses `bodyMedium` instead of `bodySmall` [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/SessionSummaryCard.kt:58]
- [x] [Review][Patch] `SessionViewModel.kt` defines 11 functions, exceeding `AGENTS.md`'s 10-function limit [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/SessionViewModel.kt:23]

### 2026-12-24 — Pass 4 (Quick, Group 4: Config, Build, Core UI/DB/Security & Onboarding)

**Code review complete.** 0 `decision-needed`, 5 `patch`, 1 `defer`, 0 rejected. Quick review (1 reviewer) ran on `androidApp`, root build/config, `core/ui`, `core/database`, `core/security`, `feature/onboarding`, and `_bmad-output` (`0d2429b..HEAD`, 865 diff lines).

- [x] [Review][Patch] `config/detekt/detekt.yml` does not set `TooManyFunctions` threshold to `10` [config/detekt/detekt.yml:1] — set explicit `11` (`>= 11` enforces `AGENTS.md`'s max 10 functions).
- [x] [Review][Patch] `GoIconButton` lacks `@Preview` and `:core:ui` component tests [core/ui/src/commonMain/kotlin/com/gokova/deutschquest/core/ui/component/GoIconButton.kt:1]
- [x] [Review][Patch] `SessionDao.recent` checks `topic != ''` instead of `TRIM(topic) != ''` and omits `id DESC` tie-breaker [core/database/src/commonMain/kotlin/com/gokova/deutschquest/core/database/dao/SessionDao.kt:26]
- [x] [Review][Patch] `story-play-one-luckentext-round-trip-plan.md` has stale status notes and unchecked resolved review items [_bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/tickets/story-play-one-luckentext-round-trip-plan.md:79]
- [x] [Review][Patch] `arch-spine-deutsch-quest.md` still cites `low` thinking level and `45 s` timeout [_bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md:91]
- [x] [Review][Defer] `story-play-one-luckentext-round-trip.md:61` still says "no validation retry here" [_bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/tickets/story-play-one-luckentext-round-trip.md:61] — deferred: ticket edits belong to Sofia (`bmad-agent-po`)

### 2026-12-24 — Pass 5 (Quick, 4 groups, review of commit `ad1b996` "fix review feedbacks")

**Code review complete.** 1 `decision-needed`, 5 `patch`, 0 `defer`, 1 rejected. Four independent quick reviewers ran on the Pass-4 file groups, scoped to commit `ad1b996` only (4,397 diff lines / 68 files) — verifying that commit's fixes for Passes 1–4, not re-litigating them.

- [x] [Review][Decision] `PinnedTextCard`'s `GAP_NUMBER` regex (`\(\d+\)`) bolds every parenthesized number in the whole pinned string, including the appended word-bank line, not just gap markers — a count, year, or distractor in the tutor's text or word bank would be bolded as if it were a gap. Options: 1) restrict the regex to the text before the word-bank boundary (or another structural anchor); 2) leave as is, accept the residual risk (low likelihood seen in sampled probe output, cosmetic impact only). Recommended: 1 — it is this commit's own new code (added to match DESIGN.md's bold-gap-numbers finding), and the fix is a bounded, low-risk change. Resolved 2026-12-24 (Gokmen): option 1 — bolding now stops at the `"word bank"` label (case-insensitive), falling back to the whole string if absent. [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/PinnedTextCard.kt:35]
- [x] [Review][Patch] `SessionRepositoryImplTest` never closes the in-memory Room database it opens in any of its 5 tests (no `@After`/`@AfterTest`), leaking a native SQLite connection per test run — matches the `CloseGuard`/`System.logW` warning seen in the live-probe run; no cross-test data corruption, but violates AGENTS.md's "always cleanly close I/O resources" [feature/practice/src/androidHostTest/kotlin/com/gokova/deutschquest/feature/practice/data/SessionRepositoryImplTest.kt]
- [x] [Review][Patch] `GoIconButtonPreview` hardcodes `contentDescription = "Send"`, a literal user-facing string in a `@Preview` function, which AGENTS.md forbids explicitly for preview providers [core/ui/src/commonMain/kotlin/com/gokova/deutschquest/core/ui/component/GoIconButton.kt]
- [x] [Review][Patch] The plan's own `## Review Triage Log` section (below) still reads "Not yet reviewed by BMAD QA..." even though four review passes have since run and resolved dozens of findings in `## Code Review` above it — directly contradicts itself; a prior Pass-4 patch item claimed to fix "stale status notes" but only touched Implementation Notes/Verification, not this section [_bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/tickets/story-play-one-luckentext-round-trip-plan.md]
- [x] [Review][Patch] `aLongChat_scrollsToTheSummary` only tests `ChatList`'s auto-scroll on the finished/summary branch; the original Pass-1 finding ("chat does not scroll to new messages") was about ordinary mid-session messages too, and no test drives a plain `messages.size` change while the session stays open (the `LaunchedEffect` dependency already covers it; this is a test-coverage gap, not a known behavior bug) [feature/practice/src/commonTest/kotlin/com/gokova/deutschquest/feature/practice/presentation/SessionContentContract.kt]
- [x] [Review][Patch] `recordedEightItemOpening_persistsTopicTargetWordsAndEightItems` builds a synthetic hand-authored reply rather than replaying a real captured fixture; the name implies fixture-driven coverage it doesn't have [feature/practice/src/androidHostTest/kotlin/com/gokova/deutschquest/feature/practice/data/SessionRepositoryImplTest.kt]

Rejected:
- `SessionRepositoryImplTest` log noise `java.lang.RuntimeException: Method isLoggable in android.util.Log not mocked` (OkHttp `AndroidLog`/`Platform.findPlatform`) — false: that test never constructs an OkHttp/Ktor client; the warning is OkHttp's own internally-caught exception, triggered once per JVM by `GeminiTutorProvider` (used in the same `-PliveGemini` run via `LiveGeminiProbeTest`), and Gradle's output capture just interleaves it under whichever test is printing nearby. Doesn't propagate, doesn't fail the build.
