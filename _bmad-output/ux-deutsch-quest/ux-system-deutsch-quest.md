---
title: "DeutschQuest v1 — System UX Design"
template: ux-system
version: 1.0.0
status: final
created: "2026-12-19"
updated: "2026-12-20"
companions: [../../docs/DESIGN.md, ../../docs/EXPERIENCE.md]
sources:
  - ../prd-deutsch-quest/prd-deutsch-quest.md (final PRD)
  - ../brief-deutsch-quest/brief-deutsch-quest.md (final product brief)
  - https://claude.ai/artifact/BWMzESaASrp31xfZS3pYcC (visual directions canvas)
---

# DeutschQuest v1 — System UX Design

This is the router for the UX system. The two contracts that builders cite live in `docs/`, because AGENTS.md makes `docs/DESIGN.md` the canonical design system:

- [DESIGN.md](../../docs/DESIGN.md): visual tokens (dark and light), Material 3 mapping, components.
- [EXPERIENCE.md](../../docs/EXPERIENCE.md): surfaces, navigation, behaviour, states, microcopy, flows.

Both win over the mockups when they disagree.

## Table of Contents
- [Design brief and foundation](#design-brief-and-foundation)
- [Visual identity and tokens](#visual-identity-and-tokens)
- [Information architecture](#information-architecture)
- [Component and state patterns](#component-and-state-patterns)
- [Interaction and accessibility](#interaction-and-accessibility)
- [Key system flows](#key-system-flows)
- [Artifacts and handoffs](#artifacts-and-handoffs)
- [Open questions](#open-questions)

## Design brief and foundation
Phone-first Compose Multiplatform app (Android and iOS with parity) on Material 3, themed only through `:core:ui`. It replaces the earlier "Soft & Modern" starter, which came from another project. Settled with Gokmen on 2026-12-19: the app is a **practice gym** of eight sibling exercises, not a course path. Builds on the [PRD](../prd-deutsch-quest/prd-deutsch-quest.md) journeys UJ-1 to UJ-4 and its invariants.

## Visual identity and tokens
Direction **D · Night gym**, picked from six explored directions: dark first with a full light peer scheme, Space Grotesk headings, Inter body text, and one lime "go" accent used only as a fill (deep olive when it must be text in light mode). Corrections are quiet: ✓ and ✗ glyphs in one grouped grading card, a soft tint on wrong rows, and the reason on its own line. See [DESIGN.md](../../docs/DESIGN.md).

## Information architecture
Bottom navigation with Practice, Words and Progress, and Settings behind a gear on Practice. Practice is a collapsible Recent list (at most 5) above an equal 8-tile shelf. Setup is a bottom sheet, and the session is full screen. See [EXPERIENCE.md#information-architecture](../../docs/EXPERIENCE.md#information-architecture).

## Component and state patterns
Key decisions from Gokmen: level is multi-select (two neighbouring levels), answers are free text in a growing multi-line composer (Enter never sends), long exercise text is pinned at the top, the session summary offers saved-word chips with ✕, and the Words tab lets you browse by state and dismiss early. See [EXPERIENCE.md#component-patterns](../../docs/EXPERIENCE.md#component-patterns) and [#state-patterns](../../docs/EXPERIENCE.md#state-patterns).

## Interaction and accessibility
No streaks, XP, mascots or locked levels. Leaving is never blocked. No formal WCAG audit, only a legibility floor: 48 dp targets, 4.5:1 text contrast in both schemes, font scaling, and meaning never carried by colour alone. See [EXPERIENCE.md#accessibility-floor](../../docs/EXPERIENCE.md#accessibility-floor).

## Key system flows
Tram-stop session (UJ-1), friend's first run (UJ-2), words come back (UJ-3), check progress (UJ-4). See [EXPERIENCE.md#key-flows](../../docs/EXPERIENCE.md#key-flows).

## Artifacts and handoffs
- [Visual directions canvas](https://claude.ai/artifact/BWMzESaASrp31xfZS3pYcC): A–F explored, **D** chosen, plus "D · Night gym, light".
- Build handoff: E01 stories replace `:core:ui` `Color.kt`, `Type.kt`, `Shape.kt` and `Spacing.kt` values with these tokens, add an extended-colours `CompositionLocal` (correct, ink-body, grading tints), and bundle the Space Grotesk and Inter font files as Compose resources.

## Open questions

| Question | Owner | Revisit when |
|---|---|---|
| Usage readout is temporary (OQ-1). | Gokmen | v2 / v3 |

**Resolved with Gokmen (2026-12-19):**
- **Per-item levels:** closed 2026-12-20 by the [architecture spine](../arch-deutsch-quest/arch-spine-deutsch-quest.md) (AD-6). Each Exercise item carries a hidden level, set when the tutor writes it and never shown during the exercise. The PRD (v1.8) holds the multi-level session model.
- **Harder** never changes the level, B2 included. It raises difficulty within the chosen levels, and levels change only in the setup sheet.
- **Theme:** Settings offers System (default, follows the phone), Dark and Light. This adds a theme preference to the PRD's Settings noun.
