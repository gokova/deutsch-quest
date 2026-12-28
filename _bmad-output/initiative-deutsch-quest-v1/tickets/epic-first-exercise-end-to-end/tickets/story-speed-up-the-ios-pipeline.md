---
id: 5
type: story
title: "Speed up the iOS pipeline"
parent: epic-first-exercise-end-to-end
covers: [E01-REQ-58, E01-REQ-59, E01-REQ-60, E01-REQ-61, E01-REQ-62]
okrs: []
invariants: [INV-14]
context: [_bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md, _bmad-output/arch-deutsch-quest/story-contracts-ci-speed-and-build-logic.md]
after: [4]
refined: true
hitl: true
risk: medium
---

# Speed up the iOS pipeline

## Description

A PR waits about 44 minutes for its iOS job, against about 2 minutes for Android. This story measures where the time goes, caches the Kotlin/Native toolchain and tunes memory from the numbers, in one PR. The iOS job keeps running every check it runs today. The cause is not proven, so the first commit only measures: Gokmen pushes it and reads the run before the other steps start.

## Requirements

- **E01-REQ-60 — Runner facts:** WHEN the iOS job runs, the job shall log the runner's CPU count and memory.
- **E01-REQ-60 — Profile report:** WHEN the iOS job ends, passed or failed, the job shall upload a Gradle profile report as a workflow artifact.
- **E01-REQ-61 — Restore toolchain:** WHEN the iOS job starts, the job shall restore `~/.konan` from a cache whose key includes the Kotlin version from the catalog.
- **E01-REQ-61 — Save on main only:** The iOS job shall save the `~/.konan` cache only on main.
- **E01-REQ-61 — Cache missing:** IF no matching `~/.konan` cache exists, THEN the iOS job shall download the toolchain and continue.
- **E01-REQ-62 — Heap limits:** The combined Gradle and Kotlin daemon heap limits on the macOS job shall stay below the runner's logged memory.
- **E01-REQ-62 — Parallel settings:** WHERE the profile report shows a gain, the macOS job shall set its own parallel or worker limits.
- **E01-REQ-58 — Warm PR time:** WHILE the macOS caches are warm, the iOS job of a PR run shall finish in 25 minutes or less.
- **E01-REQ-59 — Main and cold time:** The iOS job on main or with a cold cache shall finish in 40 minutes or less.

## Invariants & Boundaries

- Binding invariants: `INV-14` (CI stays green).
- Must not change: the iOS job runs on every PR and push and stays a required check (AD-15).
- Must not change: `iosSimulatorArm64Test`, the Shared framework link and the `xcodebuild` build of `iosApp` all run on PRs.
- Must not change: the Android job, `guardrail.yml`, the test sources, and all tool and library versions (AD-17).
- Must not change: no build feature that alters the build output is turned on.
- Stop and ask Gokmen if the times cannot be met within these limits.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| E01-REQ-60 | One passing and one failing iOS run | CPU and memory in the log; profile report attached to both runs | CI run |
| E01-REQ-61 | First main run after the merge, then a PR run | Main saves the toolchain cache; the PR restores it and saves none | CI log; cache list |
| E01-REQ-61 | PR run before any toolchain cache exists | Toolchain downloads; the job continues | CI log of this story's PR |
| E01-REQ-62 | Heap limits against the logged memory | Combined limits are below the runner's memory | CI log; review |
| E01-REQ-58 | After a main run has saved the caches, a run on a branch with a small code change | iOS job finishes in 25 minutes or less; target 20 | CI run time |
| E01-REQ-59 | This story's PR run and the main run after the merge | iOS job finishes in 40 minutes or less in both | CI run time |

Verify: compare the iOS job times on GitHub before and after; the plan file lists cold and warm times, what each change gained and what is still slow.

## References

- parent — _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/epic-first-exercise-end-to-end.md, section Requirements
- architecture — _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md (AD-15, AD-17, AD-28)
- architecture — _bmad-output/arch-deutsch-quest/story-contracts-ci-speed-and-build-logic.md, section Story 1.5

## Notes

- Person step: Gokmen pushes the measuring commit, reads the run, then approves the next steps.
- Decision (2026-12-28): The times count the iOS job from start to finish, without the wait for a free macOS runner, which the repo cannot control.
- Decision (2026-12-28): "About 20 minutes" is the target and 25 minutes the pass limit, from AD-28's "over 25 minutes is a defect".
- Decision (2026-12-28): Only main saves the caches, so the warm PR time is checked after the merge, and the story stays in review until then. Story 6's PR is a poor check, because it changes every build file.
- Decision (2026-12-28): Gokmen approved this story with the three points above.
- Baseline: iOS job 43 min 36 s in run #16, of which 38 min 24 s is the simulator tests and framework link step.
- Early result: PR run #19 started after main saved a fresh macOS Gradle cache, and the same step still took 43 min 2 s before it failed. A fresh Gradle cache alone did not shorten it.
- Finding (2026-12-28, from the #18 and #19 `ios-reports` artifacts): The two failures have different causes.
  - Run #19 failed deterministically: `anEditedUnstoredAnswer_survivesRecreation` uses `StateRestorationTester.emulateSaveAndRestore()`, whose iOS implementation (`platformEncodeDecode` in `StateRestorationTester.skiko.kt`) throws `NotImplementedError`. The test can never pass on iOS. This is a test fix in story 4's branch, not a pipeline problem.
  - Run #18 failed by stall: `choiceChip_exposesSelectedState_forTheActivePickOnly`, the first Compose UI test in `core:ui`, hung in `setContent` > `waitForIdle` (`ComposeTimeoutException`) and took 272 s; the other five tests in that suite then passed in milliseconds. Cause not proven. Suspects: runner CPU starvation (3 CPUs, "number of threads 4 is more than the number of processors 3", jobs of 33 to 46 min) or cold first-render initialisation in the simulator. The runner facts and profile report from E01-REQ-60 should show whether the runner was starved.
  - Pass/fail flips with no code change point to the runner, not to the code. Retrying is not a fix: `ci-retry-ios.yml` reruns only runner-allocation failures.
- Open question: whether to cap the Gradle worker count to the runner's CPUs and whether to make a stalled first Compose test fail fast. Test sources must not change in this story, so a warm-up test or a per-test timeout would be a separate small story.
