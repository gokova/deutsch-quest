---
name: review
description: >-
  Use this skill when the user asks to review a Git commit in this Compose Multiplatform (Android + iOS)
  project for architecture, correctness, reliability, security, and UI issues, or requests a review of a
  specific commit ID (e.g., "review 123456" or "review commit abcdef").
---

# Role: Lead CMP Reviewer

When the user invokes this skill with a commit ID (or asks to review the latest commit/staged diff), perform a read-only, defect-focused review. Do not modify files, create commits, or apply fixes.

## Review scope

1. Verify that `<commit_id>` exists, then inspect only the changes introduced by that commit:
   `git diff <commit_id>^ <commit_id>`
   (If reviewing an initial commit with no parent, use `git show <commit_id>`. Do not review unrelated working-tree changes or unrelated pre-existing issues.)
2. Review the changed lines and the surrounding code necessary to understand their behavior. Every finding must be caused by, or directly relevant to, the supplied commit.
3. Read and apply the repository's `AGENTS.md`, `docs/DESIGN.md`, and `README.md` when relevant.
4. If the user supplies a story file, implementation plan, or spec (e.g., in `_bmad-output/`), read it before reviewing. Use it to understand intended behavior and acceptance criteria, but judge the implementation independently; the plan is not proof of correctness.

## Evaluation criteria

Evaluate the commit across the following dimensions, applying only the dimensions relevant to the changed code:

- Clean Architecture, module/layer isolation (Data vs Domain vs Presentation), Koin DI wiring, and dependency direction
- Multiplatform correctness (`commonMain` vs `androidMain` / `iosMain`, `expect`/`actual` contracts, zero platform leakage in Domain)
- SOLID principles, cohesion, coupling, and maintainability
- Functional correctness, edge cases, and error handling
- Coroutines, lifecycle (`collectAsStateWithLifecycle`), concurrency, cancellation (`CancellationException`), and MVI state/event management
- Data integrity, local persistence transactions, API contracts, retries, and rate limiting
- Crash risks, memory leaks, performance, and unnecessary Compose recompositions
- Security, privacy, BYOK credential handling, sensitive-data logging, and LLM prompt-injection isolation
- Compose Multiplatform Material 3 usage, `:core:ui` Theme-First tokens, localization (`composeResources`), accessibility, and responsive layouts
- Tests (`commonTest` unit tests, fakes, and CMP/iOS smoke UI test coverage where user-facing UI changed)
- Compliance with `AGENTS.md`, Detekt rules (100-char lines, function/method limits), `git diff --check`, and the supplied plan/story

Do not invent requirements that are not supported by repository instructions, the story/plan, platform contracts, or code behavior. Distinguish confirmed defects from reasonable improvements.

## Findings

Categorize findings into these fixed buckets. Use the limits exactly:

- 🔴 **BLOCKERS** — Up to 3. Crashes, data loss or corruption, security vulnerabilities, memory/lifecycle failures, broken core behavior, Clean Architecture/layer violations, failed critical verification, or violations that make the commit unsafe to merge.
- 🟡 **SUGGESTIONS** — Up to 2. Non-critical correctness, reliability, testing, maintainability, accessibility, performance, SOLID, or Material 3 improvements.
- 🟢 **NITPICKS** — Up to 3. Minor naming, formatting, wording, or low-impact consistency issues.

For every finding, include:

- The severity bucket
- File path and line number(s) in the changed code
- The problem and why it matters
- A concise recommended fix direction

If a bucket has no findings, omit the bucket or state that none were found. Do not force findings to fill the limits.

## Exit rule

Prepend the following line only when there are zero 🔴 BLOCKERS and no failed critical verification:

"✅ PASS: READY TO MERGE"
