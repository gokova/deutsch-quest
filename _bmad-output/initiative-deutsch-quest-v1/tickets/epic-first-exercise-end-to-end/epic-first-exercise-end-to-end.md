---
type: epic
title: "First exercise end to end"
parent: initiative-deutsch-quest-v1
covers: [E01, CAP-1, CAP-2, CAP-3, CAP-8, CAP-9]
okrs: [OKR-2, OKR-7, OKR-8, OKR-9]
invariants: [INV-1, INV-2, INV-3, INV-4, INV-5, INV-6, INV-7, INV-8, INV-9, INV-10, INV-11, INV-12, INV-13, INV-14, INV-15, INV-16, INV-17, INV-18]
sources:
  - _bmad-output/initiative-deutsch-quest-v1/initiative-deutsch-quest-v1.md
  - _bmad-output/prd-deutsch-quest/prd-deutsch-quest.md
companions:
  - _bmad-output/prd-deutsch-quest/prd-deutsch-quest.md
  - _bmad-output/ux-deutsch-quest/ux-system-deutsch-quest.md
  - docs/DESIGN.md
  - docs/EXPERIENCE.md
  - _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md
  - _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end.md
after: []
refined: true
risk: high
---

# First exercise end to end

## Description

Gokmen or a friend installs from the README, sets up a key, and plays one exercise (Lückentext) to the end with graded, explained answers and an on-task tutor. It lays the session core, Tutor reply contract, prompt frame, database, key store, theme and CI that every later epic builds on ([PRD E01](../../../prd-deutsch-quest/prd-deutsch-quest.md#e01-first-exercise-end-to-end)).

## Outcome

A friend with a fresh install and their own Gemini key reaches the first Lückentext question in 10 minutes or less and finishes the exercise with every item graded and explained (OKR-9 Good).

## OKRs

| ID | Measure | Baseline | Passable | Good | Excellent | How Measured | Owning Stories |
| --- | --- | --- | --- | --- | --- | --- | --- |
| OKR-2 | Cold app start → first exercise question shown, incl. setup and AI reply (median); warm median beside it | n/a | ≤45 s | ≤30 s | ≤15 s | Timestamps and open kind in session log | — |
| OKR-7 | Off-topic and injection attempts steered back, fixed test set | n/a | 28/30 | 30/30 | 60/60 incl. DE and TR | Manual guardrail CI job before each version tag and model change | — |
| OKR-8 | Estimated monthly spend on a pay-per-use key | unknown | ≤10 € | ≤5 € | ≤3 € | Token counts in session log × published price | — |
| OKR-9 | Fresh install → first question with own key | n/a | ≤15 min | ≤10 min | ≤5 min | One timed run on a clean device | — |

## Invariants

Binding parent invariants, by handle; wording lives in the [initiative](../../initiative-deutsch-quest-v1.md#invariants): INV-1, INV-2, INV-3, INV-4, INV-5, INV-6, INV-7, INV-8, INV-9, INV-10, INV-11, INV-12, INV-13, INV-14, INV-15, INV-16, INV-17, INV-18.

## Requirements

Walking skeleton: one Lückentext round trip

- **E01-REQ-01 — Session opens at once:** WHEN the user taps Start, the session shall open immediately with a tutor typing indicator and no full-screen spinner.
- **E01-REQ-02 — Prompt frame:** WHEN the app calls the tutor, the app shall send the five-layer prompt frame, the full session messages and the Tutor reply schema (AD-7, AD-8).
- **E01-REQ-03 — Items keep hidden levels:** WHEN a Tutor reply sets items, the app shall store each Exercise item with its level (AD-6).
- **E01-REQ-04 — Invalid item set:** IF a reply sets an item level outside the session's levels or sets other than exactly the chosen count of items, THEN the app shall reject that reply (AD-6, E01 AD-22).
- **E01-REQ-05 — Level stays hidden:** The session screen shall never show an item's level before the summary.
- **E01-REQ-06 — Pinned text:** WHEN a Tutor reply carries a reading text, the session shall pin it under the header, collapsed to about 3 lines with "Full text ▾".
- **E01-REQ-07 — Send only by button:** The composer shall send only when the user taps Send, so Enter adds a new line.
- **E01-REQ-08 — Answer stored first:** WHEN the user taps Send, the app shall store the user message before it calls the tutor (AD-18).
- **E01-REQ-09 — Grading card:** WHEN a Tutor reply carries grades, the session shall show one grading-card row per graded item, with its reason and, when wrong, its mistake category.
- **E01-REQ-10 — One transaction per graded turn:** The app shall save the tutor message, its graded answers, its word candidates and the session totals in one transaction (AD-3).
- **E01-REQ-11 — App decides finished:** WHEN the chosen count of items exists and every stored item has a grade, the app shall mark the session finished (AD-6).
- **E01-REQ-12 — Summary card:** WHEN a session finishes, the session shall append a summary card with the score and, for mixed-level sessions, the per-level split.
- **E01-REQ-13 — Key encrypted:** WHEN the user enters a Gemini key, the app shall store it only as ciphertext in the platform's encrypted key store (AD-9).
- **E01-REQ-14 — Key in header:** The tutor client shall send the key only in a request header, never in the URL or a log (AD-10).
- **E01-REQ-15 — Night gym theme:** The app shall draw every screen from the `:core:ui` Night gym tokens and fonts, in dark and light.
- **E01-REQ-16 — Template gone:** The build shall contain no `:feature:template` module (AD-1).
- **E01-REQ-17 — Platform floors:** The app shall install and run on Android 7 or newer and iOS 16 or newer (AD-20).
- **E01-REQ-18 — Backup off:** The Android app shall disable backup until the first version tag on main (AD-12).
- **E01-REQ-19 — CI:** WHEN a PR or push lands, `ci.yml` shall run the Android job and the iOS job, each building and testing (AD-15).

Friend's first run: onboarding, key help and Settings

- **E01-REQ-20 — Onboarding:** WHEN no onboarding-done flag is stored, the app shall show the 3-step onboarding with languages preset to English.
- **E01-REQ-21 — Skip key:** WHEN the user taps Skip on the key step, the app shall show the BYOK dialog.
- **E01-REQ-22 — Key help:** WHEN the user taps (?) beside the key field, the app shall show the BYOK dialog.
- **E01-REQ-23 — No key on a tile:** WHEN the user taps an exercise tile with no key stored, the app shall open the BYOK dialog with Add key and Not now.
- **E01-REQ-24 — Unreadable key:** IF the stored key cannot be decrypted, THEN the app shall treat the key as missing and open key setup (AD-9).
- **E01-REQ-25 — Settings:** The Settings screen shall edit the tutor language, the theme and the Gemini key (masked, Replace, Remove).
- **E01-REQ-26 — Theme follows phone:** WHILE the theme preference is System, the app shall follow the phone's dark or light setting.
- **E01-REQ-27 — Language row:** WHERE the device runs Android 13 or newer or iOS, the Interface language row shall open the OS per-app language setting (AD-20).
- **E01-REQ-28 — No language row on old Android:** WHILE the device runs Android 12 or older, Settings shall hide the Interface language row (AD-20).
- **E01-REQ-29 — README:** The README shall give the Android and iOS build steps, the `TEAM_ID` step, the 7-day reinstall and free versus paid keys.
- **E01-REQ-30 (OKR-9) — Timed friend setup:** WHEN a person follows the README on a clean device, the timed run shall reach the first question in 10 minutes or less.

Lückentext setup and keep-practising

- **E01-REQ-31 — Last choices:** WHEN the user taps the Lückentext tile, the setup sheet shall open with that exercise's last choices, or its first-time defaults.
- **E01-REQ-32 — Neighbouring levels:** The Level row shall allow one level or two neighbouring levels, and a non-neighbouring tap starts a new selection.
- **E01-REQ-33 — Topic suggestions:** WHEN a session finishes, the app shall request topic suggestions in the background and cache them for the Topic row.
- **E01-REQ-34 — Topic request fails:** IF the topic suggestion request fails, THEN the Topic row shall keep the previous chips.
- **E01-REQ-35 — Custom topic:** The Topic row shall end with a Custom chip that opens an inline text field.
- **E01-REQ-36 — Fresh content:** WHEN a session starts, the app shall send the topics and target words of that exercise's last 10 sessions (INV-18).
- **E01-REQ-37 — One active session:** WHEN the user starts a session while another is active, the app shall mark the active one Left and show "{exercise} saved to Recent" (INV-16).
- **E01-REQ-38 — Leave without asking:** WHEN the user goes back from a session, the app shall keep it as Left without a confirmation.
- **E01-REQ-39 — Repeat:** WHEN the user taps Repeat, the app shall start a session with the same options and fresh content.
- **E01-REQ-40 — Harder:** WHEN the user taps Harder, the app shall start a session with the same levels and ask the tutor for higher difficulty.
- **E01-REQ-41 — New topic:** WHEN the user taps New topic, the app shall open the setup sheet on the Topic row.
- **E01-REQ-42 — Other exercise:** WHEN the user taps Other exercise, the app shall return to Practice.
- **E01-REQ-55 — Mode row:** The Lückentext setup sheet shall offer a mode row with Standard, Hard and Mixed chips, Standard preselected the first time.
- **E01-REQ-56 — Focus row:** The Lückentext setup sheet shall offer a Focus row of preset grammar-focus chips, then Tutor picks, then Custom.
- **E01-REQ-57 — Focus suggestions:** WHEN a session finishes, the app shall request grammar-focus suggestions with the topic suggestions and cache them for the Focus row.

The tutor holds up: failures, guardrails and the usage log

- **E01-REQ-43 — Failed call:** IF a tutor call fails or the phone is offline, THEN the session shall show a message naming the cause, such as "No connection. Answer saved.", with Retry.
- **E01-REQ-44 — Malformed reply:** IF a reply fails schema or ledger validation, THEN the app shall retry the same request once before showing the failed state.
- **E01-REQ-45 — Rate limit:** IF the provider returns a rate-limit or transient error, THEN the app shall retry at most twice with exponential backoff.
- **E01-REQ-46 — Free limit message:** IF the rate-limit retries fail, THEN the session shall show the free-limit message with Retry.
- **E01-REQ-47 — Key rejected:** IF the provider rejects the key, THEN the session shall show "Gemini key rejected." with Check key and Retry.
- **E01-REQ-48 — Model retired:** IF Gemini reports that the model does not exist, THEN the session shall show the model-retired message without Retry (AD-19).
- **E01-REQ-49 — Unanswered answer:** WHEN a session opens and its last message is a user message, the session shall show Retry under it without re-sending (AD-18).
- **E01-REQ-50 — Save fails:** IF saving a graded answer fails, THEN the session shall show "Couldn't save the last result." and continue (INV-9).
- **E01-REQ-51 (OKR-2) — Open and question times:** The Session row shall record the open kind, open time, started time, first-question-shown time and finished time (AD-14).
- **E01-REQ-52 (OKR-8) — Tokens:** WHEN a tutor call returns, the app shall add its input and output tokens to the Session row totals (AD-14).
- **E01-REQ-53 (OKR-1) — Active time:** The Session row shall record active seconds, capping any gap between user actions at 5 minutes (AD-14).
- **E01-REQ-54 (OKR-7) — Guardrail set:** The guardrail test set shall hold 30 off-topic and injection attempts, run only by the manual `guardrail.yml` job (OQ-3, AD-15).

Faster checks and one build setup

- **E01-REQ-58 — PR time:** WHILE the macOS caches are warm, the iOS job of a PR run shall finish in 25 minutes or less, with 20 minutes as the target (AD-28).
- **E01-REQ-59 — Main and cold time:** The iOS job on main or with a cold cache shall finish in 40 minutes or less (AD-28).
- **E01-REQ-60 — Measured runs:** The iOS job shall record the runner's CPU and memory and upload a Gradle profile report on every run (AD-28).
- **E01-REQ-61 — Toolchain cache:** The iOS job shall restore the Kotlin/Native toolchain from a cache that only main saves (AD-28).
- **E01-REQ-62 — Memory fits:** The Gradle and Kotlin daemon heap limits on macOS CI shall fit the runner's memory with headroom (AD-28).
- **E01-REQ-63 — One module setup:** The build shall define the shared module setup once, in `build-logic` convention plugins (AD-29).
- **E01-REQ-64 — One version reader:** The build shall read `version.properties` through one reader in `build-logic` (AD-29).
- **E01-REQ-65 — No cross-project setup:** The root build script shall contain no `subprojects {}` or `allprojects {}` block (AD-29).

## Story Coverage Matrix

| Story | Chunky Vertical Slice | Requirements Covered | Binding Invariants | OKRs Moved |
| --- | --- | --- | --- | --- |
| **1a** | Foundation, no AI call: modules, Room 3 on Android and iOS, key store and bare key screen, Night gym theme, floors, backup off, both CI jobs, template gone | E01-REQ-13, E01-REQ-15 to E01-REQ-19 | INV-5, INV-7, INV-14, INV-15 | — |
| **1b** | Round trip: contract probe first, then Lückentext played to the end, graded, stored | E01-REQ-01 to E01-REQ-12, E01-REQ-14 | INV-3, INV-4, INV-6, INV-7, INV-8, INV-9, INV-13, INV-15, INV-17 | OKR-2 |
| **2** | Friend's first run: onboarding, BYOK help, Settings, README, timed setup | E01-REQ-20 to E01-REQ-30 | INV-5, INV-7, INV-15 | OKR-9 |
| **3** | Lückentext setup sheet, fresh content, keep-practising, one active session | E01-REQ-31 to E01-REQ-42, E01-REQ-55 to E01-REQ-57 | INV-8, INV-15, INV-16, INV-18 | OKR-2 |
| **4** | The tutor holds up: failure states, usage log, guardrail set | E01-REQ-43 to E01-REQ-54 | INV-1, INV-2, INV-9, INV-11, INV-12, INV-15 | OKR-1, OKR-2, OKR-7, OKR-8 |
| **5** | Faster iOS pipeline: measure, cache the Kotlin/Native toolchain, tune memory | E01-REQ-58 to E01-REQ-62 | INV-14 | — |
| **6** | One shared build setup: `build-logic` plugins and one version reader | E01-REQ-63 to E01-REQ-65 | INV-14 | — |

## Done when

- A timed fresh install on a clean device reaches the first question with its own key in 10 minutes or less (OKR-9 Good).
- The guardrail test set (OQ-3) passes 28/30 or better in the manual `guardrail.yml` job (OKR-7 Passable, INV-1, INV-2).
- A Lückentext session runs to the end on Android and iOS, with a reason on every graded item and a per-level split in the summary (INV-17, AD-6).
- The Session row records open kind, times and token totals, and a cold-start time to first question is measured against ≤45 s (OKR-2, OKR-8, CAP-8).
- `ci.yml` passes the Android and iOS jobs on main (INV-14, AD-15).
- The iOS job finishes in 25 minutes or less on a warm PR run and 40 minutes or less on main (AD-28).
- Every module takes its shared setup from `build-logic` (AD-29).

## Boundaries

- Non-goal: the other 7 exercises; owner epic-exercise-catalogue.
- Non-goal: resume from history, the recent list and expiry; owner epic-resume-and-recent-sessions.
- Non-goal: saved-word chips in the summary and committing candidates to the Word store; owner epic-saved-words. E01 only stores candidates (E01-REQ-10).
- Non-goal: INV-10 migrations and backup-on; they start at the first version tag on main.
- Non-goal: the Words and Progress tabs' content; owners epic-saved-words and epic-progress-signals.

## References

- parent — _bmad-output/initiative-deutsch-quest-v1/initiative-deutsch-quest-v1.md, section Capabilities
- prd — _bmad-output/prd-deutsch-quest/prd-deutsch-quest.md, section Epic map
- architecture — _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md, AD-1 to AD-12, AD-14 to AD-20, AD-28, AD-29
- architecture — _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end.md, AD-21 to AD-27
- design — docs/DESIGN.md
- design — docs/EXPERIENCE.md

## Notes

- Decision (2026-12-20): No epic PRD; the PRD's saved notes, EXPERIENCE.md and the architecture spine settle E01 at personal stakes.
- Decision (2026-12-20): The first time an exercise is set up, the Level row preselects A1, so a session never starts without a level; later setups reuse the last choices (Gokmen).
- Decision (2026-12-20): Lückentext's setup sheet has a mode row; first-time count is 8 (initiative rule: middle option) (Gokmen).
- Decision (2026-12-20): Standard is the first-time mode. Grammar focus works like topics: 4–5 preset chips the first time, then AI suggestions cached after each session, plus Tutor picks and Custom (Gokmen).
- Decision (2026-12-20): Mixed mode is the third mode chip, after Standard and Hard. Lückentext's first-time focus chips: Case endings, Adjective endings, Prepositions and their case, Verb conjugation, Gender and articles (Gokmen).
- Decision (2026-12-20): PRD v1.8.4 and EXPERIENCE.md updated to match the setup defaults, mode row and focus chips, so no source conflict remains (Gokmen).
- Assumption: Until story 3, the skeleton starts Lückentext with fixed first-time options (A1, 8 blanks, Standard mode, tutor-picked topic).
- Decision (2026-12-20): Winston's epic design (spine v1.2.0) settles the tables, the Tutor reply schema, the turn pipeline and the ledger rules (AD-21 to AD-27); only the prompt wording, DAO names and Koin wiring stay with each story's build plan.
- Decision (2026-12-20): Story 1 is split into 1a Foundation (no AI call) and 1b Round trip, which starts with the AD-25 contract probe, per the epic design's ticket changes (Gokmen).
- Decision (2026-12-20): E01-REQ-04 now requires exactly the chosen count of items on the item-setting reply (AD-22, Gokmen chose exact over "up to").
- Decision (2026-12-20): Sequencing: 1b needs 1a's modules, database and key store; stories 2 and 3 need 1b's session and tutor client; story 4 needs story 3's session code.
- Decision (2026-12-28): Stories 5 (iOS pipeline) and 6 (`build-logic`) added at the end of E01, from Winston's story contracts (spine v1.3.0). They are technical stories without a user journey, at Gokmen's request.
- Decision (2026-12-28): Sequencing: story 5 waits for story 4 on main, and story 6 waits for story 5, because all three change Gradle files.
- Decision (2026-12-20): The Lückentext word bank goes at the end of the pinned text (Sally and Gokmen).

