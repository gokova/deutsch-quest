---
title: 'Share one build setup across modules'
type: chore
ticket: 6
created: '2026-12-30'
status: done
baseline_revision: 'b6532a8'
route: full
risk: medium
review: medium
context:
  - _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md
  - _bmad-output/arch-deutsch-quest/story-contracts-ci-speed-and-build-logic.md
---

<frozen-after-approval reason="human-owned intent — do not modify unless human renegotiates">

## Intent

**Traces:** E01-REQ-63, E01-REQ-64, E01-REQ-65, INV-14

**Problem:** Eight modules repeat the same Android and iOS setup, two build files parse `version.properties`, and the root script configures other projects through `subprojects {}`.

**Approach:** An included build, `build-logic`, with three binary plugins. The built app does not change. Fixes from `deferred-work.md` go in a separate commit after it.

## Boundaries & Constraints

**Always:** Same namespaces, resource packages, `versionName`, `versionCode`, `AppVersion` content, command names and detekt rules.

**Never (build-logic commit):** No change to `ci.yml`, code under `src/`, the module list, module dependencies, or tool and library versions. No new third-party library. No fix for Project Isolation.

**Ask first:** If an output cannot stay the same.

</frozen-after-approval>

## Code Map

| File | Change |
|------|--------|
| `build-logic/settings.gradle.kts`, `build-logic/build.gradle.kts` | New. Reads the root version catalog, `kotlin-dsl`, registers the three plugins, Gradle plugin artifacts as `compileOnly` |
| `build-logic/src/main/kotlin/` | New. `KmpLibraryPlugin`, `KmpComposePlugin`, `DetektPlugin`, `AppVersionReader`, `GenerateAppVersionTask` |
| `settings.gradle.kts` | `includeBuild("build-logic")` inside `pluginManagement` |
| `gradle/libs.versions.toml` | Plugin artifact libraries and the three `deutschquest.*` plugin ids |
| `build.gradle.kts` (root) | Keep the `apply false` lines, remove both `subprojects {}` blocks and `rootTest` |
| 8 KMP module scripts | Apply the plugins, delete the repeated setup |
| `androidApp/build.gradle.kts` | Apply `deutschquest.detekt`, use the version reader |
| Spine, AD-29 | Say that the detekt plugin adds the Compose rules to `detektPlugins`, the one dependency a plugin adds |

**Plugins**

- `deutschquest.kmp.library`: Kotlin Multiplatform, the AGP KMP library plugin, both iOS targets, `compileSdk` and `minSdk` from the catalog, JVM 11, host test with Android resources, namespace `com.gokova.deutschquest` plus the module path, a `test` task that depends on `testAndroidHostTest`, and it applies `deutschquest.detekt`.
- `deutschquest.kmp.compose`: the Compose Multiplatform and Compose compiler plugins.
- `deutschquest.detekt`: config file, source folders, JVM target and Compose rules, as the root does today.

**Stays in module scripts:** `androidResources`, the `shared` framework binaries and device test, the Keychain linker option and simulator setup, Room and KSP, `packageOfResClass`, the live test switches in `feature:practice`, and all dependencies.

## Tasks & Acceptance

- [x] Record before: test count from `./gradlew test`, `versionName`, `versionCode`, generated `AppVersion.kt`, namespaces and resource packages.
- [x] Add `build-logic` and the three plugins. Check the AGP 9.4.1 KMP library DSL against current docs first. E01-REQ-63
- [x] Move the version reader and the task class. E01-REQ-64
- [x] Convert the 9 modules and clean the root script. E01-REQ-63, E01-REQ-65
- [x] Fix the AD-29 wording.
- [x] Run `org.gradle.unsafe.isolated-projects=true` once, record the result here, revert.
- [x] Commit, then the follow-up commit below.

## Verification

| ID | Check | Pass |
|----|-------|------|
| REQ-63 | Read the 8 module scripts | No repeated target, SDK or JVM setup |
| REQ-63 | Temporary 101-character line, `./gradlew detekt` | Fails, then passes once removed |
| REQ-64 | Temporary other version, build, restore | APK and `AppVersion` both show it |
| REQ-65 | `./gradlew test` before and after | Same test count, all pass |
| Boundaries | Compare the "before" record | No difference |
| INV-14 | `test`, `detekt`, `assembleDebug` locally, then the PR | Both CI jobs pass, `ci.yml` unchanged |

iOS cannot be built on this Windows machine, so the iOS part is verified by the CI job only.

## Results of the build-logic commit (2026-12-30)

- Tests: 364 before and after, 3 skipped (live Gemini), none failing.
- `versionName` 0.2.0, `versionCode` 1, `AppVersion.kt`, namespaces and resource packages: no difference.
- Task graph: each KMP module has its own `test`; the root `test` and the empty `:core:detekt` and `:feature:detekt` are gone.
- A 101-character line fails `detekt`; a version of 9.9.9 reached the APK and `AppVersion` (both restored).
- Project Isolation try-run (`help`, and a dry run of `test detekt assembleDebug`): both succeeded. Reverted, nothing fixed.
- Plugin artifacts `build-logic` compiles against: AGP `gradle-api`, the Kotlin and detekt Gradle plugins.
- iOS: NOT VERIFIED until the CI run.

## Follow-up commit (approved 2026-12-30)

| Item from `deferred-work.md` | Change | Checked by |
|------|--------|------|
| iOS database and settings sit in the iCloud-backed Documents folder, errors dropped | Move both to Application Support, excluded from backup. No data move: nothing is released | iOS tests in CI |
| Cross-taps on Repeat, Harder, Back during the exit transition; double tap starting two sessions | Ignore taps once the screen is no longer resumed | Unit or UI test, device |
| `MainViewController` may register the lifecycle observers twice | Register once | CI build, iOS device |
| `AGENTS.md` still lists Coil 3 and Kotlinx DateTime | Remove them from the list | Review |

## Stays deferred

As of the follow-up commit. The feedback section below closes several of these.

| Item | Why not now |
|------|-------------|
| Production SQLite driver untested on Android (the one `TODO:`) | Needs a device test or a host native library, which is new test setup |
| Flaky iOS test from run #18 | Cause not proven |
| Destructive migration gate, backup on | Belongs to the first version tag (AD-11, AD-12) |
| Keychain survives uninstall | Needs a decision on a first-run wipe, and an iOS device |
| Composer empty after a second identical store failure | Not proven |
| Expiry and cascade tests, item foreign key, multi-row DAO | Expiry arrives with E03 |
| Lifecycle report tests | Device checks |

## Epic E01 closing checks (Gokmen, no code)

- Add the GitHub secret `GEMINI_API_KEY` and run `guardrail.yml` on main: 28/30 or better (E01-REQ-54, OKR-7).
- Time a clean-device setup from the README: 10 minutes or less (E01-REQ-30).
- Play one session on an iOS device or simulator.

## Risks

- A plugin class may not reach part of the AGP KMP DSL. That part stays in the module script (AD-29).
- `./gradlew detekt` does not lint the Kotlin code inside `build-logic`, because it is a separate build.

## Result of the follow-up commit (2026-12-30)

- All four fixes done. `test`, `detekt`, `assembleDebug` and `compileTestKotlinIosSimulatorArm64` pass.
- The double-tap test failed before the guard and passes after it.
- iOS storage: two tests per store check the folder and the backup exclusion. NOT VERIFIED until the CI run.
- Ruling: the private-folder helper is copied in `core:database` and `feature:onboarding` - a shared home needs a new module or dependency - a later change could reach only one copy.
- NOT VERIFIED: taps on a device, the iOS observer guard.

## Review

Medium, one independent reviewer. No correctness defect. Fixed: missing RESOLVED markers, no test of the backup exclusion, a long line and import order in a test. Accepted: the copied helper. The Kotlin/Native cache key now hashes `build-logic/src` (approved).

## Feedback: deferred items before closing E01 (2026-12-30, approved by Gokmen)

- [x] Wipe the iOS API key after a reinstall (a marker in user defaults).
- [x] Start window follows light or dark; test for the loading state.
- [x] iOS Keychain accessibility test.
- [x] Composer restores an answer that fails twice.
- [x] Foreign key from a grade to its item; database version 3 (wipes local data).
- [x] Android lifecycle test; `kotlin-test-junit` added to the catalog for `androidApp` tests.
- [x] Database tests with the bundled driver on an emulator: managed device and `android-device` CI job.

Results: `detekt`, `test`, `assembleDebug` and the iOS test compile pass. The device test passed 12 of 12 on a local API 34 emulator. NOT VERIFIED: iOS tests, the `android-device` job and its managed device.

Review: one independent reviewer. Fixed: the loading test exercised the theme state, not the onboarding state. Noted: the reinstall wipe also clears a key once on an install made before this change.

## Code Review

### 2026-12-30

**Code review complete.** 3 `decision-needed`, 11 `patch`, 1 `defer`, 6 rejected.

High review of `6681595..28f89c9` (50 files). `test`, `detekt`, `assembleDebug` and the iOS test compile pass locally. iOS tests and the `android-device` job have not run.

- [x] [Review][Decision] The start window ignores the in-app theme choice — chosen: set the app night mode from the stored choice (Android 12+).
- [x] [Review][Decision] `privateDirectory()` is identical in `DatabaseModule.ios.kt` and `SettingsModule.ios.kt` — chosen: keep both; look at a shared home when a third user appears.
- [x] [Review][Decision] The `android-device` job is a required check after its first green run (Gokmen sets it on GitHub).
- [x] [Review][Patch] `deferred-work.md` says the iOS storage move is verified by CI, but CI has not run [_bmad-output/initiative-deutsch-quest-v1/deferred-work.md:4]
- [x] [Review][Patch] AD-15, the CI bullet and the README do not mention the `android-device` job or its command [_bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md:215]
- [x] [Review][Patch] No test covers the tap guard on New topic, Other exercise and Check key [shared/src/commonTest/kotlin/com/gokova/deutschquest/navigation/AppNavHostContract.kt:673]
- [x] [Review][Patch] No test shows that a successful resend leaves the composer empty [feature/practice/src/commonTest/kotlin/com/gokova/deutschquest/feature/practice/presentation/SessionContentContract.kt:418]
- [x] [Review][Patch] Nothing ties the start window colour to `surfaceBase`; the test compares its own literals [androidApp/src/test/kotlin/com/gokova/deutschquest/StartWindowThemeTest.kt:19]
- [x] [Review][Patch] No recorded step turns iOS backup on at the first version tag; AD-12 names only Android [_bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md:193]
- [x] [Review][Patch] `AGENTS.md` and README do not mention `build-logic` or its plugins [AGENTS.md:45]
- [x] [Review][Patch] Two new test lines exceed 100 characters [core/database/src/iosTest/kotlin/com/gokova/deutschquest/core/database/IosDatabaseModuleTest.kt:81, feature/onboarding/src/iosTest/kotlin/com/gokova/deutschquest/feature/onboarding/di/IosSettingsModuleTest.kt:65]
- [x] [Review][Patch] This plan still calls the cache key open and lists done items under "Stays deferred" [this file]
- [x] [Review][Patch] The speed-up plan has the "Commit 2 PR run" row twice [_bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/tickets/story-speed-up-the-ios-pipeline-plan.md:107]
- [x] [Review][Patch] `LEFT JOIN` and `IS NULL` ordering are unreachable with the new foreign key [core/database/src/commonMain/kotlin/com/gokova/deutschquest/core/database/dao/GradedAnswerDao.kt:15]
- [x] [Review][Defer] `detekt` does not lint test source sets [build-logic/src/main/kotlin/com/gokova/deutschquest/buildlogic/DetektPlugin.kt:19] — deferred: same source list as before this branch

Rejected:
- No version 2 to 3 upgrade test: the destructive fallback is intended before v1, and the spine puts the migration test at v1.
- `ci.yml` and `src/` changed against the ticket boundaries: the approved follow-up commit, not the build-logic commit.
- Duplicate keys in `version.properties` now resolve to the last one: the file has no duplicate key.
- `?: Level.A1` fallback in `SessionMappers.kt` is dead: a map lookup needs a value for the type.
- One-time API key wipe on installs from before this change: already recorded above.
- `build-logic` is not linted: already recorded under Risks.

Fix pass: all patches applied. The gap sweep added two, both fixed: an app root background (the window colour goes stale after a theme change) and a test for going back to the System theme.

### 2026-12-30 (branch review 66815958..0537d663)

**Code review complete.** 0 `decision-needed`, 1 `patch`, 0 `defer`, 0 rejected.

Medium review of `66815958..0537d663` (58 files across 18 clusters, 5 parallel `two-pass` subagents). No builds or checks ran during this no-code review; `ios` CI job and `android-device` KVM job remain unverified on Windows.

- [x] [Review][Patch] `aSecondTapWhileTheScreenChanges_isIgnored` does not verify `onCheckKey` is guarded [shared/src/commonTest/kotlin/com/gokova/deutschquest/navigation/AppNavHostContract.kt:672]

Rejected: none.
