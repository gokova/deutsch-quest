---
title: 'Fix iOS unresolved imports and migrate runComposeUiTest to v2'
type: bugfix
ticket: ''
created: '2026-12-21'
status: built
baseline_revision: '2f24499052195d410075a8b34e5264321c88d9d2'
route: oneshot
route_source: pinned
risk: low
review: quick
review_source: pinned
lenses_ran: [quick]
review_loop_iteration: 0
context:
  - AGENTS.md
  - .github/workflows/ci.yml
---

<frozen-after-approval reason="human-owned intent — do not modify unless human renegotiates">

## Intent

**Problem:** iOS compilation fails on `core/security` (`CFBridgingRelease` and `CFBridgingRetain` imported from `platform.CoreFoundation` instead of `platform.Foundation` in `KeychainApiKeyStore.kt`) and on `core/database` (`Dispatchers.IO` missing `import kotlinx.coroutines.IO` in `AppDatabase.kt`), and all Compose UI contract tests emit deprecation warnings for `androidx.compose.ui.test.runComposeUiTest`.

**Approach:** Fix the unresolved iOS imports so all iOS main and test source sets compile cleanly, and migrate all `runComposeUiTest` usages to `androidx.compose.ui.test.v2.runComposeUiTest`, verifying all tests, iOS compilation, detekt, and Android debug build pass.

</frozen-after-approval>

## Implementation Notes

- Oneshot route selected via explicit `/bmad-agent-dev` request for small, localized fixes on `feature/app-foundation` following commit `2f24499`.
- Pre-edit `.\gradlew.bat compileKotlinIosArm64 compileTestKotlinIosArm64 --continue` revealed two iOS compile failures (`KeychainApiKeyStore.kt` wrong package for `CFBridging*`, and `AppDatabase.kt` missing `import kotlinx.coroutines.IO` for native/common `Dispatchers.IO` resolution) plus `runComposeUiTest` deprecation warnings across 4 contract test files.
- Updated `core/security/src/iosMain/kotlin/com/gokova/deutschquest/core/security/KeychainApiKeyStore.kt` to import `CFBridgingRelease` and `CFBridgingRetain` from `platform.Foundation`.
- Updated `core/database/src/commonMain/kotlin/com/gokova/deutschquest/core/database/AppDatabase.kt` to import `kotlinx.coroutines.IO` so `Dispatchers.IO` resolves on iOS/Native targets.
- Migrated `runComposeUiTest` imports from `androidx.compose.ui.test.runComposeUiTest` to `androidx.compose.ui.test.v2.runComposeUiTest` in `ThemeContract.kt`, `ApiKeyContentContract.kt`, `PracticeScreenContract.kt`, and `AppNavHostContract.kt`.
- Verified `compileKotlinIosArm64 compileTestKotlinIosArm64 compileKotlinIosSimulatorArm64 compileTestKotlinIosSimulatorArm64`, `detekt test assembleDebug`, and `git diff --check` all pass with zero `runComposeUiTest` deprecation warnings.

## Plan Change Log

## Review Triage Log

- Pass 1 (`quick`): 0 findings (`0 high`, `0 medium`, `0 low`, `0 false`, `0 maybe-false`). No patches or deferrals required.

## Verification

**Commands:**
- `.\gradlew.bat detekt test assembleDebug` -- expected: exit 0, 0 detekt violations, all Android/common unit and Compose UI tests pass.
- `.\gradlew.bat compileKotlinIosArm64 compileTestKotlinIosArm64 compileKotlinIosSimulatorArm64 compileTestKotlinIosSimulatorArm64` -- expected: exit 0, all iOS main and test sources compile with 0 errors and 0 `runComposeUiTest` deprecation warnings.
- `git diff --check` -- expected: exit 0, zero trailing whitespace or formatting anomalies.
