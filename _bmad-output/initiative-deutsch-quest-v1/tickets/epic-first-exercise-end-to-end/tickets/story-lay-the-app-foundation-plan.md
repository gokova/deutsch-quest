---
title: 'Lay the app foundation'
type: feature
ticket: '1a'
created: '2026-12-21'
status: built
baseline_revision: 'ffc13104bfeeb83204f24f727e41a09907e5054c'
route: full
route_source: pinned
risk: high
review: thorough
review_source: pinned
lenses_ran: [blind-hunter, edge-case-hunter, verification-gap, intent-alignment]
review_loop_iteration: 0
context:
  - docs/DESIGN.md
  - docs/EXPERIENCE.md
  - _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md
  - _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end.md
---

<frozen-after-approval reason="human-owned intent — do not modify unless human renegotiates">

## Intent

**Traces:** E01-REQ-13, E01-REQ-15, E01-REQ-16, E01-REQ-17, E01-REQ-18, E01-REQ-19; INV-5, INV-7, INV-14, INV-15

**Problem:** The repo is the starter template: no database, key store, Night gym theme or CI, and iOS targets 18.2. Story 1b (tutor round trip) has nothing to stand on.

**Approach:** Lay the new modules and the Night gym theme, open one Room 3 database with the five E01 tables on both platforms, store the Gemini key encrypted behind a bare key screen that leads to a bare Practice screen, delete the template, set the platform floors and backup off, and add the Android and iOS CI jobs. No AI call.

## Boundaries & Constraints

**Always:** INV-5 key stored only as ciphertext (iOS: Keychain, this-device-only, after first unlock). INV-7 the key appears in no log, no URL and no plain file. INV-14 `./gradlew test detekt assembleDebug` pass and `ci.yml` has both jobs. INV-15 every user-facing string comes from English `values/strings.xml` Compose resources. Features take colours, type, shapes and spacing only from `:core:ui`. Domain code has no platform imports. Database has no migrations; a schema change wipes it (AD-11). Android minSdk 24, iOS 16.0.

**Never:** No Gemini client, tutor call, session screen, `:core:ai`, `:core:model`, DataStore, Ktor, `:feature:words` or `:feature:progress` (story 1b and later epics). No onboarding steps, Settings, key removal or BYOK dialog (story 2, E01-REQ-20 to 29). No `values-de` or `values-tr`. No Kotlin 2.5 or CMP 1.13 bump (AD-17). No push, no migrations, no new libraries beyond the spine's Stack, its Testing group and Robolectric for Android host tests.

**Decisions (Gokmen, 2026-12-21):** The builder downloads the three static font files and their OFL licence texts from the official Space Grotesk and Inter GitHub releases. The Android key store is tested with Robolectric in a host test (accepted as a new test dependency, a JUnit 4 island beside `kotlin.test`). If Robolectric's fake AndroidKeyStore is not good enough, the builder may add a mocking library to fake the Keystore in the host test (Gokmen); an instrumented test is chosen only if that is much better.

## I/O & Edge-Case Matrix

| ID | Scenario | Input / State | Expected Output / Behavior | Error Handling |
|----|----------|--------------|---------------------------|----------------|
| E01-REQ-13 | First launch | No key stored | Key screen opens | No error expected |
| E01-REQ-13 | Save first key | Non-blank key typed, Save | Ciphertext stored, Practice opens | Blank key: Save disabled |
| E01-REQ-13 | Reopen key screen | Tap key action on Practice | Key screen shows the key masked (bullets + last 4), never plain | No error expected |
| E01-REQ-13 | Replace key | Save a second key | Stored ciphertext replaced; masked view shows the second | No error expected |
| INV-5 | Read stored bytes after a save | Key `abc123…` saved | Stored bytes differ from, and do not contain, the plain key | Undecryptable ciphertext loads as no key, no crash |
| INV-7 | Save and reopen | Any key | Key in no log line, no stored plain file | No error expected |
| E01-REQ-15 | Key screen and Practice | Dark and light | Night gym colours, Space Grotesk and Inter; no raw colour, dp or font in feature code | No error expected |
| E01-REQ-17 | Database round trip | One row per E01 table | Rows read back on Android host test and iOS simulator test | No error expected |
| E01-REQ-18, 16 | Read build files | Repo | `allowBackup="false"`; no template module or README note | No error expected |
| INV-14, E01-REQ-19 | PR or push | Repo | Android job (Linux) and iOS job (macOS) run | Job failure blocks the PR |

</frozen-after-approval>

## Code Map

- `settings.gradle.kts`, `shared/build.gradle.kts`, `shared/.../AppModule.kt`, `shared/.../AppNavHost.kt` -- template wired in; swap for the new modules.
- `feature/template/` -- delete; copy its layering (`data/ domain/ presentation/ navigation/ di/`, hand-written fakes under `commonTest/.../fake/`, `presentation/*Actions|UiState|UiEvent|ViewModel|Screen`) and its `build.gradle.kts` shape (androidMultiplatformLibrary, `withHostTest`, per-module `compose.resources.packageOfResClass`).
- `gradle/libs.versions.toml` -- regroup per spine Stack (nine headers); add KSP, `androidx.room3` plugin, `room3-runtime`, `room3-compiler`, `room3-sqlite-wrapper`, `sqlite-bundled`, compose `ui-test`, latest stable Robolectric (Maven shows 4.19-beta-1 as newest; pick the newest non-beta); drop coil, room 2.x, ktor, datastore, datetime (not used in 1a). Check KSP, sqlite-bundled and Material 3 on Maven Central (Maven today: KSP 2.3.16, sqlite-bundled 2.7.1, Room 3.0.3, M3 1.12.0-alpha03 still exists).
- `core/ui/.../theme/{Color,Type,Shape,Spacing,Theme}.kt` -- replace the M3 blue palette with Night gym per DESIGN.md (M3 mapping table, `DeutschQuestColors` extended through a CompositionLocal, `Spacing` screenHorizontal 20, cardPadding 12, progressBar 8). Reuse `StandardPreviews`, `SpacingTest` (update values).
- `androidApp/src/main/AndroidManifest.xml` -- `allowBackup` true to false. `androidApp/build.gradle.kts` unchanged floors (minSdk 24 already).
- `iosApp/iosApp.xcodeproj/project.pbxproj` lines 224, 283 -- `IPHONEOS_DEPLOYMENT_TARGET` 18.2 to 16.0.
- `shared/src/{commonTest,androidHostTest,iosTest}` -- placeholder example tests; replace with the Compose UI smoke test (`runComposeUiTest`) and delete the `1 + 2` examples.
- `README.md` -- remove the template note and the template line in the tree.
- No `.github/` yet; `config/detekt/detekt.yml` and root `build.gradle.kts` (aggregated `test`, detekt source sets) stay.

## Tasks & Acceptance

**Execution:**
- [x] `gradle/libs.versions.toml`, `settings.gradle.kts`, `build.gradle.kts` -- regroup catalog, add Room 3 / KSP / sqlite-bundled / ui-test, include `:core:database`, `:core:security`, `:feature:onboarding`, `:feature:practice`, drop `:feature:template` -- tracer bullet: the empty modules build before any logic
- [x] `feature/template/`, `README.md`, `shared/build.gradle.kts` -- delete the module, its README note and dependency
- [x] `core/ui/` fonts + theme -- bundle Space Grotesk and Inter (static TTFs and OFL texts downloaded from the official releases), Night gym tokens, extended colours, dark and light previews (E01-REQ-15)
- [x] `core/security/` -- `expect`/`actual` key store: Android Keystore AES-GCM with only ciphertext in an app file; iOS Keychain this-device-only; decrypt failure returns no key (E01-REQ-13, INV-5, INV-7)
- [x] `core/database/` -- Room 3 `AppDatabase` with the five E01 tables per the epic design (`session`, `message`, `exercise_item`, `graded_answer`, `word_candidate`), their DAOs, bundled SQLite driver, `schemas/` exported, per-platform builder behind `expect`/`actual` (AD-2, AD-13)
- [x] `feature/onboarding/` -- bare key screen: domain (`SaveApiKeyUseCase`, `ObserveMaskedApiKeyUseCase`, repository interface), data, MVI ViewModel, stateless screen, route, Koin module, English strings
- [x] `feature/practice/` -- bare Practice screen: title plus a key action that calls `onOpenKey`; route, Koin module, English strings. No navigation to onboarding from inside the module
- [x] `shared/` -- `AppNavHost` chooses start route from "key stored?" without flashing the wrong screen, passes `onOpenKey`; `appModules` and Koin platform modules (Android context)
- [x] `androidApp/AndroidManifest.xml`, `iosApp/project.pbxproj` -- `allowBackup=false` (E01-REQ-18), deployment target 16.0 (E01-REQ-17)
- [x] `.github/workflows/ci.yml` -- Android job on Linux (detekt, `test`, `assembleDebug`); iOS job on macOS (iOS simulator tests of every module, Compose UI smoke test) (E01-REQ-19)
- [x] tests -- `ViewModel` tests with a fake key store (save, masked view, replace), key-store round trip, database round trip in `commonTest` (runs on Android host and iOS simulator), Compose UI smoke test for key screen and Practice

**Acceptance Criteria:**
- E01-REQ-15: WHEN a screen draws, it shall use only `:core:ui` tokens; detekt shall fail no composable for hard-coded colour or size.
- E01-REQ-15: The app shall bundle Space Grotesk and Inter as Compose resources and every UI string shall come from `values/strings.xml`.
- E01-REQ-16: The repo shall contain no `:feature:template` module and no README mention of it.
- E01-REQ-17: The app shall install on Android 7 (minSdk 24) and target iOS 16.0.
- E01-REQ-18: The Android manifest shall declare `android:allowBackup="false"`.
- E01-REQ-19: `ci.yml` shall hold an Android job (Linux) and an iOS job (macOS), each triggered by pull_request and push.
- INV-14: `./gradlew test`, `./gradlew detekt` and `./gradlew assembleDebug` shall pass.

## Implementation Notes

- Versions checked on Maven on 2026-12-21: KSP 2.3.16, Room 3 3.0.3, sqlite-bundled 2.7.1, Robolectric 4.18.1 (4.19-beta-1 is newer, skipped), Material 3 stays 1.12.0-alpha03. The `room3-sqlite-wrapper` artifact is not in the catalog because nothing uses it. The room3 Gradle extension is `room3 { schemaDirectory(...) }`.
- Android key store test: Robolectric has no `AndroidKeyStore` provider, so the host test installs a small hand-written fake JCA provider (`FakeAndroidKeyStoreProvider`) that keeps AES keys in memory and asserts the production key spec (AES-GCM, no padding, encrypt and decrypt). No mocking library was needed. The real Keystore ran on an API 34 emulator: the stored file held only ciphertext.
- Database round trip on the Android host test uses `AndroidSQLiteDriver` (Robolectric's native SQLite), because the bundled SQLite driver has no native library for Android host tests (`UnsatisfiedLinkError: sqliteJni`). `buildAppDatabase` takes the driver as a parameter with the bundled driver as default; the iOS test and the app use the bundled one.
- Compose UI smoke tests are `commonTest` contract classes run by a Robolectric subclass (Android host, `sdk=35` in `robolectric.properties`, because the Espresso in the Compose test library fails on API 37) and a plain subclass in `iosTest`. They live in each feature module, because each module's generated `Res` and test tags are internal. `androidx.compose.ui:ui-test-manifest` 1.12.0-beta01 (the AndroidX build CMP 1.12.2 uses) was added to the catalog for the Robolectric activity.
- `:feature:practice` has no Koin module and no ViewModel yet: the screen has no state, so a module would be an empty placeholder (AGENTS.md: no dead code). Story 1b adds both with the session.
- `:feature:onboarding` gets the start route from `ObserveMaskedApiKeyUseCase` in `:shared` (`StartViewModel`), so no extra "has key" use case exists.
- Previews are plain `@Preview` in commonMain (dark and light), because `@StandardPreviews` is Android-only.
- Removed from `:shared` the template's unused `compose-multiplatform.xml` drawable and the `components-resources` dependency.
- iOS code (`KeychainApiKeyStore`, the iOS database module, `iosTest` classes, iOS deployment target) cannot compile on this Windows machine; the macOS CI job is its first check.
- Review patches applied (2026-12-21): `ApiKeyStore.clear()` added; iOS Keychain tests start and end empty; reading never creates a Keystore key and Keychain read errors other than "not found" throw (the repository maps them to "no key"); Android write swaps the file through a `.bak` so a failed save keeps the old key; `ApiKeyContent` is public and `ApiKeyScreen` is internal, reached through `apiKeyDestination` in `:feature:onboarding`; detekt `ForbiddenImport` blocks `dp`, `sp` and `Color` outside `:core:ui`; iOS CI also links the Shared framework. Tests added: `AppNavHostContract`, `AppModulesContract` (not the database: see TODO), password semantics on the key field, database non-null columns.
- Temporary workarounds carry `TODO:` comments: database driver gap (story 1b, `AndroidDatabaseRoundTripTest`, `AppModulesContract`) and the missing `xcodebuild` CI step (`ci.yml`, after story 2).
- Compose UI tests that load shared Koin module vals must close their Koin after each test; an unclosed Koin keeps the earlier test's singletons.
- Run on an API 34 emulator: first launch shows the key screen, save opens Practice, the key action shows the key masked (bullets plus last four), a second save replaces it, a restart opens Practice, dark and light both render with Space Grotesk and Inter. No plain key in logcat.

## Plan Change Log

## Review Triage Log

| Finding | Verdict | Evidence |
|---|---|---|
| Key save exceptions unhandled / double-tap | patched | `ApiKeyViewModel` catches, shows `key_save_failed`, `saving` guard; tests `saveFailure_...`, `doubleTapSave_storesOnce` |
| Start screen hangs if the store read throws | patched | `StartViewModel` falls back to key screen; test `unreadableStore_fallsBackToTheKeyScreen` |
| Android store: ProviderException, concurrent saves, stale .tmp | patched | `AndroidKeystoreApiKeyStore` catch, `Mutex`, `finally` delete |
| iOS Keychain delete-then-add can lose the key | patched | `SecItemUpdate` first, `SecItemAdd` on `errSecItemNotFound` (unverified locally; macOS CI) |
| UiState toString could print typed key (INV-7) | patched | redacted `toString`; asserted in VM test |
| Typography mapping untested | patched | `TypographyTest` |
| NavHost UI test, Koin graph resolution test, extra Keychain tests, iOS DB path/backup, destructive migration gate, FK/composite FK, transaction DAO, form scroll, CI trigger dedupe, other nits | deferred | `deferred-work.md` |
| robolectric.properties missing in security/database; long test lines; unused database; template .idea entries | rejected | tests pass without it; detekt excludes tests; plan requires the database; untracked |

## Design Notes

- Modules created now are only those 1a uses; `:core:ai`, `:core:model` (no shared noun is used yet) and the words and progress modules arrive with their first user. The five tables store enums as stable string codes, so `:core:model` is not needed yet.
- Android key store: the host test runs under Robolectric and reads the stored file bytes to prove only ciphertext is on disk. Robolectric's fake `AndroidKeyStore` has no hardware-backed or non-exportable guarantee, so that property is checked by review and the manual phone run.
- The key screen is a stand-in; story 2 replaces it. Keep it one screen with one field, a Save button and the masked view.
- Feature modules never depend on each other: `:shared` wires `onOpenKey` and the start route.
- A 1a build commits locally only; Gokmen marks both CI jobs required on main after pushing.

## Verification

**Commands:**
- `./gradlew test detekt assembleDebug` -- expected: BUILD SUCCESSFUL, 0 detekt violations
- `./gradlew :core:database:testAndroidHostTest :core:security:testAndroidHostTest` -- expected: round-trip and ciphertext tests pass
- `git diff --check` -- expected: no output

**Manual checks (if no CLI):**
- iOS code (`iosMain` actuals, `iosTest`, deployment target) cannot compile on this Windows machine. It is first verified by the macOS CI job after Gokmen pushes.
- On an Android phone: first launch shows the key screen in Night gym, save shows Practice, the key action shows the key masked, a second save replaces it, light and dark both look right.
- Both CI jobs pass on the PR, then Gokmen marks them required on main.

## Code Review

### 2026-12-21 — 4 decision-needed, 11 patch, 1 defer, 16 rejected (thorough, 4 lenses, by inspection; commit 3413445 vs ffc13104bfeeb83204f24f727e41a09907e5054c)

- [x] [Review][Decision→Defer, chose 1 (2026-12-21): accept, add a TODO naming story 1b] Production database driver never tested on Android — Host test uses in-memory AndroidSQLiteDriver, so BundledSQLiteDriver and the `databaseModule` file path run only on a manual emulator; nothing resolves AppDatabase at runtime. Options: (1) accept and record as a known gap until 1b; (2) add a file-backed round trip through `databaseModule` once a driver loadable on the host exists; (3) add an instrumented test. Recommended: (1) with a note, since the plan says the bundled driver has no host native library; 1b's first real use will surface it. [AndroidDatabaseRoundTripTest.kt, DatabaseModule.android.kt]
- [x] [Review][Patch, chose 1 (2026-12-21)] iOS Keychain tests are not hermetic and lack "nothing stored" and replace-wipe cases — Needs `clear()` on `ApiKeyStore` (new public surface). Options: (1) add `clear()` and move the cases into `ApiKeyStoreContract`; (2) clean via a test-only helper in iosTest; (3) leave deferred. Recommended: (1), story 2 needs key removal anyway. [ApiKeyStore.kt, KeychainApiKeyStoreTest.kt]
- [x] [Review][Patch, chose 1 (2026-12-21)] No automated check for "no raw colour or size in feature code" (E01-REQ-15) — Detekt has no such rule. Options: (1) add a detekt `ForbiddenPattern` for `Color(0x` and `\d+\.dp` outside `:core:ui`; (2) change the verification row to "review". Recommended: (1), cheap and keeps the invariant mechanical. [config/detekt/detekt.yml]
- [x] [Review][Patch, chose 2 (2026-12-21): framework link now, add a TODO for the xcodebuild step] iOS CI job never links the framework or builds `iosApp` — Only `iosSimulatorArm64Test` runs, so the 16.0 deployment target and Xcode build are unchecked (INV-14). Options: (1) add `linkDebugFrameworkIosSimulatorArm64` plus an `xcodebuild` build; (2) add only the framework link; (3) leave for later. Recommended: (2) now, (1) when iosApp stabilises. [.github/workflows/ci.yml]
- [x] [Review][Patch, chose 1 (2026-12-21)] Screen split inverts AGENTS.md — `ApiKeyScreen` (stateful) is public and `ApiKeyContent` (stateless) is internal; AGENTS.md wants the reverse. Plan keeps it for per-module smoke tests. Options: (1) make Content public, Screen internal; (2) amend AGENTS.md to allow this; (3) accept. Recommended: (1), small and matches the written rule. [ApiKeyScreen.kt, ApiKeyContent.kt]
- [x] [Review][Patch] gradlew is not executable (fixed in the index 2026-12-21, mode 100755, not committed) (mode 100644), both CI jobs fail with Permission denied [gradlew]
- [x] [Review][Patch] Add an AppNavHost Compose UI test in :shared (empty store → key screen, save → Practice, stored key → Practice, key action → key screen, save returns without stacking) [shared/.../navigation/AppNavHost.kt]
- [x] [Review][Patch] Add a test resolving `appModules` (StartViewModel, ApiKeyViewModel) on Android host and iOS; consider `createdAtStart` or a database open check [shared/.../di/AppModule.kt]
- [x] [Review][Patch] Assert INV-7 on screen: the field has the Password semantics and the masked node text equals the masked string; typed text absent from the tree [ApiKeyContent.kt, ApiKeyContentContract]
- [x] [Review][Patch] Android `write()` can lose the existing key when `renameTo` fails and the retry fails after `file.delete()`; keep the old file until the new one is in place [AndroidKeystoreApiKeyStore.kt:44-53]
- [x] [Review][Patch] `ApiKeyViewModel.uiState` does not guard `store.load()` failures that `StartViewModel` handles; make both behave the same [ApiKeyViewModel.kt:20-30]
- [x] [Review][Patch] Typed text is wiped if the user types while a save is in flight; clear only when input still equals the saved text [ApiKeyViewModel.kt:37-52]
- [x] [Review][Patch] Keychain read treats every non-success status as "no key", and Android `load()` creates a Keystore key as a side effect; separate not-found from other failures [KeychainApiKeyStore.kt:65-78, AndroidKeystoreApiKeyStore.kt:60-64]
- [x] [Review][Patch] `git diff --check` fails: trailing whitespace at OFL-SpaceGrotesk.txt:21 and FakeApiKeyRepository.kt:16; ApiKeyPreviews.kt:14 (106 chars) and KeychainApiKeyStore.kt:68 (101) exceed the 100 limit in AGENTS.md
- [x] [Review][Patch] Database round-trip tests only use null for nullable columns (focus, firstQuestionAt, finishedAt, score); add non-null cases [DatabaseRoundTripContract.kt]
- [x] [Review][Defer] AGENTS.md still lists Ktor, Room KMP, DataStore, Coil and kotlinx-datetime as catalog libraries — deferred: the fix edits an agent-context file

#### Rejected
- save("") crashing the iOS store — false: the use case and ViewModel block blank keys.
- iOS URLForDirectory null, StartViewModel stuck in Loading — false: not reachable in the code.
- DAO `@Insert` ABORT on re-grade — rejected: nothing in 1a calls it, 1b design question.
- Unconditional destructive migration — rejected: ticket boundary (AD-11), listed in deferred-work.
- CI double run, mutable action tags, cancel-in-progress, missing report upload — rejected: low impact, deferred.
- Accessibility gaps, font provenance, iOS Documents backup, duplicate fakes, robolectric.properties copies, MaskedApiKey formatting, transitive JUnit, Keystore load race — rejected: low, rare, or on a stand-in screen story 2 replaces.

Note (2026-12-21): any temporary solution from these patches carries a `TODO:` comment naming what to fix and in which story or epic.

### 2026-12-21 — 2 decision-needed, 4 patch, 2 defer, 5 rejected (quick, 3 chunks by inspection; squashed commit c75de3d vs ffc13104bfeeb83204f24f727e41a09907e5054c)

- [x] [Review][Decision→Patch, chose a (2026-12-21): join `exercise_item.position`] `GradedAnswerDao.forSession` orders by `itemId`, a TEXT column, so "10" sorts before "2" — nothing in 1a calls it, but story 1b will read answers in item order. Options: (1) order by a join on `exercise_item.position`; (2) add a `position` column to `graded_answer`; (3) leave it and let 1b decide. Recommended: (1) — no schema change, `position` already exists. [core/database/.../dao/GradedAnswerDao.kt]
- [x] [Review][Decision→Defer, chose c (2026-12-21): leave both for story 2] Dark cold start shows a white frame — the manifest window theme is `Theme.Material.Light.NoActionBar`, and no test asserts that `StartUiState.Loading` draws neither screen. Options: (1) add a night-aware window theme (background from the Night gym colours) and a Loading test; (2) add only the Loading test; (3) leave both for story 2's real key screen. Recommended: (2) now, (1) when a splash is designed — the flash is cosmetic and a theme file adds a second place for colours. [androidApp/src/main/AndroidManifest.xml, shared/.../AppNavHostContract.kt]
- [x] [Review][Patch] Android key write can lose the old key and leaves a gap — `finally` deletes `.bak` after a failed restore, nothing reads `.bak`, and `load()` runs outside `writeLock`; replace the `.bak` swap with `pending.renameTo(file)` (an atomic replace on Android) and read under the lock [core/security/.../AndroidKeystoreApiKeyStore.kt:44-76]
- [x] [Review][Patch] Key action stacks two key screens on a double tap — add `launchSingleTop = true` to `navigate(ApiKeyRoute)` and a double-tap case to `AppNavHostContract` [shared/.../navigation/AppNavHost.kt:42]
- [x] [Review][Patch] `DeutschQuestTheme` rebuilds the colour scheme on every recomposition — wrap it in `remember(darkTheme)` [core/ui/.../theme/Theme.kt:12-14]
- [x] [Review][Patch] `ApiKeyStore.load()` KDoc says it throws when the store cannot be read, but the Android store returns null for IO and provider errors — state the real contract in the KDoc [core/security/.../ApiKeyStore.kt:11-15]
- [x] [Review][Defer] `:core:database` declares Room 3 runtime and bundled SQLite as `implementation` while `AppDatabase` and `buildAppDatabase` expose `RoomDatabase` and `SQLiteDriver` — deferred: unconfirmed and `low`; settled by the first consumer module in story 1b failing or passing to compile [core/database/build.gradle.kts:28-29]
- [x] [Review][Defer] Keychain tests run in a plain Kotlin/Native binary and may hit `errSecMissingEntitlement` on the iOS CI job — deferred, unverified `medium`: settled by the first macOS CI run [KeychainApiKeyStoreTest.kt, ci.yml:47-48]

#### Rejected
- `GoButton` has no preview — false: it renders in `ApiKeyPreviews` in dark and light.
- Practice has no stateful/stateless split or `Actions` class — low: the screen holds no state (plan accepted no ViewModel), a wrapper for one lambda is dead code.
- detekt `ForbiddenImport` is bypassable by wildcard or fully qualified use — low: a stronger rule needs a custom detekt rule, review covers the gap.
- Reopening the key screen draws a Loading spinner — low: fixing it needs cached state, and story 2 replaces the screen.
- Practice has no navigation destination helper like onboarding's — low: consistency nit with no caller affected.

### 2026-12-21 (Group 1) — 3 decision-needed, 11 patch, 0 defer, 10 rejected (thorough, 4 lenses, Group 1 vs ffc13104bfeeb83204f24f727e41a09907e5054c)

- [x] [Review][Decision→Defer, chose 1 (2026-12-21): there is already a todo and/or plan to fix it in next stories] Android `databaseModule` and `BundledSQLiteDriver` are unverified in Android tests — `AndroidDatabaseRoundTripTest` uses `inMemoryDatabaseBuilder` + `AndroidSQLiteDriver()` and `AppModulesContract` skips `AppDatabase`, leaving `BundledSQLiteDriver()` and `DatabaseModule.android.kt` untested by automated tests. Options:
  1. Keep accepted as a known gap with the existing `TODO:` comments until story 1b (as decided in the earlier review).
  2. Add an Android instrumented test (`androidDeviceTest`) now that resolves `databaseModule` with `BundledSQLiteDriver`.
  Recommended: Option 1 — host tests lack the native `sqliteJni` library, and story 1b is the first real consumer. [DatabaseModule.android.kt:10-21, AndroidDatabaseRoundTripTest.kt:10-20]
- [x] [Review][Decision→Defer, chose 1 (2026-12-21): there is already a todo and/or plan to fix it in next stories] CI iOS job leaves `xcodebuild` for `iosApp` as a TODO, leaving 16.0 target and SwiftUI build unverified — `ios` job runs `iosSimulatorArm64Test` and `:shared:linkDebugFrameworkIosSimulatorArm64` without building `iosApp` via `xcodebuild`. Options:
  1. Keep the existing `# TODO` until after story 2 as previously recorded in the plan.
  2. Add an unsigned `xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -destination 'generic/platform=iOS Simulator' CODE_SIGNING_ALLOWED=NO build` step to `.github/workflows/ci.yml` now.
  Recommended: Option 2 — verifies `IPHONEOS_DEPLOYMENT_TARGET = 16.0` and `iosApp` integration in CI with no signing needed. [.github/workflows/ci.yml:45-47, project.pbxproj:224]
- [x] [Review][Decision→Defer, chose 1 (2026-12-21): there is already a todo and/or plan to fix it in next stories] iOS DB uses `NSDocumentDirectory` (iCloud-backed) instead of Application Support with backup exclusion — `NSDocumentDirectory` is backed up to iCloud by default; `deferred-work.md` already tracks moving it to `NSApplicationSupportDirectory` with `NSURLIsExcludedFromBackupKey`. Options:
  1. Keep deferred as already tracked in `deferred-work.md` (only fix `create = true` now).
  2. Switch `DatabaseModule.ios.kt` to `NSApplicationSupportDirectory` with `create = true` and `NSURLIsExcludedFromBackupKey` now.
  Recommended: Option 1 — already tracked in `deferred-work.md` and `deutschquest.db` holds no API key. [DatabaseModule.ios.kt:20-28]
- [x] [Review][Patch] iOS `databasePath` calls `URLForDirectory` with `create = false`, risking a startup crash if the directory is missing [core/database/src/iosMain/kotlin/com/gokova/deutschquest/core/database/DatabaseModule.ios.kt:20-28]
- [x] [Review][Patch] `KeychainApiKeyStore` lacks `Mutex` synchronization across `load`, `save`, and `clear` [core/security/src/iosMain/kotlin/com/gokova/deutschquest/core/security/KeychainApiKeyStore.kt:51-65]
- [x] [Review][Patch] `KeychainApiKeyStore.save("")` crashes with `IndexOutOfBoundsException` on `pinned.addressOf(0)` [core/security/src/iosMain/kotlin/com/gokova/deutschquest/core/security/KeychainApiKeyStore.kt:85-89]
- [x] [Review][Patch] iOS `databaseModule` and file-backed Room 3 open are unverified on simulator [shared/src/iosTest/kotlin/com/gokova/deutschquest/di/IosAppModulesTest.kt:5-7]
- [x] [Review][Patch] `AndroidKeystoreApiKeyStore.write` does not call `parentFile?.mkdirs()` [core/security/src/androidMain/kotlin/com/gokova/deutschquest/core/security/AndroidKeystoreApiKeyStore.kt:58-61]
- [x] [Review][Patch] `GradedAnswerDao.forSession` sorts `NULL` positions ahead of positioned items [core/database/src/commonMain/kotlin/com/gokova/deutschquest/core/database/dao/GradedAnswerDao.kt:13-18]
- [x] [Review][Patch] `DatabaseRoundTripContract.closeDatabase` throws if `createDatabase` fails in `@BeforeTest` [core/database/src/commonTest/kotlin/com/gokova/deutschquest/core/database/DatabaseRoundTripContract.kt:25-28]
- [x] [Review][Patch] `KeychainApiKeyStore` `CFRelease` null-safety and `SecItemUpdate` missing `kSecAttrAccessible` [core/security/src/iosMain/kotlin/com/gokova/deutschquest/core/security/KeychainApiKeyStore.kt:90-133]
- [x] [Review][Patch] Security contract and Android Keystore tests miss multi-byte UTF-8, shorter replacement, missing Keystore alias, and fake `keySize` check [core/security/src/commonTest/kotlin/com/gokova/deutschquest/core/security/ApiKeyStoreContract.kt:1-79]
- [x] [Review][Patch] Detekt `ForbiddenImport` misses wildcard/`Dp`/`TextUnit` imports and exempts all of `:core:ui` [config/detekt/detekt.yml:20-23]
- [x] [Review][Patch] `docs/DESIGN.md` still references deleted `Color.kt` [docs/DESIGN.md:202]

#### Rejected
- AndroidKeystore `write` fallback delete-then-rename can lose key — low/complex: Android POSIX `renameTo` overwrites atomically; `.bak` complexity was deliberately removed in prior review.
- AndroidKeystore `save` does not regenerate an invalidated Keystore key — low: `createSecretKey()` is not auth-bound, so invalidation is undemonstrated.
- `Cipher.iv` length not asserted against `IV_SIZE_BYTES` — false: AES/GCM/NoPadding always produces a 12-byte IV.
- `decrypt` allows 13..27 byte inputs to reach `Cipher.doFinal` — false: `AEADBadTagException` (`GeneralSecurityException`) is caught and returns `null`.
- `clear()` leaves `KEY_ALIAS` in `AndroidKeyStore` — false: non-exportable AES key without ciphertext poses no secret exposure.
- `AndroidManifest.xml` omits `dataExtractionRules` — false: `E01-REQ-18` requires `allowBackup="false"`, and AD-12 defers `dataExtractionRules` to v1.
- Database tests omit CASCADE/expiry checks and future indices — false: E03 scope; story 1a checks 1-row round trips.
- `inter` lacks `inter_bold.ttf` — false: approved plan explicitly mandates the 3 static font files.
- `deutschQuestTypography()` allocates `FontFamily` before `remember` — low: `Font` is `@Composable`, root theme rarely recomposes, negligible cost.
- `GoButton` lacks standalone `@Preview` / `core/ui` test — low: rendered in `ApiKeyPreviews` and tested via `ApiKeyContentContract`.

### 2026-12-21 (Group 2) — 2 decision-needed, 10 patch, 0 defer, 7 rejected (thorough, 4 lenses, Group 2 vs ffc13104bfeeb83204f24f727e41a09907e5054c)

- [x] [Review][Decision→Patch, chose 1 (2026-12-21): keep editable, add isSaving to UiState, emit KeySaved only when input still matches typed] `ApiKeyViewModel` emits `KeySaved` even if user edits input mid-save, and `saving` is not in `UiState` — Editing `input` while `saveApiKey(typed)` is in flight keeps the edit in `input` yet still emits `KeySaved`, navigating away and discarding the edit; meanwhile `GoButton` stays enabled during I/O. Options:
  1. Keep `OutlinedTextField` editable during save (preserving `typingWhileASaveIsInFlight_keepsTheNewText`), add `isSaving` to `ApiKeyUiState.Content` so `GoButton` disables during I/O, and emit `KeySaved` only when `input` still equals `typed`.
  2. Disable `OutlinedTextField` and `GoButton` (`isSaving = true`) while saving so `input` cannot diverge mid-save, and emit `KeySaved` on completion (updating `typingWhileASaveIsInFlight_keepsTheNewText`).
  Recommended: Option 1 — preserves the existing test contract and user's mid-flight edit while disabling duplicate save taps and preventing silent edit loss. [ApiKeyViewModel.kt:25,43-61, ApiKeyUiState.kt:10-16]
- [x] [Review][Decision→Defer, chose 1 (2026-12-21): there is already a todo and/or plan to fix it in next stories] `AppModulesContract` omits `AppDatabase` resolution for `appModules` — `AppModulesContract` skips `AppDatabase` (`TODO` at lines 31-32); resolving `AppDatabase` from `:shared` tests requires `core:database` to expose `room3-runtime` as `api` (deferred in `deferred-work.md:15`), while `IosDatabaseModuleTest` now verifies `databaseModule` directly on iOS and Android host testing was deferred to story 1b. Options:
  1. Keep accepted with the existing `TODO:` until story 1b (consistent with Group 1 D1 and `deferred-work.md:15`).
  2. Change `room3-runtime` from `implementation` to `api` in `core/database/build.gradle.kts` now and add an `AppDatabase` resolution test in `IosAppModulesTest`.
  Recommended: Option 1 — consistent with Group 1 D1 and `deferred-work.md:15` without widening `:core:database` transitive APIs prematurely. [AppModulesContract.kt:15-32, AppModule.kt:17-23]
- [x] [Review][Patch] `ApiKeyViewModel.onSave` does not reset `saveFailed` before retrying [feature/onboarding/src/commonMain/kotlin/com/gokova/deutschquest/feature/onboarding/presentation/ApiKeyViewModel.kt:43-58]
- [x] [Review][Patch] `ApiKeyRepositoryImpl.loadMasked` treats blank/whitespace stored values as a valid key [feature/onboarding/src/commonMain/kotlin/com/gokova/deutschquest/feature/onboarding/data/repository/ApiKeyRepositoryImpl.kt:26-33]
- [x] [Review][Patch] `ApiKeyForm` lacks `verticalScroll` and `imePadding` for compact viewports or 130% font scale [feature/onboarding/src/commonMain/kotlin/com/gokova/deutschquest/feature/onboarding/presentation/ApiKeyContent.kt:70-122]
- [x] [Review][Patch] `PracticeScreen` `TextButton` lacks 48 dp minimum touch target height [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/PracticeScreen.kt:46-54]
- [x] [Review][Patch] `ApiKeyContent` save-error UI branch (`state.saveFailed`) and `ImeAction`/whitespace cases lack UI test coverage [feature/onboarding/src/commonTest/kotlin/com/gokova/deutschquest/feature/onboarding/presentation/ApiKeyContentContract.kt:21-105]
- [x] [Review][Patch] `AppNavHost` first-launch back-stack clearing (`popUpTo(ApiKeyRoute)`) is unverified [shared/src/commonTest/kotlin/com/gokova/deutschquest/navigation/AppNavHostContract.kt:55-64]
- [x] [Review][Patch] `ApiKeyScreen` `LaunchedEffect` captures `onKeySaved` without `rememberUpdatedState` or `repeatOnLifecycle` [feature/onboarding/src/commonMain/kotlin/com/gokova/deutschquest/feature/onboarding/presentation/ApiKeyScreen.kt:23-29]
- [x] [Review][Patch] `OutlinedTextField` omits `isError = state.saveFailed` [feature/onboarding/src/commonMain/kotlin/com/gokova/deutschquest/feature/onboarding/presentation/ApiKeyContent.kt:92-106]
- [x] [Review][Patch] `openPracticeAfterKeySaved` lacks `launchSingleTop` when navigating to `PracticeRoute` [shared/src/commonMain/kotlin/com/gokova/deutschquest/navigation/AppNavHost.kt:54-59]
- [x] [Review][Patch] Unit/UI tests miss retry-after-failure, no-`KeySaved`-on-failure, repository save failure, and back-from-key-screen [feature/onboarding/src/commonTest/kotlin/com/gokova/deutschquest/feature/onboarding/presentation/ApiKeyViewModelTest.kt:123-143]

#### Rejected
- `SaveApiKeyUseCase` persists internal whitespace if pasted — low: `OutlinedTextField` uses `singleLine = true`; adding new validation UX/strings on the stand-in screen replaced in story 2 adds unnecessary complexity.
- `ApiKeyRepository` omits `clear()` — false: key removal is explicitly out of scope for story 1a (story 2).
- `StartViewModel` `try/catch` redundant with `ApiKeyRepositoryImpl` — false: defensive fallback for `ApiKeyRepository` contract, covered by `StartViewModelTest`.
- `ApiKeyRepositoryImpl.observeMasked` re-reads `store.load()` per collector — false: intentional freshness on resubscription.
- `KEY_MASKED_TAG` lacks screen-reader `contentDescription` — low: requires new localized string on stand-in screen replaced in story 2.
- `PracticeScreen` vs `apiKeyDestination` encapsulation differs — low: consistency nit with no affected caller, previously rejected.
- `ApiKeyPreviews` omits first-launch/`saveFailed`/`Loading` previews — low: dark & light previews already exist for the stand-in screen.
