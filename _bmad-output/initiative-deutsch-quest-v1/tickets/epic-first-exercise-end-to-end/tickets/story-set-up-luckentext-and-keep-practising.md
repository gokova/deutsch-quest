---
id: 3
type: story
title: "Set up Lückentext and keep practising"
parent: epic-first-exercise-end-to-end
covers: [E01-REQ-31, E01-REQ-32, E01-REQ-33, E01-REQ-34, E01-REQ-35, E01-REQ-36, E01-REQ-37, E01-REQ-38, E01-REQ-39, E01-REQ-40, E01-REQ-41, E01-REQ-42, E01-REQ-55, E01-REQ-56, E01-REQ-57]
okrs: [OKR-2]
invariants: [INV-8, INV-15, INV-16, INV-18]
context: [docs/DESIGN.md, docs/EXPERIENCE.md, _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md, _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end.md]
after: [1b]
refined: true
hitl: false
risk: medium
---

# Set up Lückentext and keep practising

## Description

The Lückentext setup sheet remembers each choice and offers neighbouring levels, count, Standard, Hard or Mixed mode, and cached grammar-focus and topic chips. The summary's keep-practising chips start the next round in seconds, and new sessions avoid recent topics and target words.

## Requirements

- **E01-REQ-31 — Sheet opens:** WHEN the user taps the Lückentext tile with a key stored, the app shall open the setup sheet.
- **E01-REQ-31 — First-time choices:** WHEN Lückentext has no earlier session, the setup sheet shall preselect A1, 8 blanks and Standard.
- **E01-REQ-31 — Last choices:** WHEN Lückentext has an earlier session, the setup sheet shall preselect that session's choices.
- **E01-REQ-31 — Count row:** The Count row shall offer 6, 8 and 10 blanks.
- **E01-REQ-32 — Neighbouring levels:** WHEN the user taps a level next to the one selected, the Level row shall select both.
- **E01-REQ-32 — New selection:** WHEN the user taps a level not next to the selection, the Level row shall select only that level.
- **E01-REQ-55 — Mode row:** The setup sheet shall offer a Mode row with Standard, Hard and Mixed chips.
- **E01-REQ-56 — First focus chips:** WHEN no focus suggestions are cached, the Focus row shall offer Case endings, Adjective endings, Prepositions and their case, Verb conjugation, Gender and articles.
- **E01-REQ-56 — Focus row ends:** The Focus row shall end with Tutor picks, then Custom.
- **E01-REQ-57 — Focus suggestions:** WHEN a session finishes, the app shall request grammar-focus suggestions in the background and cache them for the Focus row.
- **E01-REQ-33 — Topic suggestions:** WHEN a session finishes, the app shall request topic suggestions in the background and cache them for the Topic row.
- **E01-REQ-34 — Suggestion request fails:** IF a suggestion request fails, THEN the setup sheet shall keep the previous chips.
- **E01-REQ-35 — Custom:** WHEN the user taps Custom, the setup sheet shall open an inline text field for that row.
- **E01-REQ-36 — Fresh content:** WHEN a session starts, the app shall send the topics and target words of Lückentext's last 10 sessions to avoid.
- **E01-REQ-37 — One active session:** WHEN the user starts a session while another is active, the app shall mark the active one Left.
- **E01-REQ-37 — Snackbar:** WHEN a session is marked Left by a new start, the app shall show "{exercise} saved to Recent".
- **E01-REQ-38 — Leave without asking:** WHEN the user goes back from a session, the app shall mark it Left without a confirmation.
- **E01-REQ-39 — Repeat:** WHEN the user taps Repeat, the app shall start a session with the same options and fresh content.
- **E01-REQ-40 — Harder:** WHEN the user taps Harder, the app shall start a session with the same levels and a higher-difficulty instruction to the tutor.
- **E01-REQ-41 — New topic:** WHEN the user taps New topic, the app shall open the setup sheet on the Topic row.
- **E01-REQ-42 — Other exercise:** WHEN the user taps Other exercise, the app shall return to Practice.

## Invariants & Boundaries

- Binding invariants: `INV-8` (minimal data to the AI), `INV-15` (all text localized), `INV-16` (one active exercise), `INV-18` (fresh content).
- Must not change: the ledger and finished rules from story 1b now use the chosen count (6, 8 or 10), never the tutor's word (AD-22).
- Must not change: Harder never changes the level, B2 included (keep-practising rule).
- Must not change: the Recent list and Resume arrive in E03; this story only marks sessions Left.
- Must not change: suggestions use the provider's separate `suggest` request with `topics` and `focuses` lists; the turn pipeline stays as story 1b built it (AD-21).

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| E01-REQ-31 | First open; then open after an A2+B1, 10, Hard session | A1, 8, Standard; then A2+B1, 10, Hard | UI test with a fake store |
| E01-REQ-32 | A2 selected, tap B1, then tap A1 | A2+B1, then A1 only | ViewModel test |
| E01-REQ-55, 56 | Open the sheet with no cache | Mode chips Standard, Hard, Mixed; the five focus chips, Tutor picks, Custom | UI test |
| E01-REQ-33, 34, 57 | Finish a session with the suggestion call succeeding, then failing | New topic and focus chips cached; on failure the old chips stay | Repository test with a fake provider |
| E01-REQ-36 | 12 earlier Lückentext sessions | Request carries topics and target words of the newest 10 only | Fake provider capturing the request |
| E01-REQ-37, 38 | Start a new session while one is active; press back | Old one Left with snackbar; back marks Left, no dialog | UI test |
| E01-REQ-39 to 42 | Tap each chip on a finished B2 session | Repeat same options; Harder still B2 with the harder instruction; New topic opens Topic row; Other exercise shows Practice | UI test with a fake provider |

Verify: after a finished A2+B1 session, Gokmen taps Harder and is in a new A2+B1 round within seconds; reopening the setup sheet shows the last choices and new topic and focus chips.

## References

- parent — _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/epic-first-exercise-end-to-end.md, section Requirements
- design — docs/EXPERIENCE.md#component-patterns
- design — docs/EXPERIENCE.md#key-flows
- design — docs/DESIGN.md, section Components
- architecture — _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md (AD-4, AD-6, AD-7)
- architecture — _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end.md#story-seam-contracts
- architecture — _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end.md#data-schema-and-migrations
- architecture — _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end.md (AD-21, AD-22)
- prd — _bmad-output/prd-deutsch-quest/prd-deutsch-quest.md, section Shared nouns and seams (session levels, keep-practising rule)

## Notes

- Assumption: The first time, Topic and Focus preselect Tutor picks, so Start works without a choice.
