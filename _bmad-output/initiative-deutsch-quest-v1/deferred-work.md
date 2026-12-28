# Deferred work

- source_plan: story-lay-the-app-foundation-plan / summary: iOS Keychain extra tests (nothing stored returns null, accessibility attribute) / evidence: iOS not buildable locally
- source_plan: story-lay-the-app-foundation-plan / summary: iOS database path to Application Support with backup exclusion; Keychain survives uninstall / evidence: review finding
- source_plan: story-lay-the-app-foundation-plan / summary: gate destructive migration before first post-v1 release (AD-11) / evidence: buildAppDatabase uses fallbackToDestructiveMigration
- source_plan: story-lay-the-app-foundation-plan / summary: FK cascade/expiry tests, graded_answer to exercise_item composite FK, @Transaction multi-row DAO method / evidence: review finding
- source_plan: story-lay-the-app-foundation-plan / summary: key form scroll/imePadding; CI push+pull_request trigger dedupe; theme remember; MaskedApiKey placement; AGENTS.md catalog list drift; Keychain read non-success distinction / evidence: review nits

## Deferred from: code review of story-lay-the-app-foundation-plan (2026-12-21)
- AGENTS.md still lists Ktor, Room KMP, DataStore, Coil 3 and Kotlinx DateTime as catalog libraries, but DataStore and Kotlinx DateTime are not in `libs.versions.toml` yet (Coil 3 was removed by the spine); the fix edits an agent-context file.

## Deferred from: code review of story-lay-the-app-foundation-plan (2026-12-21)

- Keychain tests run in a plain Kotlin/Native binary and may fail with `errSecMissingEntitlement` (-34018) on the iOS CI job. Unverified `medium`; settled by the first macOS CI run.
- Dark cold start shows a white frame (manifest window theme is `Theme.Material.Light.NoActionBar`) and no test asserts that `StartUiState.Loading` draws neither screen. Deferred by Gokmen to story 2, when the real key screen lands; the reason: cosmetic, and a night-aware window theme adds a second place for colours.

## Deferred from: code review of story-lay-the-app-foundation-plan (2026-12-21, Group 1)
- Android `databaseModule` and `BundledSQLiteDriver` are unverified in automated Android tests (already tracked via `TODO:` in `AndroidDatabaseRoundTripTest.kt` for story 1b; re-checked in 1b: still no host SQLite native library).
- RESOLVED (2026-12-28, Story 1.3): CI `ios` job leaves `xcodebuild` for `iosApp` as a `# TODO` in `.github/workflows/ci.yml` until after story 2 (reason: there is already a todo and/or plan to fix it in next stories).
- iOS DB uses `NSDocumentDirectory` (iCloud-backed) instead of `NSApplicationSupportDirectory` with backup exclusion (already tracked in `deferred-work.md` above; reason: there is already a todo and/or plan to fix it in next stories).

## Deferred from: code review of story-play-one-luckentext-round-trip-plan (2026-12-23)
- RESOLVED (2026-12-28, Story 1.3): `SessionDestination` / `SessionScreen` has no `topBar` header or `onNavigateBack` callback yet (on iOS there is no UI exit from `OpenFailed` or `Finished`); deferred by Gokmen to Story 3's leave-session/header flow.

## Deferred from: code review (2026-12-23) of story-play-one-luckentext-round-trip-plan.md

- No log-spy test for E01-REQ-14; it needs the Ktor logging dependency (only needed if Ktor's `Logging` plugin is ever enabled; otherwise E01 Story 4 / pre-release check).
- A reply cut off at `MAX_TOKENS` reads as Malformed; give it its own handling in story 4.
- Tokens billed for failed or rejected tutor attempts are not added to the session (story 4).

## Deferred from: code review of story-play-one-luckentext-round-trip-plan (2026-12-24)
- `story-play-one-luckentext-round-trip.md:61` still states "no validation retry here" after Pass 1 resolved to keep the 1 validation retry in `PlayTurnUseCase` (ticket files are owned by Sofia / `bmad-agent-po`).

## Deferred from: bmad-build finalize review of story-play-one-luckentext-round-trip-plan (2026-12-24)
- source_plan: `_bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/tickets/story-play-one-luckentext-round-trip-plan.md`
  summary: RESOLVED (2026-12-24, Winston) — AD-23 corrected to say the synthetic start turn is sent on every call, matching `GeminiTutorProvider.buildRequestBody()`. This plan's frozen Acceptance Criteria still say "on the opening call" only; left as-is, since the plan is a frozen build-plan record, not live architecture.
  evidence: Verified at `core/ai/src/commonMain/kotlin/com/gokova/deutschquest/core/ai/gemini/GeminiTutorProvider.kt:223-225`; AD-23 fixed in `arch-epic-first-exercise-end-to-end.md`.

## Deferred from: code review of story-friends-set-up-the-app-on-their-own-plan (2026-12-25)
- RESOLVED (2026-12-28, Story 1.3): `TutorLanguage` in `:core:model` only defines `ENGLISH` and `SessionViewModel.openSession()` hardcodes `TutorLanguage.ENGLISH` instead of passing the stored tutor-language preference from Onboarding/Settings; deferred by Gokmen — injecting tutor language into Practice/Session is scoped to Story 1.3.
- `SettingsModule.ios.kt` stores `settings.preferences_pb` in `NSDocumentDirectory` (iCloud-backed) and drops `NSError` (`error = null`), matching `DatabaseModule.ios.kt`; move both to `NSApplicationSupportDirectory` with backup exclusion together.
- `E01-REQ-30` (`OKR-9`) timed clean-device README setup run (≤10 min) is a manual human check to run and record in the PR before merge (after Group 3 `TEAM_ID` README fix).

## Deferred from: code review (2026-12-28) of story-set-up-luckentext-and-keep-practising-plan.md

- Double tap on Repeat or Harder may start two sessions (`PracticeDestination.kt:61`). Settle by a double tap on a device. Device check 2026-12-28 (Gokmen): no second session seen; the taps may not have been fast enough.
- New topic may not scroll to the Topic row while the sheet animates open (`SetupSheetContent.kt:43`). Settle on a short screen or landscape. RESOLVED (2026-12-28): Gokmen checked it in landscape; the sheet opens and the Topic row is fully visible.
- The iOS `xcodebuild` step may not resolve `Shared` (`.github/workflows/ci.yml:94`). Settle by the first macOS CI run.

## Deferred from: code review (2026-12-28) of story-set-up-luckentext-and-keep-practising-plan.md

- Unguarded `sessionNavigation()` cross-taps during exit transition (`Repeat`/`Harder` <-> `Back`/`New topic`/`Other exercise`) can pop a newly restarted session or strand `SETUP_ON_TOPIC` in `SavedStateHandle` (`shared/src/commonMain/kotlin/com/gokova/deutschquest/navigation/PracticeDestination.kt:55-68`, `feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/navigation/SessionDestination.kt:9-12`). Settle by rapid cross-tap on a device during exit transition.
