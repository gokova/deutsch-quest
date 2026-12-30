---
title: "DeutschQuest v1 — Architecture Spine"
template: arch-spine
version: 1.3.0
status: final
created: "2026-12-20"
updated: "2026-12-28"
sources:
  - ../prd-deutsch-quest/prd-deutsch-quest.md (PRD v1.6.0)
  - ../ux-deutsch-quest/ux-system-deutsch-quest.md (UX system router)
  - ../../docs/DESIGN.md (design tokens)
  - ../../docs/EXPERIENCE.md (screens, states, grading and summary cards)
  - ../brief-deutsch-quest/sources-exercise-prompts.md (the tested exercise prompts)
  - ../../AGENTS.md (repo rules: Clean Architecture, MVI, Koin, detekt)
  - live repo on branch feature/product-planning (modules, version catalog, manifest, iOS config)
  - spine review Q&A with Gokmen, 2026-12-20 (word candidates, unfinished turns, model retirement, platform floors, reply fields, item counts)
  - ../initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end.md (E01 epic design, AD-21 to AD-27; v1.2.0 clarifications)
---

# DeutschQuest v1 — Architecture Spine

## Table of Contents
- [Context and inherited invariants](#context-and-inherited-invariants): PRD links, OKR bounds, brownfield starting point
- [Coupling radar](#coupling-radar): cross-epic signals from the PRD's saved notes
- [Design paradigm and boundaries](#design-paradigm-and-boundaries): module map, dependency direction, data ownership
- [AI and probabilistic boundaries](#ai-and-probabilistic-boundaries): tutor seam, validation, fallbacks, spend rails
- [Invariants and decisions](#invariants-and-decisions): AD-1 … AD-20, AD-28, AD-29 (AD-21 to AD-27 live in the E01 epic design)
- [Consistency conventions](#consistency-conventions): naming, IDs, time, errors, logging
- [Stack](#stack): verified versions and the grouped version catalog
- [Structural seed and operations](#structural-seed-and-operations): scaffold, ERD, CI, backup, eval gate
- [Capability map](#capability-map): epic → module → AD
- [Explicitly deferred decisions](#explicitly-deferred-decisions): what E01–E06 decide
- [Open questions](#open-questions): none open; follow-ups landed

## Context and inherited invariants
This spine is the lean build substrate for one app, built by one builder. It turns [PRD v1.6](../prd-deutsch-quest/prd-deutsch-quest.md) and the [UX system](../ux-deutsch-quest/ux-system-deutsch-quest.md) into decisions that E01–E06 stories must not get incompatibly wrong. It closes **AI contract (OQ-2)**. Stakes: personal use, with friends as secondary users.

**OKR bounds that shape decisions**

| OKR | Passable | Good | What it binds here |
|---|---|---|---|
| Time to first question (OKR-2) | ≤45 s | ≤30 s | Cold start budget, stateless call size, medium model thinking level (AD-8, AD-14) |
| Resumed sessions (OKR-3) | 50% | 70% | Exercise item ledger knows the open items (AD-6) |
| Guardrail hold (OKR-7) | 28/30 | 30/30 | Prompt frame and user-text isolation (AD-7), manual guardrail CI job (AD-15) |
| Cost on a paid key (OKR-8) | ≤10 € | ≤5 € | Token totals per session (AD-14), output token cap (AI boundaries) |
| Friend setup (OKR-9) | ≤15 min | ≤10 min | No App Group or extra signing in v1 (AD-13), platform floors and the README build steps (AD-20) |

**Invariants every AD below respects:** tutor stays on task (INV-1, INV-2), AI output is only text with plain links (INV-3, INV-4), key encrypted, sent only to the provider, never leaked (INV-5 to INV-7), minimal data to the AI (INV-8), records stay whole (INV-9), updates keep data (INV-10, from v1 per AD-11), metrics from records (INV-11), failed AI call keeps the answer (INV-12), fixed mistake categories (INV-13), CI green (INV-14), all text localized (INV-15), one active exercise (INV-16), every item explained (INV-17), fresh content (INV-18).

**Brownfield starting point (read from the repo on 2026-12-20).** Modules are `:androidApp`, `:shared`, `:core:ui` and the starter `:feature:template` (a counter demo). The version catalog is the template's. No `.github/workflows` exist. `androidApp` ships `android:allowBackup="true"`. `iosApp` targets iOS 18.2 and takes the signing team and bundle id from `TEAM_ID` in `iosApp/Configuration/Config.xcconfig`. The repo conventions in [AGENTS.md](../../AGENTS.md) (Clean Architecture, MVI `StateFlow`, Koin, type-safe navigation, detekt limits) are ratified as-is.

## Coupling radar
Cross-epic signals swept from the PRD's "Saved for this epic" notes and shared nouns:

| Signal | Epics touched | Settled by |
|---|---|---|
| Tutor reply contract shapes every exercise and later providers | E01, E02, v2 providers | AD-4, AD-5 |
| Per-item level feeds the summary split, accuracy and weak spots | E01, E02, E06 | AD-6 |
| Session word candidates become saved Words when the summary is left | E01, E04 | AD-2, AD-3 |
| Session expiry removes messages but metrics must survive | E03, E06 | AD-14 |
| Saved words feed the widget now and an iOS widget later | E04, E05, v2 | AD-13 |
| Topic chips are generated in the background after each session and cached | E01, E02 | AD-4 (same provider seam, separate request kind) |
| Recent topics and target words go into every new session prompt | E01, E02, E03 | AD-7 |

## Design paradigm and boundaries
Clean Architecture per feature (data, domain, presentation), MVI with one `StateFlow<UiState>` per screen, Koin DI, as in [AGENTS.md](../../AGENTS.md). Features never depend on each other. They share contracts through `:core:model` and data through `:core:database`.

| Module | Owns |
|---|---|
| `:feature:onboarding` | Onboarding, key setup with BYOK help, Settings screen (CAP-1) |
| `:feature:practice` | Exercise shelf, setup sheet, session chat, grading and summary cards, keep-practising, recent history, resume, expiry (CAP-2 to CAP-4, CAP-8 records) |
| `:feature:words` | Word save, normalize and merge, quiz selection and the learned rule (CAP-5, CAP-6 logic) |
| `:feature:progress` | Weak spots, learned words, accuracy trend, OKR readout (CAP-7, CAP-8 display) |
| `:core:ai` | Tutor provider interface, Gemini implementation, prompt frame assembly, reply schema and validation |
| `:core:database` | The one Room database, entities, DAOs, schema export, expiry cleanup query |
| `:core:security` | Encrypted key store (`expect`/`actual`) |
| `:core:model` | Shared nouns: `Level`, `MistakeCategory`, `ExerciseType`, `TutorLanguage`, `WordClass` |
| `:core:ui` | Night gym theme tokens and shared components ([DESIGN.md](../../docs/DESIGN.md)) |
| `:shared` | App root, `NavHost`, Koin `appModules`, iOS `MainViewController` |
| `:androidApp` | Android entry point, Glance quiz widget (E05), backup rules |

```mermaid
flowchart TD
  androidApp --> shared
  androidApp --> fwords[":feature:words"]
  shared --> fonb[":feature:onboarding"]
  shared --> fprac[":feature:practice"]
  shared --> fwords
  shared --> fprog[":feature:progress"]
  fonb --> csec[":core:security"]
  fprac --> cai[":core:ai"]
  fprac --> cdb[":core:database"]
  fwords --> cdb
  fprog --> cdb
  cai --> csec
  cai --> cmodel[":core:model"]
  cdb --> cmodel
  fonb & fprac & fwords & fprog --> cui[":core:ui"]
  fonb & fprac & fwords & fprog --> cmodel
```

**Data ownership.** `:core:database` holds every table. Each feature's repository uses only the DAOs for the records it owns: practice owns Session, Exercise item, Message and Graded answer; words owns Word and Quiz answer; progress only reads. Practice owns word candidates. Committing candidates to Words is the one place where practice writes words, through a single transaction DAO method in `:core:database` (AD-3). Settings live in DataStore, owned by `:feature:onboarding`. The interface language comes from the OS per-app language setting on Android 13+ and iOS, and from the phone language on Android 12 and older (AD-20).

**Telemetry hooks.** The Session row carries the OKR fields (AD-14). Graded answers carry level and mistake tag. Quiz answers carry the date. No analytics SDK, no network telemetry.

## AI and probabilistic boundaries
**Deterministic code owns:** item levels, the expected-item check, session finished state, scores and accuracy, word merge, expiry, all state commits. **The model owns:** exercise text, items, per-item verdicts and reasons, mistake tag choice, word suggestions, topic suggestions.

| Step | Probabilistic? | Guard |
|---|---|---|
| Write the exercise (items + hidden levels) | yes | App rejects levels outside the session's levels, and item sets that break the exercise's expected-item rule (AD-6) |
| Grade a user message | yes | Grades must reference known open item ids; mistake category is a schema enum (INV-13); reason, correct answer and user answer required (INV-17) |
| Off-topic or injection in user text | yes | Tutor rules in the system instruction; user text only in user turns (AD-7); guardrail test set (OKR-7) |
| Decide the session is finished | no | App: all stored items graded (AD-6) |
| Topic chip suggestions | yes | Background request after a session; failure leaves the previous chips |
| Render links or markup in AI text | no | Plain text only, links not tappable (INV-3, INV-4) |

**Fallbacks.**
- IF the reply fails schema or ledger validation, THEN the practice turn pipeline retries the same request once (E01 AD-21; `:core:ai` cannot see the ledger). IF the retry fails, THEN the app shows the "AI call failed" state with Retry and keeps the typed answer (INV-12).
- IF the provider returns a rate-limit or transient error, THEN the app retries with exponential backoff, at most 2 retries, then shows the same failed state. `CancellationException` is never caught.
- IF the provider rejects the key, THEN the app shows a key error that links to key setup.
- IF the provider reports that the model does not exist, THEN the app shows the "model retired" error (AD-19).

**Spend and loop rails.** One model call per user send on the happy path. At most 2 attempts per send (1 validation retry), and each attempt makes at most 3 HTTP calls (2 transient retries), so the worst case is 6 calls (E01 AD-21). A fixed max output tokens per call. No agent loops and no tools. Model id and thinking level live in one config object in `:core:ai`. The medium thinking level serves the time-to-first-question bound (OKR-2) [tuned in E01: Flash Lite passed 10/10 with median ~8.6 s].

**Eval gate.** The guardrail test set (OQ-3) runs in the manual `guardrail.yml` job before each version tag and after each model change. Passable is 28/30 (OKR-7).

## Invariants and decisions

### AD-1 — Module map by ownership [ADOPTED]
- **Binds:** all
- **Prevents:** features growing per epic and reaching into each other's data.
- **Rule:** Modules follow the table in [Design paradigm and boundaries](#design-paradigm-and-boundaries). Feature modules never depend on other feature modules. `:feature:template` stays as a pattern reference until the E01 walking skeleton copies its structure, and that story deletes it and its README note.

### AD-2 — One Room database, feature-owned DAOs [ADOPTED]
- **Binds:** E01, E03, E04, E05, E06
- **Prevents:** cross-database writes that cannot be atomic, and features editing each other's tables.
- **Rule:** `:core:database` holds one Room database. Each feature repository uses only the DAOs of the records it owns.
- **Rule:** The one exception is the candidate-commit transaction DAO method (AD-3). Practice calls it to write Words.

### AD-3 — One transaction per graded turn; words come from candidates [ADOPTED]
- **Binds:** E01, E02, E04
- **Prevents:** a grade saved without its message, word candidates or token totals (INV-9), and unwanted words like "Hallo" reaching the Word store.
- **Rule:** The practice repository writes the tutor message, its graded answers, its word candidates and the session's updated totals in one Room transaction.
- **Rule:** The summary shows the word candidates. ✕ deletes a candidate, and nothing reaches the Word store for it.
- **Rule:** WHEN the user leaves the summary (keep-practising chip, back, or starting another exercise), the app commits the remaining candidates to Words in one transaction.
- **Rule:** WHEN the app starts, it commits the remaining candidates of finished sessions.
- **Rule:** A commit inserts a Word only when no Word with the same merge key exists. The merge key is normal form + word class. The app never suggests a dismissed Word as a candidate again.
- **Rule:** Words have no link to sessions. A Word stores its first source exercise and date.

### AD-4 — Tutor provider seam [ADOPTED]
- **Binds:** E01, E02, v2 providers
- **Prevents:** Gemini types leaking into features, and a rewrite when ChatGPT or Claude arrive.
- **Rule:** `:core:ai` exposes two suspend calls with domain types only: `reply(TutorRequest): Result<TutorReply>` for every exercise turn, and `suggest(SuggestionRequest): Result<Suggestions>` for the next session's topic and focus chips. Gemini is the only v1 implementation. The model id lives in one config object.
- **Why:** OpenAI and Claude also offer schema-forced JSON output (from memory, check when v2 starts), so the same `TutorReply` fits them.

### AD-5 — Tutor reply is schema-forced JSON [ADOPTED]
- **Binds:** E01, E02
- **Prevents:** parsing grades out of free text, and grading cards drawn differently per exercise.
- **Rule:** Every call sets JSON output with a response schema ([Gemini structured outputs](https://ai.google.dev/gemini-api/docs/generate-content/structured-output)). The reply has optional parts: `text`, `items` (id + hidden level), `grades` (item id, correct or rubric score, `correctAnswer`, `userAnswer`, reason, mistake category), `words` (normal form + word class, the AD-3 merge key), `pinned` (reading text), `topic` and `targetWords` (stored per session for INV-18). Every field is required; unused parts are empty (E01 AD-24). The app draws the grading and summary cards only from `grades`.

### AD-6 — Exercise item ledger with hidden levels [ADOPTED]
- **Binds:** E01, E02, E03, E06
- **Prevents:** grading that changes a level, level tags shown inside the exercise, and the tutor wrongly ending a session.
- **Rule:** WHEN a reply sets items, the app stores each Exercise item with its level. A grade takes its level from the stored item. The UI never shows an item's level during the exercise; the per-level split shows only in the summary and Progress. The app marks the session finished WHEN the exercise's expected-item rule is met AND every stored item has a grade. A multi-stage exercise is therefore not finished after its first stage.
- **Rule:** Each exercise definition declares its expected-item rule (Lückentext: exactly the chosen count, set once by the item-setting reply, per E01 AD-22; Vocabulary Loop: words × 3 stages; Essay: 1 rubric item). The app validates the items of each reply against that rule.

### AD-7 — Five-layer prompt frame, English only [ADOPTED]
- **Binds:** E01, E02
- **Prevents:** per-exercise prompt drift, and user text acting as instructions (OKR-7).
- **Rule:** The system instruction holds, in order: tutor rules, exercise rules, session options, practice data (INV-18, INV-8). The reply schema travels as the response schema. User text goes only in user turns. Prompts are English text files bundled with the app; the tutor language enters as "reply in {tutor language}". The original prompts drop their "ask me / wait" steps.

### AD-8 — Stateless calls with full session history [ADOPTED]
- **Binds:** E01, E03
- **Prevents:** provider-side state that resume and a provider switch cannot rebuild.
- **Rule:** Each call sends the frame plus the whole session's messages. The app keeps no conversation state at the provider.

### AD-9 — Own key store, no library [ADOPTED]
- **Binds:** E01
- **Prevents:** depending on deprecated EncryptedSharedPreferences ([Android docs](https://developer.android.com/reference/kotlin/androidx/security/crypto/package-summary)) or an unmaintained wrapper.
- **Rule:** `:core:security` uses `expect`/`actual`. On Android, a non-exportable Android Keystore AES-GCM key encrypts the AI key, and only the ciphertext is stored. On iOS, a Keychain entry is this-device-only and accessible after first unlock. IF the key cannot be decrypted, THEN the app treats it as missing and opens key setup.

### AD-10 — Key only in a request header [ADOPTED]
- **Binds:** E01
- **Prevents:** key leaks through URLs or logs (INV-6, INV-7).
- **Rule:** The Gemini client sends the key in a request header, never in the URL. HTTP logging never records headers or bodies.

### AD-11 — Volatile schema until v1 [ADOPTED]
- **Binds:** E01 to E06
- **Prevents:** nullable columns and defensive checks kept only to save throwaway test data.
- **Rule:** Before the first version tag on main, the database is wiped on any schema change. From that tag on, every schema change has a Room migration and a CI migration test (INV-10).

### AD-12 — Backup off until v1, then on without the key [ADOPTED]
- **Binds:** E01, release
- **Prevents:** a restored older schema crashing a dev build, and a restored key that cannot be decrypted.
- **Rule:** E01 sets `allowBackup="false"`. At the first version tag, backup turns on for the database and settings, with data-extraction rules that always exclude the encrypted key file. On iOS the same step removes the backup exclusion of the `private` data folder, set in `core:database` and `feature:onboarding`, and updates their tests.

### AD-13 — Quiz logic shared, widget thin [ADOPTED]
- **Binds:** E04, E05, v2 iOS widget
- **Prevents:** rewriting quiz rules for the iOS widget, and App Group signing blocking friends' builds in v1.
- **Rule:** Word selection, the learned rule (correct on 3 different days) and "don't ask again" live in `:feature:words` common code. The Android widget is a Jetpack Glance UI in `:androidApp`. The database file path sits behind one `expect`/`actual`, so v2 can move the iOS file into an App Group container.

### AD-14 — OKR numbers live on the Session row [ADOPTED]
- **Binds:** E01, E03, E06
- **Prevents:** metrics vanishing when expiry deletes messages (INV-11).
- **Rule:** Each Session row stores the open kind (cold or warm) and the open time.
- **Rule:** Each Session row stores the started, first-question-shown and finished times.
- **Rule:** Each Session row stores left and resumed counts, and input and output token totals.
- **Rule:** Each Session row stores active seconds. The app caps any gap between user actions at 5 minutes.
- **Rule:** The time-to-first-question headline is the cold-start median. Progress shows the warm median beside it, so cold minus warm reads as startup cost.

### AD-15 — Required CI on main, manual guardrail job [ADOPTED]
- **Binds:** all
- **Prevents:** a broken main, and the AI key reaching forks or PRs.
- **Rule:** `ci.yml` runs an Android job, an `android-device` job (database tests with the bundled driver on a managed emulator) and an iOS job on every PR and push. All three are required checks on main; `android-device` becomes required after its first green run. `guardrail.yml` runs only on manual dispatch with the key secret.

### AD-16 — Room 3 instead of Room 2.8 [ADOPTED]
- **Binds:** E01 to E06
- **Prevents:** starting greenfield on a line that is in maintenance mode.
- **Rule:** Use `androidx.room3` with the bundled SQLite driver and KSP, as in the [Room KMP setup](https://developer.android.com/kotlin/multiplatform/room). The catalog's `room = 2.8.5` is replaced.
- **Why:** Room 2.x is in maintenance mode, while Room 3 is the KMP-focused line, stable since July 2026 ([Room 3 releases](https://developer.android.com/jetpack/androidx/releases/room3)).

### AD-17 — Keep Kotlin 2.4 and CMP 1.12 for E01 [ADOPTED]
- **Binds:** E01
- **Prevents:** a toolchain bump mixed into the walking skeleton.
- **Rule:** E01 builds on Kotlin 2.4.21 and Compose Multiplatform 1.12.2. Kotlin 2.5.0 and CMP 1.13.0 come in a separate upgrade story once KSP and Room 3 work with them.

### AD-18 — Unfinished turns resume as Retry; drafts are not saved [ADOPTED]
- **Binds:** E01, E03
- **Prevents:** lost answers after the OS kills the app (INV-12), silent token spend, and draft duplicates.
- **Rule:** WHEN the user taps Send, the app stores the user message before it calls the provider.
- **Rule:** WHEN a session opens and its last message is a user message, the app shows Retry under that message. The app never re-sends it without a tap.
- **Rule:** WHEN a session opens and its last message is a tutor message, the session continues as Left.
- **Rule:** The app keeps composer text in memory only. The app does not persist drafts.

### AD-19 — Pinned model id with a clear retirement error [ADOPTED]
- **Binds:** E01
- **Prevents:** silent model drift without a guardrail run (OKR-7), and a vague failure when Google retires the model.
- **Rule:** `:core:ai` config pins one model id. No moving alias and no Settings field.
- **Rule:** IF Gemini reports that the model does not exist, THEN `:core:ai` returns `TutorError.ModelRetired`, and the session shows an "update the app" message.
- **Rule:** A model change happens in the repo, followed by the guardrail job, and friends rebuild.

### AD-20 — Platform floors and friend builds [ADOPTED]
- **Binds:** E01, CAP-9
- **Prevents:** cutting older phones out, and a Settings row with no target.
- **Rule:** Android minSdk stays 24.
- **Rule:** WHERE the device runs Android 13 or newer, the Settings "Interface language" row opens the OS per-app language screen.
- **Rule:** WHILE the device runs Android 12 or older, the app hides that row and follows the phone's language.
- **Rule:** The iOS deployment target is 16.0. E01 lowers it from the template's 18.2.
- **Rule:** Friends set `TEAM_ID` in `iosApp/Configuration/Config.xcconfig` locally. The README covers that step and the 7-day reinstall on a free Apple account (data is kept, because the bundle id stays the same).

### AD-28 — iOS CI stays required on every PR; measured, cached and time-boxed [ADOPTED]
- **Binds:** CI story (iOS speed), every later story that waits on a PR run
- **Prevents:** merging iOS breakage that Windows development cannot see (all PR failures so far were iOS checks), and 45-minute runs that tie Gokmen to the screen.
- **Rule:** AD-15 is unchanged. The iOS job runs on every PR and push and stays a required check. No change may remove it from PRs, skip it by path, or move its tests or the app build to `main` only.
- **Rule:** The iOS job logs runner CPU and memory, and uploads a Gradle `--profile` report on every run. Tuning decisions come from those numbers.
- **Rule:** The job restores and saves the Kotlin/Native toolchain (`~/.konan`) with a key that includes the Kotlin version. Only `main` saves it.
- **Rule:** Gradle and Kotlin daemon heap sizes on macOS CI fit inside the runner's memory with headroom. Parallel settings are set per job from the measurements, not globally.
- **Rule:** Time targets: about 20 minutes on a PR with a warm cache, and 35 to 40 minutes on `main` or a cold cache. A cold run may take longer; a warm PR run over 25 minutes is a defect to fix.
- **Rule:** IF the targets cannot be met with the job unchanged, THEN the story stops and Gokmen decides. The story does not weaken AD-15 on its own.
- **Why:** Measured runs: iOS 43 to 49 minutes against Android 2 minutes (runs #13 and #16). Only a macOS Gradle cache from commit 0d2429b existed, and `~/.konan` was never cached. The cause is not proven; the first step is to measure.

### AD-29 — Build logic in a `build-logic` included build; no cross-project configuration [ADOPTED]
- **Binds:** the build-logic story, every new module
- **Prevents:** the same target setup copied into each module, two parsers for `version.properties`, and `subprojects {}` blocks that block Project Isolation later.
- **Rule:** `build-logic` is an included build declared in `pluginManagement`. Its plugins are binary `Plugin<Project>` classes under the `deutschquest.` id prefix. Plugin artifacts come from the version catalog.
- **Rule:** The plugin set is `deutschquest.kmp.library` (Kotlin Multiplatform plus the AGP KMP library plugin, both iOS targets, SDK levels, JVM 11, host test, namespace derived from the module path, a `test` task), `deutschquest.kmp.compose` (Compose plugins) and `deutschquest.detekt` (config, source set, compose rules). `androidApp` applies `deutschquest.detekt` directly. A new plugin needs two or more users.
- **Rule:** AGP 9 KMP-library DSL that the plugin class cannot reach at compile time stays in the module script. Convention plugins stay declarative and add no dependency a module should declare; the one they add is the Compose rules in `detektPlugins`.
- **Rule:** One reader for `version.properties` lives in `build-logic`. `androidApp` and `feature:onboarding` both use it. The `generateAppVersion` task class moves there.
- **Rule:** The root `build.gradle.kts` has no `subprojects {}` or `allprojects {}`. The aggregate `test` comes from a `test` task in each module, found by name.
- **Rule:** Project Isolation stays out of scope. The story records one try-run of the flag and its result, and fixes nothing for it.
- **Why:** Eight KMP modules repeat the Android and iOS setup, and the Story 1.2 review logged the parsing duplicate. The convention-plugin guide Sofia attached and the AGP 9 migration guidance both point to this shape.

## Consistency conventions

| Concern | Convention |
|---|---|
| Packages | `com.gokova.deutschquest.<core|feature>.<name>.<layer>` (as in the template) |
| Shared enums | `Level` (A1, A2, B1, B2), `MistakeCategory` (the 16 PRD entries), `ExerciseType` (8). Stored by stable string code, never by ordinal |
| Row IDs | Room auto-increment `Long` for local rows. Exercise item key = session id + the tutor's item id |
| Time | Instants as UTC epoch milliseconds. Calendar days (practice days, learned rule) use the device time zone through kotlinx-datetime |
| AI errors | One sealed `TutorError` in `:core:ai`: network, unavailable, rate limited, invalid key, model retired, malformed reply, blocked. Features map it to UI states |
| Logging | Never log the AI key, request headers, request bodies or user answers |
| Strings | All UI text in Compose resources, in English, German and Turkish (INV-15). Prompt files are English and are not UI strings |
| Prompt files | One file per exercise plus one tutor-rules file, under `:core:ai` resources |
| Config | Model id, thinking level, token cap, timeouts and the model's published token prices (for the OKR-8 estimate) in one `:core:ai` config object |
| Navigation | Type-safe `@Serializable` routes per feature `navigation/` package |

## Stack
Versions checked on the web on 2026-12-20. Entries marked "catalog" are kept from the current catalog without a fresh check.

| Name | Version | Note |
|---|---|---|
| Kotlin | 2.4.21 | 2.5.0 released 2026-12-02 ([Kotlin releases](https://kotlinlang.org/docs/releases.html)); upgrade later (AD-17) |
| Compose Multiplatform | 1.12.2 | 1.13.0 is out ([JetBrains blog](https://blog.jetbrains.com/kotlin/category/releases/)); upgrade later (AD-17) |
| AGP | 9.4.1 | catalog |
| KSP | 2.3.12 | New; versioned apart from Kotlin since 2.3 ([google/ksp](https://github.com/google/ksp)) [ASSUMPTION: confirm the latest on Maven Central in E01] |
| Room 3 (`androidx.room3`) | 3.0.3 | Replaces Room 2.8.5 (AD-16) |
| SQLite bundled (`androidx.sqlite:sqlite-bundled`) | 2.7.x | [ASSUMPTION: latest 2.7 patch; 2.8.0 is still a release candidate] |
| DataStore Preferences | 1.3.0 | Current stable ([DataStore releases](https://developer.android.com/jetpack/androidx/releases/datastore)) |
| Ktor client | 3.6.3 | Catalog has 3.4.1; add OkHttp (Android) and Darwin (iOS) engines ([Ktor releases](https://ktor.io/docs/releases.html)) |
| Koin | 4.2.2 | Current stable; 4.3.0 is beta |
| Jetpack Glance appwidget | 1.2.0 | New for E05 ([Glance releases](https://developer.android.com/jetpack/androidx/releases/glance)) |
| kotlinx-serialization | 1.12.0 | catalog |
| kotlinx-coroutines | 1.11.0 | catalog |
| kotlinx-datetime | 0.7.1 | catalog; needed for calendar days |
| Navigation Compose (JetBrains) | 2.9.2 | catalog |
| Lifecycle (JetBrains) | 2.11.0 | catalog |
| Material 3 (Compose MP) | 1.12.0-alpha03 | catalog; alpha [ASSUMPTION: no stable that matches CMP 1.12 yet; recheck with the CMP upgrade] |
| detekt | 1.23.8 | catalog |
| Gemini model | `gemini-3.5-flash-lite` | Flash Lite: the Flash tier returned 503 or timed out on every call in the Dec 2026 AD-25 probe, Flash Lite passed 10/10 ([Gemini models](https://ai.google.dev/gemini-api/docs/models.md.txt)); config only, not a catalog entry |

**Removed from the catalog:** Coil (v1 shows no images), Room 2.x artifacts.

**Grouped catalog layout.** E01 reorders `gradle/libs.versions.toml` under these comment headers, in `[versions]`, `[libraries]` and `[plugins]` alike. Each group holds only entries in use:

1. Build and plugins: AGP, Kotlin, Compose compiler, KSP, Room 3 plugin, serialization, detekt
2. Android platform: core-ktx, activity-compose, appcompat
3. UI: Compose Multiplatform, Material 3, resources, tooling, Glance
4. Architecture: lifecycle, navigation, Koin
5. Async and serialization: coroutines, kotlinx-serialization, kotlinx-datetime
6. Network: Ktor core, content negotiation, JSON, OkHttp engine, Darwin engine
7. Storage: Room 3 runtime and compiler, sqlite-bundled, DataStore
8. Testing: kotlin-test, coroutines-test, Koin test, Compose UI test, Room testing
9. Tooling: detekt Compose rules

## Structural seed and operations
**Deployment.** Sideloaded builds from the repo; a release is a version tag on main. No backend and no store publication.

**Directory scaffold (new modules only).**
```
core/
  ai/        # provider seam, Gemini client, prompt frame, reply schema; resources/prompts/*.md
  database/  # Room 3 database, entities, DAOs; schemas/ (exported, in git)
  model/     # Level, MistakeCategory, ExerciseType, TutorLanguage, WordClass
  security/  # KeyStore expect/actual
  ui/        # exists
feature/
  onboarding/  practice/  words/  progress/
androidApp/
  .../widget/  # Glance quiz widget (E05)
.github/workflows/
  ci.yml  guardrail.yml
```

**Core entities.**
```mermaid
erDiagram
  SESSION ||--o{ EXERCISE_ITEM : sets
  SESSION ||--o{ MESSAGE : holds
  SESSION ||--o{ WORD_CANDIDATE : suggests
  EXERCISE_ITEM ||--o| GRADED_ANSWER : "graded as"
  WORD ||--o{ QUIZ_ANSWER : "asked in"
```
Word has no relation to Session: candidates become Words by merge key (AD-3), and committed candidates are deleted. Graded answers, words and the Session row survive expiry; only messages are deleted. Exercise items survive with the session, because graded answers point to them.

**Operations.**
- **CI (AD-15, AD-28):** the Android job on Linux runs detekt, the common tests and `assembleDebug`, plus the migration test from v1. The `android-device` job runs `:core:database:pixel2api30AndroidDeviceTest`. The iOS job on macOS runs the simulator tests and the Compose UI smoke tests. The guardrail job is manual.
- **Backup (AD-12):** off until v1, then on without the key file.
- **Cost envelope:** token totals per session feed the monthly paid-key estimate (OKR-8, Good ≤5 €). There is no runtime spend cap; the BYOK user owns their quota.
- **App start:** commit the remaining word candidates of finished sessions (AD-3). Then delete the messages of sessions left over 14 days ago or pushed out of the 5 most recent.
- **Timeouts:** [tuned in E01: 60 s request timeout per AI call against OKR-2].

## Capability map

| Epic | Capabilities | Modules | Governing decisions |
|---|---|---|---|
| E01 First exercise end to end | CAP-1, CAP-2 core, CAP-3, CAP-8 records, CAP-9 | `:feature:onboarding`, `:feature:practice`, all `:core:*`, CI | AD-1 to AD-12, AD-14 to AD-20 |
| E02 Exercise catalogue | CAP-2, CAP-3 | `:feature:practice`, `:core:ai` prompts | AD-5 to AD-7 |
| E03 Resume and recent sessions | CAP-4 | `:feature:practice`, `:core:database` | AD-6, AD-8, AD-14, AD-18 |
| E04 Saved words | CAP-5 | `:feature:words`, `:core:database` | AD-2, AD-3, AD-13 |
| E05 Quick-quiz widget (Android) | CAP-6 | `:androidApp` widget, `:feature:words` | AD-13 |
| E06 Progress signals | CAP-7, CAP-8 display | `:feature:progress` | AD-6, AD-14 |

## Explicitly deferred decisions

| Deferred | Owner | Revisit when |
|---|---|---|
| Exact tables, columns and DAO methods | E01 stories (one more table per later epic) | Each epic's first story |
| Exact JSON field names and the schema per exercise | E01 (frame and Lückentext), E02 (others) | E01 walking skeleton |
| Prompt texts and the tutor rules file | E01, E02 | Per exercise |
| Guardrail test set, the 30 attempts (OQ-3) | E01 | Before E01 is done |
| Topic chip request shape and cache | E01 | Setup sheet story |
| Glance layout and update cadence | E05 | E05 start |
| iOS DB move to an App Group, WidgetKit | v2 | iOS widget work |
| Second provider (ChatGPT, Claude) | v2 | A friend needs a non-Gemini key |
| Progress queries and trend math | E06 | E06 start |
| Kotlin 2.5 / CMP 1.13 upgrade | Own story after E01 | KSP and Room 3 confirm support |
| Project Isolation for Gradle | Later, if sync or CI configuration time hurts | The build-logic story has recorded a try-run result (AD-29) |
| Library versions and alternatives | Any story | Gokmen allows updating template versions or swapping in better libraries; record a swap as a new AD |

## Open questions
v1.3.0 (2026-12-28): AD-28 (iOS CI speed, with AD-15 kept) and AD-29 (build-logic) added with Gokmen. They also change the iOS time targets from the earlier "warm 15 minutes" lean to about 20 minutes on a PR and 35 to 40 on `main`.

v1.2.0 (2026-12-20): the E01 epic design clarified AD-5 (reply fields), AD-6 (Lückentext exact count) and the retry rails. No AD changed its intent.

None open at the spine level. The PRD follow-ups (Exercise item, OKR-2 open kind, word candidates, platform floors) landed in PRD v1.8.2. The EXPERIENCE.md follow-ups (chip ✕ rule, composer line, resumed and model-retired states, hidden language row) landed on 2026-12-20. Sally decided that a candidate already in Words, or dismissed, is hidden from the summary chips.
