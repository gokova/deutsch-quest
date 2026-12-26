---
title: 'Set up Lückentext and keep practising'
type: feature
ticket: 3
created: '2026-12-26'
status: done
baseline_revision: '71647fceb6a5f01ef08383749dbe989d490e34b5'
route: full
route_source: auto
risk: medium
review: medium
review_source: default
lenses_ran: [medium]
review_loop_iteration: 1
context: [docs/DESIGN.md, docs/EXPERIENCE.md, _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md, _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end.md]
---

<frozen-after-approval reason="human-owned intent — do not modify unless human renegotiates">

## Intent

**Traces:** E01-REQ-31, E01-REQ-32, E01-REQ-33, E01-REQ-34, E01-REQ-35, E01-REQ-36, E01-REQ-37, E01-REQ-38, E01-REQ-39, E01-REQ-40, E01-REQ-41, E01-REQ-42, E01-REQ-55, E01-REQ-56, E01-REQ-57, INV-8, INV-15, INV-16, INV-18, OKR-2

**Problem:** Story 1b starts every Lückentext round with fixed defaults (A1, 8 blanks, Standard, tutor-picked topic) and gives the learner no setup sheet, no topic or grammar-focus suggestions, no repetition avoidance, no back exit from a session, and no keep-practising chips on the summary card.

**Approach:** Add a `ModalBottomSheet` setup flow on Practice with remembered last choices, neighbouring-level selection (`LevelSelection.toggled`), Count (6, 8, 10), Mode (`Standard`, `Hard`, `Mixed`), Focus (preset defaults then cached AI suggestions, `Tutor picks`, `Custom`), and Topic (cached AI suggestions, `Tutor picks`, `Custom`). Backfill the Room `suggestion_cache` table (database v2) and a separate `TutorProvider.suggest` request triggered in the background on session completion, send the newest 10 sessions' topics and target words for repetition avoidance (`INV-18`), enforce one active session (`INV-16`) with `{exercise} saved to Recent` snackbar + frictionless back-leave, and add the four keep-practising chips (`Repeat`, `Harder`, `New topic`, `Other exercise`) to `SessionSummaryCard`. Also land the deferred tutor-language wiring (`SettingsTutorLanguageSource`), `SessionHeader` with back navigation, and the CI `xcodebuild` step.

## Boundaries & Constraints

**Always:** `INV-8` (suggestion requests carry only levels, tutor language, recent topics, and mistake codes — never raw user text; AD-7 keeps user-chosen topic/focus text out of the system frame and in the user turn), `INV-15` (all UI text localized to English, German, and Turkish Compose resources), `INV-16` (starting a session marks any active session `LEFT` atomically), `INV-18` (new sessions receive topics and target words from up to 10 most recent other sessions of that exercise). Ledger and finished rules from story 1b continue to use the chosen count (6, 8, or 10) rather than the tutor's word (`AD-22`). `Harder` keeps the exact same level(s), including `B2`. Suggestions use `TutorProvider.suggest` without altering the turn pipeline (`AD-21`).

**Never:** No Recent list UI or Resume flow (`E03` — this story only marks sessions `LEFT`), no per-failure retry messages or error states (`story 4`), no Words or Progress features (`E04`/`E06`), and no schema migrations (`AD-11` wipes on v2 bump).

## I/O & Edge-Case Matrix

| ID | Scenario | Input / State | Expected Output / Behavior | Error Handling |
|----|----------|--------------|---------------------------|----------------|
| E01-REQ-31 | First-time Lückentext setup | Key stored, no earlier Lückentext session | Setup sheet opens preselected to `A1`, `8` blanks, `Standard`, `Tutor picks` | No error expected |
| E01-REQ-31 | Subsequent setup | Earlier session had `A2+B1`, `10`, `Hard` (or `harder=true`) | Sheet opens preselected to `A2+B1`, `10`, `Hard`, `harder` reset to `false` | Read failure falls back to defaults |
| E01-REQ-32 | Level selection | `A2` selected -> tap `B1` -> tap `A1` -> tap `B2` | `A2+B1` -> `A1` only -> `B2` only; tapping one of two selected drops it | Single selected level stays selected |
| E01-REQ-55 | Mode row | Setup sheet opens | Shows `Standard`, `Hard`, `Mixed` chips | No error expected |
| E01-REQ-56 | Focus row | No cached suggestions | Shows 5 presets (`Case endings`, `Adjective endings`, `Prepositions and their case`, `Verb conjugation`, `Gender and articles`), `Tutor picks`, `Custom` | Last choice outside cache still appears as a chip |
| E01-REQ-33/34/57 | Background suggestions | Session finishes; `suggest` succeeds then fails | Cache updated with new topic/focus chips; on failure or empty list, previous chips remain | Caught in `RefreshSuggestionsUseCase` (rethrows `CancellationException`) |
| E01-REQ-35 | Custom chip tapped | Tap `Custom` on Focus or Topic | Inline text field opens; trimmed to 80 chars single-line; blank reverts to `Tutor picks` | No error expected |
| E01-REQ-36 | Fresh content | 12 prior Lückentext sessions exist | `recentPracticeData` sends topics and target words from newest 10 other sessions only | Blank topics filtered out |
| E01-REQ-37 | New start with active session | One `ACTIVE` session exists; start another | Existing active session marked `LEFT`; snackbar shows `"{exercise} saved to Recent"` | Atomic inside `createSession` transaction |
| E01-REQ-38 | Leave session | Tap back arrow in `SessionHeader` | Session marked `LEFT` in background scope without confirmation; returns to Practice | Failure swallowed safely (`leaveAllActive` covers on next start) |
| E01-REQ-39..42 | Keep-practising chips | Finished `B2` session; tap each chip | `Repeat` restarts same options; `Harder` restarts `B2` with `harder=true`; `New topic` returns to Practice with sheet scrolled to Topic; `Other exercise` returns to Practice | No error expected |

</frozen-after-approval>

## Code Map

- `core/model/.../TutorLanguage.kt` -- add `displayName` (`English`, `German`, `Turkish`) for prompt layers.
- `core/database/.../entity/SuggestionCacheEntity.kt`, `dao/SuggestionCacheDao.kt`, `AppDatabase.kt`, `schemas/.../2.json` -- add `suggestion_cache` table and bump `AppDatabase` to version 2.
- `core/database/.../dao/SessionDao.kt` -- add `latest`, `leaveAllActive`, `leave`, `addTokens`, and update `recent` query.
- `core/ai/.../domain/{Suggestions.kt, TutorProvider.kt, TutorRequest.kt}` -- add `SuggestionRequest`/`Suggestions`, `TutorProvider.suggest()`, `PracticeMode.MIXED`, and `SessionOptions(focus, topic, harder)`.
- `core/ai/.../gemini/{GeminiTransport.kt, GeminiTutorProvider.kt, GeminiDto.kt, GeminiReplySchema.kt, TutorReplyMapper.kt, TutorInput.kt, GapMarkers.kt}` -- extract `GeminiTransport` for shared HTTP/retry/error handling; add suggestion schema/parsing, `toSingleLine()` sanitization (`MAX_VALUE_CHARS = 80`), `withUniformGaps()` cloze marker normalization, and `startTurnText` carrying chosen topic/focus in the user turn.
- `core/ai/.../prompt/{LueckentextRules.kt, PromptFrameBuilder.kt, SuggestionRules.kt}` -- update prompt rules for `Mixed` mode, grammar focus, and `harder` instruction without quoting user text into the system frame; add `buildSuggestionInstruction`.
- `feature/practice/.../domain/{LevelSelection.kt, TutorLanguageSource.kt}` + `domain/model/{CreatedSession.kt, SessionSnapshot.kt, SetupData.kt}` + `domain/repository/{SessionRepository.kt, SuggestionRepository.kt}` -- pure level-selection rules, language bridge, setup/session models, and repository contracts.
- `feature/practice/.../domain/usecase/{LoadSetupUseCase.kt, LeaveSessionUseCase.kt, RefreshSuggestionsUseCase.kt, StartSessionUseCase.kt}` -- setup loading, background leave/suggestion refresh, and `TutorLanguageSource` injection.
- `feature/practice/.../data/{SessionRepositoryImpl.kt, SessionOptionsMapper.kt, SessionMappers.kt, SuggestionRepositoryImpl.kt}` -- transactional `createSession` (`leaveAllActive`), `latestOptions`, `leaveSession`, `addTokens`, and `SuggestionCacheDao`-backed cache persistence.
- `feature/practice/.../navigation/{SessionRoute.kt, SessionNavigation.kt, SessionDestination.kt}` -- serialize `SessionOptions` on `SessionRoute` and wire `SessionNavigation` callbacks (`onBack`, `onRestart`, `onNewTopic`, `onOtherExercise`).
- `feature/practice/.../presentation/{SetupViewModel.kt, SetupUiState.kt, SetupActions.kt, SetupEdits.kt, SetupSheet.kt, SetupSheetContent.kt, SetupFixedRows.kt, SetupChoiceRow.kt, SetupPreviews.kt, OptionLabels.kt}` -- setup bottom sheet MVI state, chip rows, inline Custom fields, and previews.
- `feature/practice/.../presentation/{SessionHeader.kt, KeepPractisingChips.kt, SessionScreen.kt, SessionViewModel.kt, SessionBody.kt, SessionContent.kt, SessionSummaryCard.kt, SessionActions.kt, SessionUiEvent.kt, SessionUiMapper.kt, ChatList.kt}` -- top header with back arrow and setup summary, keep-practising chip row on summary, `ShowSavedToRecent` snackbar event, and background suggestion refresh on finish.
- `feature/practice/.../di/PracticeModule.kt` -- register `practiceBackgroundScope`, `SuggestionRepositoryImpl`, new use cases, and `SetupViewModel`.
- `feature/practice/src/commonMain/composeResources/values*/strings.xml` -- EN, DE, and TR strings for setup sheet, session header, snackbar, and keep-practising chips.
- `shared/.../di/{AppModule.kt, SettingsTutorLanguageSource.kt}` + `shared/.../navigation/{AppNavHost.kt, PracticeDestination.kt}` -- wire `SettingsTutorLanguageSource`, host `SetupSheet` on Practice via `SavedStateHandle`, and provide `NavHostController.sessionNavigation()`.
- `.github/workflows/ci.yml` -- replace iOS app build `TODO` with the unsigned `xcodebuild` step targeting `iphonesimulator`.

## Tasks & Acceptance

**Execution:**
- [x] `core/model/.../TutorLanguage.kt` -- add `displayName` for prompt instructions (`ENGLISH`, `GERMAN`, `TURKISH`).
- [x] `core/database/.../` -- add `SuggestionCacheEntity` and `SuggestionCacheDao`, bump `AppDatabase` to version 2 (export `2.json`), and add `latest`, `leaveAllActive`, `leave`, `addTokens` to `SessionDao`.
- [x] `core/ai/.../` -- add `PracticeMode.MIXED`, `SessionOptions(focus, topic, harder)`, `SuggestionRequest`/`Suggestions`, `TutorProvider.suggest`, `SuggestionRules`, `PromptFrameBuilder` updates (announcing topic/focus in system frame while sending values in `startTurnText`), `GeminiReplySchema` suggestion schema, `GeminiTransport` extraction, `TutorInput.toSingleLine()`, and `GapMarkers.withUniformGaps()`.
- [x] `feature/practice/.../domain/` -- add `LevelSelection.toggled`, `TutorLanguageSource`, `CreatedSession`, `SetupData`, `SuggestionRepository`, `LoadSetupUseCase`, `LeaveSessionUseCase`, `RefreshSuggestionsUseCase`, and update `SessionRepository` and `StartSessionUseCase` (resolving deferred Story 2 tutor-language wiring).
- [x] `feature/practice/.../data/` -- update `SessionRepositoryImpl` (`createSession` leaving active sessions, `latestOptions`, `leaveSession`, `addTokens`), add `SessionOptionsMapper` and `SuggestionRepositoryImpl`.
- [x] `feature/practice/.../presentation/` & `navigation/` & `di/` -- implement `SetupViewModel`, `SetupSheet`/`SetupSheetContent`/`SetupFixedRows`/`SetupChoiceRow`/`SetupEdits`/`SetupPreviews`, `SessionRoute` with options, `SessionNavigation`, `SessionHeader` (resolving deferred Story 1b back button), `KeepPractisingChips`, `SessionSummaryCard` wiring, `SessionViewModel` (`ShowSavedToRecent`, `leaveSession`, `refreshSuggestions`), `PracticeModule` bindings, and EN/DE/TR string resources.
- [x] `shared/.../` -- add `SettingsTutorLanguageSource` in `AppModule`, extract `PracticeDestinationContent` + `sessionNavigation()`, and connect `AppNavHost` with `SetupSheet` and `SessionNavigation`.
- [x] `.github/workflows/ci.yml` -- add `xcodebuild` iOS simulator app build step (resolving Story 1a CI `TODO`).
- [x] Tests (`commonTest`, `androidHostTest`, `shared/commonTest`) -- `GapMarkersTest`, `GeminiTutorProviderTest`, `PromptFrameBuilderTest`, `LevelSelectionTest`, `SessionRepositoryImplTest`, `SetupViewModelTest`, `SessionViewModelTest`, `SessionContentContract`, `AppNavHostContract`, plus updated fakes (`FakeSessionRepository`, `FakeSuggestionRepository`, `FakeTutorProvider`).

**Acceptance Criteria:**
- E01-REQ-31..35, 55..57: Setup sheet opens with defaults on first run or last choices on subsequent runs (`harder` cleared), supports neighbouring level selection, 6/8/10 blanks, Standard/Hard/Mixed modes, preset/cached focus and topic chips, Tutor picks, and 80-char inline Custom fields, keeping old chips on suggestion failure.
- E01-REQ-36..38, INV-16, INV-18: Starting a session sends up to 10 recent sessions' topics and target words, marks any active session `LEFT` with `"{exercise} saved to Recent"` snackbar, and back navigation marks the session `LEFT` without confirmation.
- E01-REQ-39..42: Summary keep-practising chips restart (`Repeat`), restart harder at the same levels (`Harder`), reopen Practice scrolled to Topic (`New topic`), or return to Practice (`Other exercise`).

## Implementation Notes

- **Rulings recorded during build:**
  - *Ruling:* A chosen topic and focus travel in the start user turn, not the system instruction (`GeminiTutorProvider.startTurnText`) -- `AD-7` keeps user text out of the system frame -- `AD-23`'s start turn is no longer purely fixed text.
  - *Ruling:* The tutor's echo of a custom topic can appear later as a "recent topic" in the system instruction, marked as a subject only (`PromptFrameBuilder.practiceDataLayer`) -- `AD-7` places practice data in the system frame -- a user could steer their own tutor with up to 80 single-line characters.
  - *Ruling:* Tapping one of two selected levels drops it (`LevelSelection.kt`) -- the ticket does not specify deselection of a two-level pair -- one extra tap to reselect if accidental.
  - *Ruling:* The suggestion cache is a new Room table (`suggestion_cache`) and `AppDatabase` is bumped to version 2 -- `AD-11` allows destructive wipe before the first release tag -- local sessions are erased on update.
- **Deferred items resolved alongside Story 3:**
  - Story 2 deferred tutor language: `SettingsTutorLanguageSource` bridges `ObserveTutorLanguageUseCase` into `StartSessionUseCase`.
  - Story 1b deferred session header & back exit: `SessionHeader` adds the back arrow (`SESSION_BACK_TAG`), exercise title, and level/count/mode summary; `SessionViewModel.onCleared()` calls `LeaveSessionUseCase` on a module-scoped `CoroutineScope`.
  - Story 1a CI `TODO`: `.github/workflows/ci.yml` now runs `xcodebuild build ... -target iosApp -sdk iphonesimulator`.
- **Transport split & cloze gap normalization:** Extracted `GeminiTransport` from `GeminiTutorProvider` to share HTTP call/retry/parsing logic across `reply()` and `suggest()` within Detekt limits; added `GapMarkers.withUniformGaps` so varied tutor blank styles render uniformly as `(n)\u00A0________`.

## Plan Change Log

- **2026-12-26 (post-hoc documentation alignment):** Story 3 was originally built directly with a `-result.md` artifact (`story-set-up-luckentext-and-keep-practising-result.md`) before commit `b8cc58d` (`add Lückentext setup sheet and keep-practising`). Per Gokmen's request, this `-plan.md` replaces the `-result.md` file to match Stories 1a, 1b, and 2 while preserving the exact baseline, rulings, review log, verification command counts, and AC proof matrix from the build.

## Review Triage Log & Code Review

**Review (level `medium`, baseline `71647fceb6a5f01ef08383749dbe989d490e34b5`):** two fresh reviewers (data and tutor layer; UI and navigation). No crash or data-loss defect found.

- [x] [Review][Patch] Added missing keep-practising journey tests (`AppNavHostContract`, `SessionContentContract`)
- [x] [Review][Patch] Removed two unused imports
- [x] [Review][Patch] Strengthened "never instructions" wording on recent topics in `PromptFrameBuilder` and `SuggestionRules`
- **Kept as a ruling:** custom-topic echo in later `recentTopics` system instructions (`AD-7`).
- **Open coverage note:** `New topic` opened immediately after finishing can display the previous cached chips until the sheet is reopened if the background `RefreshSuggestionsUseCase` call finishes after the sheet loads.

## Design Notes

- `SessionRoute` serializes the chosen `SessionOptions` directly as navigation route arguments, so `Repeat` and `Harder` (`options.copy(harder = true)`) can replace `SessionRoute` via `popUpTo<SessionRoute> { inclusive = true }` without shared mutable navigation state.
- `PracticeDestinationContent` stores `luckentextSetup` (`OPEN` or `TOPIC`) in `PracticeRoute`'s `SavedStateHandle`; tapping `New topic` writes `TOPIC` onto `previousBackStackEntry?.savedStateHandle` before popping `SessionRoute`, causing `SetupSheetContent` to scroll directly to the Topic row via `BringIntoViewRequester`.
- `LeaveSessionUseCase` and `RefreshSuggestionsUseCase` execute on a `SupervisorJob() + Dispatchers.Default` `CoroutineScope` (`practiceBackgroundScope`) in `PracticeModule` so leaving a session or finishing a round never cancels persistence or background chip refresh when `SessionViewModel` clears.

## Verification

**Command:** `./gradlew test detekt assembleDebug` -- 295 tests, 2 skipped, 0 failed (observed on commit `b8cc58dbbc3afd5456ae88b9a9e59398e02b6f8d`, baseline `71647fceb6a5f01ef08383749dbe989d490e34b5`).

**NOT VERIFIED for every row:** Android device or emulator run, iOS build and tests, live Gemini calls.

Paths under `feature/practice` below are rooted at `feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/`.

| ID | Implementation | Test | Observed Result |
| --- | --- | --- | --- |
| E01-REQ-31 | `domain/usecase/LoadSetupUseCase.kt:11`, `presentation/SetupFixedRows.kt:20` | `SetupViewModelTest` | pass |
| E01-REQ-32 | `domain/LevelSelection.kt:10` | `LevelSelectionTest` | pass |
| E01-REQ-33 | `domain/usecase/RefreshSuggestionsUseCase.kt:15` | `SessionViewModelTest` | pass |
| E01-REQ-34 | `data/SuggestionRepositoryImpl.kt:9` | `SessionViewModelTest`, `SessionRepositoryImplTest` | pass |
| E01-REQ-35 | `presentation/SetupChoiceRow.kt:20` | `SetupViewModelTest` (state only) | pass; typing in the field NOT VERIFIED |
| E01-REQ-36 | `data/SessionRepositoryImpl.kt:196` | `SessionRepositoryImplTest` | pass |
| E01-REQ-37 | `data/SessionRepositoryImpl.kt:44`, `presentation/SessionViewModel.kt:87` | `SessionRepositoryImplTest`, `SessionViewModelTest` | pass; rendered snackbar text NOT VERIFIED |
| E01-REQ-38 | `presentation/SessionViewModel.kt:75` | `AppNavHostContract`, `SessionViewModelTest` | pass (header back arrow; system back NOT VERIFIED) |
| E01-REQ-39 | `presentation/SessionScreen.kt:50` | `AppNavHostContract` | pass |
| E01-REQ-40 | `presentation/SessionScreen.kt:51` | `AppNavHostContract`, `PromptFrameBuilderTest` | pass |
| E01-REQ-41 | `presentation/SetupSheet.kt:23` | `AppNavHostContract` | pass; scroll on a short screen NOT VERIFIED |
| E01-REQ-42 | `presentation/SessionScreen.kt:54` | `AppNavHostContract` | pass |
| E01-REQ-55 | `presentation/SetupFixedRows.kt:46` | `SessionContentContract` | pass |
| E01-REQ-56 | `presentation/SetupEdits.kt:11` | `SetupViewModelTest`, `SessionContentContract` | pass |
| E01-REQ-57 | `domain/usecase/RefreshSuggestionsUseCase.kt:15` | `GeminiTutorProviderTest`, `SessionViewModelTest` | pass |
| INV-8 | suggestion request carries levels, topics, mistake codes only | `GeminiTutorProviderTest` | pass; see the echo ruling above |
| INV-15 | EN, DE, TR strings | build | pass |
| INV-16 | `data/SessionRepositoryImpl.kt:44` | `SessionRepositoryImplTest` | pass |
| INV-18 | `data/SessionRepositoryImpl.kt:196` | `SessionRepositoryImplTest` | pass |
| OKR-2 | keep-practising starts a new round without the sheet | none | NOT VERIFIED (needs a timed device run) |
| Deferred: tutor language | `shared/.../di/SettingsTutorLanguageSource.kt` | `SessionViewModelTest` | pass |
| Deferred: session header and back | `presentation/SessionHeader.kt` | `AppNavHostContract` | pass |
| CI TODO: iOS app build | `.github/workflows/ci.yml` | none | NOT VERIFIED (first macOS CI run) |

## Code Review

### 2026-12-28

**Code review complete.** 0 `decision-needed`, 24 `patch`, 3 `defer`, 11 rejected.

Level `high`, code change `71647fc..baeb4ee` (sharded), plus `.github/workflows/ci-retry-ios.yml` from `71647fc`. No Gradle run during the review itself.

All 24 patches are applied. `./gradlew test detekt assembleDebug` passed afterwards. The gap sweep found no new production defect and two weak tests, both fixed. Not run: iOS build and tests, device run, live Gemini calls, the retry workflow.

Behaviour and CI (medium):
- [x] [Review][Patch] Preset focus reaches the tutor as the enum code, such as `PREPOSITIONS_AND_CASE` [core/ai/src/commonMain/kotlin/com/gokova/deutschquest/core/ai/gemini/GeminiTutorProvider.kt:99]
- [x] [Review][Patch] Retry workflow reruns several failed jobs one by one; GitHub refuses the second. Use per-job rerun only for one job [.github/workflows/ci-retry-ios.yml:112]
- [x] [Review][Patch] Gap rewrite also rewrites a matching number in the word bank; rewrite each id once [core/ai/src/commonMain/kotlin/com/gokova/deutschquest/core/ai/gemini/GapMarkers.kt:16]

Missing tests (medium):
- [x] [Review][Patch] Non-default choices (B2, 10, Mixed, focus, topic) through `SessionRoute` to `createSession`, Harder included [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/navigation/SessionRoute.kt:21]
- [x] [Review][Patch] Setup sheet chip taps and Custom field wiring [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/SetupSheet.kt:38]
- [x] [Review][Patch] New topic test passes without scrolling to the Topic row [shared/src/commonTest/kotlin/com/gokova/deutschquest/navigation/AppNavHostContract.kt:517]
- [x] [Review][Patch] Stored tutor language mapping [shared/src/commonMain/kotlin/com/gokova/deutschquest/di/SettingsTutorLanguageSource.kt:13]
- [x] [Review][Patch] Suggestion request body (INV-8) [core/ai/src/commonTest/kotlin/com/gokova/deutschquest/core/ai/gemini/GeminiTutorProviderTest.kt:91]
- [x] [Review][Patch] Gap normalisation on a parsed reply [core/ai/src/commonMain/kotlin/com/gokova/deutschquest/core/ai/gemini/TutorReplyMapper.kt:55]
- [x] [Review][Patch] A finished session stays finished after leave and after a new start [core/database/src/commonMain/kotlin/com/gokova/deutschquest/core/database/dao/SessionDao.kt:30]
- [x] [Review][Patch] "saved to Recent" text on screen [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/SessionScreen.kt:87]
- [x] [Review][Patch] Setup read-failure defaults and 80-character cap [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/SetupViewModel.kt:31]
- [x] [Review][Patch] `suggestion_cache` and new session queries in the common (iOS too) database contract [core/database/src/commonTest/kotlin/com/gokova/deutschquest/core/database/DatabaseRoundTripContract.kt:14]
- [x] [Review][Patch] Both suggestion fakes wipe chips on an empty list, unlike the contract [feature/practice/src/commonTest/kotlin/com/gokova/deutschquest/feature/practice/fake/FakeSuggestionRepository.kt]

Docs (medium):
- [x] [Review][Patch] AD-23, AD-4 and the start-turn KDoc are stale [_bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md:154]
- [x] [Review][Patch] README says the question appears on tile tap, and omits the iOS app build in CI [README.md:84]
- [x] [Review][Patch] `deferred-work.md` still lists three resolved items [_bmad-output/initiative-deutsch-quest-v1/deferred-work.md:19]

Small cleanups (low):
- [x] [Review][Patch] Comments claim no user text enters the system frame; the custom-topic echo does [core/ai/src/commonMain/kotlin/com/gokova/deutschquest/core/ai/domain/Suggestions.kt:7]
- [x] [Review][Patch] Suggestion cache read and write are not one transaction [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/data/SuggestionRepositoryImpl.kt:17]
- [x] [Review][Patch] 80-character limit defined twice [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/SetupEdits.kt:9]
- [x] [Review][Patch] Topic-list cleanup duplicated, and `prompt` imports from `gemini` [core/ai/src/commonMain/kotlin/com/gokova/deutschquest/core/ai/prompt/SuggestionRules.kt:15]
- [x] [Review][Patch] Unused `SessionRoute` defaults [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/navigation/SessionRoute.kt:13]
- [x] [Review][Patch] `SetupSheet` is public and stateful [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/SetupSheet.kt:30]
- [x] [Review][Patch] No previews for `SessionHeader` and `KeepPractisingChips` [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/SessionHeader.kt]

Deferred:
- [x] [Review][Defer] Double tap on Repeat or Harder may start two sessions [shared/src/commonMain/kotlin/com/gokova/deutschquest/navigation/PracticeDestination.kt:61] - deferred: settle by a double tap on a device
- [x] [Review][Defer] New topic may not scroll while the sheet animates open [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/SetupSheetContent.kt:43] - deferred: settle on a short screen or landscape
- [x] [Review][Defer] iOS `xcodebuild` step may not resolve `Shared` [.github/workflows/ci.yml:94] - deferred: settle by the first macOS CI run

Rejected:
- Custom-topic echo in the system frame: recorded ruling.
- Tapping one of a selected level pair: recorded ruling.
- Remembered Custom returns as an ordinary chip: the plan's I/O matrix asks for it.
- Stale chips right after New topic: recorded coverage note.
- "saved to Recent" rarely appears: back already marks Left, as E01-REQ-38 asks.
- Suggestion refresh skipped on back during the last turn: millisecond window, only old chips stay.
- Word-bank label detection is English only: cosmetic bolding, label not verified.
- Preset and suggested chips in different languages: no rule broken.
- Same topic in the start turn and the avoid list: the start turn names the choice, no verified effect.
- Gap regex on Kotlin/Native: `GapMarkersTest` is in `commonTest`, iOS CI runs it.
- Live Gemini suggestion schema: tested on the phone by Gokmen, no evidence of a fault.

### 2026-12-28 (Thorough re-review)

**Code review complete.** 0 `decision-needed`, 19 `patch`, 1 `defer`, 6 `rejected`.

Level `high`, code change `71647fc..dc0786f` (sharded across 9 clusters, 94 files, excluding `71647fc`).

All 19 patches are applied. `./gradlew detekt test assembleDebug` passed afterwards (320 tests, 2 skipped, 0 failed) and `git diff --check` is clean. The bounded gap sweep found no additional findings. Not run: iOS build and tests, device run, live Gemini calls.

Concurrency & UI logic (`medium`):
- [x] [Review][Patch] `SessionViewModel.onCleared()` misses in-flight `createSession()`, leaving an orphaned `ACTIVE` row and false `"saved to Recent"` snackbar [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/SessionViewModel.kt:75]
- [x] [Review][Patch] `RefreshSuggestionsUseCase` runs untracked concurrent network refreshes that can overwrite newer cached chips with stale ones [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/domain/usecase/RefreshSuggestionsUseCase.kt:21]
- [x] [Review][Patch] Duplicate visible Focus chip when remembered `MistakeCategory` preset code collides with cached AI focus label [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/SetupEdits.kt:23]

Missing tests (`medium`):
- [x] [Review][Patch] `SetupViewModel` is omitted from `AppModulesContract` [shared/src/commonTest/kotlin/com/gokova/deutschquest/di/AppModulesContract.kt:19]
- [x] [Review][Patch] System-frame announcement for chosen grammar focus (`options.focus != null`) is untested [core/ai/src/commonMain/kotlin/com/gokova/deutschquest/core/ai/prompt/PromptFrameBuilder.kt:51]
- [x] [Review][Patch] Custom grammar-focus fallback and sanitization (`?: focus.toSingleLine()`) in `startTurnText` are untested [core/ai/src/commonMain/kotlin/com/gokova/deutschquest/core/ai/gemini/GeminiTutorProvider.kt:105]
- [x] [Review][Patch] Suggestion response schema and malformed-payload path in `GeminiTutorProvider.suggest` are untested [core/ai/src/commonMain/kotlin/com/gokova/deutschquest/core/ai/gemini/GeminiTutorProvider.kt:43]
- [x] [Review][Patch] `RefreshSuggestionsUseCase` payload fields (`NO_SESSION`, `levels`, `tutorLanguage`, `recentTopics`) and saved `focuses` are unpinned [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/domain/usecase/RefreshSuggestionsUseCase.kt:33]
- [x] [Review][Patch] Clearing Custom after a prior non-null chip/remembered choice is tested with non-discriminating `null` input [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/SetupEdits.kt:50]
- [x] [Review][Patch] `withTopic` and `SetupSheet` `topic.onPick` / `"Tutor picks"` wiring have zero test coverage [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/SetupSheet.kt:50]
- [x] [Review][Patch] Setup chip selection state (`selected`) is never asserted in UI tests [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/SetupFixedRows.kt:30]
- [x] [Review][Patch] `SetupSheet` dismissal and reload-on-reopen with updated `latestOptions` / suggestions are unverified in navigation tests [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/SetupSheet.kt:62]
- [x] [Review][Patch] `New topic` `showTopicRow` pass-through between `PracticeDestination`, `SetupSheet`, and `SetupSheetContent` is unverified on a short viewport [shared/src/commonMain/kotlin/com/gokova/deutschquest/navigation/PracticeDestination.kt:44]
- [x] [Review][Patch] `Repeat` / `Harder` replacing the back stack (`popUpTo<SessionRoute>`) is untested [shared/src/commonMain/kotlin/com/gokova/deutschquest/navigation/PracticeDestination.kt:60]
- [x] [Review][Patch] `SessionHeader` title and setup summary formatting have zero test coverage [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/SessionHeader.kt:31]
- [x] [Review][Patch] `SetupEdits.including` deduplication (`selected in this`) is untested [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/SetupEdits.kt:27]

Small cleanups (`low`):
- [x] [Review][Patch] `practiceBackgroundScope` lacks `onClose` cancellation on Koin teardown [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/di/PracticeModule.kt:31]
- [x] [Review][Patch] Blank-only lists overwrite cached chips in `SuggestionRepositoryImpl.save` [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/data/SuggestionRepositoryImpl.kt:35]
- [x] [Review][Patch] `SetupEdits.asCustomText()` only strips `'\n'`, leaving `\r`/`\u2028`/`\u2029` until AI boundary sanitization [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/SetupEdits.kt:52]

Deferred:
- [x] [Review][Defer] Unguarded `sessionNavigation()` cross-taps during exit transition can pop a newly restarted session or strand `SETUP_ON_TOPIC` in `SavedStateHandle` [shared/src/commonMain/kotlin/com/gokova/deutschquest/navigation/PracticeDestination.kt:55] - deferred: settle by rapid cross-tap (`Repeat`/`Harder` -> `Back`/`New topic` or `New topic` -> `Repeat`/`Harder`) on a device during exit transition

Rejected:
- Double-tap on `Repeat`/`Harder` (`PracticeDestination.kt:61`): settled in prior review (`settled_defers`).
- iOS `xcodebuild` static `Shared` link without `FRAMEWORK_SEARCH_PATHS` (`.github/workflows/ci.yml:94-102`): settled in prior review (`settled_defers`).
- Custom-topic echo in `recentTopics` system frame (`PromptFrameBuilder.kt:67-73`): settled in prior review (`prior_rejected` / recorded ruling).
- Stale chips right after `New topic` if background `RefreshSuggestionsUseCase` is still in flight: settled in prior review (`prior_rejected` / coverage note).
- Preset focus chips in interface language vs AI-suggested chips in `tutorLanguage`: settled in prior review (`prior_rejected`).
- `SuggestionRules.kt:6` asks for 4 items while `TutorReplyMapper.kt:28,43` caps at `MAX_SUGGESTIONS = 5`: `REFUTED` — `MAX_SUGGESTIONS = 5` is an intentional defensive upper cap (`E01-REQ-33`, `E01-REQ-57`).

### 2026-12-28 (Final quick check)

> **Code review complete.** 0 `decision-needed`, 0 `patch`, 0 `defer`, 1 rejected.

Level low. Scope: the six production files changed by the re-review fixes in `3e0016d`. `./gradlew test detekt assembleDebug` passed. `git diff --check` was clean.

Rejected:

- `RefreshSuggestionsUseCase.kt:187`: three finished sessions within milliseconds can let an old save overlap a newer one. Low impact, not proven reachable.
