---
type: epic
title: "Progress signals"
parent: initiative-deutsch-quest-v1
covers: [E06, CAP-7, CAP-8]
okrs: [OKR-5, OKR-4, OKR-1]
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
after: [epic-first-exercise-end-to-end, epic-saved-words]
refined: false
risk: low
---

# Progress signals

## Description

Progress shows the weak-spot tracker, learned words, accuracy trend and a minimal OKR readout ([PRD E06](../../../prd-deutsch-quest/prd-deutsch-quest.md#e06-progress-signals)).

## Outcome

Gokmen opens Progress and sees whether the top mistake categories shrink, how many words are learned, and the accuracy trend per level (OKR-5).

## OKRs

| ID | Measure | Baseline | Passable | Good | Excellent | How Measured | Owning Stories |
| --- | --- | --- | --- | --- | --- | --- | --- |
| OKR-5 | Mistakes in the top 3 categories per 100 graded answers, month 3 vs month 1, same level | n/a | −20% | −40% | −60% | Mistake tags | — |
| OKR-4 | Words that reach "learned" per month (Android only in v1) | 0 | 30 | 60 | 100 | Word store | — |
| OKR-1 | Days with ≥1 graded answer, per 30 days | not tracked | 15 | 22 | 27 | Session log, monthly | — |

## Invariants

Binding parent invariants, by handle; wording lives in the [initiative](../../initiative-deutsch-quest-v1.md#invariants): INV-10, INV-11, INV-14, INV-15.

## Done when

- Every shown number recalculates from stored records (INV-11).
- The accuracy trend appears after 5 sessions of the same exercise and level, grouped by each item's own level.
- The OKR readout shows OKR-1, OKR-2 (cold median with warm beside it), OKR-3 and OKR-8 from the Session rows.
- `ci.yml` stays green (INV-14).

## Boundaries

- Non-goal: "practise my weak spots" and readiness nudges; later.
- Open question: OQ-1 decides whether the OKR readout stays, changes or goes after the first month.

## References

- parent — _bmad-output/initiative-deutsch-quest-v1/initiative-deutsch-quest-v1.md, section Capabilities
- prd — _bmad-output/prd-deutsch-quest/prd-deutsch-quest.md, section Epic map
- architecture — _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md, AD-6, AD-14
- design — docs/DESIGN.md
- design — docs/EXPERIENCE.md

## Notes

- Waits on epic-first-exercise-end-to-end because: it needs graded answers with levels and mistake tags, and the Session row OKR fields.
- Waits on epic-saved-words because: it needs the Word store for learned words.
