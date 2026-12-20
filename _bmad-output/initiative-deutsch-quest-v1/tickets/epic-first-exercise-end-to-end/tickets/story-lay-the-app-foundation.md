---
id: 1a
type: story
title: "Lay the app foundation"
parent: epic-first-exercise-end-to-end
covers: [E01-REQ-13, E01-REQ-15, E01-REQ-16, E01-REQ-17, E01-REQ-18, E01-REQ-19]
okrs: []
invariants: [INV-5, INV-7, INV-14, INV-15]
context: [docs/DESIGN.md, docs/EXPERIENCE.md, _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md, _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end.md]
after: []
refined: true
hitl: true
risk: medium
---

# Lay the app foundation

## Description

The app builds and runs on Android 7+ and iOS 16+ in the Night gym theme, opens one Room 3 database with the E01 tables on both platforms, and saves a Gemini key encrypted from a bare key screen. It makes no AI call: it lays the new modules, deletes the starter template and turns on both CI jobs, so story 1b can start with the contract probe. Gokmen marks both CI jobs as required checks on main.

## Requirements

- **E01-REQ-13 — Key screen on launch:** WHEN the app launches with no key stored, the app shall open the key screen.
- **E01-REQ-13 — Practice after save:** WHEN the user saves a key on the key screen, the app shall open Practice.
- **E01-REQ-13 — Key stored encrypted:** WHEN the user saves a key, the app shall store only its ciphertext in the platform key store.
- **E01-REQ-13 — Key masked:** The key screen shall show a saved key only masked.
- **E01-REQ-13 — Reopen key screen:** WHEN the user taps the key action on Practice, the app shall open the key screen.
- **E01-REQ-13 — Replace key:** WHEN the user saves a new key on the key screen, the app shall replace the stored ciphertext.
- **E01-REQ-15 — Tokens:** Every screen shall take colours, type, shapes and spacing only from the `:core:ui` Night gym tokens, in dark and light.
- **E01-REQ-15 — Fonts:** The app shall bundle Space Grotesk and Inter as Compose resources.
- **E01-REQ-15 — English strings:** Every user-facing string shall come from the English `values/strings.xml` Compose resources.
- **E01-REQ-16 — Template gone:** The repo shall contain no `:feature:template` module and no README note about it.
- **E01-REQ-17 — Android floor:** The Android app shall install and run on Android 7 (API 24).
- **E01-REQ-17 — iOS floor:** The iOS app shall install and run on iOS 16.
- **E01-REQ-17 — Database on both platforms:** The app shall open its Room 3 database with the E01 tables on Android and on iOS.
- **E01-REQ-18 — Backup off:** The Android app shall declare backup disabled.
- **E01-REQ-19 — Android job:** WHEN a PR or push lands, `ci.yml` shall run detekt, the common tests and `assembleDebug` on Linux.
- **E01-REQ-19 — iOS job:** WHEN a PR or push lands, `ci.yml` shall run the iOS simulator tests and a Compose UI smoke test on macOS.

## Invariants & Boundaries

- Binding invariants: `INV-5` (key stays encrypted), `INV-7` (key never leaks), `INV-14` (CI stays green), `INV-15` (all text localized).
- Must not change: no tutor call, no Gemini client and no session screen; story 1b adds them.
- Must not change: the key screen is a bare stand-in; story 2 replaces it with onboarding and Settings.
- Must not change: the database has no migrations; a schema change wipes it until the first version tag on main (AD-11).

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| E01-REQ-13 | First launch; save a key; tap the key action on Practice; save a second key | Key screen first; Practice after save; key shown masked; second key replaces the first | UI test; ViewModel test with a fake key store |
| E01-REQ-13 | Read the stored key bytes after a save | Only ciphertext in storage; the plain key appears in no stored file or log | Platform test on Android and iOS |
| E01-REQ-15 | Key screen and Practice in dark and light | Night gym colours, Space Grotesk and Inter; no raw colour or size in feature code | Previews; detekt; review |
| E01-REQ-16, 17, 18 | Read the build files and the repo | No template module or README note; minSdk 24; iOS target 16.0; backup disabled | Build files; review |
| E01-REQ-17 | Write and read one row of each E01 table | Rows read back on Android and on iOS | Android host test; iOS simulator test |
| E01-REQ-19 | Open a PR | Android and iOS jobs both run and pass | CI run |

Verify: on an Android phone and the iOS simulator, a first launch opens the key screen in Night gym, a saved key shows masked and Practice opens; `ci.yml` passes both jobs on the PR.

## References

- parent — _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/epic-first-exercise-end-to-end.md, section Requirements
- design — docs/DESIGN.md, sections Colors, Typography, Shapes, Components
- architecture — _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end.md#codebase-grounding
- architecture — _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end.md#data-schema-and-migrations
- architecture — _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end.md#stack
- architecture — _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end.md#spine-impact-and-deferred
- architecture — _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md (AD-1, AD-2, AD-9, AD-11, AD-12, AD-15, AD-16, AD-17, AD-20)

## Notes

- Person step: Gokmen marks the Android and iOS jobs as required checks on main in GitHub.
- Decision (2026-12-20): Split from story 1 per the epic design's ticket changes; this half has no AI call (Gokmen).
- Decision (2026-12-20): WHEN no key is stored, the app opens the bare key screen on launch; after the save it opens Practice, which has an action to reopen the key screen to view the masked key or replace it (story 1 grill-me, Gokmen).
- Decision (2026-12-20): Story 1a ships English resources only and the tutor language stays English; story 2 adds `values-de` and `values-tr`, so INV-15 holds at the end of the epic (story 1 grill-me, Gokmen).
- Decision (2026-12-20): The database holds all five E01 tables from the epic design now, so story 1b adds no schema (Sofia, slicing).
- Assumption: The spine's three unchecked versions (KSP, sqlite-bundled, Material 3 alpha) are checked on Maven Central in this story, per the epic design's Stack section.
