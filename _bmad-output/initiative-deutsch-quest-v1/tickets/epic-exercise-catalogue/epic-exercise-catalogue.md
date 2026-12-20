---
type: epic
title: "Exercise catalogue"
parent: initiative-deutsch-quest-v1
covers: [E02, CAP-2, CAP-3]
okrs: [OKR-1, OKR-2, OKR-5, OKR-7]
invariants: [INV-1, INV-2, INV-3, INV-4, INV-8, INV-9, INV-12, INV-13, INV-14, INV-15, INV-17, INV-18]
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

# Exercise catalogue

## Description

The other 7 text exercises run on the E01 core, each with its prompt adapted into the shared frame, its tap-to-configure options, grading and mistake tags ([PRD E02](../../../prd-deutsch-quest/prd-deutsch-quest.md#e02-exercise-catalogue)).

## Outcome

Gokmen picks any of the 8 v1 exercises from the shelf and runs it to the end on either platform.

## OKRs

| ID | Measure | Baseline | Passable | Good | Excellent | How Measured | Owning Stories |
| --- | --- | --- | --- | --- | --- | --- | --- |
| OKR-1 | Days with ≥1 graded answer, per 30 days | not tracked | 15 | 22 | 27 | Session log, monthly | — |
| OKR-2 | Cold app start → first exercise question shown, incl. setup and AI reply (median); warm median beside it | n/a | ≤45 s | ≤30 s | ≤15 s | Timestamps and open kind in session log | — |
| OKR-5 | Mistakes in the top 3 categories per 100 graded answers, month 3 vs month 1, same level | n/a | −20% | −40% | −60% | Mistake tags | — |
| OKR-7 | Off-topic and injection attempts steered back, fixed test set | n/a | 28/30 | 30/30 | 60/60 incl. DE and TR | Manual guardrail CI job before each version tag and model change | — |

## Invariants

Binding parent invariants, by handle; wording lives in the [initiative](../../initiative-deutsch-quest-v1.md#invariants): INV-1, INV-2, INV-3, INV-4, INV-8, INV-9, INV-12, INV-13, INV-14, INV-15, INV-17, INV-18.

## Done when

- Every one of the 7 added exercises runs to the end on Android and iOS (CAP-2).
- Each exercise declares its expected-item rule and the app marks it finished only when that rule is met and every item is graded (AD-6).
- The guardrail test set gains per-exercise cases and still passes 28/30 or better (OKR-7, CAP-3).
- `ci.yml` stays green (INV-14).

## Boundaries

- Non-goal: listening and voice exercises (#4, #5, #6, #10); later or never per the PRD.
- Non-goal: the Level Checkpoint gate; later.

## References

- parent — _bmad-output/initiative-deutsch-quest-v1/initiative-deutsch-quest-v1.md, section Capabilities
- prd — _bmad-output/prd-deutsch-quest/prd-deutsch-quest.md, section Epic map
- architecture — _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md, AD-5 to AD-7
- design — docs/DESIGN.md
- design — docs/EXPERIENCE.md

## Notes

- Waits on epic-first-exercise-end-to-end because: it needs the session core, Tutor reply contract, prompt frame and Lückentext pattern.
