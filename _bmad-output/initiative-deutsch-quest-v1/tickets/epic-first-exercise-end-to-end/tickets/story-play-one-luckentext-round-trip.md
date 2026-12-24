---
id: 1b
type: story
title: "Play one Lückentext round trip"
parent: epic-first-exercise-end-to-end
covers: [E01-REQ-01, E01-REQ-02, E01-REQ-03, E01-REQ-04, E01-REQ-05, E01-REQ-06, E01-REQ-07, E01-REQ-08, E01-REQ-09, E01-REQ-10, E01-REQ-11, E01-REQ-12, E01-REQ-14]
okrs: [OKR-2]
invariants: [INV-3, INV-4, INV-6, INV-7, INV-8, INV-9, INV-13, INV-15, INV-17]
context: [docs/DESIGN.md, docs/EXPERIENCE.md, _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md, _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end.md, _bmad-output/brief-deutsch-quest/sources-exercise-prompts.md]
after: [1a]
refined: true
hitl: true
risk: high
---

# Play one Lückentext round trip

## Description

The story opens with a live contract probe that proves Gemini follows the Tutor reply schema and the ledger rules before any session UI is built. Then Gokmen taps Lückentext and plays one round with fixed first-time options (A1, 8 blanks, Standard, tutor-picked topic) until the summary card, with every item graded and explained. Gokmen supplies the Gemini key for the probe and pastes it on the test device.

## Requirements

- **E01-REQ-01 — Session opens at once:** WHEN the user taps the Lückentext tile with a key stored, the app shall open the session screen with a tutor typing indicator.
- **E01-REQ-01 — No spinner:** The session screen shall show no full-screen spinner while the first question is pending.
- **E01-REQ-02 — System instruction:** WHEN the app calls the tutor, the system instruction shall hold tutor rules, Lückentext rules, session options and practice data, in that order.
- **E01-REQ-02 — User text isolated:** The app shall send user text only in user turns.
- **E01-REQ-02 — Schema and history:** Each tutor call shall carry the Tutor reply response schema and every earlier message of the session.
- **E01-REQ-02 — Synthetic start:** WHEN the app makes any tutor call, the app shall send one fixed start turn that the app never stores as a message.
- **E01-REQ-03 — Ledger:** WHEN a Tutor reply sets items, the app shall store each Exercise item with its item id and level.
- **E01-REQ-03 — Practice data stored:** WHEN the item-setting reply is accepted, the app shall store its topic and target words on the Session row.
- **E01-REQ-04 — Level out of range:** IF a reply sets an item level outside the session's levels, THEN the app shall reject the reply.
- **E01-REQ-04 — Wrong item count:** IF the item-setting reply sets a number of items other than the chosen count, THEN the app shall reject the reply.
- **E01-REQ-04 — Items set once:** IF a reply after the item-setting reply sets any item, THEN the app shall reject the reply.
- **E01-REQ-05 — Level stays hidden:** The session screen shall show no item level before the summary card.
- **E01-REQ-06 — Pinned text:** WHEN a reply carries a pinned text, the session shall pin it under the header, collapsed to about 3 lines.
- **E01-REQ-06 — Full text:** WHEN the user taps "Full text ▾", the pinned text shall expand in place and scroll apart from the chat.
- **E01-REQ-07 — Enter adds a line:** WHEN the user presses Enter in the composer, the composer shall add a new line.
- **E01-REQ-07 — Send button:** The composer shall send only when the user taps Send.
- **E01-REQ-07 — Send disabled while waiting:** WHILE a tutor reply is pending, the session shall disable the Send button.
- **E01-REQ-08 — Answer stored first:** WHEN the user taps Send, the app shall store the user message before it calls the tutor.
- **E01-REQ-09 — Grading card:** WHEN a reply carries grades, the session shall show one grading card with one row per graded item.
- **E01-REQ-09 — Wrong row:** Each wrong row shall show the ✗ glyph, item number, correct answer, "(you wrote …)", reason and mistake category.
- **E01-REQ-09 — Correct row:** Each correct row shall show the ✓ glyph, item number, correct answer and reason.
- **E01-REQ-09 — Unknown item graded:** IF a grade names an item id that is not in the ledger, THEN the app shall reject the reply.
- **E01-REQ-09 — Item graded twice:** IF a grade names an item that already has a grade, THEN the app shall reject the reply.
- **E01-REQ-09 — Missing category:** IF a wrong grade has no mistake category, THEN the app shall reject the reply.
- **E01-REQ-09 — Missing reason:** IF any grade has an empty reason, THEN the app shall reject the reply.
- **E01-REQ-09 — Failed turn:** IF a turn fails, THEN the session shall stop the typing indicator, enable Send and show one generic snackbar.
- **E01-REQ-10 — One transaction:** The app shall save each tutor message with its graded answers, word candidates and session token totals in one transaction.
- **E01-REQ-11 — Partial grading:** WHEN a reply grades some of the open items, the app shall keep the session open.
- **E01-REQ-11 — Finished by the app:** WHEN 8 items are stored and each has a grade, the app shall mark the session finished.
- **E01-REQ-12 — Summary card:** WHEN the session is finished, the session shall append a summary card with the score as "n / 8".
- **E01-REQ-12 — Per-level split:** WHERE a session holds two levels, the summary card shall show the per-level split, such as "B1 4/4 · A2 2/4".
- **E01-REQ-12 — Mistake counts:** The summary card shall show the count of wrong items per mistake category.
- **E01-REQ-12 — Composer hidden:** WHILE the session is finished, the session screen shall hide the composer.
- **E01-REQ-14 — Key in header:** The tutor client shall send the key only in a request header.
- **E01-REQ-14 — Quiet logging:** The HTTP logging shall record no request headers and no bodies.

## Invariants & Boundaries

- Binding invariants: `INV-3` (AI output is only text), `INV-4` (links stay plain), `INV-6` (key goes only to the provider), `INV-7` (key never leaks), `INV-8` (minimal data to the AI), `INV-9` (records stay whole), `INV-13` (fixed mistake categories), `INV-15` (all text localized), `INV-17` (every item explained).
- Must not change: the probe runs first; no session UI is built until 9 of 10 opening replies pass on the first attempt (AD-25).
- Must not change: `PlayTurnUseCase` is the only caller of the tutor, and the ViewModel sees only the turn outcome (AD-21).
- Must not change: Practice shows only the Lückentext tile until E02.
- Must not change: no setup sheet, keep-practising chips or per-failure messages here; Pass 1 kept one validation retry in `PlayTurnUseCase`; stories 3 and 4 add the rest.
- Must not change: word candidates are stored only, never shown or committed to Words (E04).

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| AD-25 probe | `-PliveGemini`, key in `GEMINI_API_KEY`, 10 sessions with mixed levels, counts and modes | ≥9/10 opening replies pass `TurnPolicy` first time; pass rate per rule, tokens and latency printed; 3–5 replies saved as `commonTest` fixtures | Live Android host test, run by Gokmen; output pasted in the PR |
| E01-REQ-01, 02 | Tap Lückentext with a key | Session opens with typing indicator; request has the frame in order, schema set, one unstored start turn, user text only in user turns | Fake provider capturing the request; UI test |
| E01-REQ-03, 04 | Recorded fixture; then a C1 item, 7 or 9 items in an 8-item session, items on a later reply | Fixture accepted with topic and target words on the Session row; each bad reply rejected, nothing stored | `TurnPolicy` and repository unit tests |
| E01-REQ-05, 12 | A2+B1 session graded 4/4 and 2/4 with two Case mistakes | No level during play; summary "6 / 8 · B1 4/4 · A2 2/4" with the mistake counts; composer hidden | Unit test on the ledger; UI test |
| E01-REQ-07, 08 | Type 3 lines with Enter, tap Send | 3-line bubble; message row exists before the provider is called | ViewModel test with a fake provider |
| E01-REQ-09 | Grades for items 1 (right) and 2 (wrong); then grades for item 99, item 1 again, a wrong grade with no category, an empty reason; then a failing fake | Two rows with reasons and category on the wrong one; each bad reply rejected; failure stops the indicator, enables Send, shows the snackbar | UI test; `TurnPolicy` unit tests; ViewModel test |
| E01-REQ-10 | Save fails while writing a graded answer | No message, grade, candidate or total from that turn is stored | Room in-memory transaction test |
| E01-REQ-11 | 8 items stored, 5 graded, then 3 more graded | Open after 5; finished only after the 8th grade | Unit test |
| E01-REQ-14 | Call the tutor with a log spy | Key only in a header; logs hold no header or body | HTTP client test |

Verify: Gokmen runs the probe and it passes, then pastes a real key on an Android phone, taps Lückentext, answers all 8 blanks across two sends, and sees every row graded with a reason, then the summary card; the iOS simulator smoke test passes in CI.

## References

- parent — _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/epic-first-exercise-end-to-end.md, section Requirements
- design — docs/DESIGN.md, sections Colors, Typography, Components
- design — docs/EXPERIENCE.md#component-patterns
- design — docs/EXPERIENCE.md#state-patterns
- architecture — _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end.md#story-seam-contracts
- architecture — _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end.md#component-and-state-flows
- architecture — _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end.md#ai-and-probabilistic-boundaries
- architecture — _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end.md (AD-21 to AD-25, AD-27)
- architecture — _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md (AD-3 to AD-8, AD-10, AD-18, AD-19)
- architecture — _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md#ai-and-probabilistic-boundaries
- source — _bmad-output/brief-deutsch-quest/sources-exercise-prompts.md, section 2

## Notes

- Person steps: Gokmen sets `GEMINI_API_KEY` and runs the probe; Gokmen pastes a Gemini key on the test device.
- High-risk check beyond the criteria: one full real-key round on a physical Android phone before review, since fakes and fixtures cannot prove latency or the tutor's tone.
- Decision (2026-12-20): Split from story 1 per the epic design's ticket changes; this half starts with the AD-25 contract probe (Gokmen).
- Decision (2026-12-20): The cloze text with numbered blanks goes in `pinned`, and the word bank goes at the end of `pinned` (Sally and Gokmen; replaces the grill-me choice of the chat `text`).
- Decision (2026-12-20): Story 1 ships one generic failure state; story 4 replaces it with the per-failure messages (AD-27, story 1 grill-me, Gokmen).
- Decision (2026-12-20): The summary card shows the score, the per-level split and the mistake-category counts, and the composer hides once the session is finished (story 1 grill-me, Gokmen).
- Decision (2026-12-20): Every UI string is extracted to English `values/strings.xml` and the tutor language stays English; story 2 adds `values-de` and `values-tr`, so INV-15 holds at the end of the epic (story 1 grill-me, Gokmen).
- Decision (2026-12-20): The item-setting reply sets exactly the chosen count; Gokmen chose exact over "up to" (AD-22).
- Assumption: The Lückentext prompt wording is settled in this story's build plan, as the epic design defers it.
- Decision (2026-12-24): Corrected two stale lines flagged in `deferred-work.md` (logged by Amelia, ticket files owned by Sofia): the synthetic start turn is sent on every tutor call, not only the opening call (matches `GeminiTutorProvider.buildRequestBody`); Pass 1 kept one validation retry in `PlayTurnUseCase`, so it is no longer listed as "must not change."
