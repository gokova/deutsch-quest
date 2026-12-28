---
title: "Story contracts: iOS CI speed and build-logic plugins"
for: Sofia (product owner), to turn into two stories under E01
decided: "2026-12-28, with Gokmen"
governs: AD-15 (unchanged), AD-28, AD-29 in arch-spine-deutsch-quest.md
---

# Story contracts: iOS CI speed and build-logic plugins

Two stories, in this order. Each story is one PR. Gokmen pushes; agents never push.

## Story 1.5 — iOS CI speed (`.github/workflows/ci.yml`, `gradle.properties`)

**Goal.** A PR run of `ci.yml` finishes in about 20 minutes with a warm cache. A run on `main` or with a cold cache finishes in 35 to 40 minutes. Today it takes 43 to 49 minutes (runs #13, #16), against 2 to 3 minutes for Android.

**Must do, in this order inside the one PR**
1. **Measure.** On the iOS job, log runner CPU count and RAM, and upload a Gradle `--profile` report as a workflow artifact on every run (not only on failure). Gokmen pushes this commit and reads the run before step 2.
2. **Cache the Kotlin/Native toolchain.** Restore and save `~/.konan`, with a key that includes the Kotlin version from the catalog. Only `main` saves it; PRs only restore.
3. **Tune from the numbers.** Gradle and Kotlin daemon heap sizes on the macOS job must fit the runner's RAM with headroom (today 4 GB + 3 GB). Add parallel or worker limits for the macOS job only if the profile shows it helps.
4. **Report the result** in the story's plan file: before and after times for cold and warm runs, what each change gave, and anything still slow.

**Done when.** A warm PR run is about 20 minutes or less, a cold or `main` run is 40 minutes or less, both CI jobs are green, and the plan file records the numbers.

**Must not change**
- AD-15: the iOS job runs on every PR and push and stays a required check. Do not skip it by path, do not make it `main`-only, and do not move the simulator tests or the `xcodebuild` app build out of PR runs.
- What the iOS job proves: `iosSimulatorArm64Test`, the Shared framework link, and the `xcodebuild` build of `iosApp` (iOS 16.0 target) all keep running.
- The Android job (Linux), `guardrail.yml`, and the test sources.
- Kotlin, Compose Multiplatform and library versions (AD-17). No new libraries.
- Do not turn on build features that change build output.

**Stop and ask Gokmen if** the targets cannot be met without weakening AD-15 or changing what the iOS job runs.

## Story 1.6 — build-logic convention plugins (`build-logic/`, root and module `build.gradle.kts`)

**Goal.** One place for the shared module setup and for reading `version.properties`, with no `subprojects {}` in the root build.

**Must do**
1. Add `build-logic` as an included build declared in `pluginManagement`, with binary `Plugin<Project>` classes under the `deutschquest.` id prefix. Plugin artifacts come from the version catalog.
2. Add these plugins:
   - `deutschquest.kmp.library`: Kotlin Multiplatform plus the AGP library plugin for KMP (`com.android.kotlin.multiplatform.library`), the `iosArm64` and `iosSimulatorArm64` targets, `compileSdk` and `minSdk` from the catalog, JVM 11, the host test, `namespace` derived from the module path, and a `test` task that depends on the Android host test.
   - `deutschquest.kmp.compose`: the Compose Multiplatform and Compose compiler plugins.
   - `deutschquest.detekt`: today's root `subprojects {}` setup (config file, source folders, JVM target, compose rules). `androidApp` applies it directly.
3. Move the `version.properties` parsing into one reader in `build-logic`, and make `androidApp` and `feature:onboarding` use it. Move the `generateAppVersion` task class there too.
4. Convert all 8 KMP modules (`core:ai`, `core:database`, `core:model`, `core:security`, `core:ui`, `feature:onboarding`, `feature:practice`, `shared`) and `androidApp`. Remove the `subprojects {}` blocks and the aggregate `test` hack from the root `build.gradle.kts`.
5. Leave AGP 9 KMP-library DSL that a plugin class cannot reach (for example the `android { ... }` block extras such as `androidResources` and the device test builder in `shared`) in the module script.
6. Run the flag `org.gradle.unsafe.isolated-projects=true` once, record the outcome in the plan file, and revert it. Fix nothing for it.

**Done when.** `./gradlew test`, `./gradlew detekt` and `./gradlew assembleDebug` pass; `iosSimulatorArm64Test` and the `:shared` framework link still work (checked by the CI iOS job); no module script repeats the target setup; there is one `version.properties` reader.

**Must not change**
- Output: every module's `namespace`, the `packageOfResClass` of the generated resources, the app's `versionName` (0.2.0) and `versionCode`, and the generated `AppVersion` content.
- Command names CI relies on: `test`, `detekt`, `assembleDebug`, `iosSimulatorArm64Test`, `:shared:linkDebugFrameworkIosSimulatorArm64`.
- Detekt behaviour: same config file, same 100-character limit, same rules, no new suppressions.
- Versions of Kotlin, AGP, Compose and libraries (AD-17), the module list and module dependencies, and any source code under `src/`.
- Do not add `subprojects {}` / `allprojects {}`, cross-project lookups, or dependencies inside a plugin that a module should declare.
- No new third-party libraries. The new catalog entries are only the Gradle plugin artifacts that `build-logic` compiles against.

**Order note.** Story 1.6 changes the same Gradle files as Story 1.5's memory settings. Merge 1.5 first. Story 1.6's `build-logic` change must not alter `ci.yml`.
