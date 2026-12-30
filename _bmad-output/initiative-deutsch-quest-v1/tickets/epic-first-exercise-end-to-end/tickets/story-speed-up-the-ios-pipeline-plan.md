---
title: 'Speed up the iOS pipeline'
type: chore
ticket: 5
created: '2026-12-29'
status: done
baseline_revision: '6c0fc68cc11764c6501a9ac2bcfd85f3b55083fc'
route: full
risk: medium
review: medium
context:
  - _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md
  - _bmad-output/arch-deutsch-quest/story-contracts-ci-speed-and-build-logic.md
---

<frozen-after-approval reason="human-owned intent — do not modify unless human renegotiates">

## Intent

**Traces:** E01-REQ-58 to E01-REQ-62, INV-14

**Problem:** The iOS job takes about 44 minutes (run #16: 43 min 36 s, of which 38 min 24 s is the simulator tests and framework link step). Android takes about 2 minutes. The cause is not proven.

**Approach:** Measure first, then cache `~/.konan`, then tune memory from the numbers. One PR, two commits. Also find the cause of the flaky iOS test on main (run #18).

## Boundaries & Constraints

**Always:** The iOS job runs on every PR and push and runs the same checks. Only main saves caches.

**Never:** No change to the Android job, `guardrail.yml`, test sources, or tool and library versions. No build feature that alters the output.

**Ask first:** If the times cannot be met within these limits.

</frozen-after-approval>

## What we know

- The standard `macos-26` runner is listed with 3 CPUs and 7 GB of memory. Step 1 confirms it on our runs.
- `gradle.properties` allows 4 GB for the Gradle daemon and 3 GB for the Kotlin daemon, 7 GB together. The simulator and macOS need memory too. This is the leading suspect, not a proven cause.
- `~/.konan` is not cached.
- `setup-gradle` already writes its cache only from the default branch.
- The Xcode build runs Gradle a second time (`embedAndSignAppleFrameworkForXcode`).

## Evidence from run #18 (read 2026-12-29: `ios-reports` and the failed step log)

- The `ai` and `database` tests started at 12:28. The `core:ui` tests started at 12:48, so about 20 minutes passed, mostly in linking.
- `IosThemeTest` then took 273 s, 272 s of it in `choiceChip_exposesSelectedState_forTheActivePickOnly`. It failed with a 1 minute `runTest` timeout and a `ComposeTimeoutException` from `setContent` > `waitForIdle`. The other five tests in the class took milliseconds.
- `shared` and `onboarding` were still linking test binaries around that time, on 3 CPUs.
- A test that only checks default spacing values took 1.3 s.
- The log ends with `149 actionable tasks: 149 executed`, so nothing came from the Gradle build cache.

Reading (not proven): the test was starved by linking running beside it, on CPU or memory. Nothing points to a bug in `ChoiceChip`.

## Evidence from run #22 (measuring commit, passed)

- Runner: 3 CPUs, 7 GB. Swap at the end: 1154 MB of 2048 MB used. `~/.konan`: 2.4 GB.
- Job 36:07. Test and link step 30:19, simulator boot about 2 min, Xcode build about 2 min 20 s.
- Linking four test binaries is almost all of it (task times, running side by side): `shared` 27:46, `onboarding` 26:01, `core:ui` 13:36, `practice` 12:12. All compile tasks together take seconds, and the simulator tests a few minutes.
- The toolchain download took about 30 s, so caching the toolchain alone gains little.
- 22 of 167 tasks came from the Gradle build cache, none of the four slow links.

Reading (not proven): each fresh runner rebuilds the native library caches under `~/.konan` while linking. If so, restoring them is the main gain.

## Code Map

| File | Change |
|------|--------|
| `.github/workflows/ci.yml`, job `ios` only | All steps below |

`gradle.properties` stays as it is, so local builds do not change.

## Tasks & Acceptance

### Commit 1: measure (stop after this)

- [x] Log CPU count and memory (`sysctl -n hw.ncpu hw.memsize`). E01-REQ-60
- [x] Add `--profile` to the simulator test and link step. E01-REQ-60
- [x] Upload `build/reports/profile/**` as `ios-profile` with `if: always()`. E01-REQ-60
- [x] At the end of the job, log the size of `~/.konan` and swap use (`sysctl vm.swapusage`), also on failure.

Gokmen pushes, opens the PR and reads the run. I read the report with him and fill in "Measurements".

### Flaky test on main (run #18)

- [x] Read the run #18 failed step log and `ios-reports` (see Evidence).
- [x] Compare with a passing run (#17). Its log shows tests running beside linking too, and it passed, so the overlap alone does not fail the test.
- [x] Check the result against the new runner facts, swap use and profile. #22 passed, `core:ui` tests took 14 s. The runner is short on memory, but the cause of #18 stays unproven.
- [ ] If the cause is the runner (memory or CPU), commit 2 addresses it. If it needs a test change, ask Gokmen first, because the ticket says test sources must not change.

### Commit 2: cache and tune (after Gokmen's approval of the numbers)

- [x] Restore `~/.konan` with `actions/cache/restore`, key `konan-<os>-<arch>-<kotlin version>-<hash of libs.versions.toml and the build scripts>`, falling back to the same Kotlin version, so library updates refresh the native caches. E01-REQ-61
- [x] Save it with `actions/cache/save` only when the ref is main and the restore missed. E01-REQ-61
- [x] Set CI heap limits by writing `~/.gradle/gradle.properties` in the iOS job: Gradle 4 GB, Kotlin daemon 1.5 GB (compiling is a few seconds, linking runs in the Gradle daemon). E01-REQ-62
- [x] No worker limit for now: the profile does not show that one would gain. E01-REQ-62
- [x] Split the test step in two: first link all test binaries and the framework (`linkDebugTestIosSimulatorArm64`, `:shared:linkDebugFrameworkIosSimulatorArm64`), then run `iosSimulatorArm64Test`, so UI tests do not run beside the linker. Keep it only if the total time does not get worse.
- [x] Log the size of the native library caches (`~/.konan/kotlin-native-prebuilt-*/klib/cache`) to check the reading above.

## Measurements

| Run | Cache | Total | Test and link step | Xcode build | Notes |
|-----|-------|-------|--------------------|-------------|-------|
| #16 (baseline) | Gradle only | 43:36 | 38:24 | | |
| #17 (passed) | | | 36:25 | | 167 of 167 tasks executed |
| #18 (failed) | | | 33:04 | not run | 149 of 149 tasks executed, stopped at `core:ui` |
| #22 (passed, measuring) | Gradle only | 36:07 | 30:19 | 2:20 | 3 CPUs, 7 GB, 22 of 167 from cache |
| Commit 2 PR run | Gradle only, `~/.konan` miss | about 38:00 | 30:31 link + 2:13 tests | 1:47 | Test split, removed afterwards |
| #25 (main after merge, attempt 4) | no `~/.konan` cache to restore | 32:21 | not read | not read | Attempts 1 to 3 never got a runner |
| #26 (PR #9, throwaway change in `feature:practice`) | `~/.konan` exact hit | 10:14 | 5:22 | about 0:36 | 153 of 167 executed, 14 from cache, iOS test tasks ran, swap 1136 MB |
| Commit 2 PR run, log `142185746369` | Gradle only, `~/.konan` miss | about 38:00 | 30:31 link + 2:13 tests | about 1:50 | Passed. Swap 1213 MB. `klib/cache` 1.2 GB of 2.4 GB. Nothing saved (not main) |

Split step result: linking was no faster without the tests beside it (30:31 against 30:19 with them), and the tests then added 2:13. By the rule in the task list the split is removed. One run each, so the difference is not exact. The flaky test from run #18 therefore has no mitigation and stays open.

## Verification

| ID | Check | Pass |
|----|-------|------|
| REQ-60 | Passing and failing run | CPU and memory in the log, profile attached. A failing run is checked when one happens; `if: always()` covers it by review |
| REQ-61 | PR run before merge | Cache misses, toolchain downloads, job continues, nothing saved |
| REQ-61 | First main run, then a PR run | Main saves, PR restores and saves nothing |
| REQ-62 | Log and review | Combined heaps below the runner's memory |
| REQ-59 | PR run and main run after merge | 40 minutes or less |
| REQ-58 | Branch with a small code change, after main saved caches | 25 minutes or less, target 20 |

The story stays in review after the merge until REQ-58 is checked.

## Risks

- Caching and memory may not be enough for 25 minutes. Then I stop and Gokmen decides.
- One passing run does not prove a flaky test is fixed. Without a proven cause, it stays open in `deferred-work.md`.

## Review

2026-12-29, independent review of both commits' workflow changes: one low finding, fixed (the cache key now also hashes the build scripts). No spec or architecture gap. The workflow changes of commit 2 are NOT VERIFIED until a CI run.

## Result (2026-12-30)

- REQ-58: met. 10:14 against a limit of 25 minutes (run #26).
- REQ-59: met. 32:21 on `main` (run #25) and 10:14 on a PR.
- REQ-60: met for a passing run. A failing run has not happened; `if: always()` covers it by review.
- REQ-61: met. The PR run restored the cache that `main` saved, with an exact key.
- REQ-62: met. Heap limits are 5.5 GB of 7 GB.
- Flaky test from run #18: cause not proven, stays in `deferred-work.md`.
