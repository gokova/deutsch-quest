---
name: DeutschQuest · Night gym
description: A dark-first practice gym for adult German learners. Bold, quick and calm under pressure, with one lime "go" accent and quiet, readable corrections.
status: final
updated: 2026-12-19
sources:
  - ../_bmad-output/prd-deutsch-quest/prd-deutsch-quest.md
  - ../_bmad-output/ux-deutsch-quest/ux-system-deutsch-quest.md
  - https://claude.ai/artifact/BWMzESaASrp31xfZS3pYcC (direction D and its light scheme)
colors:
  # Dark scheme (designed first)
  surface-base-dark: '#111214'
  surface-raised-dark: '#1C1E22'
  surface-high-dark: '#26292E'
  surface-highest-dark: '#33363C'
  border-dark: '#33363C'
  outline-dark: '#44484F'
  ink-primary-dark: '#F2F2F0'
  ink-body-dark: '#C9CCD1'
  ink-secondary-dark: '#A3A7AE'
  go-text-dark: '#D4F23C'
  correct-dark: '#4ADE80'
  wrong-dark: '#FF8A7A'
  wrong-tint-dark: '#3A2220'
  on-wrong-tint-dark: '#D9C3BF'
  # Light scheme
  surface-base: '#F6F7F5'
  surface-raised: '#FFFFFF'
  surface-high: '#ECEEEA'
  surface-highest: '#E1E5DC'
  border: '#DADDE0'
  outline: '#C4C8CC'
  ink-primary: '#15171A'
  ink-body: '#3F444B'
  ink-secondary: '#5B6068'
  go-text: '#4B5E00'
  correct: '#1E7A46'
  wrong: '#B42318'
  wrong-tint: '#FCE9E7'
  on-wrong-tint: '#5A2A24'
  # Shared by both schemes
  go: '#D4F23C'
  on-go: '#111214'
typography:
  display:
    fontFamily: Space Grotesk
    fontSize: 30sp
    fontWeight: 700
    lineHeight: 36sp
  headline:
    fontFamily: Space Grotesk
    fontSize: 20sp
    fontWeight: 700
    lineHeight: 26sp
  title:
    fontFamily: Space Grotesk
    fontSize: 16sp
    fontWeight: 700
    lineHeight: 22sp
  body:
    fontFamily: Inter
    fontSize: 15sp
    fontWeight: 400
    lineHeight: 22sp
  reading:
    fontFamily: Inter
    fontSize: 16sp
    fontWeight: 400
    lineHeight: 26sp
  body-small:
    fontFamily: Inter
    fontSize: 13sp
    fontWeight: 400
    lineHeight: 19sp
  meta:
    fontFamily: Inter
    fontSize: 12sp
    fontWeight: 400
    lineHeight: 16sp
  section-label:
    fontFamily: Inter
    fontSize: 11sp
    fontWeight: 600
    lineHeight: 14sp
    letterSpacing: 0.1em
  button:
    fontFamily: Space Grotesk
    fontSize: 14sp
    fontWeight: 700
    lineHeight: 18sp
rounded:
  xs: 4dp
  sm: 8dp
  md: 14dp
  lg: 16dp
  xl: 24dp
  full: 9999dp
spacing:
  none: 0dp
  micro: 2dp
  extraSmall: 4dp
  small: 8dp
  iconSmall: 12dp
  medium: 16dp
  large: 24dp
  extraLarge: 32dp
  extraExtraLarge: 48dp
  huge: 64dp
  screenHorizontal: 20dp
  sheetHorizontal: 20dp
  cardPadding: 12dp
  minTouchTarget: 48dp
  progressBarHeight: 8dp
components:
  button-go:
    background: '{colors.go}'
    text: '{colors.on-go}'
    typography: '{typography.button}'
    shape: '{rounded.full}'
    minHeight: '{spacing.minTouchTarget}'
  button-secondary:
    background: transparent
    border: '{colors.outline-dark} / {colors.outline}'
    text: '{colors.ink-primary-dark} / {colors.ink-primary}'
    shape: '{rounded.full}'
  button-text:
    text: '{colors.go-text-dark} / {colors.go-text}'
  exercise-tile:
    background: '{colors.surface-raised-dark} / {colors.surface-raised}'
    name: '{typography.title}'
    descriptor: '{typography.meta}'
    shape: '{rounded.md}'
    padding: '{spacing.cardPadding}'
  recent-row:
    background: '{colors.surface-raised-dark} / {colors.surface-raised}'
    shape: '{rounded.lg}'
  choice-chip-selected:
    background: '{colors.go}'
    text: '{colors.on-go}'
    shape: '{rounded.full}'
  choice-chip:
    background: '{colors.surface-high-dark} / {colors.surface-high}'
    text: '{colors.ink-primary-dark} / {colors.ink-primary}'
    shape: '{rounded.full}'
  bubble-tutor:
    background: '{colors.surface-high-dark} / {colors.surface-high}'
    text: '{typography.body}'
    shape: '{rounded.lg}, tail corner {rounded.xs}'
  bubble-user:
    background: '{colors.surface-highest-dark} / {colors.surface-highest}'
    text: '{typography.body}'
    shape: '{rounded.lg}, tail corner {rounded.xs}'
  grading-card:
    background: '{colors.surface-raised-dark} / {colors.surface-raised}'
    shape: '{rounded.lg}'
  grading-row-wrong:
    background: '{colors.wrong-tint-dark} / {colors.wrong-tint}'
    glyph: '{colors.wrong-dark} / {colors.wrong}'
    reason: '{colors.on-wrong-tint-dark} / {colors.on-wrong-tint}'
    shape: '{rounded.sm}'
  grading-row-correct:
    background: transparent
    glyph: '{colors.correct-dark} / {colors.correct}'
    reason: '{colors.ink-secondary-dark} / {colors.ink-secondary}'
  composer:
    background: '{colors.surface-raised-dark} / {colors.surface-raised}'
    border: '{colors.border-dark} / {colors.border}'
    shape: '{rounded.lg}'
  progress-bar:
    track: '{colors.surface-high-dark} / {colors.surface-highest}'
    fill: '{colors.go}'
    fillEdge: 'none / 1.5dp {colors.go-text}'
    height: '{spacing.progressBarHeight}'
  nav-bar:
    background: '{colors.surface-base-dark} / {colors.surface-base}'
    indicator: '{colors.go}'
    indicatorText: '{colors.on-go}'
---

# DeutschQuest design system · Night gym

Mockups: [visual directions canvas](https://claude.ai/artifact/BWMzESaASrp31xfZS3pYcC) (direction D, plus "D · Night gym, light"). This file and [EXPERIENCE.md](EXPERIENCE.md) win over any mockup when they disagree.

## Brand & Style

DeutschQuest is a **practice gym**, not a course. There's no path, no locked levels, no streaks and no mascots. There are eight sibling exercises, and the learner picks one the way you pick a station at the gym. The look follows from that. It's dark first, with bold geometric headings (Space Grotesk), plain readable body text (Inter), chunky tiles, and one signal-lime accent that means "go".

It's also exam practice for adults. Energy lives in the chrome (starting, resuming, progress). The tutor's corrections stay calm and readable: quiet glyphs, a soft tint on wrong answers, and the reason always spelled out.

Dark is designed first, and light is a full peer scheme. By default the app follows the system setting, and Settings can pin Dark or Light.

## Colors

The palette is near-neutral greys plus one accent and two grading colours. Each dark token has a light partner without the `-dark` suffix, and `go` and `on-go` are shared.

- **Go lime (`{colors.go}` #D4F23C)** is the only brand colour. It's used **only as a fill**, always with `{colors.on-go}` text: the Go button (Start, Resume, Send), the selected choice chip, the active nav indicator and the progress-bar fill. Never use it for decoration, grading or illustrations.
- **Go text (`{colors.go-text-dark}` / `{colors.go-text}`)** is the lime when it has to be text: text buttons ("Hide", "Full text"), links in app chrome, the step counter, focus rings. In light mode it turns into deep olive #4B5E00 because lime text on white is unreadable.
- **Surfaces** stack by tone, not shadow: `surface-base` for the screen, `surface-raised` for tiles, cards, sheets and the composer, `surface-high` for tutor bubbles and tracks, and `surface-highest` for the user's own bubbles.
- **Ink**: `ink-primary` for titles and answers, `ink-body` for long German text (pinned exercise text, reading passages), `ink-secondary` for descriptors, timestamps and grading reasons.
- **Correct (`correct`) and wrong (`wrong`)** colour only the ✓ and ✗ glyphs, the mistake-category label and the weak-spot bars. A wrong row also gets `wrong-tint` behind it with `on-wrong-tint` reason text. Never fill a whole message or button with them.
- **Failure notice:** the tutor failure notice uses `error` for its icon and one-line text, with no fill.

**Material 3 mapping** (in `:core:ui` `DeutschQuestColors.kt` / `ExtendedColors.kt` / `Theme.kt`):

| M3 role | Dark | Light |
|---|---|---|
| `primary` / `onPrimary` | go-text-dark / on-go | go-text / #FFFFFF |
| `primaryContainer` / `onPrimaryContainer` | go / on-go | go / on-go |
| `background`, `surface` | surface-base-dark | surface-base |
| `surfaceContainer` | surface-raised-dark | surface-raised |
| `surfaceContainerHigh` | surface-high-dark | surface-high |
| `surfaceContainerHighest` | surface-highest-dark | surface-highest |
| `onSurface` / `onSurfaceVariant` | ink-primary-dark / ink-secondary-dark | ink-primary / ink-secondary |
| `outlineVariant` / `outline` | border-dark / outline-dark | border / outline |
| `error` / `errorContainer` / `onErrorContainer` | wrong-dark / wrong-tint-dark / on-wrong-tint-dark | wrong / wrong-tint / on-wrong-tint |

`correct`, `ink-body` and the grading tints have no M3 slot. Expose them as an extended `DeutschQuestColors` object through a `CompositionLocal` in `:core:ui` (for example `MaterialTheme.extendedColors.correct`), never as raw `Color(0xFF…)` in features.

Contrast as drawn: every text token passes 4.5:1 on the surfaces it sits on in its own scheme (for example ink-secondary on surface-raised is 6.9:1 dark and 6.5:1 light, and go-text on white is 7.3:1).

## Typography

There are two families, bundled as Compose resources (both under the SIL Open Font License): **Space Grotesk** for display, headline, title and buttons, and **Inter** for everything you read.

| Token | Use |
|---|---|
| `display` 30/36 | Screen titles: "Let's train", "Words", "Progress" |
| `headline` 20/26 | Session title, sheet titles, dialog titles |
| `title` 16/22 | Exercise tile names, recent-row names, word normal forms |
| `body` 15/22 | Chat messages, answers, settings rows |
| `reading` 16/26 | Pinned exercise text and reading passages, in `ink-body` |
| `body-small` 13/19 | Grading rows, summary details |
| `meta` 12/16 | Descriptors, timestamps, "2 of 5" |
| `section-label` 11/14, caps, +0.1em | Section labels: RECENT, STATIONS |
| `button` 14/18 | All buttons and chips |

Sizes are `sp` and follow the system font scale. German compounds are long, so tile names may wrap to two lines rather than being truncated.

## Layout & Spacing

Use the `MaterialTheme.spacing` scale (4 / 8 / 12 / 16 / 24 / 32 / 48 / 64 dp). Screen edges use `screenHorizontal` (20 dp). Tiles and cards use `cardPadding` (12 dp) inside and `small` (8 dp) between each other. Sections are separated by `medium` to `large`.

Phone first, portrait, single column. The exercise shelf is a 2-column grid of equal tiles. On widths of 600 dp and up it becomes 3 or 4 columns, and the session screen caps its chat at 640 dp centred.

## Elevation & Depth

No drop shadows. Depth comes from tone: base, then raised, then high, then highest. A bottom sheet is `surface-raised` over a scrim. Nothing floats except the snackbar.

## Shapes

| Token | Use |
|---|---|
| `xs` 4 dp | Bubble tail corner |
| `sm` 8 dp | Grading rows, small tags |
| `md` 14 dp | Exercise tiles, settings icon button |
| `lg` 16 dp | Recent rows, cards, bubbles, the grading card, the composer |
| `xl` 24 dp | Bottom-sheet top corners, dialogs |
| `full` | Go buttons, secondary buttons, choice chips, nav indicator, progress bar |

Rule of thumb: things you **press** are pills, and things that **hold content** are rounded rectangles.

## Components

- **Go button.** A pill in `go` with `on-go` text, at least 48 dp tall. There's only one per screen region: Start in the setup sheet, Resume on a recent row, Send in the composer (icon only, round, with a label for screen readers).
- **Secondary button.** An outlined pill in `outline` with `ink-primary` text: Review, Repeat with these settings.
- **Text button.** `go-text`, no container: Hide or Show Recent, Full text ▾, Undo.
- **Exercise tile.** `surface-raised`, `md` corners, name in `title`, descriptor in `meta` and `ink-secondary`. It never gets an icon pill or badge. All eight look equal.
- **Recent row.** `surface-raised`, `lg` corners. On the left, the name and level in `title`, plus state and progress in `meta`. On the right, Resume (Go button) for a left session or Review (secondary) for a finished one.
- **Choice chip** (setup sheet, Words filters, keep-practising). Unselected chips are `surface-high` with `ink-primary`. Selected chips are `go` with `on-go`. Saved-word chips on the session summary add a trailing ✕ with its own 48 dp target.
- **Pinned exercise text.** A `surface-raised` strip under the session header showing the first lines in `reading` and `ink-body`. Gap numbers are bold `ink-primary`. "Full text ▾" expands it in place.
- **Chat bubbles.** Tutor bubbles are `surface-high`, left-aligned, with the bottom-left tail corner. User bubbles are `surface-highest`, right-aligned, with the bottom-right tail corner, keeping line breaks as typed. Neither is lime.
- **Grading card.** One `surface-raised` card per tutor grading turn, holding one row per item. Each row has a glyph (✓ in `correct`, ✗ in `wrong`), then **item number · correct answer** in bold, then for wrong rows "(you wrote …)" in `ink-secondary`, then the reason on its own line, then for wrong rows the mistake category in `wrong`, `meta` weight 600. Wrong rows sit on `wrong-tint`. Never use coloured number pills or full-colour row fills.
- **Composer.** A multi-line text field on `surface-raised` with a `border` outline and `lg` corners. It grows from 1 to 6 lines, then scrolls. The Send button sits to its right, aligned to the bottom. An expand icon opens the full-screen editor for Essay and Micro-Story.
- **Session summary card.** `surface-raised`. Score in `headline` ("6 / 8", or rubric scores for open exercises), per-level split and mistake categories in `body-small`, then saved-word chips, then keep-practising chips.
- **Progress bar.** 8 dp tall with `full` corners and a `go` fill. In dark mode it sits on a `surface-high` track. In light mode lime is too close to the pale track, so the track is `surface-highest` and the fill gets a 1.5 dp `go-text` (olive) edge. No shadow.
- **Navigation bar.** Three destinations (Practice, Words, Progress). The active one is a `go` pill indicator with `on-go` label. Inactive ones are `ink-secondary`.
- **Stat tile** (Progress). `surface-raised`, a big number in `display`, a label in `meta`.
- **Weak-spot bar.** The category name in `body-small`, a bar in `wrong` at 70% alpha on a `surface-high` track, and a trend arrow with a percentage in `meta`.
- **Word row.** Normal form in `title` (`der Tisch, -e`), meaning in `meta`, and on Android a quiz-progress mark ("2/3 days") in `ink-secondary` on the right.

## Do's and Don'ts

| Do | Don't |
|---|---|
| Use lime only as a fill for go, selected and progress, always with `on-go` text | Use lime as text in light mode (use `go-text`), for grading, or as decoration |
| Show corrections with quiet ✓ and ✗ glyphs, a soft tint and a written reason | Use red or green number pills, full-colour bubbles, or confetti |
| Separate layers by tone | Use drop shadows or gradients |
| Treat all eight exercises as equal tiles | Use locks, stars, streaks, XP or mascots |
| Take every colour, size, radius and space from `:core:ui` tokens | Write `Color(0xFF…)`, raw `dp` or ad-hoc fonts in feature code |
| Design every screen in dark and light, and check both previews | Ship a screen that has only been looked at in one scheme |
| Let German words wrap | Truncate exercise names or word forms with an ellipsis |
