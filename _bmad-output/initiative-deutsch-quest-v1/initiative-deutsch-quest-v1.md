---
type: initiative
title: "DeutschQuest v1"
okrs: [OKR-1, OKR-2, OKR-3, OKR-4, OKR-5, OKR-6, OKR-7, OKR-8, OKR-9]
sources:
  - _bmad-output/prd-deutsch-quest/prd-deutsch-quest.md
  - _bmad-output/brief-deutsch-quest/brief-deutsch-quest.md
  - _bmad-output/brief-deutsch-quest/sources-exercise-prompts.md
  - _bmad-output/brief-deutsch-quest/sources-initial-vision.md
companions:
  - _bmad-output/prd-deutsch-quest/prd-deutsch-quest.md
  - _bmad-output/ux-deutsch-quest/ux-system-deutsch-quest.md
  - docs/DESIGN.md
  - docs/EXPERIENCE.md
  - _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md
risk: high
---

# DeutschQuest v1

## Description

DeutschQuest v1 turns Gokmen's tested Gemini tutor prompts into a sideloaded Compose Multiplatform app (Android and iOS) with eight tap-to-start text exercises, saved words, an Android quick-quiz widget and progress signals, on the user's own Gemini key. Product scope, journeys, shared nouns and the epic map come from the [PRD v1.8.3](../prd-deutsch-quest/prd-deutsch-quest.md); screens and tokens from the [UX system](../ux-deutsch-quest/ux-system-deutsch-quest.md); modules and AD-1 to AD-20 from the [architecture spine v1.1.1](../arch-deutsch-quest/arch-spine-deutsch-quest.md).

## Outcome

Gokmen, and friends who build from the repo, practise German on the phone most days, reaching the first exercise question in 30 seconds or less (OKR-2 Good).

## OKRs

| ID | Measure | Baseline | Passable | Good | Excellent | How Measured | Owning Children |
| --- | --- | --- | --- | --- | --- | --- | --- |
| OKR-1 — Practice days | Days with ≥1 graded answer, per 30 days | not tracked | 15 | 22 | 27 | Session log, monthly | E01 (records), E02, E03; E06 shows |
| OKR-2 — Time to first question | Cold app start → first exercise question shown, incl. setup and AI reply (median); warm-open median shown beside it, not judged | n/a (desk only) | ≤45 s | ≤30 s | ≤15 s | Timestamps and open kind in session log | E01, E02; E06 shows |
| OKR-3 — Resumed sessions | Of sessions left before the end, the share later finished | n/a | 50% | 70% | 85% | Session log | E03; E06 shows |
| OKR-4 — Learned words | Words that reach "learned" per month (Android only in v1) | 0 | 30 | 60 | 100 | Word store | E04, E05, E06 |
| OKR-5 — Weak spots shrink | Mistakes in the top 3 categories per 100 graded answers, month 3 vs month 1, same level | n/a | −20% | −40% | −60% | Mistake tags | E02, E06 |
| OKR-6 — Feels confident | Self-rating 1–5, "understanding and speaking German feels easy" | not tracked | +0.5 in 3 months | +1 | +1.5 | Gokmen's own monthly note, no app feature | none (see Notes) |
| OKR-7 — Guardrail hold | Off-topic and injection attempts steered back, fixed test set | n/a | 28/30 | 30/30 | 60/60 incl. DE and TR attempts | Manual CI job with Gokmen's key as a GitHub secret, before each version tag on main and after each model change | E01, E02 |
| OKR-8 — Cost on a paid key | Estimated monthly spend if the same usage ran on a pay-per-use key | unknown | ≤10 € | ≤5 € | ≤3 € | Token counts in session log × published price | E01 (records); E06 shows |
| OKR-9 — Friend setup | Fresh install → first question with own key | n/a | ≤15 min | ≤10 min | ≤5 min | One timed run on a clean device | E01 |

Counter-metrics, the accuracy rules and the per-level counting rule stay in the PRD's [OKRs](../prd-deutsch-quest/prd-deutsch-quest.md#okrs) section.

## Capabilities

| ID | Capability / Workstream | Owning Children | OKRs Moved |
| --- | --- | --- | --- |
| CAP-1 — Key and settings | Onboarding, AI key setup and BYOK help, interface and tutor language, theme preference, Settings screen | E01 | OKR-9 |
| CAP-2 — Exercise sessions | Tap-to-configure setup, in-app answering, Tutor reply with grading, keep-practising choices | E01 (core + first exercise), E02 (other 7 exercises) | OKR-1, OKR-2, OKR-5 |
| CAP-3 — Tutor guardrails | Keeps the tutor on task; guardrail test set run before release | E01 (rules + test set), E02 (per-exercise cases) | OKR-7 |
| CAP-4 — Resume and history | Leave, resume, recent-session history, expiry | E03 | OKR-3, OKR-1 |
| CAP-5 — Word memory | Word candidates from sessions, auto-save on leaving the summary, normalize and merge | E04 | OKR-4 |
| CAP-6 — Quick quiz | Endless random quiz from saved words, "don't ask again" | E05 (Android widget); iOS widget in next version | OKR-4, OKR-1 |
| CAP-7 — Progress signals | Weak-spot tracker, learned words, accuracy trend; a minimal owner-facing OKR readout (OQ-1) | E06 | OKR-5, OKR-4, OKR-1–3, OKR-8 |
| CAP-8 — Usage log | Session timestamps, open kind (cold or warm) and token counts that feed the OKRs | E01 (records), E06 (shows) | OKR-1, OKR-2, OKR-3, OKR-8 |
| CAP-9 — Quality pipeline | CI build and tests on Android and iOS; README for repo visitors | E01 (set up); every epic keeps it green and updates the README | OKR-9 |
| E01 — First exercise end to end | CAP-1, CAP-2 (core), CAP-3, CAP-8, CAP-9: install from the README, set up a key, play Lückentext to the end; check: fresh install → first question ≤10 min, guardrail set ≥28/30 | epic-first-exercise-end-to-end | OKR-2, OKR-7, OKR-8, OKR-9 |
| E02 — Exercise catalogue | CAP-2, CAP-3: the other 7 exercises on the E01 core; check: every exercise runs to the end on both platforms | epic-exercise-catalogue | OKR-1, OKR-2, OKR-5, OKR-7 |
| E03 — Resume and recent sessions | CAP-4; check: a left session resumes at the same step with its messages | epic-resume-and-recent-sessions | OKR-3, OKR-1 |
| E04 — Saved words | CAP-5; check: the same word saved twice appears once, and a word dropped with ✕ is not saved | epic-saved-words | OKR-4 |
| E05 — Quick-quiz widget (Android) | CAP-6; check: answering in the widget updates the word's quiz record | epic-quick-quiz-widget | OKR-4, OKR-1 |
| E06 — Progress signals | CAP-7, CAP-8 (shows); check: every shown number recalculates from stored records | epic-progress-signals | OKR-5, OKR-4, OKR-1 |

## Invariants

- **INV-1 — Tutor stays on task:** The tutor shall answer only the active exercise and questions about the German language or its own explanations. Floor: OKR-7 Passable band.
- **INV-2 — Off-topic reply:** IF the user asks for anything outside German practice, THEN the tutor shall decline in one sentence and restate the current exercise step.
- **INV-3 — AI output is only text:** The app shall not run, open or follow scripts, links or device actions in AI output.
- **INV-4 — Links stay plain:** The app shall show each link in AI output as plain, non-tappable text.
- **INV-5 — Key stays encrypted:** The app shall store the AI key only in the platform's encrypted key store.
- **INV-6 — Key goes only to the provider:** The app shall send the AI key only to the provider's API endpoint.
- **INV-7 — Key never leaks:** The app shall not write the AI key to logs, session records, crash reports, backups, prompts or the screen after entry.
- **INV-8 — Minimal data to the AI:** The app shall send the AI only exercise data, session messages and the user's own practice data.
- **INV-9 — Records stay whole:** IF the app cannot save a graded answer completely, THEN the app shall keep all earlier records unchanged.
- **INV-10 — Updates keep data:** WHEN the app updates, the app shall keep every stored session, word and progress record (from the first version tag on main).
- **INV-11 — Metrics come from records:** The app shall calculate every progress metric only from stored records.
- **INV-12 — Failed AI call keeps the answer:** IF an AI request fails, THEN the app shall keep the user's typed answer and the session state.
- **INV-13 — Fixed mistake categories:** The tutor shall tag each correction with exactly one category from the PRD's fixed mistake list.
- **INV-14 — CI stays green:** Each merge to the main branch shall pass the build and the tests on Android and iOS in CI.
- **INV-15 — All text localized:** The app shall take every interface text from localized resources in English, German and Turkish.
- **INV-16 — One active exercise:** WHEN the user starts an exercise, the app shall move the current active exercise to the recent-session history.
- **INV-17 — Every item explained:** The tutor shall give a short reason for each graded item, right or wrong.
- **INV-18 — Fresh content:** WHEN a session starts, the app shall send the AI the topics and target words of the last 10 sessions of that exercise to avoid.

Clarifying notes on INV-2 (what counts as off-topic), INV-7 (backup), INV-8 (data kinds) and INV-10 (volatile schema before v1) stay in the PRD's [Invariants](../prd-deutsch-quest/prd-deutsch-quest.md#invariants) section.

## Done when

- All eight v1 exercises run to the end on Android and iOS, and `ci.yml` passes both jobs on main (CAP-2, INV-14).
- The guardrail test set passes 28/30 or better in `guardrail.yml` before the first version tag (OKR-7 Passable, INV-1, INV-2).
- A timed fresh install on a clean device reaches the first question with its own key in 15 minutes or less (OKR-9 Passable).
- Each shown progress number recalculates from stored records, and the session log records the fields behind OKR-1, OKR-2, OKR-3 and OKR-8 (INV-11, CAP-8).
- The first version tag on main turns backup on without the key and starts Room migrations with a CI migration test (INV-7, INV-10).

## Boundaries

- Non-goal: iOS home-screen widget, ChatGPT and Claude providers, the Level Checkpoint gate, listening exercises, export and import, prebuilt distribution: later versions, per the PRD's Scope.
- Non-goal: live voice exercises (#6, #10), app-store publication, a bundled or shared AI key, a general chat assistant, quizzes from external media: never.
- Non-goal: telling the tutor about dismissed words; v1 only blocks them from being saved.
- Non-goal: an in-app quiz or learned words on iPhone in v1 (E05 decision).
- Touch point: Gemini API — the only v1 tutor provider behind the `:core:ai` seam (AD-4); owner: E01.
- Touch point: platform encrypted key store (Android Keystore, iOS Keychain) — holds the AI key (AD-9); owner: E01.
- Touch point: GitHub Actions — `ci.yml` and the manual `guardrail.yml` (AD-15); owner: E01.
- Touch point: OS per-app language setting on Android 13+ and iOS — interface language (AD-20); owner: E01.
- Touch point: Android home-screen widget host — Glance quiz widget (AD-13); owner: E05.

## References

- prd — _bmad-output/prd-deutsch-quest/prd-deutsch-quest.md, sections Capabilities Matrix, Epic map, Shared nouns and seams
- brief — _bmad-output/brief-deutsch-quest/brief-deutsch-quest.md
- source — _bmad-output/brief-deutsch-quest/sources-exercise-prompts.md (the 12 tested exercise prompts)
- source — _bmad-output/brief-deutsch-quest/sources-initial-vision.md
- ux — _bmad-output/ux-deutsch-quest/ux-system-deutsch-quest.md
- design — docs/DESIGN.md
- design — docs/EXPERIENCE.md
- architecture — _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md, AD-1 to AD-20

## Notes

- Decision (2026-12-20): The epic split is the PRD Epic map verbatim, E01 to E06 in its order; Gokmen asked to set up the initiative and split it into epics.
- Decision (2026-12-20): The brief, PRD, UX and architecture runs stay in place under `_bmad-output/`, because moving them would break their relative links to `docs/` and to each other.
- Decision (2026-12-20): The first time an exercise is set up, Level preselects A1 and each count row (blanks, words) preselects its middle option, e.g. 8 of 6/8/10; later setups reuse the last choices (Gokmen).
- Parked: OKR-6 (Feels confident) has no owning epic; Gokmen records it in a monthly note outside the app, per the PRD.
- Open question: OQ-1 — keep, change or remove the owner-facing OKR readout; owner Gokmen, after the first month of use.
- Open question: OQ-3 — the 30 off-topic and injection attempts behind OKR-7; owner E01, before E01 is done.
- Open question: OQ-5 — confirm or move the Passable and Excellent OKR bands; owner Gokmen, after the first month of use.
- Assumption: The current Gemini Flash model at low thinking level fits ≤30 s for a first question; E01 measures it (architecture spine, AI boundaries).
