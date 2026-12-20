---
type: epic
title: "Quick-quiz widget (Android)"
parent: initiative-deutsch-quest-v1
covers: [E05, CAP-6]
okrs: [OKR-4, OKR-1]
invariants: [INV-10, INV-11, INV-14, INV-15]
sources:
  - _bmad-output/initiative-deutsch-quest-v1/initiative-deutsch-quest-v1.md
  - _bmad-output/prd-deutsch-quest/prd-deutsch-quest.md
companions:
  - _bmad-output/prd-deutsch-quest/prd-deutsch-quest.md
  - _bmad-output/ux-deutsch-quest/ux-system-deutsch-quest.md
  - docs/DESIGN.md
  - docs/EXPERIENCE.md
  - _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md
after: [epic-saved-words]
refined: false
risk: low
---

# Quick-quiz widget (Android)

## Description

An endless random quiz from saved words runs on the Android home screen, with "don't ask again" ([PRD E05](../../../prd-deutsch-quest/prd-deutsch-quest.md#e05-quick-quiz-widget-android)).

## Outcome

Gokmen answers quick word quizzes from the Android home screen, and words reach "learned" after correct answers on 3 different days (OKR-4).

## OKRs

| ID | Measure | Baseline | Passable | Good | Excellent | How Measured | Owning Stories |
| --- | --- | --- | --- | --- | --- | --- | --- |
| OKR-4 | Words that reach "learned" per month (Android only in v1) | 0 | 30 | 60 | 100 | Word store | — |
| OKR-1 | Days with ≥1 graded answer, per 30 days | not tracked | 15 | 22 | 27 | Session log, monthly | — |

## Invariants

Binding parent invariants, by handle; wording lives in the [initiative](../../initiative-deutsch-quest-v1.md#invariants): INV-10, INV-11, INV-14, INV-15.

## Done when

- Answering in the widget updates the word's quiz record.
- A word correct on 3 different days counts as learned.
- "Don't ask again" dismisses the word.
- `ci.yml` stays green (INV-14).

## Boundaries

- Non-goal: an iOS widget or in-app quiz in v1 (PRD decision).
- Touch point: Android home-screen widget host (Glance); owner this epic.

## References

- parent — _bmad-output/initiative-deutsch-quest-v1/initiative-deutsch-quest-v1.md, section Capabilities
- prd — _bmad-output/prd-deutsch-quest/prd-deutsch-quest.md, section Epic map
- architecture — _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md, AD-13
- design — docs/DESIGN.md
- design — docs/EXPERIENCE.md

## Notes

- Waits on epic-saved-words because: it needs the Word store and quiz rules in :feature:words.
