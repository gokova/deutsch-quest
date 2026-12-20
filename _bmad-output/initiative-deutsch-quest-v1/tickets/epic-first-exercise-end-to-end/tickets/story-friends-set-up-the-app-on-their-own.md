---
id: 2
type: story
title: "Friends set up the app on their own"
parent: epic-first-exercise-end-to-end
covers: [E01-REQ-20, E01-REQ-21, E01-REQ-22, E01-REQ-23, E01-REQ-24, E01-REQ-25, E01-REQ-26, E01-REQ-27, E01-REQ-28, E01-REQ-29, E01-REQ-30]
okrs: [OKR-9]
invariants: [INV-5, INV-7, INV-15]
context: [docs/DESIGN.md, docs/EXPERIENCE.md, _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md, _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end.md]
after: [1b]
refined: true
hitl: true
risk: medium
---

# Friends set up the app on their own

## Description

A friend builds from the README, passes the 3-step onboarding, adds or skips the key with BYOK help, and later edits every choice in Settings. It replaces story 1a's bare key screen. A person times one fresh install on a clean device against OKR-9.

## Requirements

- **E01-REQ-20 — Onboarding on first launch:** WHEN no onboarding-done flag is stored, the app shall open onboarding step 1.
- **E01-REQ-20 — English preset:** Onboarding step 1 shall preset the tutor language to English, with one Next tap to continue.
- **E01-REQ-20 — Onboarding done:** WHEN the user finishes step 3, the app shall store the onboarding-done flag.
- **E01-REQ-20 — Practice after onboarding:** WHEN the onboarding-done flag is stored, the app shall open on Practice.
- **E01-REQ-21 — Skip key:** WHEN the user taps Skip on the key step, the app shall show the BYOK dialog.
- **E01-REQ-22 — Key help:** WHEN the user taps (?) beside a key field, the app shall show the BYOK dialog.
- **E01-REQ-23 — No key on a tile:** WHEN the user taps a tile with no key stored, the app shall show the BYOK dialog with Add key and Not now.
- **E01-REQ-23 — Add key:** WHEN the user taps Add key, the app shall replace the dialog with the Settings key field.
- **E01-REQ-24 — Unreadable key:** IF the stored key cannot be decrypted, THEN the app shall treat the key as missing.
- **E01-REQ-25 — Settings entry:** WHEN the user taps the gear on Practice, the app shall open Settings.
- **E01-REQ-25 — Tutor language:** Settings shall let the user pick the tutor language from English, German and Turkish.
- **E01-REQ-25 — Theme choice:** Settings shall offer Theme as System, Dark and Light, with System as the default.
- **E01-REQ-25 — Key row:** Settings shall show the stored key masked, with Replace and Remove.
- **E01-REQ-25 — Remove confirmed:** WHEN the user taps Remove, the app shall ask for confirmation in a dialog before deleting the key.
- **E01-REQ-25 — Version:** Settings shall show the app version.
- **E01-REQ-26 — Theme follows phone:** WHILE the theme preference is System, the app shall follow the phone's dark or light setting.
- **E01-REQ-27 — Language row:** WHERE the device runs Android 13 or newer or iOS, the Interface language row shall open the OS per-app language setting.
- **E01-REQ-28 — Hidden row:** WHILE the device runs Android 12 or older, Settings shall hide the Interface language row.
- **E01-REQ-29 — README Android:** The README shall give the steps to build and install the Android app.
- **E01-REQ-29 — README iOS:** The README shall give the iOS build steps, including setting `TEAM_ID` in `iosApp/Configuration/Config.xcconfig`.
- **E01-REQ-29 — README reinstall:** The README shall explain the 7-day reinstall on a free Apple account and that data is kept.
- **E01-REQ-29 — README key:** The README shall explain where to get a Gemini key and the free versus paid difference.
- **E01-REQ-30 (OKR-9) — Timed setup:** WHEN a person follows the README on a clean device, the timed run shall reach the first question in 10 minutes or less.

## Invariants & Boundaries

- Binding invariants: `INV-5` (key stays encrypted), `INV-7` (key never leaks), `INV-15` (all text localized).
- Must not change: story 1a's key storage and story 1b's tutor client; this story only adds the screens around them.
- Must not change: Words and Progress tabs stay empty placeholders until E04 and E06.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| E01-REQ-20 | Fresh install | Step 1 with English preset; after step 3, Practice opens and a relaunch skips onboarding | UI test |
| E01-REQ-21, 22, 23 | Skip the key step, tap (?), tap the tile with no key, tap Add key | BYOK dialog each time; Add key lands on the Settings key field | UI test |
| E01-REQ-24 | Corrupt the stored ciphertext | App treats the key as missing; tile opens the BYOK dialog | Platform test |
| E01-REQ-25 | Replace, then Remove and confirm | Masked new key; after Remove, no key stored | UI test |
| E01-REQ-26 | System theme, phone switched dark then light | App follows each switch | UI test or manual |
| E01-REQ-27, 28 | Android 13 emulator and Android 12 emulator | Row opens the OS screen on 13; row absent on 12 | Manual on two emulators |
| E01-REQ-29, 30 | Clean device, README only, own key | First Lückentext question in ≤10 min | Timed manual run, time noted in the PR |

Verify: someone who has not built the app follows only the README on a clean device and reaches the first Lückentext question with their own key in 10 minutes or less.

## References

- parent — _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/epic-first-exercise-end-to-end.md, section Requirements
- design — docs/EXPERIENCE.md#information-architecture
- design — docs/EXPERIENCE.md#component-patterns
- design — docs/EXPERIENCE.md#key-flows
- design — docs/DESIGN.md, section Components
- architecture — _bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md (AD-9, AD-20)
- architecture — _bmad-output/initiative-deutsch-quest-v1/tickets/epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end/arch-epic-first-exercise-end-to-end.md#spine-impact-and-deferred

## Notes

- Person step: Gokmen or a friend times one fresh install on a clean device and records the time (OKR-9).
- Decision (2026-12-20): Stories 1a and 1b ship English resources only; this story adds `values-de` and `values-tr` for every string, so INV-15 holds at the end of the epic (story 1 grill-me, Gokmen).
- Assumption: The builder drafts the German and Turkish strings and Gokmen reviews them in the PR.
