---
type: epic
title: "Resume and recent sessions"
parent: initiative-deutsch-quest-v1
covers: [E03, CAP-4]
okrs: [OKR-3, OKR-1]
invariants: [INV-9, INV-10, INV-11, INV-12, INV-14, INV-15, INV-16]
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

# Resume and recent sessions

## Description

A session left at the tram stop continues at home; the app keeps 5 recent sessions and expires unfinished ones after 14 days ([PRD E03](../../../prd-deutsch-quest/prd-deutsch-quest.md#e03-resume-and-recent-sessions)).

## Outcome

Gokmen leaves a session mid-way and later finishes it from the Recent list, at the same step with its messages (OKR-3).

## OKRs

| ID | Measure | Baseline | Passable | Good | Excellent | How Measured | Owning Stories |
| --- | --- | --- | --- | --- | --- | --- | --- |
| OKR-3 | Of sessions left before the end, the share later finished | n/a | 50% | 70% | 85% | Session log | — |
| OKR-1 | Days with ≥1 graded answer, per 30 days | not tracked | 15 | 22 | 27 | Session log, monthly | — |

## Invariants

Binding parent invariants, by handle; wording lives in the [initiative](../../initiative-deutsch-quest-v1.md#invariants): INV-9, INV-10, INV-11, INV-12, INV-14, INV-15, INV-16.

## Done when

- A left session resumes at the same step with its messages on Android and iOS.
- A resumed session that ends with the user's message shows Retry and never re-sends silently (AD-18).
- Only the 5 most recent sessions stay in history, and an unfinished session's messages are removed after 14 days while its items, grades and Session row stay (AD-14).
- The Session row counts left and resumed events (OKR-3).
- `ci.yml` stays green (INV-14).

## Boundaries

- Non-goal: saved drafts; composer text lives in memory only (AD-18).

## References

- parent — _bmad-output/initiative-deutsch-quest-v1/initiative-deutsch-quest-v1.md, section Capabilities
- prd — _bmad-output/prd-deutsch-quest/prd-deutsch-quest.md, section Epic map
- architecture — _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md, AD-6, AD-8, AD-14, AD-18
- design — docs/DESIGN.md
- design — docs/EXPERIENCE.md

## Notes

- Waits on epic-first-exercise-end-to-end because: it needs the stored session, messages, Exercise item ledger and Session row.
