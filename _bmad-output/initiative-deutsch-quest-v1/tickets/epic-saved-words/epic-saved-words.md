---
type: epic
title: "Saved words"
parent: initiative-deutsch-quest-v1
covers: [E04, CAP-5]
okrs: [OKR-4]
invariants: [INV-8, INV-9, INV-10, INV-11, INV-14, INV-15]
sources:
  - _bmad-output/initiative-deutsch-quest-v1/initiative-deutsch-quest-v1.md
  - _bmad-output/prd-deutsch-quest/prd-deutsch-quest.md
companions:
  - _bmad-output/prd-deutsch-quest/prd-deutsch-quest.md
  - _bmad-output/ux-deutsch-quest/ux-system-deutsch-quest.md
  - docs/DESIGN.md
  - docs/EXPERIENCE.md
  - _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md
after: [epic-first-exercise-end-to-end]
refined: false
risk: medium
---

# Saved words

## Description

Words from the Vocabulary Loop and up to 5 important words from other exercises are offered as candidates in the summary, saved on leaving it, stored in normal form and merged ([PRD E04](../../../prd-deutsch-quest/prd-deutsch-quest.md#e04-saved-words)).

## Outcome

Gokmen keeps the useful words of each session without typing them, and a dismissed word never comes back as a candidate (OKR-4).

## OKRs

| ID | Measure | Baseline | Passable | Good | Excellent | How Measured | Owning Stories |
| --- | --- | --- | --- | --- | --- | --- | --- |
| OKR-4 | Words that reach "learned" per month (Android only in v1) | 0 | 30 | 60 | 100 | Word store | — |

## Invariants

Binding parent invariants, by handle; wording lives in the [initiative](../../initiative-deutsch-quest-v1.md#invariants): INV-8, INV-9, INV-10, INV-11, INV-14, INV-15.

## Done when

- The same word saved twice appears once.
- A word dropped with ✕ is not saved.
- Candidates left at app kill save at the next app start (AD-3).
- The Words tab browses words by state and dismisses early.
- `ci.yml` stays green (INV-14).

## Boundaries

- Non-goal: telling the tutor about dismissed words; later.
- Touch point: quiz selection and the learned rule live in :feature:words, built by epic-quick-quiz-widget.

## References

- parent — _bmad-output/initiative-deutsch-quest-v1/initiative-deutsch-quest-v1.md, section Capabilities
- prd — _bmad-output/prd-deutsch-quest/prd-deutsch-quest.md, section Epic map
- architecture — _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md, AD-2, AD-3, AD-13
- design — docs/DESIGN.md
- design — docs/EXPERIENCE.md

## Notes

- Waits on epic-first-exercise-end-to-end because: it needs word candidates in the Tutor reply and the session summary.
