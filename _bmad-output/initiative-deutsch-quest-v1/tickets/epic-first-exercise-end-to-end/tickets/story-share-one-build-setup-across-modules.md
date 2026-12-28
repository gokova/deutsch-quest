---
id: 6
type: story
title: "Share one build setup across modules"
parent: epic-first-exercise-end-to-end
covers: [E01-REQ-63, E01-REQ-64, E01-REQ-65]
okrs: []
invariants: [INV-14]
context: [_bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md, _bmad-output/arch-deutsch-quest/story-contracts-ci-speed-and-build-logic.md]
after: [5]
refined: true
hitl: false
risk: medium
---

# Share one build setup across modules

## Description

Eight modules repeat the same Android and iOS setup, and two build files each parse `version.properties`. This story moves both into `build-logic`, an included build with three plugins: `deutschquest.kmp.library`, `deutschquest.kmp.compose` and `deutschquest.detekt`. The built app does not change.

## Requirements

- **E01-REQ-63 — Library plugin:** The `deutschquest.kmp.library` plugin shall set the iOS targets, SDK levels, JVM 11, host test, namespace and `test` task of each KMP module.
- **E01-REQ-63 — Compose plugin:** The `deutschquest.kmp.compose` plugin shall apply the Compose Multiplatform and Compose compiler plugins.
- **E01-REQ-63 — Detekt plugin:** The `deutschquest.detekt` plugin shall apply today's detekt config, source folders, JVM target and Compose rules.
- **E01-REQ-63 — All modules converted:** All 8 KMP modules shall apply `deutschquest.kmp.library` in place of their own copy of that setup.
- **E01-REQ-63 — App module:** The `androidApp` module shall apply `deutschquest.detekt`.
- **E01-REQ-64 — One reader:** The `androidApp` and `feature:onboarding` modules shall take the app version from the one `build-logic` reader.
- **E01-REQ-65 — Clean root:** The root build script shall contain no `subprojects {}` or `allprojects {}` block.
- **E01-REQ-65 — One test command:** WHEN `./gradlew test` runs, the build shall run the Android host tests of every module that has them.

## Invariants & Boundaries

- Binding invariants: `INV-14` (CI stays green).
- Must not change: every module's namespace, the generated resource packages, `versionName`, `versionCode` and the generated `AppVersion` content.
- Must not change: the commands `test`, `detekt`, `assembleDebug`, `iosSimulatorArm64Test` and `:shared:linkDebugFrameworkIosSimulatorArm64`.
- Must not change: detekt's rules and 100-character limit; no new suppressions.
- Must not change: `ci.yml`, code under `src/`, the module list, module dependencies, and tool and library versions (AD-17).
- Must not change: plugins add no dependency that a module should declare, and no new third-party library comes in.
- Module-only Android settings that a plugin cannot reach stay in the module script (AD-29).
- Project Isolation is out of scope: one try-run is recorded in the plan file and reverted.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| E01-REQ-63 | Read the 8 KMP module scripts | No script repeats the target, SDK or JVM setup | Review |
| E01-REQ-63 | Run `./gradlew detekt` with a temporary 101-character line | Detekt fails on that line, then passes once it is removed | Command run |
| E01-REQ-64 | Set a different version in `version.properties` and build, then restore it | The app version and the Settings version row both show it | Build output; app |
| E01-REQ-65 | Run `./gradlew test` before and after the change | Same number of tests, all passing | Test reports |
| Boundaries | Compare namespaces, resource packages and `AppVersion` before and after | No difference | Generated files |
| INV-14 | Open the PR | Android and iOS jobs both pass with `ci.yml` unchanged | CI run |

Verify: `./gradlew test detekt assembleDebug` passes, both CI jobs are green, and the installed app still shows version 0.2.0 in Settings.

## References

- parent — _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/epic-first-exercise-end-to-end.md, section Requirements
- architecture — _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md (AD-17, AD-29)
- architecture — _bmad-output/arch-deutsch-quest/story-contracts-ci-speed-and-build-logic.md, section Story 1.6

## Notes

- Decision (2026-12-28): Project Isolation stays out of scope (Winston and Gokmen, AD-29).
