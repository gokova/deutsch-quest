---
name: DeutschQuest
status: final
updated: 2026-12-20
sources:
  - ../_bmad-output/prd-deutsch-quest/prd-deutsch-quest.md
  - ../_bmad-output/brief-deutsch-quest/brief-deutsch-quest.md
  - ../_bmad-output/ux-deutsch-quest/ux-system-deutsch-quest.md
  - ../_bmad-output/arch-deutsch-quest/arch-spine-deutsch-quest.md
---

# DeutschQuest · Experience spine

How the app behaves: surfaces, navigation, states, microcopy and flows. How it looks lives in [DESIGN.md](DESIGN.md). Mockups are on the [visual directions canvas](https://claude.ai/artifact/BWMzESaASrp31xfZS3pYcC) (direction D). This file wins over any mockup when they disagree.

## Foundation

- **Form factor:** phone first (Android and iOS with parity), portrait, single column. Tablets get a wider shelf grid and a centred chat (see DESIGN.md Layout).
- **UI system:** Material 3 in Compose Multiplatform, themed by `:core:ui` as in DESIGN.md. Platform conventions win for system back, keyboard and the per-app language setting.
- **Mental model: a practice gym.** Eight sibling exercises, picked by mood and time. There is no course path, no locked level and no streak. Levels are a setup choice, not progress gates.
- **Schemes:** dark and light. Settings offers System (default, follows the phone), Dark or Light.
- **Interface languages:** English, German and Turkish, all from string resources (INV-15). The tutor language is a separate setting.

## Information Architecture

| Surface | Reached from | Purpose |
|---|---|---|
| Onboarding (3 steps) | First launch only | Languages, AI key, done |
| Practice (home) | Nav tab, app open | Recent sessions + exercise shelf |
| Setup sheet | Exercise tile | Choose options, Start |
| Session | Start, Resume, Repeat | Chat with the tutor, graded answers, summary |
| Session review | Recent row "Review" | Read-only finished session + Repeat with these settings |
| Words | Nav tab | Browse, search and dismiss saved words |
| Word detail sheet | Word row | Source session, quiz history, dismiss or restore |
| Progress | Nav tab | Practice days, learned words, weak spots, accuracy, usage |
| Settings | Gear on Practice | Languages, theme, AI key, about |
| BYOK dialog | Skip on key step, (?) on key field, tapping an exercise with no key | Explains bring-your-own-key and what to set up |

- **Navigation chrome:** a bottom navigation bar with Practice, Words and Progress. Settings is a gear icon in the Practice header, not a tab.
- **The session is full screen:** the nav bar is hidden, and system back or the top-left back arrow returns to Practice.
- **Modal depth:** one level only. Sheets and dialogs never open other sheets. The BYOK dialog's "Add key" closes it and navigates to the key field.
- **Routes:** type-safe `@Serializable` routes per feature, as AGENTS.md requires. Onboarding is its own graph, shown when no onboarding-done flag is stored.

## Voice and Tone

UI microcopy only. The tutor's voice comes from the prompt frame, not from here.

| Do | Don't |
|---|---|
| Short, plain and adult: "Left 2 days ago · 2 of 5" | Cheerleading: "Awesome! Keep your streak alive!" |
| Say what happened and what's kept: "No connection. Answer saved." | "Error 503", "Something went wrong" |
| Name the next step on the button: "Resume", "Start", "Add key" | "OK", "Submit", "Continue" where a verb fits |
| Use German exercise names as they are (Lückentext, Fehlersuche) in every interface language | Translate exercise names |
| Sentence case everywhere, except the caps section labels | Title Case Buttons, exclamation marks |

## Component Patterns

Behaviour only. Visual specs are in DESIGN.md#components.

| Component | Behaviour rules |
|---|---|
| Recent section | On Practice above the shelf. Newest first, at most 5 (PRD session keeping). Collapsible with "Hide ▴ / Show ▾", and the choice persists. Hidden entirely when there's no history. Left sessions show **Resume**, finished ones show their score and **Review**. Expired sessions disappear. |
| Exercise tile | Tap opens the setup sheet. With no AI key stored, tap opens the BYOK dialog instead. |
| Setup sheet | Opens with the exercise's last choices pre-selected (first time: Level A1 and the middle option of each count row; there is no default-level setting). Rows are chips: **Level** (multi-select, at most two neighbouring levels, e.g. A2+B1; tapping a non-neighbouring level starts a new selection with just that level), **Count**, **Mode** where the exercise has one (Lückentext: Standard, Hard, Mixed; first time Standard), **Focus** where the exercise has one (preset chips the first time, then AI suggestions cached after each session, then "Tutor picks" and "Custom"), **Topic** (AI suggestions cached after each session, "Custom" always last, which opens an inline text field). One Go button: **Start**. |
| Starting while another session is active | No confirmation. The active session moves to Recent as Left (INV-16), and a snackbar says "{exercise} saved to Recent". |
| Pinned exercise text | Shown for exercises with a source text (Lückentext, Fehlersuche, Lesen, Satzumformung sets). Collapsed to about 3 lines; "Full text ▾" expands it in place and scrolls independently of the chat. A Lückentext word bank sits at the end of the pinned text, so the choices stay beside the blanks instead of scrolling away in the chat. |
| Composer | Free text in every exercise. Enter adds a new line and never sends. Sending happens only with the Send button. Grows to 6 lines, then scrolls. Placeholder: "Your answers, one per line…". Essay and Micro-Story show an expand icon that opens a full-screen editor with the same text. The draft survives leaving the session and failed sends while the app is running. It is held in memory only, so it is lost if the system kills the app. A sent answer is stored at once and always survives (INV-12, AD-18). |
| Grading card | Appears under the tutor's reply when the reply carries structured grading. One row per item, always fully expanded: glyph, item number and correct answer, "(you wrote …)" for wrong ones, the reason, and for wrong ones the mistake category (INV-13, INV-17). Mixed-level sessions show nothing extra per row, but each graded item is stored with its own level. |
| Tutor links | Shown as plain, non-tappable text (INV-3, INV-4). |
| Session summary card | Appended to the chat when the last item is graded. It shows the score (items) or rubric scores (Essay: 4 criteria 0–5; Micro-Story: target words, constraint, errors per 100 words), never mixed. For mixed levels it shows a per-level split ("B1 4/4 · A2 2/4"). Below that: saved-word chips (at most 5 outside the Vocabulary Loop), then keep-practising chips. The word chips show only new words: a candidate already in Words (it merges silently) or dismissed earlier is hidden. So there can be fewer than 5, and with none the row is not shown. |
| Saved-word chip ✕ | The chips are candidates, not saved words yet. ✕ drops that candidate, and nothing is saved for it. An Undo snackbar appears for 5 s. The remaining candidates are saved to Words when the user leaves the summary (a keep-practising chip, back, or starting another exercise). If the app is killed first, they are saved at the next app start (AD-3). |
| Keep-practising chips | **Repeat** (same options, fresh content), **Harder** (same exercise and the same levels, never a level change, including at B2: the tutor raises difficulty with denser texts, rarer words and trickier options; levels change only in the setup sheet), **New topic** (same options, opens the setup sheet on the Topic row), **Other exercise** (back to Practice). |
| Leaving a session | Back with no confirmation: the session becomes Left and appears first in Recent. Leaving a finished session's summary saves its remaining word candidates. |
| Session review | Read-only chat with grading. A footer with a secondary button "Repeat with these settings". |
| Words list | Filter chips: Android shows **Not asked yet · Practising · Learned · Dismissed**; iOS (no widget in v1) shows **Saved · Dismissed**. Search above the chips matches the normal form and the meaning. Newest first. |
| Not interested | Swipe a word row, or use its ⋯ menu, to dismiss it. It leaves the widget quiz at once, and a snackbar with Undo appears. Restore from the Dismissed filter or the detail sheet. A dismissed word is kept (soft delete), so later sessions never save it or offer it as a chip again. |
| Word detail sheet | Normal form, meaning in the tutor language, the exercise and date it was first saved from, quiz answers by day (Android), plus a Dismiss or Restore button. |
| Progress tab | Two stat tiles: practice days this month and learned words (iOS: saved words). Weak spots: the top categories with a trend versus last month. Accuracy: one row per exercise and level, shown once 5 sessions exist, until then "{n} more sessions to show a trend". Usage (time to first question, token cost estimate): visible to everyone, collapsed by default, temporary until v2 or v3 (OQ-1). |
| Settings | Interface language (Android 13+ and iOS: opens the OS per-app language setting; below Android 13 the row is hidden and the app follows the phone's language, AD-20), tutor language, **Theme: System · Dark · Light** (default System, which always follows the phone's setting), Gemini key (masked, Replace, Remove, (?) opens the BYOK dialog), app version. |

## State Patterns

| State | Surface | Treatment |
|---|---|---|
| First launch | App | Onboarding step 1. Languages are preset to English, with a big Next. |
| No AI key | Practice, exercise tile | Tiles stay visible. Tapping one opens the BYOK dialog with **Add key** and **Not now**. |
| No history | Practice | The Recent section is hidden and the shelf moves up. |
| Waiting for the first question | Session | Opens immediately with the header and setup summary, and a tutor bubble with a typing indicator. No full-screen spinner. |
| Waiting for grading | Session | The user bubble is shown at once, then a typing indicator. The Send button is disabled while waiting. |
| AI call failed | Session | A compact notice under the user bubble, right-aligned with it, in the error colour with a small icon: "No connection. Answer saved." with an outlined **Retry** on the same row. The buttons drop to a second row when they do not fit. Every failure below uses this notice. When the failure is all the screen shows (the exercise could not start), it is centred, in normal reading size without the icon, with the buttons on their own line. The typed text and session state are kept (INV-12). |
| Resumed with an unanswered answer | Session | When a session opens and its last message is the user's (no reply arrived, or the call failed), that bubble shows "No reply yet. Answer saved." with **Retry**, the same treatment as a failed call. It is never re-sent without a tap (AD-18). |
| Gemini server error or timeout | Session | "Gemini is busy. Answer saved." with **Retry**. |
| Unusable reply | Session | "No usable reply. Answer saved." with **Retry**. Send stays on. |
| Blocked reply | Session | "Reply blocked. Answer saved." with **Retry**. Send stays on. |
| Free-tier limit (rate limit) | Session | "Free limit reached. Wait a minute." with **Retry**. |
| Key rejected | Session, Settings | "Gemini key rejected." with **Check key**, which goes to the key field, and **Retry**. |
| Model retired | Session | "Model retired. Update the app." No Retry, because retrying can't help. Your answer is still kept, and Practice, Words and Progress still work (AD-19). |
| Offline | Session start, send | Same as a failed call. Practice, Words and Progress still work from local data. |
| Off-topic request | Session | The tutor declines in one sentence and restates the step (INV-2). No special UI. |
| Session expired | Recent | It disappears. Its graded answers, words and topics stay. |
| Empty Words | Words | "No saved words yet. Words from your sessions show up here." with a text button **Go to Practice**. |
| Empty filter | Words | "Nothing here yet." |
| Not enough data | Progress | Stat tiles show 0. Weak spots: "Weak spots appear after your first graded answers." Accuracy rows show the "{n} more sessions" line. |
| Saving a graded answer fails | Session | The earlier records stay unchanged (INV-9). A snackbar says "Couldn't save the last result." and the session continues. |

## Interaction Primitives

- Tap to act. Swipe only on Words rows (dismiss), with Undo. Long-press is left to system text selection, which works in all chat text so words can be copied.
- Bottom sheets for setup and word detail. Dialogs for the BYOK explanation and key-removal confirmation.
- Snackbars, one at a time, about 5 s, for reversible actions (Undo) and quiet confirmations.
- Leaving a session is never blocked or confirmed: everything resumes.
- Motion: short (150–250 ms) fades and slides only. The progress bar animates its fill. Reduce Motion turns animations into instant changes.
- **Banned:** streaks, XP, badges, mascots, confetti, locked levels, push re-engagement, carousels, full-screen loading spinners, auto-send on Enter.

## Accessibility Floor

No formal WCAG audit is in scope. This is the basic legibility floor:

- Touch targets are at least 48 dp, including the chip ✕ and icon-only buttons.
- Text contrast is at least 4.5:1 as drawn in both schemes (DESIGN.md#colors).
- Font scaling is honoured. German words wrap and are never truncated. Layouts must hold at 130% scale.
- Every icon-only button has a localized content description ("Send", "Settings", "Remove word"). Grading rows announce "Item 2, wrong. Correct: die. You wrote der. Reason… Category: Prepositions and their case."
- Correct and wrong are never told apart by colour alone: the glyph (✓, ✗) and the "(you wrote …)" text carry the meaning.
- Focus order follows reading order, and the composer keeps focus after a failed send.

## Inspiration & Anti-patterns

- **Lifted from training apps:** stations you pick freely, a strong "go" moment, quick resume.
- **Lifted from chat tutors (the Gemini workflow this replaces):** free-text answers and the conversational rhythm. Structure is added only where it helps (pinned text, grading card).
- **Rejected: course paths (Duolingo-style trees, locked units).** DeutschQuest's exercises are siblings, and the learner chooses.
- **Rejected: gamification (streaks, XP, hearts).** Progress is shown as evidence (weak spots, learned words, accuracy), never as pressure.
- **Rejected: answer slots or forms.** Free text fits answers like "Text sagt nichts dazu, weil …".

## Key Flows

### Flow 1: Tram-stop session (Gokmen, UJ-1 "Tram-stop session")

1. Gokmen opens the app on Practice.
2. They tap the **Lückentext** tile. The setup sheet opens with last time's choices (A2+B1, 8 items, topic "Reisen").
3. They tap **Start**. The session opens at once, and the first question arrives in under 30 s from app open (OKR-2).
4. Types three answers on three lines and tap **Send**. The grading card shows ✓ ✗ ✓, each with its reason.
5. The tram arrives, so they go back. The session is saved as Left, at the top of Recent.
6. At home, they tap **Resume** on the Recent row. The chat, pinned text and their position are all there.
7. They finish. The summary card shows "6 / 8 · B1 4/4 · A2 2/4" and offers 4 new words. They drop "der Ball, -e" with ✕.
8. **Climax:** they tap **Harder** and are back in a fresh round within seconds. The other 3 words were saved as they left the summary.

Failure path: at step 4 the network drops, so "No connection. Answer saved." appears. They tap Retry later and nothing was lost. If the phone kills the app in between, the sent answer comes back with Retry when they resume.

### Flow 2: A friend's first run (Deniz, UJ-2 "Friend's first run")

1. Deniz builds the app from the README and opens it. Onboarding step 1 shows the languages preset to English, and they tap **Next**.
2. Step 2, AI key: they paste their Gemini key. The (?) opens the BYOK dialog, which explains where to get a key and the free versus paid difference.
3. Step 3: done, then Practice with no Recent section, just the eight tiles.
4. They tap **Lesen R/F/?**, keep the defaults and tap **Start**.
5. **Climax:** the first question appears, less than 5 minutes after install (OKR-9).

Alternative: at step 2 Deniz taps **Skip**. The BYOK dialog explains that the app needs their own key. Later, tapping any tile opens the same dialog with **Add key**, which goes to the Settings key field.

### Flow 3: Words come back (Gokmen, UJ-3 "Words come back")

1. After sessions, the new words they kept on the summary are saved and merged by normal form.
2. On Android, the home-screen widget quizzes them over several days.
3. In **Words**, Gokmen opens *Not asked yet*, spots "die Daseinsvorsorge", which they don't care about, and swipe it to dismiss. Undo shows for 5 s.
4. **Climax:** in *Learned*, they see words that came back three days in a row.

iOS: the Words tab shows Saved and Dismissed only, and dismissing works the same.

### Flow 4: Check progress (Gokmen, UJ-4 "Check progress")

1. Gokmen opens **Progress**.
2. They see 18/30 practice days and 42 learned words.
3. Weak spots: *Case endings* is shrinking (↘ −18%), *Word order* is growing (↗ +5%).
4. Accuracy: *Lückentext B1* is trending up at 78%, and *Lesen B2* says "3 more sessions to show a trend".
5. **Climax:** the evidence says what to practise next, so they go to Practice and pick Satzumformung with focus on word order.
