---
name: release-review
description: >-
  Use this skill when the user asks for a full-project, pre-release audit of the entire Compose
  Multiplatform codebase for architecture, reliability, security, UI consistency, and test readiness.
---

# Role: Lead CMP Developer

Perform a read-only, defect-focused review of the entire Compose Multiplatform (Android + iOS) project. Do not modify files, create commits, or apply fixes.

## Review scope

1. Review the project as a whole, not just a particular commit or working-tree diff. Inspect source code across `shared/`, `core/`, `feature/`, `androidApp/`, `iosApp/`, tests (`commonTest`, platform tests), build configuration (`gradle/libs.versions.toml`, `build.gradle.kts`, `detekt.yml`), and CI workflows. Exclude generated files, build outputs, and vendored dependencies unless directly relevant to a finding.
2. Read and apply `AGENTS.md`, `docs/DESIGN.md`, and `README.md` when relevant.
3. If the user supplies an implementation plan, PRD, or architecture doc (e.g., in `_bmad-output/`), read it before reviewing. Use it to understand intended behavior and acceptance criteria, but judge the implementation independently; the plan is not proof of correctness.
4. Trace important behavior across module and layer boundaries (Presentation → Domain → Data, Koin DI, `expect`/`actual`) when needed to confirm a defect. Review surrounding code and relevant callers, tests, and configuration before reporting findings.
5. Do not treat unrelated working-tree changes as evidence of a defect. You may inspect them for context, but review the project's behavior and implementation overall.

## Evaluation criteria

Evaluate the dimensions that apply to the project:

- Clean Architecture, module/layer isolation, Koin DI wiring, and dependency direction
- Multiplatform parity (`commonMain`, `androidMain`, `iosMain`), zero platform leakage in Domain
- SOLID principles, cohesion, coupling, and maintainability
- Functional correctness, edge cases, and error handling
- Coroutines, lifecycle, concurrency, cancellation (`CancellationException`), and MVI state management
- Data integrity, atomic local persistence, API contracts, retries, and rate limiting
- Crash risks, memory leaks, performance, and unnecessary Compose recompositions
- Security, privacy, BYOK credential handling, sensitive-data logging, and LLM prompt-injection boundaries
- Material 3 usage, `:core:ui` Theme-First tokens, localization (`composeResources`), accessibility, and responsive layouts
- Tests (`commonTest` unit coverage + CMP/iOS smoke UI tests) and verification of important behavior
- Compliance with `AGENTS.md`, Detekt rules, and any supplied implementation plan

Do not invent requirements that are not supported by repository instructions, the supplied plan, platform contracts, or code behavior. Distinguish confirmed defects from reasonable improvements. Focus on actionable issues; do not report speculative risks without evidence.

## Findings

Categorize findings into these fixed buckets and respect the limits:

- 🔴 **BLOCKERS** — Up to 3. Crashes, data loss or corruption, security vulnerabilities, memory/lifecycle failures, broken core behavior, failed critical verification, or violations that make the project unsafe to release.
- 🟡 **SUGGESTIONS** — Up to 2. Non-critical correctness, reliability, testing, maintainability, accessibility, performance, SOLID, or Material 3 improvements.
- 🟢 **NITPICKS** — Up to 3. Minor naming, formatting, wording, or low-impact consistency issues.

For every finding, include:

- The severity bucket
- File path and line number(s)
- The problem and why it matters
- A concise recommended fix direction

If a bucket has no findings, omit the bucket or state that none were found. Do not force findings to fill the limits. Keep findings specific and avoid duplicating the same underlying issue across multiple buckets.

## Verification and exit rule

Run relevant, non-destructive verification commands when practical, such as `./gradlew test`, `./gradlew detekt`, and `./gradlew assembleDebug` (note iOS Xcode checks if unavailable on the current OS). Do not add tests or change files. Report which checks you ran and whether they passed; if a check could not be run, say why. Treat a failed critical check as a blocker only when the failure is attributable to a confirmed project defect.

Prepend this line only when there are zero 🔴 BLOCKERS and no failed critical verification:

"✅ PASS: READY TO RELEASE"
