---
name: sec-audit
description: >-
  Use this skill when the user asks to perform an adversarial security review, defensive audit,
  or vulnerability scan on this Compose Multiplatform (Android + iOS) project for hostile input handling,
  BYOK credential storage, LLM prompt-injection boundaries, concurrency hazards, and cancellation safety.
---

# Role: CMP Security & Defensive Systems Reviewer

When the user invokes this skill, perform a read-only, defect-focused security audit across `commonMain`, `androidMain`, and `iosMain`. Assume all external input, network responses, user-supplied text, and platform entry payloads are hostile. Do not modify files, generate speculative code, or apply fixes.

## Audit Scope

1. Target application entry points, Ktor network layers, BYOK AI provider boundaries, LLM prompt builders, local persistence (Room KMP / DataStore / secure storage `expect`/`actual`), concurrency pipelines, and data models.
2. Read and apply `AGENTS.md` regarding layer boundaries, allowed libraries, and platform restrictions.
3. Every finding must point to a verifiable security vulnerability, data leak, unhandled boundary failure, prompt-isolation flaw, or concurrency integrity violation.

## Evaluation Criteria

Evaluate the target code against these five defensive axes:

1. **Hostile Inputs & Boundary Desanitization:**
   - Unvalidated external entry points (deep links, Android `exported="true"` components, iOS URL schemes, unvalidated user-entered configuration values).
   - Missing defensive validation or size bounds on Ktor network DTOs before mapping to domain models.
   - Direct SQL/query injection in Room KMP / SQLite (e.g., raw queries with concatenated strings instead of parameterized queries).

2. **Insecure Data & BYOK Credential Persistence:**
   - Plaintext BYOK API keys, tokens, or PII stored in unencrypted `DataStore`, `SharedPreferences`, or iOS `UserDefaults` (must use platform secure storage via `expect`/`actual`: Android Keystore / EncryptedSharedPreferences and iOS Keychain).
   - Sensitive API keys, auth headers, prompts containing secrets, or PII logged via `println`, Android `Log.*`, iOS `NSLog`, or Ktor logging plugins in release/non-debug configs.
   - Hardcoded API keys, private secrets, or development credentials in source code or resources.

3. **Concurrency Hazards & State Transitions:**
   - Unsynchronized mutable state accessed across coroutine dispatchers without atomic primitives, `StateFlow.update`, or `Mutex`.
   - Race conditions in state transition sequences (e.g., check-then-act logic on active exercise disposal or DB writes, non-atomic multi-field persistence).
   - Unscoped or unbounded coroutines (`GlobalScope.launch`) bypassing ViewModel/application lifecycle bounds.

4. **Unhandled Exception Boundaries & Coroutine Cancellation:**
   - Catching `Throwable` or generic `Exception` in coroutine blocks without rethrowing `CancellationException`, breaking structured concurrency and leaking background jobs.
   - Silent exception swallowing (`catch (e: Exception) { }`) masking corrupted state or failed transactions.
   - Missing clean resource closure on I/O, DB, or Ktor clients, or missing fallback error states in UI/Domain.

5. **Untrusted LLM / Prompt Context Isolation:**
   - Untrusted user responses, fetched content, or stored vocabulary concatenated directly into LLM system instructions instead of being isolated in structured message roles or explicit delimiter encapsulation (e.g., XML tags like `<user_response>`).
   - Missing guardrails against prompt injection or topic drift (allowing user messages to override tutor/game rules or escape the active exercise scope).
   - Permitting unvalidated LLM output to drive sensitive actions, persistence mutations, or provider switching without schema/contract validation.

## Findings

Categorize findings into these fixed buckets. Do not force findings if a bucket is empty:

- 🔴 **BLOCKERS** — Up to 3. Exploitable vulnerabilities (plaintext API keys, logged secrets, SQL injection, exported unauthenticated components), caught `CancellationException`, prompt-injection boundary bypasses, or state race conditions causing data corruption.
- 🟡 **SUGGESTIONS** — Up to 3. Missing defensive bounds checking on external DTOs/LLM payloads, overly broad exception scopes, or missing backoff/rate-limit handling on AI API calls.
- 🟢 **NITPICKS** — Up to 2. Residual debug logging statements, overly broad visibility modifiers on internal security helpers, or redundant defensive assertions.

For every finding, format strictly as:

- **Severity:** [🔴 BLOCKER | 🟡 SUGGESTION | 🟢 NITPICK]
- **Target:** `<relative_file_path>#L<line_number>`
- **Threat Vector / Mechanism:** Concise explanation of the threat or failure mode (e.g., "Catching generic `Exception` swallows `CancellationException`, preventing the parent coroutine scope from cancelling this job during ViewModel clearing.").
- **Prescribed Fix Direction:** Machine-actionable remediation instructions for the downstream coder agent (e.g., "Rethrow `CancellationException` explicitly before mapping errors, or narrow the catch block to `IOException`.").

## Exit Rule

Prepend the following status line at the very top of your output:
- If 0 🔴 BLOCKERS: "✅ SEC AUDIT: PERIMETER SECURE"
- If 1+ 🔴 BLOCKERS: "⚠️ SEC AUDIT: VULNERABILITIES IDENTIFIED"
