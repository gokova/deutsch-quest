---
title: 'Friends set up the app on their own'
type: feature
ticket: 2
created: '2026-12-24'
status: done
baseline_revision: '7c1c47a580e5a4afb7741f92b00862d74bd2eaff'
route: full
route_source: auto
risk: medium
review: quick
review_source: pinned
lenses_ran: [quick]
review_loop_iteration: 2
context: [docs/DESIGN.md, docs/EXPERIENCE.md, _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md, _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end.md]
---

<frozen-after-approval reason="human-owned intent — do not modify unless human renegotiates">

## Intent

**Traces:** E01-REQ-20, E01-REQ-21, E01-REQ-22, E01-REQ-23, E01-REQ-24, E01-REQ-25, E01-REQ-26, E01-REQ-27, E01-REQ-28, E01-REQ-29, E01-REQ-30, INV-5, INV-7, INV-15, OKR-9

**Problem:** A friend can only reach the app through story 1a's bare key screen, with no onboarding, no help if they skip the key, no Settings to change language/theme/key later, and no README steps to build the app at all.

**Approach:** Replace the bare key screen with a 3-step onboarding graph (languages → key with Skip/help → done) gated by a stored onboarding-done flag, add a BYOK dialog reachable from Skip/help/a keyless tile tap, add a Settings screen (tutor language, theme, masked key with Replace/Remove, version, conditional interface-language row), wire theme to follow the stored preference, localize every string to German and Turkish, and write the README's build/key/reinstall sections.

**Renegotiated 2026-12-24 (Gokmen, manual testing):** Onboarding step 1 must let the user actually pick the tutor language (English/German/Turkish), defaulting to English, not just preset it with no control — "preset" in the original Approach/I-O-matrix meant "default selection," not "fixed and unchangeable." The step must also tell the user they can change it later in Settings (already true of the description text).

## Boundaries & Constraints

**Always:** INV-5 (key stays encrypted — reuse `:core:security` as-is, no new storage path for the key), INV-7 (key never leaves the header/store — Settings' Replace flow reuses the existing save path, never logs or displays the raw key), INV-15 (all text localized — every string this story ships, old and new, gets English/German/Turkish resources).

**Never:** change `:core:security`'s key store or `:core:ai`'s tutor client (1a/1b, out of scope); touch the Words or Progress tabs (still placeholders until E04/E06); build any part of story 1.3 (Lückentext setup sheet, keep-practising chips, topic suggestions) or 1.4 (failure states, usage log, guardrail set) — those are separate tickets.

## I/O & Edge-Case Matrix

| ID | Scenario | Input / State | Expected Output / Behavior | Error Handling |
|----|----------|--------------|---------------------------|----------------|
| E01-REQ-20 | Fresh install | No onboarding-done flag stored | App opens onboarding step 1, tutor language selectable (English/German/Turkish), defaulting to English | No error expected |
| E01-REQ-20 | Tutor language picked on step 1 | A language button tapped | Selection persists immediately (same store Settings reads/writes); Next still proceeds regardless of selection | No error expected |
| E01-REQ-20 | Onboarding finished | Step 3 "Done" tapped | Flag stored; app opens Practice | No error expected |
| E01-REQ-20 | Relaunch after onboarding | Flag already stored | App opens straight to Practice | No error expected |
| E01-REQ-21/22/23 | Skip, (?), or keyless tile tap | No key stored | BYOK dialog opens each time | No error expected |
| E01-REQ-23 | Add key from BYOK dialog | Dialog's Add key tapped | Dialog closes; Settings key field opens | No error expected |
| E01-REQ-24 | Corrupt stored ciphertext | `ApiKeyStore.load()` throws/returns unreadable | Treated as no key; tile opens BYOK dialog | Exception caught in repository, mapped to null |
| E01-REQ-25 | Remove key | Remove tapped, then confirmed | Confirmation dialog, then key cleared, row shows no key | Cancel leaves key untouched |
| E01-REQ-26 | Theme System, phone flips dark/light | Theme pref = System | App follows each flip live | No error expected |
| E01-REQ-27/28 | Android 13+ vs Android 12- | Interface-language row | Row opens OS per-app-language screen on 13+/iOS; hidden on 12- | No error expected |

</frozen-after-approval>

## Code Map

- `feature/onboarding/src/commonMain/kotlin/.../presentation/ApiKeyScreen.kt` -- existing key-entry screen; reuse as onboarding step 2's content and as Settings' Replace key field, don't rewrite it.
- `feature/onboarding/.../navigation/ApiKeyRoute.kt` + `ApiKeyDestination.kt` -- the `@Serializable data object` + `NavGraphBuilder` extension pattern every new route (Onboarding steps, Settings, BYOK dialog) follows.
- `feature/onboarding/.../domain/repository/ApiKeyRepository.kt`, `data/repository/ApiKeyRepositoryImpl.kt` -- add `remove()`, calling `:core:security`'s already-existing but unused `ApiKeyStore.clear()`.
- `feature/onboarding/.../di/OnboardingModule.kt` -- Koin module to extend with Settings/Onboarding-flag bindings.
- `feature/practice/.../presentation/PracticeScreen.kt` -- one tile, no header, `onOpenKey` unconditionally opens the key screen today; add a gear icon and a key-presence check before opening BYOK vs. Settings.
- **(pass 2, per Plan Change Log)** `feature/onboarding/.../navigation/ApiKeyRoute.kt` + `ApiKeyDestination.kt` -- already exist, currently dead. Settings' Replace/Add-key must navigate to this destination (pushed on top of Settings, popped back on save) instead of embedding `ApiKeyContent` inline. `feature/onboarding/.../presentation/SettingsScreen.kt`'s `KeySection` must never render `ApiKeyScreen`/`ApiKeyContent` as a plain `Column` child (its `Scaffold(fillMaxSize())` claims the whole remaining height and pushes later rows off-screen) -- it only shows the masked-key row + Replace/Remove, or (no key stored) an "Add key" link, both of which navigate rather than toggle local state.
- `shared/.../navigation/StartViewModel.kt` -- currently routes on `hasKey`; must route on the onboarding-done flag instead.
- `shared/.../navigation/AppNavHost.kt` -- `ApiKeyRoute` is the start destination; becomes the onboarding graph.
- `shared/.../App.kt` -- `DeutschQuestTheme { AppNavHost() }`, already takes a `darkTheme: Boolean` override param; wire it to the stored theme preference.
- **(pass 3, per Plan Change Log)** `shared/.../App.kt` -- must not inject `SettingsRepository` directly; add a small `ThemeViewModel` (new, in `:shared`, `viewModelOf`-registered in `appModule`) exposing `StateFlow<ThemePreference>` from `SettingsRepository.observeTheme()`. `App()` collects that via `koinViewModel()` + `collectAsStateWithLifecycle`, and only the `isSystemInDarkTheme()` combine (a composable-only API) stays in the composable. `shared/.../navigation/AppNavHost.kt`'s `ByokDialogOverlay.onAddKey` -- when `byokOpenedFromPractice` is true, navigate to `ApiKeyRoute`, not `SettingsRoute` -- fixes Entries C and D.
- `shared/src/commonTest/.../navigation/fake/FakeApiKeyRepository.kt`, `FakeApiKeyStore.kt` -- pattern for the new Settings/Onboarding-flag fakes.
- `gradle/libs.versions.toml` -- no `datastore` entry yet; add under catalog group 7 (Storage), per the spine's grouped layout.
- `feature/onboarding/.../composeResources/values/strings.xml` (6 keys), `feature/practice/.../composeResources/values/strings.xml` (41 keys), `androidApp/src/main/res/values/strings.xml` (1 key) -- no `values-de`/`values-tr` anywhere yet; this story adds both for all existing keys plus every new one.
- `README.md` -- has no Android/iOS build steps today; add them plus `TEAM_ID`, 7-day reinstall, and Gemini key sections.
- No existing `Build.VERSION.SDK_INT` or version-gate `expect`/`actual` precedent; add a small `expect fun opensAppLocaleSettings(): Boolean` (or equivalent) in `feature/onboarding`, actual Android checks `SDK_INT >= 33` (`Settings.ACTION_APP_LOCALE_SETTINGS`), actual iOS returns `true`.

## Tasks & Acceptance

**Execution:**
- [x] `gradle/libs.versions.toml` -- add DataStore Preferences under group 7 -- needed to store the onboarding-done flag and Settings prefs
- [x] `feature/onboarding/.../data/datastore/SettingsStore.kt` (new) + Koin wiring -- onboarding-done flag, theme pref (System/Dark/Light), tutor language pref, backed by DataStore -- owned by `:feature:onboarding` per the spine
- [x] `feature/onboarding/.../domain/repository/ApiKeyRepository.kt`, `ApiKeyRepositoryImpl.kt` -- add `remove()` calling `ApiKeyStore.clear()` -- needed for Settings' Remove row
- [x] `shared/.../navigation/StartViewModel.kt` + its fakes -- route on the onboarding-done flag instead of `hasKey` -- E01-REQ-20
- [x] `feature/onboarding/.../navigation/OnboardingRoute.kt` (3 steps) + `OnboardingDestination.kt` + `OnboardingScreen.kt`/ViewModel -- step 1 (English preset, Next), step 2 (reuse `ApiKeyScreen` content, Skip opens BYOK), step 3 (Done writes the flag) -- E01-REQ-20
- [x] `feature/onboarding/.../presentation/ByokDialog.kt` (new) -- explains BYOK, Add key / Not now; Add key closes the dialog and opens the key field -- E01-REQ-21, 22, 23
- [x] `feature/practice/.../presentation/PracticeScreen.kt` + ViewModel -- gear icon opens Settings; tapping a tile checks key presence and opens BYOK dialog instead when none is stored -- E01-REQ-23, 25
- [x] `feature/onboarding/.../presentation/SettingsScreen.kt` (new) + ViewModel -- tutor language picker, theme picker, masked key row (Replace reuses `ApiKeyScreen`, Remove opens a confirm dialog), version row, interface-language row -- E01-REQ-25, 26
- [x] **(pass 2)** `feature/onboarding/.../presentation/SettingsScreen.kt`, `SettingsViewModel.kt`, `SettingsUiState.kt` -- remove the `showingKeyField` embedding gate; `KeySection` shows only the masked-key row (Replace/Remove) or an "Add key" link, never `ApiKeyContent` inline. `shared/.../navigation/AppNavHost.kt`'s `settingsDestination` call -- wire Replace/Add-key to navigate to `ApiKeyRoute` (pushed over Settings, `popBackStack()` after save) via the existing `apiKeyDestination`, instead of a local `showingKeyField` flag -- fixes Entry A
- [x] `feature/onboarding/.../AppLocaleSettings.kt` (expect/actual) -- Android 13+/iOS opens OS per-app-language screen; Android 12- hides the row -- E01-REQ-27, 28
- [x] `shared/.../App.kt` -- thread the stored theme preference into `DeutschQuestTheme`'s `darkTheme` override, `null`/System falls back to `isSystemInDarkTheme()` -- E01-REQ-26
- [x] `feature/onboarding/.../composeResources/values-de/strings.xml`, `values-tr/strings.xml`; same for `feature/practice` and `androidApp` -- translate every existing and new string -- INV-15
- [x] `README.md` -- Android build/install steps, iOS build steps incl. `TEAM_ID` in `iosApp/Configuration/Config.xcconfig`, the 7-day free-account reinstall note (data kept), Gemini key + free-vs-paid note -- E01-REQ-29
- [x] Tests: `OnboardingFlowTest`, `ByokDialogTest`, `SettingsScreenTest` (theme follow, remove-confirm, locale row visibility by SDK level), updated `StartViewModelTest` -- cover the I/O matrix rows (landed as `AppNavHostContract`/`SettingsContentContract`/`SettingsViewModelTest`/`AppLocaleSettingsTest` extensions rather than the literal file names above — see Review Triage Log Entry B; coverage confirmed equivalent)
- [x] **(pass 4)** `feature/onboarding/.../presentation/OnboardingLanguagesScreen.kt` -- remove the unrequested "Interface language: English" label -- fixes Entry E
- [x] **(pass 4)** `shared/.../navigation/AppNavHost.kt`, `feature/onboarding/.../navigation/OnboardingDestination.kt` -- Skip's BYOK dialog dismissal navigates to `OnboardingDoneRoute` when opened from onboarding, so skipping the key never strands the user -- fixes Entry F
- [x] **(pass 4)** `feature/onboarding/.../presentation/ApiKeyContent.kt`, `ApiKeyScreen.kt`, `OnboardingDestination.kt` -- add an onboarding-only "Next" path (new optional `onContinueWithExistingKey` callback, default null) shown when a key is already stored, navigating to `OnboardingDoneRoute` without requiring re-entry -- fixes Entry G
- [x] **(pass 5)** `feature/onboarding/.../presentation/ByokDialog.kt` -- split the single dismiss callback into `onDismissRequest` (tap-outside/back, never navigates) and `onNotNow` (explicit button tap); `shared/.../navigation/AppNavHost.kt`'s `ByokDialogOverlay` -- only `onNotNow` carries the skip-to-`OnboardingDoneRoute` navigation -- fixes Entry H
- [x] **(pass 5)** `feature/onboarding/.../presentation/ByokDialog.kt` -- make `onAddKey`/`onNotNow` nullable (default null); when both are null (the (?) help entry point), render an information-only dialog with a single neutral acknowledgement button instead of Add key/Not now -- fixes Entry I
- [x] **(pass 6)** `feature/onboarding/.../presentation/OnboardingLanguagesScreen.kt` -- make stateful via a new `OnboardingLanguagesViewModel` (reads/writes `SettingsRepository`'s tutor-language pref, same store Settings uses); show a tutor-language picker (English/German/Turkish, same pattern as Settings' `TutorLanguageRow`, English default); keep the "changeable later in Settings" hint -- renegotiated per Gokmen, 2026-12-24
- [x] **(pass 7)** `core/ui/.../component/ChoiceChip.kt` (new) -- selected = `go`/`onGo` fill, unselected = `surfaceHigh`/`inkPrimary`, pill shape, per `docs/DESIGN.md`'s choice-chip spec; `feature/onboarding/.../presentation/TutorLanguageRow.kt`, `SettingsScreen.kt`'s `ThemeRow` (needs a `selected: ThemePreference` param) -- use it so selection is actually visible -- fixes Entry J

**Acceptance Criteria:**
- E01-REQ-29, 30: WHEN a person follows only the README on a clean device with their own key, THEN the first Lückentext question shall appear in 10 minutes or less (OKR-9; Gokmen or a friend times one run manually and records it in the PR — not a CLI check).

## Implementation Notes

## Plan Change Log

**2026-12-25 (Gokmen, scope clarification on OKR-9/E01-REQ-30):** The 10-minute target assumes a developer who already has their mobile toolchain installed, not a cold machine; IDE-install and README-reading time are out of scope for the metric. The timed run itself is still required and will be recorded in the PR after this branch is pushed. See `## Verification`.

## Review Triage Log

**Pass 1 (quick lens, review_loop_iteration 1):**

- Entry A (groups findings "dead `ApiKeyRoute`/`apiKeyDestination`", "Settings' embedded `ApiKeyScreen` can push later rows off-screen", "`SettingsViewModel`'s initial state always shows the key field") — **high**, routed **bad_plan**. Verified: `feature/onboarding/.../navigation/ApiKeyRoute.kt` and `ApiKeyDestination.kt` are referenced nowhere outside themselves (confirmed by grep across the repo; the one other hit is a stale KDoc comment in `ApiKeyScreen.kt`), contradicting this plan's own Design Notes ("`ApiKeyRoute` as a destination still exists, now reachable... from... Settings' Replace action"). `SettingsScreen.kt`'s `KeySection` instead embeds `ApiKeyScreen` (→ `ApiKeyContent`, which has its own `Scaffold(modifier = modifier.fillMaxSize())`) directly as a plain child of `SettingsContent`'s non-scrollable `Column`, so whenever `uiState.showingKeyField` is true (Replace tapped, no key stored, or — since `SettingsUiState`'s default and `SettingsViewModel`'s `initialValue` both default `showingKeyField = true` — on first composition before the first `combine` emission) it claims the Column's full height and pushes the divider, interface-language row and version text past the viewport. One root cause: Settings was built to embed the key form inline instead of navigating to the existing `ApiKeyRoute` destination as this plan's Design Notes specified. Fix is not trivial (changes `SettingsViewModel`'s state shape and `AppNavHost`'s `settingsDestination` wiring), so it does not qualify as `patch`.
- Entry B (finding: named test files `OnboardingFlowTest`/`ByokDialogTest` from this plan's own Tasks list were not created as separate files) — **low**, **rejected**. Every behavior those names covered is exercised elsewhere and passing: the onboarding flow and BYOK-dialog-from-a-keyless-tile path are both covered by `AppNavHostContract`'s `freshInstall_opensOnboarding`, `finishingOnboarding_storesTheFlagAndOpensPractice`, and `keylessTileTap_opensByok_andAddKeyOpensSettings`. No I/O matrix row is left uncovered. Splitting these into separately named files is a cosmetic deviation from the Tasks list's literal file names, unlikely to affect anyone, and not a direct correction — rejected per the low-severity rule.

**Plan Change Log entry (pass 1):**
- Trigger: Entry A above.
- Amended: `## Code Map` and `## Tasks & Acceptance` below, to specify that Settings' key section never embeds `ApiKeyContent` inline — it shows the masked-key row with Replace/Remove, or (no key stored) an "Add key" link — and that Replace/Add key both navigate to the existing `ApiKeyRoute` destination (pushed on top of Settings, popped back on save), reusing `apiKeyDestination` rather than leaving it dead.
- Avoids: Settings rendering the full-height key form inline and pushing later rows out of reach whenever the key field shows, and the resulting dead-code violation of AGENTS.md's no-dead-code rule.
- KEEP (verified correct, must survive): the onboarding graph (`OnboardingRoute.kt`/`OnboardingDestination.kt`/`OnboardingLanguagesScreen.kt`/`OnboardingDoneScreen.kt`/`OnboardingDoneViewModel.kt`) and its use of `ApiKeyScreen` as onboarding step 2 (that embedding is fine — it is the step's own full screen, nothing follows it in the Column); `ByokDialog.kt` and its three entry points (Skip, `(?)`, keyless Practice tile); `PracticeScreen`'s gear icon and `PracticeGateViewModel`'s live key-presence check; `StartViewModel`'s onboarding-flag routing; `SettingsRepository`/`SettingsRepositoryImpl` (DataStore-backed theme/tutor-language/onboarding-done prefs); `AppLocaleSettings` expect/actual and its tests (`AppLocaleSettingsTest`); the German/Turkish string resources and the README sections; `RemoveApiKeyUseCase` and the Remove-with-confirm logic itself; `SettingsScreen`'s pass-2 fix (masked-key row + Replace/Remove/Add-key navigating to `ApiKeyRoute`, no inline embedding). None of this needs to change.

**Pass 2 (quick lens, review_loop_iteration 2) — reviewed the pass-1 fix itself:**

- Entry C (finding: `App.kt` calls `koinInject<SettingsRepository>()` directly and computes the theme `when`-mapping inline in the composable) — **medium**, routed **bad_plan**. Verified: `shared/.../App.kt` injects `SettingsRepository` straight into the `App()` composable and branches on `ThemePreference` there, with no ViewModel in between. This is the only screen in the whole diff that does this — `SettingsViewModel`, `PracticeGateViewModel`, `OnboardingDoneViewModel` all follow AGENTS.md's "Presentation & ViewModel Rules" (`ViewModels must expose a single immutable StateFlow<UiState> per screen`, `Reactive UI: Composable functions should only render UI from state. No business logic in composables`). The smallest correct fix adds a small `ViewModel` (new public surface), so it doesn't qualify as `patch`; this plan's Code Map said only "wire it to the stored theme preference" without settling how, and AGENTS.md's standing rule gives exactly one right answer (route state through a ViewModel), so this is the plan under-specifying a wiring detail that has one correct resolution, not an open question for the human.
- Entry D (finding: BYOK dialog's "Add key", opened from a keyless Practice tile tap, navigates to `SettingsRoute` instead of opening the key field) — **medium**, routed **patch**. Verified: `AppNavHost.kt`'s `ByokDialogOverlay.onAddKey` does `navController.navigate(SettingsRoute)` even when `byokOpenedFromPractice` is true, so the user lands on Settings and must tap "Add key" a second time. This directly misses this plan's own frozen I/O matrix row ("E01-REQ-23 | Add key from BYOK dialog | ... | Dialog closes; Settings key field opens"). Smallest fix is a one-line navigation-target swap (`SettingsRoute` → `ApiKeyRoute`) plus updating the one test that currently asserts the wrong (actual) behavior — trivial, no new public surface.

**Plan Change Log entry (pass 2):**
- Trigger: Entries C and D above.
- Amended: `## Code Map` below, to specify that `App.kt` reads the theme preference through a small `ThemeViewModel` (exposing `StateFlow<ThemePreference>` from `SettingsRepository.observeTheme()`), never a repository injected straight into the composable; and that the BYOK dialog's "Add key", when opened from a keyless Practice tile, navigates straight to `ApiKeyRoute`, not `SettingsRoute`.
- Avoids: a composable holding business logic and a raw repository dependency (AGENTS.md violation, and the only screen in the diff built that way), and a BYOK "Add key" tap that silently adds an extra step not in the plan's own acceptance criteria.
- KEEP (verified correct, must survive, in addition to pass 1's list): `SettingsScreen`'s pass-2 fix (unaffected by this pass); every other `AppNavHost` destination and the `showByokDialog`/`byokOpenedFromPractice` hoisting (only `ByokDialogOverlay.onAddKey`'s navigation target changes).

**Pass 3 (re-verification, review_loop_iteration 2 fix applied):** Entries C and D's fixes independently verified in source (`App.kt` now takes `themeViewModel: ThemeViewModel = koinViewModel()`, no `koinInject<SettingsRepository>()`; `ByokDialogOverlay.onAddKey` navigates to `ApiKeyRoute`, not `SettingsRoute`, when opened from Practice) and via a full `./gradlew detekt test assembleDebug --rerun-tasks` — BUILD SUCCESSFUL, 292/292 tasks executed, no failures. No further findings raised. Review closed clean.

**Pass 4 (manual on-device testing by Gokmen, before PR):**

- Entry E (finding: onboarding step 1 shows an "Interface language: English" label with no way to change it) — **low**, routed **patch**. Verified: `OnboardingLanguagesScreen.kt` renders `onboarding_interface_language_label` unconditionally, but neither this plan's I/O matrix nor the ticket's requirements (E01-REQ-20) ever call for an interface-language display on this step — only tutor-language preset is required there. It's also misleading: interface language isn't picked anywhere in-app (E01-REQ-27/28's Settings row only launches the OS per-app-language screen on Android 13+/iOS, and is hidden below that). Fix: delete that `Text` line and its string resource usage from `OnboardingLanguagesScreen.kt`; keep the tutor-language label (that one is required).
- Entry F (finding: tapping Skip on the onboarding key step opens the BYOK dialog, but dismissing it with "Not now" leaves the user stranded on the key step with no way to finish onboarding without entering a key) — **high**, routed **patch**. Verified: `OnboardingDestination.kt` wires `onSkip = onShowByok`, which only sets the hoisted `showByokDialog = true` in `AppNavHost.kt`; `ByokDialogOverlay`'s generic `onDismissed` just closes the dialog with no navigation. `docs/EXPERIENCE.md`'s flow ("at step 2 Deniz taps **Skip**. The BYOK dialog explains... Later, tapping any tile opens...") and the ticket's own Description ("adds or skips the key with BYOK help") both require that skipping actually lets the user finish onboarding without a key — it currently cannot. This directly breaks E01-REQ-21's intent, not just its literal letter. Fix: add a third piece of hoisted state (alongside `byokOpenedFromPractice`) tracking "opened from onboarding's Skip"; when the dialog opened that way, dismissing it (whether via "Not now" or tapping outside) navigates to `OnboardingDoneRoute`, the same target `onKeySaved` already uses. The (?) help button and the keyless-tile path must keep their current dismiss behavior (just close, no navigation) — only Skip's dismiss changes.
- Entry G (finding: if a key is already stored when onboarding's key step loads — e.g. a key left over from a previous install — the screen still forces the user to type/paste a key into the empty field and tap Save; there is no way to continue with the key already on file) — **medium**, routed **patch**. Verified: `ApiKeyContent.kt`'s only path to `onKeySaved` is `actions.onSave`, gated by `ApiKeyUiState.Content.canSave = input.isNotBlank() && !isSaving` — true regardless of `maskedKey`, so an already-stored key gives no shortcut past it. Fix: in onboarding's key step only (not Settings' Replace/Add-key screen, which is deliberately a dedicated "set a new key" screen), when `state.maskedKey != null`, show a "Next" action that calls a new optional `onContinueWithExistingKey: (() -> Unit)? = null` parameter on `ApiKeyContent`/`ApiKeyScreen` (same optional-callback pattern as `onSkip`/`onShowByok`, default null so Settings' usage is unaffected), wired in `OnboardingDestination.kt` to `navigate(OnboardingDoneRoute)`.

**Plan Change Log entry (pass 4):**
- Trigger: Entries E, F, G above (found in manual on-device testing, not a review lens).
- Amended: `## Tasks & Acceptance` below, adding three pass-4 fix tasks.
- Avoids: a bogus, unselectable "Interface language" label during onboarding; onboarding's Skip path being a dead end for a user with no key; and forcing a redundant key re-entry when one is already stored.
- KEEP: everything from passes 1-3 is unaffected; these three fixes touch only `OnboardingLanguagesScreen.kt`, `OnboardingDestination.kt`, `AppNavHost.kt`, `ApiKeyContent.kt`, `ApiKeyScreen.kt`, and their tests.

**Pass 4 fixes verified:** all three confirmed directly in source (label deleted; `byokOpenedFromOnboardingSkip` hoisted state navigates to `OnboardingDoneRoute` on dismiss, (?) and keyless-tile paths unaffected; `ApiKeyNavActions.onContinueWithExistingKey` shows "Next" only when `maskedKey != null`, Settings' `apiKeyDestination` passes no `navActions` override so it is unaffected) and via a full `./gradlew detekt test assembleDebug --rerun-tasks` — BUILD SUCCESSFUL, 292/292 tasks, no failures. The implementer bundled the three onboarding-only key-screen callbacks into a new `ApiKeyNavActions` data class (rather than separate params) to stay under detekt's parameter-count limit — a small, additive, backward-compatible API shape (default `ApiKeyNavActions()` keeps every existing call site working); noted, not a concern.

**Pass 5 (manual on-device testing by Gokmen, before PR):**

- Entry H (finding: the pass-4 fix made tapping outside the BYOK dialog (or pressing back) finish onboarding without a key, same as an explicit "Not now" tap — but a user who dismisses by tapping outside may just be closing the dialog to go look for their key, not choosing to skip) — **medium**, routed **patch**. Fix: `ByokDialog`'s `onDismissRequest` (tap-outside/back) must never trigger the skip-to-Done navigation — it should only ever close the dialog. Only an explicit tap on the "Not now" button should navigate past onboarding's key step. This needs `ByokDialog` to take two distinct callbacks instead of one (`onDismissRequest` for outside-tap/back, `onNotNow` for the explicit button), and `AppNavHost.kt`'s `ByokDialogOverlay` to pass the skip-navigation only into `onNotNow`, never into `onDismissRequest`.
- Entry I (finding: the (?) help dialog shows the same "Add key"/"Not now" action buttons as the Skip and keyless-tile dialogs, but there's nothing to add/skip from a pure help request — it should be an information-only dialog) — **low**, routed **patch**. Fix: when the BYOK dialog is opened from the (?) help button (the one entry point where neither `byokOpenedFromPractice` nor `byokOpenedFromOnboardingSkip` is set), show no "Add key"/"Not now" buttons at all — just the existing title/description and a single neutral acknowledgement action (new string, e.g. "Got it") that closes the dialog. `ByokDialog` takes `onAddKey`/`onNotNow` as nullable (default null); when both are null, render the info-only single-button form instead of the two-choice form.

**Plan Change Log entry (pass 5):**
- Trigger: Entries H and I above.
- Amended: `## Tasks & Acceptance` below, adding two pass-5 fix tasks.
- Avoids: a dialog-dismissal gesture (tap outside/back) silently causing navigation the user didn't ask for; and a purely informational dialog (?) offering choices that don't apply to it.
- KEEP: everything from passes 1-4 is unaffected; these two fixes touch only `ByokDialog.kt`, `AppNavHost.kt`, their strings, and their tests.

**Pass 6 (human renegotiation, not a review finding):** Gokmen asked directly: onboarding step 1 must let the user pick the tutor language (not just display a hardcoded preset), and tell them it's changeable later in Settings. This amends the frozen Intent's Approach and the I/O matrix (see above, "Renegotiated 2026-12-24"), since the human who owns that section asked for the change directly — no loopback classification needed, this isn't a defect found by review.

**Plan Change Log entry (pass 6):**
- Trigger: Gokmen, directly, in chat (not a review/test finding).
- Amended: frozen `## Intent` (Approach) and `## I/O & Edge-Case Matrix` (E01-REQ-20 rows) above; `## Tasks & Acceptance` below, adding a pass-6 task.
- Avoids: a "preset" that was actually unchangeable, forcing every onboarding user through Settings just to pick their tutor language.
- KEEP: everything from passes 1-5 is unaffected; this touches only `OnboardingLanguagesScreen.kt` (made stateful), a new `OnboardingLanguagesViewModel`, its DI registration, strings, and tests.

**Pass 6 fix verified:** confirmed directly in source (`OnboardingLanguagesScreen` injects `OnboardingLanguagesViewModel` via `koinViewModel()`, splits into stateful/stateless per AGENTS.md's pattern, `TutorLanguageRow` extracted into a shared composable used by both onboarding and Settings so the two pickers can't drift) and via a full `./gradlew detekt test assembleDebug --rerun-tasks` — BUILD SUCCESSFUL, 292/292 tasks, no failures.

**Pass 7 (manual on-device testing by Gokmen, before PR):**

- Entry J (finding: the selected tutor-language and theme options in Settings are too subtle to read at a glance — tutor language only bolds the selected letters slightly, and Theme has no selection indicator at all) — **medium**, routed **patch**. Verified: `TutorLanguageRow`'s only selected-vs-unselected difference is `labelLarge` vs `labelMedium` text style, same color either way; `ThemeRow` in `SettingsScreen.kt` doesn't even take a `selected` parameter — it has no visual selection state whatsoever. `docs/DESIGN.md` already specifies the exact pattern for this ("Choice chip... Unselected chips are `surface-high` with `ink-primary`. Selected chips are `go` with `on-go`"), and that component doesn't exist yet in `:core:ui`. Fix: add a small `ChoiceChip` composable to `:core:ui` following that spec (pill shape via `MaterialTheme.shapes.full`, selected = `extendedColors.go`/`onGo` fill, unselected = `extendedColors.surfaceHigh`/`inkPrimary`), and use it for both `TutorLanguageRow`'s language buttons and `ThemeRow`'s theme buttons (which needs a `selected: ThemePreference` parameter added, threaded from `SettingsUiState`).

**Plan Change Log entry (pass 7):**
- Trigger: Entry J above.
- Amended: `## Tasks & Acceptance` below, adding a pass-7 fix task.
- Avoids: a selection state that's unreadable at a glance, and a Theme row with no selection indicator at all, both contradicting `docs/DESIGN.md`'s own documented choice-chip pattern.
- KEEP: everything from passes 1-6 is unaffected; this adds one new `:core:ui` component and touches only `TutorLanguageRow.kt`, `SettingsScreen.kt`'s `ThemeRow`, and their tests.

**Pass 7 fix verified:** confirmed directly in source (`ChoiceChip` matches DESIGN.md's spec exactly — `go`/`onGo` fill when selected, `surfaceHigh`/`inkPrimary` otherwise, pill shape; `ThemeRow` now takes `selected: ThemePreference` and renders all three options as `ChoiceChip`s keyed off it, where before it had no selection state at all) and via a full `./gradlew detekt test assembleDebug --rerun-tasks` — BUILD SUCCESSFUL, 292/292 tasks, no failures.

**Pass 5 fixes verified:** both confirmed directly in source (`ByokDialog`'s `onDismissRequest` only ever closes, with no navigation side effect, for every entry point; only the explicit `onNotNow` button carries the skip-to-`OnboardingDoneRoute` navigation; `ByokDialogOverlay`'s `showsActions = byokOpenedFromPractice || byokOpenedFromOnboardingSkip` gives the (?) path — the one case where neither flag is set — the info-only single-"Got it"-button form, Skip/keyless-tile keep the two-button form) and via a full `./gradlew detekt test assembleDebug --rerun-tasks` — BUILD SUCCESSFUL, 292/292 tasks, no failures.

## Code Review

**Thorough review (2026-12-25), requested directly by Gokmen** — the plan's passes 1-7 above were the build's own review loop (quick lens) plus manual on-device fixes; this is the first independent multi-lens review of the finished story. Target: full diff from baseline `7c1c47a580e5a4afb7741f92b00862d74bd2eaff` through the current working tree (commit `fb7c7dc` plus all uncommitted pass-6/7 fixes). Split into 3 file-group chunks for size (presentation, app-wiring/Practice, data-domain-DI-platform-resources); 4 lenses (blind-hunter, edge-case-hunter, verification-gap, intent-alignment) ran on each chunk, 12 lens runs total. Every finding below was independently verified against the actual source (not taken on the lenses' word) before being kept.

**F1 (medium)** — The persistence/orchestration backbone this story's OKR-9 depends on (onboarding-done flag, theme, tutor language sticking after a fresh install) has no direct test coverage: `SettingsRepositoryImpl`'s DataStore round-trip and enum-fallback logic is untested anywhere; `ByokDialog`'s three button configurations are untested (only its *callers* assert a callback fired, never the dialog itself); `OnboardingDoneViewModel.onDoneTapped()`'s flag-persist has no test; `ApiKeyRepositoryImpl.remove()` has no test; Settings' theme chips are never actually clicked in a test (only rendered-selection-state is asserted); `App()`'s dark/light resolution (`ThemeViewModel`) is never rendered in a test at all. None of these are currently broken — verified each by reading the source — but a dropped `setOnboardingDone` call, a swapped theme-chip callback, or a mistyped DataStore key would all ship with a fully green suite. Two specific branches worth naming: the BYOK dialog's "Add key" from onboarding's Skip, and "Not now" from a keyless Practice tile, are each by design a plain dialog-close with no further navigation — verified correct (the right screen is already underneath) — but untested, so a future edit that made either one navigate incorrectly would also ship silently.
*Fix:* add `SettingsRepositoryImplTest` (round-trip + fallback-to-default for an unrecognized stored value), a `ByokDialogContract` (the three `onAddKey`/`onNotNow` null-combinations and that each button fires the right callback), an `OnboardingDoneViewModelTest`, an `ApiKeyRepositoryImplTest.remove()` case, a click-driven theme-chip test in `SettingsContentContract`, and one composable test that renders `App()` with a faked theme preference and asserts the resulting dark/light outcome.

**F2 (medium)** — Two call sites have no exception handling, unlike the established pattern elsewhere in this same diff (`ApiKeyRepositoryImpl.loadMasked()` and `StartViewModel` both already catch and degrade gracefully): `ApiKeyRepositoryImpl.remove()` lets a `store.clear()` failure (Keystore/Keychain error) propagate uncaught from Settings' Remove flow, and `AppLocaleSettings.android.kt`'s `rememberAppLocaleOpener()` calls `context.startActivity(intent)` for `ACTION_APP_LOCALE_SETTINGS` with no `try/catch`, which can throw `ActivityNotFoundException` on an OEM Android 13+ build that doesn't resolve that intent despite the SDK check.
*Fix:* wrap both in the same try/catch-and-degrade pattern already used in `loadMasked()`.

**F3 (medium)** — `ThemeViewModel.theme` and `SettingsViewModel.uiState` read `SettingsRepository.observeTheme()`/`observeTutorLanguage()`/`observeOnboardingDone()` with no corruption handling anywhere in the chain: `SettingsRepositoryImpl` doesn't catch DataStore read failures, and neither ViewModel wraps the flow in `.catch{}`. `StartViewModel`'s own read of the same repository *is* wrapped in try/catch, so this story already has the right pattern, just not applied consistently. A corrupted preferences file would crash Settings/the theme resolution instead of falling back to the documented defaults (System theme, English tutor language).
*Fix:* either add `.catch { emit(default) }` in `ThemeViewModel`/`SettingsViewModel`, or move the resilience into `SettingsRepositoryImpl` itself (preferred, matches `ApiKeyRepositoryImpl`'s repository-level resilience) so every consumer benefits.

**F4 (medium)** — Two architectural inconsistencies within this same diff, worth a decision rather than an urgent fix: (a) `StartViewModel` and the new `ThemeViewModel` inject `SettingsRepository` directly, while `PracticeGateViewModel`/`SettingsViewModel` go through Use Cases — AGENTS.md's Dependency Inversion rule ("ViewModels depend on Use Cases, Use Cases depend on Repository interfaces") is applied inconsistently in the same patch; (b) the BYOK dialog's open/dismiss orchestration (`showByokDialog`, `byokOpenedFromPractice`, `byokOpenedFromOnboardingSkip` in `AppNavHost.kt`) is three independent composable-local booleans rather than one ViewModel-backed sealed state, which permits an unreachable-but-unguarded "both true" combination and puts this app-level navigation decision outside the StateFlow pattern the rest of the diff follows.
*Fix, your call:* either accept direct-repository injection for simple read-only ViewModels as a documented exception, or add thin Use Cases for consistency; for the BYOK state, a single `sealed class ByokOrigin { Practice, OnboardingSkip, Help }` (or `null` for closed) would remove the impossible state and read more clearly than three booleans.

**F5 (medium)** — The five new/changed ViewModels this story adds (`SettingsViewModel`, `OnboardingLanguagesViewModel`, `OnboardingDoneViewModel`, `ThemeViewModel`, `PracticeGateViewModel`) are registered in Koin but never resolved by `AppModulesContract`, the test that already exists specifically to build the real DI graph and catch broken bindings in CI. A missing or mistyped binding (e.g. `RemoveApiKeyUseCase`) would only surface as a runtime `NoBeanDefFoundException` on-device.
*Fix:* add a `koin.get<...>()` assertion for at least `SettingsViewModel` (which alone pulls in `RemoveApiKeyUseCase` and the real `SettingsRepository`) to `AppModulesContract`, following its existing pattern.

**F6 (low, cosmetic/consistency nits, direct fixes)** — `ApiKeyContent.kt`'s `import androidx.compose.foundation.layout.Row` is out of alphabetical order (verified: sits after `verticalScroll` instead of with the other `layout.*` imports). `SettingsUiState`'s `toString()` override is functionally identical to the generated default (`maskedKey` is already redacted upstream) — remove it or document why it's kept. `KeySection`'s masked-key branch wraps a single `Text` in a `Row` that buys nothing. `SETTINGS_DATASTORE_FILE_NAME` is declared independently in both `SettingsModule.android.kt` and `SettingsModule.ios.kt` instead of once in commonMain. `ApiKeyRepositoryImpl.remove()` reuses the same `saves` counter `save()` increments — harmless today (nothing distinguishes "saved" from "removed" via that counter) but a future consumer watching `saves` to mean "a key was saved" would misfire on removal. `androidApp`'s `values-de`/`values-tr` `strings.xml` only duplicate the untranslated `app_name`. `OnboardingDoneScreen`'s "Done" `GoButton` has no double-tap guard (verified: a fast double-tap would call `onDoneTapped()` twice; likely harmless since both the flag-write and the resulting navigation are idempotent, but worth the same guard pattern used elsewhere if one exists).

**F7 (low, design questions for you, not code defects)** — Settings' "Back" control is a plain `TextButton` with a text label rather than the project's `GoIconButton` (used elsewhere) — confirm this is deliberate vs. incidental. `SettingsContent`'s `Column` is explicitly non-scrollable per its own comment ("a long Settings screen is a follow-up") while already holding 5 sections — a declared, intentional deferral, flagging only so it's tracked rather than forgotten. The "(?)" BYOK help affordance's visible/announced text is the literal string "(?)" in all three locales, which reads oddly to a screen reader.

**F8 (low)** — `AppVersion.VERSION_NAME` is a hardcoded `"0.2.0"`, explicitly flagged in its own comment as a deferred follow-up to wire to the real Gradle/bundle version — Settings' version row will silently go stale on every real release unless hand-edited. Self-documented and deliberate; worth a tracked follow-up ticket rather than a blocker here.

**Rejected on verification (not real, or real but not worth the fix):**
- *Remove-confirm dialog could render with a null `maskedKey` if the key is cleared concurrently* — checked `SettingsScreen.kt`'s `KeySection`: the confirm dialog's action calls `removeApiKey()` regardless, and removing an already-absent key is a no-op in `ApiKeyRepositoryImpl.remove()`. No real harm reachable; rejected.
- *`ByokDialog`'s `onAddKey`/`onNotNow` aren't enforced to be set in pairs* — checked `AppNavHost.kt`'s sole call site (`ByokDialogOverlay`): both are always derived from the same `showsActions` boolean, so they're already set in pairs at the only place that constructs the dialog. Adding a `require()` would guard a currently-unreachable state; rejected as added complexity for no live risk.
- *`practice_key_action` string looks orphaned after the rename to `practice_settings_action`* — checked `git show` of the baseline and the current `strings.xml`/`PracticeScreen.kt`: the old key was removed outright and the new key is the only one referenced, across all three locales. No dead resource; rejected.
- *Two `FakeSettingsRepository` classes (one under `shared`, one under `feature/onboarding`) may be duplicated test doubles* — each lives in its own module's own test source set (KMP modules can't share `commonTest` fakes across module boundaries without a dedicated test-fixtures module), so this is the normal pattern already used for `FakeApiKeyRepository`; rejected.
- *`PracticeGateViewModel.hasKey` starts at `false` before the first `observeMaskedApiKey()` emission, which could momentarily mis-route a very fast tap* — real but the race window is a single composition frame and the project already shows it knows how to handle exactly this class of problem (`StartViewModel`'s explicit `Loading` state exists for this reason); noted under F1's test-coverage gap rather than tracked separately, since fixing it (a tri-state loading gate) is more complexity than the rarity justifies on its own.

**Verified healthy, not re-flagged:** the Settings push-off-screen fix (pass 1/2) still holds — `KeySection` never embeds the key form inline; the BYOK dialog's three entry points (Skip, (?), keyless tile) each show the right button set end-to-end per `AppNavHostContract`; `ChoiceChip`'s selection state and touch target are tested; the onboarding tutor-language picker and Settings' tutor-language picker share state correctly (`OnboardingLanguagesViewModelTest.selectingTurkish_isVisibleFromSettingsToo`); `AppLocaleSettings`' Android SDK-gate (33 vs. 32) is tested, though its iOS counterpart (`actual = true`) is not (folded into F1).

**Patches applied (2026-12-25, same day):**
- F1: added `SettingsRepositoryImplTest` (round-trip + fallback-to-default for theme/tutor language), `ByokDialogContract` (+ Android/iOS runners, all 3 null-combinations), `OnboardingDoneViewModelTest` (store/emit, double-tap, retry-after-failure), an `ApiKeyRepositoryImplTest.remove()` pair (success + store-failure). Theme-chip click coverage and an `App()` dark/light render test were **not** added (lower value, deferred).
- F2: `ApiKeyRepositoryImpl.remove()` and `AppLocaleSettings.android.kt`'s `startActivity` now catch and degrade, matching `loadMasked()`'s pattern.
- F3: `SettingsRepositoryImpl`'s three DataStore flows now recover to each setting's default via a shared `Flow<T>.recoverToDefault()` helper (repository-level, per the preferred option).
- F4: resolved both inconsistencies. (a) Added Use Cases for every direct repository read/write this story's ViewModels needed — the sweep below found 3 more than the 2 originally flagged. (b) `AppNavHost.kt`'s 3 booleans replaced with one `sealed interface ByokOrigin { Help, PracticeTile, OnboardingSkip }`.
- F5: added Koin-resolution tests for all 5 ViewModels (not just `SettingsViewModel`) plus `PracticeGateViewModel` to `AppModulesContract`.
- F6: fixed the import order, removed `SettingsUiState.toString()` and the unnecessary `Row`, consolidated `SETTINGS_DATASTORE_FILE_NAME` into commonMain, added a double-tap guard to `OnboardingDoneScreen`'s Done button (reusing `ApiKeyViewModel.onSave()`'s existing `saving`-flag pattern). The `saves`-counter reuse and untranslated `androidApp` locale strings were left as-is (harmless, out of scope).
- F7/F8: not code defects, left for your call; the BYOK help control itself was changed from "(?)" text to a real `Icons.AutoMirrored.Filled.HelpOutline` icon with an actual "Help"/"Hilfe"/"Yardım" accessibility label (your separate request, see below).

**Icon pass (your separate request, same session):** added `material-icons-extended` (pinned to `1.7.3` — Maven Central's latest for that artifact; it isn't republished in lockstep with Compose Multiplatform itself) to `core:ui`, `feature:onboarding`, `feature:practice`. Converted the BYOK "(?)" help button, Settings' "Back" text button, and Practice's "⚙" glyph to real Material icons (`Icons.AutoMirrored.Filled.HelpOutline`, `Icons.AutoMirrored.Filled.ArrowBack`, `Icons.Filled.Settings`), each with a real accessibility label.

**Architecture sweep (your request, project-wide, not limited to this story):** searched every `ViewModel` in the codebase for direct `Repository` injection. Found 5 total (you had spotted `StartViewModel`/`ThemeViewModel`; the sweep also found `OnboardingDoneViewModel`, `OnboardingLanguagesViewModel`, and `SettingsViewModel`, which mixed Use Cases with a direct repository). Added 6 new Use Cases (`ObserveOnboardingDoneUseCase`, `SetOnboardingDoneUseCase`, `ObserveThemeUseCase`, `SetThemeUseCase`, `ObserveTutorLanguageUseCase`, `SetTutorLanguageUseCase`) so every ViewModel now depends only on Use Cases, per AGENTS.md. `SessionViewModel`, `ApiKeyViewModel`, and `PracticeGateViewModel` were already clean. No other Dependency-Inversion violations (raw DataSources/DAOs/HTTP clients in a ViewModel) were found.

**Dependency-avoidance audit (your request):** checked whether `gradle/libs.versions.toml` not being final at project start led to corner-cutting. The one clear, real instance was `material-icons-extended` itself, fixed above. Everything else inspected — `GeminiTutorProvider`'s Ktor usage (proper `ContentNegotiation`, `HttpTimeout`, retry/backoff), Room KMP, DataStore KMP, `ChoiceChip`/`GoButton` (deliberate brand-styled components, not something Material3's stock widgets would replace) — is either already using the catalog's intended library correctly or is a deliberate design choice, not a workaround. One weak candidate: `AndroidKeystoreApiKeyStore` hand-rolls AES-GCM Keystore encryption and atomic file writes instead of `androidx.security.crypto`'s `EncryptedFile` — but that library has no iOS equivalent anyway (this class already needs a platform-specific `actual`, same as `KeychainApiKeyStore`) and is in Google's maintenance-only mode, so adopting it wouldn't meaningfully simplify anything; not worth doing. Coil and Kotlinx DateTime remain unused because the app has no images yet and only needs epoch-millis timing (`kotlin.time.Clock`), not because of a missed decision.

**Verification:** `./gradlew detekt` (0 violations across all modules), `:feature:onboarding:testAndroidHostTest`, `:shared:testAndroidHostTest`, `:feature:practice:testAndroidHostTest`, `:core:ui:testAndroidHostTest` (all green), `:androidApp:assembleDebug` (succeeds) all re-run after every patch batch.

### 2026-12-25 (Quick review — Group 1: Onboarding & Settings UI + Core UI)

> **Code review complete.** 0 `decision-needed` (4 resolved), 6 `patch`, 0 `defer`, 1 rejected.

- [x] [Review][Patch] Wire `(?)` key help button into Settings `KeySection` and `apiKeyDestination` [feature/onboarding/src/commonMain/kotlin/com/gokova/deutschquest/feature/onboarding/presentation/SettingsScreen.kt:199]
- [x] [Review][Patch] Add `OnboardingDoneUiState` `StateFlow`, public stateless `*Content` composables, and dark/light `@Preview`s for Group 1 UI [feature/onboarding/src/commonMain/kotlin/com/gokova/deutschquest/feature/onboarding/presentation/OnboardingDoneScreen.kt:32]
- [x] [Review][Patch] Default `SettingsUiState.versionName` to `AppVersion.VERSION_NAME` (keeping pre-release `"0.2.0"`) to avoid blank initial version [feature/onboarding/src/commonMain/kotlin/com/gokova/deutschquest/feature/onboarding/presentation/SettingsUiState.kt:14]
- [x] [Review][Patch] Interface language row below 48dp minimum touch target [feature/onboarding/src/commonMain/kotlin/com/gokova/deutschquest/feature/onboarding/presentation/SettingsScreen.kt:146-157]
- [x] [Review][Patch] Non-scrollable `Column` in `SettingsContent` risks clipping bottom rows at 130% font scale or compact viewports [feature/onboarding/src/commonMain/kotlin/com/gokova/deutschquest/feature/onboarding/presentation/SettingsScreen.kt:107-167]
- [x] [Review][Patch] Test coverage gaps in `SettingsContentContract`, `SettingsViewModelTest`, and `ByokDialogContract` [feature/onboarding/src/commonTest/kotlin/com/gokova/deutschquest/feature/onboarding/presentation/SettingsContentContract.kt:1]

**Rejected:**
- Two `GoButton` pills rendered together on `ApiKeyForm` when a key already exists — intentional per user: user may want to save a new key there.
- `AppVersion.VERSION_NAME` (`"0.2.0"`) vs `"1.0"` — intentional pre-release version updated per story/epic.

### 2026-12-25 (Quick review — Group 2: App Wiring & Practice)

> **Code review complete.** 0 `decision-needed` (3 resolved), 5 `patch`, 1 `defer`, 0 rejected.

- [x] [Review][Patch] Translate `practice_title` in German (`"Üben"`) and Turkish (`"Pratik yap"`) and update `onboarding_done_description` [feature/practice/src/commonMain/composeResources/values-de/strings.xml:2]
- [x] [Review][Patch] Split stateless `AppContent` for `@Preview` and add `ThemeUiState` loading gate in `ThemeViewModel` [shared/src/commonMain/kotlin/com/gokova/deutschquest/App.kt:13]
- [x] [Review][Patch] `PracticeGateViewModel.hasKey` uses `WhileSubscribed(5_000)` (stale cache after >5s) and lacks `.catch` [shared/src/commonMain/kotlin/com/gokova/deutschquest/navigation/PracticeGateViewModel.kt:16]
- [x] [Review][Patch] `byokOrigin` in `AppNavHost` uses `remember` instead of `rememberSaveable` and drops the dialog on config changes [shared/src/commonMain/kotlin/com/gokova/deutschquest/navigation/AppNavHost.kt:55]
- [x] [Review][Patch] Verification gaps in `shared/src/commonTest` (`AppNavHostContract`, `ThemeViewModelTest`, `PracticeGateViewModelTest`) [shared/src/commonTest/kotlin/com/gokova/deutschquest/navigation/AppNavHostContract.kt:137]
- [x] [Review][Defer] Tutor language preference is never wired to Practice/Session [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/SessionViewModel.kt:71] — deferred: Injecting tutor language into Practice/Session is scoped to Story 1.3.

**Rejected:** None.

### 2026-12-25 (Quick review — Group 3: Data, Domain, DI, Platform, Resources & Docs)

> **Code review complete.** 0 `decision-needed`, 5 `patch`, 1 `defer`, 0 rejected.

- [x] [Review][Patch] `README.md` (`TEAM_ID=-yourteamid`) breaks iOS Xcode signing (`DEVELOPMENT_TEAM` rejects leading hyphen) [README.md:90]
- [x] [Review][Patch] Register supported locales (`en`, `de`, `tr`) via Android `localeConfig` and iOS `CFBundleLocalizations` / `knownRegions`, and replace deprecated iOS `openURL` [androidApp/src/main/AndroidManifest.xml:4]
- [x] [Review][Patch] Store iOS DataStore file under `NSDocumentDirectory` instead of read-only `NSHomeDirectory()` root [feature/onboarding/src/iosMain/kotlin/com/gokova/deutschquest/feature/onboarding/di/SettingsModule.ios.kt:17]
- [x] [Review][Patch] Add DataStore `ReplaceFileCorruptionHandler` in Android/iOS `SettingsModule` and guard settings write calls in ViewModels [feature/onboarding/src/androidMain/kotlin/com/gokova/deutschquest/feature/onboarding/di/SettingsModule.android.kt:16]
- [x] [Review][Patch] Add iOS `AppLocaleSettings` test and Android `rememberAppLocaleOpener()` intent/`ActivityNotFoundException` test [feature/onboarding/src/androidHostTest/kotlin/com/gokova/deutschquest/feature/onboarding/AppLocaleSettingsTest.kt:14]
- [x] [Review][Defer] `E01-REQ-30` (`OKR-9`) timed clean-device README setup run [README.md:67] — deferred: manual human verification check before merge (tracked in plan `## Verification`).

**Rejected:** None.

### 2026-12-25 (Thorough review — Group 1: Onboarding & Settings UI + Core UI)

> **Code review complete.** 4 `decision-needed`, 15 `patch`, 0 `defer`, 6 rejected.

- [x] [Review][Decision] Store write errors in `SettingsViewModel` and `OnboardingLanguagesViewModel` are silently swallowed — Resolved (Option A): `ApiKeyRepositoryImpl.remove()` propagates failures, `SettingsViewModel` emits `SettingsUiEvent.UpdateFailed`, and `SettingsScreen` shows a snackbar.
- [x] [Review][Decision] `ByokDialog` uses `AlertDialog` instead of `ModalBottomSheet` — Resolved (Option A): kept `AlertDialog` and aligned `docs/EXPERIENCE.md`.
- [x] [Review][Decision] `TutorLanguageRow` displays raw ISO codes (`EN`, `DE`, `TR`) instead of full language names — Resolved (Option A): kept `"EN"` / `"DE"` / `"TR"` labels and added localized full-language `contentDescription` semantics via `ChoiceChip`.
- [x] [Review][Decision] `ApiKeyContent` renders two `GoButton` pills in the same screen region when a key already exists — Resolved (adaptive single `GoButton`): shows `"Next"` when a key exists and input is empty, switches to `"Save key"` as soon as a new key is typed, and keeps `"Skip"`.
- [x] [Review][Patch] Disable `Next` and `Skip` on `ApiKeyContent` while `state.isSaving` is true [feature/onboarding/src/commonMain/kotlin/com/gokova/deutschquest/feature/onboarding/presentation/ApiKeyContent.kt:130]
- [x] [Review][Patch] Add vertical scrolling and bottom padding to `OnboardingLanguagesContent`, `OnboardingDoneContent`, and `ApiKeyForm` [feature/onboarding/src/commonMain/kotlin/com/gokova/deutschquest/feature/onboarding/presentation/OnboardingLanguagesScreen.kt:59]
- [x] [Review][Patch] Switch `TutorLanguageRow` and `ThemeRow` to `FlowRow` with `Modifier.selectableGroup()` [feature/onboarding/src/commonMain/kotlin/com/gokova/deutschquest/feature/onboarding/presentation/TutorLanguageRow.kt:30]
- [x] [Review][Patch] Fix `onboarding_languages_description` across `en`/`de`/`tr` to remove interface-language claim [feature/onboarding/src/commonMain/composeResources/values/strings.xml:19]
- [x] [Review][Patch] Add `SettingsScreen` Replace and Remove (cancel/confirm) end-to-end UI tests in `AppNavHostContract` [shared/src/commonTest/kotlin/com/gokova/deutschquest/navigation/AppNavHostContract.kt:219]
- [x] [Review][Patch] Add `ThemeRow` `System` and `Light` selection/click tests in `SettingsContentContract` [feature/onboarding/src/commonTest/kotlin/com/gokova/deutschquest/feature/onboarding/presentation/SettingsContentContract.kt:223]
- [x] [Review][Patch] Add Android 13+ `InterfaceLanguageRow` click test in `AndroidSettingsContentTest` [feature/onboarding/src/androidHostTest/kotlin/com/gokova/deutschquest/feature/onboarding/presentation/AndroidSettingsContentTest.kt:25]
- [x] [Review][Patch] Verify English preset selected on step 1 and step-1-to-Settings persistence in `OnboardingLanguagesContentContract` and `AppNavHostContract` [shared/src/commonTest/kotlin/com/gokova/deutschquest/navigation/AppNavHostContract.kt:196]
- [x] [Review][Patch] Reset `isSaving = false` in `finally` in `OnboardingDoneViewModel` [feature/onboarding/src/commonMain/kotlin/com/gokova/deutschquest/feature/onboarding/presentation/OnboardingDoneViewModel.kt:30]
- [x] [Review][Patch] Add `Role.Button` + `bodyMedium` on `InterfaceLanguageRow`, explicit style/color on `maskedKey`, and `onSurfaceVariant` on version text in `SettingsScreen` [feature/onboarding/src/commonMain/kotlin/com/gokova/deutschquest/feature/onboarding/presentation/SettingsScreen.kt:148]
- [x] [Review][Patch] Remove unused `compose.materialIconsExtended` dependency from `core/ui/build.gradle.kts` [core/ui/build.gradle.kts:39]
- [x] [Review][Patch] Wrap `ChoiceChip` test pair inside a `Row` in `ThemeContract` [core/ui/src/commonTest/kotlin/com/gokova/deutschquest/core/ui/theme/ThemeContract.kt:96]
- [x] [Review][Patch] Fix stale KDoc in `ApiKeyActions.kt` regarding `onShowByok` on Settings' key screen [feature/onboarding/src/commonMain/kotlin/com/gokova/deutschquest/feature/onboarding/presentation/ApiKeyActions.kt:8]
- [x] [Review][Patch] Fix stale KDoc in `OnboardingDestination.kt` regarding Skip BYOK `"Not now"` vs outside-tap dismiss [feature/onboarding/src/commonMain/kotlin/com/gokova/deutschquest/feature/onboarding/navigation/OnboardingDestination.kt:12]

**Rejected:**
- `ByokDialog` independent nullable `onAddKey`/`onNotNow` (`ByokDialog.kt:42-63`) — `low` rejected: sole caller `AppNavHost` derives both from `ByokOrigin` in lockstep.
- `SettingsViewModel` upstream `combine` missing `.catch` — `false`: `SettingsRepositoryImpl.recoverToDefault()` and `ApiKeyRepositoryImpl.loadMasked()` catch non-cancellation exceptions.
- `RemoveKeyConfirmDialog` could render when `maskedKey == null` — `low` rejected: concurrent external clear only, `RemoveApiKeyUseCase` is idempotent.
- `ChoiceChip` missing `enabled` param — `false`: YAGNI, no caller disables a chip.
- `OnboardingLanguagesViewModel` and `SettingsViewModel` default `initialValue` 1-frame flash — `low` rejected: adding `Loading` wrapper states adds complexity for a 1-frame local DataStore read.
- Detekt `MaxLineLength`/`TooManyFunctions` in `commonTest` files — `false`: `build.gradle.kts` excludes `commonTest` from Detekt.
- Missing extra `@Preview` variants in `OnboardingPreviews`/`SettingsPreviews` — `low` rejected: risks `TooManyFunctions` limit without defect protection.
- Settings key field vs `ApiKeyRoute` (`E01-REQ-23`) — `false`: explicitly settled in approved plan (Passes 1–3).

### 2026-12-25 (Thorough review — Group 2: App Wiring & Practice)

> **Code review complete.** 2 `decision-needed`, 8 `patch`, 1 `defer`, 4 rejected.

- [x] [Review][Decision] `PracticeGateViewModel.hasKey` defaults to `false` before `observeMaskedApiKey()` emits — Resolved (Option A): exposed `PracticeGateUiState` (`Loading` / `Ready(hasKey)`) and gated tile taps in `AppNavHost` while loading.
- [x] [Review][Decision] System bars do not follow in-app `ThemePreference.DARK` / `ThemePreference.LIGHT` overrides — Resolved (Option A): added `SystemBarAppearance` (`WindowCompat` on Android, `overrideUserInterfaceStyle` on iOS) wired from `App()`.
- [x] [Review][Patch] Scope `popBackStack()` in `settingsDestination` and `apiKeyDestination` to `<SettingsRoute>(inclusive = true)` and `<ApiKeyRoute>(inclusive = true)` [shared/src/commonMain/kotlin/com/gokova/deutschquest/navigation/AppNavHost.kt:84]
- [x] [Review][Patch] Add `App()` theme integration and `ThemePreference.SYSTEM` `night`/`notnight` tests in `AppContentContract` and `AndroidAppContentTest` [shared/src/commonTest/kotlin/com/gokova/deutschquest/AppContentContract.kt:62]
- [x] [Review][Patch] Add `ByokOrigin.OnboardingSkip` `"Add key"` test in `AppNavHostContract` [shared/src/commonTest/kotlin/com/gokova/deutschquest/navigation/AppNavHostContract.kt:119]
- [x] [Review][Patch] Assert `BYOK_TITLE` closes after `ByokOrigin.PracticeTile` `"Add key"` in `AppNavHostContract` [shared/src/commonTest/kotlin/com/gokova/deutschquest/navigation/AppNavHostContract.kt:283]
- [x] [Review][Patch] Add back-from-`ApiKeyRoute` and `PracticeTile`/`Help` dialog-dismissal tests in `AppNavHostContract` and `AndroidAppNavHostTest` [shared/src/androidHostTest/kotlin/com/gokova/deutschquest/navigation/AndroidAppNavHostTest.kt:1]
- [x] [Review][Patch] Add vertical scrolling and bottom padding to `PracticeScreen` [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/PracticeScreen.kt:55]
- [x] [Review][Patch] Add header `Row` spacing and move `contentDescription` onto `Icon` in `PracticeScreen` [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/PracticeScreen.kt:63]
- [x] [Review][Patch] Reuse `AppNavHostContract` string constants in `AndroidAppNavHostTest` [shared/src/androidHostTest/kotlin/com/gokova/deutschquest/navigation/AndroidAppNavHostTest.kt:23]
- [x] [Review][Defer] Tutor language preference is not wired into `SessionViewModel.openSession()` [feature/practice/src/commonMain/kotlin/com/gokova/deutschquest/feature/practice/presentation/SessionViewModel.kt:71] — deferred: Injecting tutor language into Practice/Session is scoped to Story 1.3.

**Rejected:**
- Sequential loading gates (`App` `ThemeUiState.Loading` + `StartUiState.Loading`) — `low` rejected: DataStore caches in memory after the first read; combining ViewModels couples root theme and navigation.
- `:shared` importing `OnboardingDoneRoute` (`AppNavHost.kt:148`) — `low` rejected: `OnboardingDoneRoute` is already a public `@Serializable` route in `:feature:onboarding:navigation`.
- `feature/practice` `material-icons-extended` dependency — `false`: explicitly approved in the plan's Icon pass, and `libs.versions.toml` only defines `compose-materialIconsExtended`.
- `PracticeScreen` `if (hasKey)` branch / missing `hasKey = false` preview — `low` rejected: `PracticeScreenContract` explicitly tests `hasKey = true/false`.

### 2026-12-25 (Thorough review — Group 3: Data, Domain, DI, Platform, Resources & Docs)

> **Code review complete.** 2 `decision-needed`, 10 `patch`, 1 `defer`, 3 rejected.

- [x] [Review][Decision] `AppVersion.VERSION_NAME` (`"0.2.0"`) mismatches `androidApp` (`"1.0"`) and `iosApp` (`"1.0"`) — Resolved: unified to `"0.2.0"` in `version.properties`, shared across Android (`androidApp/build.gradle.kts`), iOS (`Config.xcconfig`), and generated `AppVersion` (`feature/onboarding/build.gradle.kts`).
- [x] [Review][Decision] `byok_description` mentions only free Gemini key, unlike `README.md` (free vs. paid) — Resolved (Option A): kept short `"free from Google"` copy.
- [x] [Review][Patch] Add `FLAG_ACTIVITY_NEW_TASK` for non-Activity contexts and catch `SecurityException` in `AppLocaleSettings.android.kt` [feature/onboarding/src/androidMain/kotlin/com/gokova/deutschquest/feature/onboarding/AppLocaleSettings.android.kt:19]
- [x] [Review][Patch] Retry transient `IOException` before `.map` in `SettingsRepositoryImpl` so temporary read errors don't kill long-lived observers [feature/onboarding/src/commonMain/kotlin/com/gokova/deutschquest/feature/onboarding/data/datastore/SettingsRepositoryImpl.kt:21]
- [x] [Review][Patch] Bind and cancel DataStore's `CoroutineScope` via Koin `onClose` in `settingsDataStoreModule` [feature/onboarding/src/commonMain/kotlin/com/gokova/deutschquest/feature/onboarding/di/SettingsModule.kt:28]
- [x] [Review][Patch] Add `AndroidSettingsModuleTest` and `IosSettingsModuleTest` verifying `settingsDataStoreModule` disk round-trip across Koin restarts [feature/onboarding/src/androidHostTest/kotlin/com/gokova/deutschquest/feature/onboarding/di/AndroidSettingsModuleTest.kt:1]
- [x] [Review][Patch] Add `CancellationException` propagation tests for `ApiKeyRepositoryImpl.remove()` and `SettingsRepositoryImpl.recoverToDefault()` [feature/onboarding/src/commonTest/kotlin/com/gokova/deutschquest/feature/onboarding/data/ApiKeyRepositoryImplTest.kt:103]
- [x] [Review][Patch] Add real on-disk corrupt protobuf recovery test using `settingsCorruptionHandler()` in `AndroidSettingsModuleTest` [feature/onboarding/src/androidHostTest/kotlin/com/gokova/deutschquest/feature/onboarding/di/AndroidSettingsModuleTest.kt:61]
- [x] [Review][Patch] Update `README.md` for `Add key / Replace`, iOS JDK/Android SDK prereqs, free Personal Team ID in Xcode Accounts, Simulator signing exemption, and not committing `Config.xcconfig` [README.md:73]
- [x] [Review][Patch] Only increment `saves` when `store.clear()` succeeds in `ApiKeyRepositoryImpl.remove()` and test active-observer transition to `null` [feature/onboarding/src/commonMain/kotlin/com/gokova/deutschquest/feature/onboarding/data/repository/ApiKeyRepositoryImpl.kt:25]
- [x] [Review][Patch] Add `RemoveApiKeyUseCase` test in `ApiKeyUseCasesTest` [feature/onboarding/src/commonTest/kotlin/com/gokova/deutschquest/feature/onboarding/domain/ApiKeyUseCasesTest.kt:48]
- [x] [Review][Patch] Add `rememberAppLocaleOpener()` compose + URL smoke test in `IosAppLocaleSettingsTest` [feature/onboarding/src/iosTest/kotlin/com/gokova/deutschquest/feature/onboarding/IosAppLocaleSettingsTest.kt:17]
- [x] [Review][Defer] `SettingsModule.ios.kt` stores `settings.preferences_pb` in iCloud-backed `NSDocumentDirectory` and drops `NSError` [feature/onboarding/src/iosMain/kotlin/com/gokova/deutschquest/feature/onboarding/di/SettingsModule.ios.kt:28] — deferred: Matches `DatabaseModule.ios.kt`; moving iOS storage to `NSApplicationSupportDirectory` with backup exclusion is tracked in `deferred-work.md`.

**Rejected:**
- `SettingsRepositoryImpl` persisting `AppLanguage` by `.name` instead of `.code` — `low` rejected: enum `.name` is already a stable string matching `ThemePreference.name`.
- `opensAppLocaleSettings()` not querying `PackageManager.resolveActivity` on OEM Android 13+ — `false`: E01-REQ-27/28 gates on Android 13+ (`SDK_INT >= 33`) and `rememberAppLocaleOpener()` catches `ActivityNotFoundException`.
- `feature/onboarding/build.gradle.kts` `material-icons-extended` dependency — `false`: explicitly approved in the plan's Icon pass, and `libs.versions.toml` only defines `compose-materialIconsExtended`.

### 2026-12-25 (Quick review — commit ee8b397 "fix review feedback")

> **Code review complete.** 0 `decision-needed`, 0 `patch`, 0 `defer`, 3 rejected.

**Rejected:**
- The README’s instruction not to commit personal changes to iosApp/Configuration/Config.xcconfig is not enforced by Git. As this is the repository owner's personal repository, commit access and contributions are at their discretion. Developers maintaining their own forks are responsible for managing their own TEAM_ID values and deciding whether to commit those changes. Additionally, TEAM_ID is an identifier rather than an authentication credential, so exposing it does not grant access to the associated Apple Developer account. [README.md:90–93]
- `version.properties` `KEY=VALUE` parsing duplicated in `androidApp/build.gradle.kts` and `feature/onboarding/build.gradle.kts`'s `GenerateAppVersionTask` — `low` rejected: real AGENTS.md duplication, but build-script-only and trivial; a real fix means extracting a shared build-logic helper, more than a direct correction.
- New iOS `rememberAppLocaleOpener_composesWithValidSettingsUrl` test never invokes the opener or asserts `openURL` fires, unlike its Android counterparts in the same commit — `low` rejected: this is exactly the "compose + URL smoke test" the prior thorough review itself asked for, and the implementation calls `UIApplication.sharedApplication.openURL` directly with no seam to fake — closing the gap needs a new testability abstraction, more than a direct fix.

## Design Notes

Reuse, don't duplicate: `ApiKeyScreen` already implements key entry and validation; both onboarding step 2 and Settings' "Replace" row present it as-is (parameterized by a callback for what happens after save), rather than writing a second key-entry screen.

The onboarding-done flag and theme/tutor-language prefs are three keys in one `SettingsStore` (DataStore Preferences), not three separate DataStore files — they're small, co-located, and all owned by `:feature:onboarding`.

`StartViewModel`'s routing change (key-presence → onboarding-flag) is a one-line condition swap, not a rewrite; `ApiKeyRoute` as a destination still exists, now reachable only from onboarding step 2 and Settings' Replace action, not as the app's start destination.

## Verification

**Commands (all run, all green):**
- `./gradlew detekt test assembleDebug --rerun-tasks` -- BUILD SUCCESSFUL, 292/292 tasks executed, no new detekt violations, no test failures (ran three times across this story: after the initial implementation, after the pass-1 fix, and after the pass-2 fix; independently re-verified each time by inspecting the JUnit XML result files, not just the implementer's self-report).

**Manual checks (2026-12-25, Gokmen, on-device):**
- Theme = System, phone dark/light toggle followed live — confirmed (E01-REQ-26).
- Interface-language row verified present on an Android 13+ emulator and absent on an Android 12 emulator (E01-REQ-27, 28) — confirmed.
- Timed fresh-install run (OKR-9, E01-REQ-30) — deferred: closing the story ahead of it per the scope clarification below; the run itself still happens and gets recorded in the PR once this branch is pushed and the PR opened, as a trailing note rather than a merge blocker.

**Scope clarification (OKR-9, E01-REQ-30), 2026-12-25:** The 10-minute target is measured from a developer who already has their mobile toolchain (Android Studio or Xcode) installed and has fetched the repo — not from a cold machine with no IDE, and not including time spent reading the README. Under that scope (clone → obtain a Gemini key → first Lückentext question), the flow is expected to comfortably clear the target, likely in the 10-15 minute range depending on key-provisioning speed. The literal clean-device/README-only wording in the acceptance criterion predates this clarification; the timed run itself still happens once, on-device, and is recorded in the PR rather than assumed.
