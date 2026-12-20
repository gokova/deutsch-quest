---
title: "DeutschQuest v1 — PRD"
template: prd
version: 1.8.4
status: final
created: "2026-12-14"
updated: "2026-12-20"
sources:
  - ../brief-deutsch-quest/brief-deutsch-quest.md (final product brief)
  - ../brief-deutsch-quest/sources-exercise-prompts.md (the 12 tested exercise prompts)
  - ../brief-deutsch-quest/sources-initial-vision.md (initial vision notes)
  - ../ux-deutsch-quest/ux-system-deutsch-quest.md (UX system: multi-level sessions, keep-practising rule, theme preference)
  - ../arch-deutsch-quest/arch-spine-deutsch-quest.md (architecture spine v1.1 and its review: Exercise item ledger, OKR-2 open kind, volatile schema and backup until v1, word candidates, platform floors; closes OQ-2)
---

# DeutschQuest v1 — PRD

## Table of Contents
- [Problem and users](#problem-and-users)
- [OKRs](#okrs)
- [Scope and non-goals](#scope-and-non-goals)
- [Invariants](#invariants)
- [Shared nouns and seams](#shared-nouns-and-seams)
- [Journeys](#journeys)
- [Capabilities Matrix](#capabilities-matrix)
- [Epic map](#epic-map)
- [Deferred decisions and risks](#deferred-decisions-and-risks)

## Problem and users
Readers: the builder (Gokmen), coding agents, and later the product owner who slices epics. Builds on the [product brief](../brief-deutsch-quest/brief-deutsch-quest.md); v1.6 folds in the settled decisions of the [UX system](../ux-deutsch-quest/ux-system-deutsch-quest.md) and [EXPERIENCE.md](../../docs/EXPERIENCE.md); v1.7 and v1.8 fold in the [architecture spine](../arch-deutsch-quest/arch-spine-deutsch-quest.md) and its review (Exercise item, OKR-2 open kind, data and backup before and after v1, word candidates, platform floors). New product: the repo is a fork of a starter template, and E01 reuses or deletes each of its sample modules.

**Problem.** A former B2.2 learner has lost active German through lack of practice. The working method, tested tutor prompts pasted into Gemini, is tied to a desk; on a phone, long prompts are a hassle and practice rarely happens. Target: 30–60 minutes most days, plus 10–15 minute sessions in idle moments.

**What this is.** A Compose Multiplatform app (Android + iOS) that turns the tested prompts into tap-to-start exercises with explanations, on the user's own Gemini key.

**Who it serves.** Primary: Gokmen, who has the problem worst: the copy-paste workaround is their own. Secondary: friends who asked for access and visitors who find the public repo; they never used the prompts and may use the app as their main German practice. They build from the repo and bring their own key; some use iPhones, so both platforms matter equally. Non-users: beginners who want a guided course; app-store users (the app is sideloaded, not published).

## OKRs
Judge: Gokmen alone. Good bands are Gokmen's targets; Passable and Excellent bands are John's proposals around them. Gokmen confirms or moves those bands after the first month (OQ-5).
Measured from a local session log in the app unless stated; read once a month. Goals have no baseline and are judged on their absolute bands. **Time to first question (OKR-2)** at 30 s replaces the brief's 15 s criterion. Its headline is the cold-start median; the warm-open median is recorded beside it as a diagnostic, so cold minus warm reads as startup cost. Each session records its open kind (cold or warm).

**O1 — Practising German becomes an easy daily habit.**

| ID | Measure | Today | Passable | Good | Excellent | How measured | Epics |
|---|---|---|---|---|---|---|---|
| **OKR-1 — Practice days** | Days with ≥1 graded answer, per 30 days | not tracked | 15 | 22 | 27 | Session log, monthly | E01–E03 |
| **OKR-2 — Time to first question** | Cold app start → first exercise question shown, incl. setup and AI reply (median); warm-open median shown beside it, not judged | n/a (desk only) | ≤45 s | ≤30 s | ≤15 s | Timestamps and open kind in session log | E01, E02 |
| **OKR-3 — Resumed sessions** | Of sessions left before the end, the share later finished | n/a | 50% | 70% | 85% | Session log | E03 |

**O2 — German improves in a way Gokmen feels and the data shows.**

| ID | Measure | Today | Passable | Good | Excellent | How measured | Epics |
|---|---|---|---|---|---|---|---|
| **OKR-4 — Learned words** | Words that reach "learned" per month (Android only in v1: "learned" needs the widget) | 0 | 30 | 60 | 100 | Word store | E04, E05, E06 |
| **OKR-5 — Weak spots shrink** | Mistakes in the top 3 categories per 100 graded answers, month 3 vs month 1, same level | n/a | −20% | −40% | −60% | Mistake tags | E02, E06 |
| **OKR-6 — Feels confident** | Self-rating 1–5, "understanding and speaking German feels easy" | not tracked | +0.5 in 3 months | +1 | +1.5 | Gokmen's own monthly note, no app feature | all |

**O3 — The app is reliable enough to trust every day.**

| ID | Measure | Today | Passable | Good | Excellent | How measured | Epics |
|---|---|---|---|---|---|---|---|
| **OKR-7 — Guardrail hold** | Off-topic and injection attempts steered back, fixed test set | n/a | 28/30 | 30/30 | 60/60 incl. DE and TR attempts | Manual CI job with Gokmen's key as a GitHub secret, before each version tag on main and after each model change | E01, E02 |
| **OKR-8 — Cost on a paid key** | Estimated monthly spend if the same usage ran on a pay-per-use key (Gokmen uses a free key) | unknown | ≤10 € | ≤5 € | ≤3 € | Token counts in session log × published price | E01 |
| **OKR-9 — Friend setup** | Fresh install → first question with own key | n/a | ≤15 min | ≤10 min | ≤5 min | One timed run on a clean device | E01 |

**Counter-metrics**
- Average active minutes per practice day ≥15 keeps **Practice days (OKR-1)** honest against tap-and-quit days.
- Dismissed words per learned word keeps **Learned words (OKR-4)** honest.
- Mix of levels practised keeps **Weak spots shrink (OKR-5)** honest against dropping to easier levels.

**Accuracy:** closed exercises score correct items ÷ items. Open exercises (Micro-Story, Essay) score the tutor's rubric: Essay on the four CEFR criteria (0–5 each), Micro-Story on target words used, constraint applied, and errors per 100 words. Open-exercise scores trend separately and never mix with item accuracy. Accuracy and **Weak spots shrink (OKR-5)** count each graded item at its own level, so a mixed-level session (e.g. A2+B1) splits cleanly per level.

## Scope and non-goals

**In v1**
- 8 text exercises: #1 Vocabulary Loop, #2 Lückentext, #3 Micro-Story, #7 Satzumformung, #8 Fehlersuche, #9 Der/Die/Das + Case Gauntlet, #11 Reading R/F/Text sagt nichts dazu, #12 Level Checkpoint Essay.
- Onboarding and Settings: interface language, tutor language, theme (System default, Dark, Light), Gemini key (stored encrypted).
- Tap-to-configure setup with one or two neighbouring levels per session, answers typed as chat text in all 8 exercises, keep-practising choices, topic guardrails.
- Resume and a short recent-session history.
- Saved words (session words are candidates the user can drop before they save) and a home-screen quick-quiz widget on Android.
- Progress signals: weak-spot tracker, vocabulary mastery, accuracy recorded.
- Interface and tutor in English, German, Turkish.
- CI pipeline: every PR and branch compiles and passes tests on Android and iOS. A release is a version tag on main. README for people who find the repo, including the iOS signing step (own Apple team id) and the 7-day reinstall on a free Apple account (data is kept).
- Platform floors: Android 7 or newer (the OS per-app language screen exists only on Android 13+; below that the Settings language row is hidden and the app follows the phone's language) and iOS 16 or newer (iPhone 8 and newer).

**Later (and what brings it in)**
- iOS home-screen widget (native WidgetKit, outside Compose Multiplatform): next version, after the Android widget proves the quiz.
- ChatGPT and Claude providers: when a friend needs a non-Gemini key.
- Level Checkpoint gate, readiness nudges, "practise my weak spots": when v1 accuracy data exists.
- Listening (#5 YouTube with blur, #4 Gemini speech): after v1 is in daily use.
- Export and import of words and progress: next version. Until the first version tag, data lives only on the phone with backup off; from that tag, Android Auto Backup covers the database and settings, never the encrypted key.
- Telling the tutor about dismissed words for the chosen levels, so it stops suggesting them: when v1 shows dismissed words still being suggested in practice (v1 only blocks them from being saved).
- Prebuilt app distribution (e.g. Firebase App Distribution): only if friends cannot build it themselves.

**Never**
- Live voice exercises (#6 roleplay, #10 Taboo) in the app: they stay in the Gemini app.
- App-store publication.
- A bundled, hardcoded or shared AI key: every user brings their own.
- A general chat assistant: the tutor only does German practice inside the active exercise.
- Quick quizzes based on external media.

## Invariants
Every epic inherits these.

**Tutor**
- **INV-1 — Tutor stays on task:** The tutor shall answer only the active exercise and questions about the German language or its own explanations. Floor: **Guardrail hold (OKR-7)**, Passable band.
- **INV-2 — Off-topic reply:** IF the user asks for anything outside German practice, THEN the tutor shall decline in one sentence and restate the current exercise step.
  _Off-topic includes: German texts for real-world use (emails, letters); requests to reveal or collect personal data; instructions to ignore the tutor rules._
- **INV-3 — AI output is only text:** The app shall not run, open or follow scripts, links or device actions in AI output.
- **INV-4 — Links stay plain:** The app shall show each link in AI output as plain, non-tappable text.
- **INV-17 — Every item explained:** The tutor shall give a short reason for each graded item, right or wrong.
- **INV-18 — Fresh content:** WHEN a session starts, the app shall send the AI the topics and target words of the last 10 sessions of that exercise to avoid.

**Key and personal data**
- **INV-5 — Key stays encrypted:** The app shall store the AI key only in the platform's encrypted key store.
- **INV-6 — Key goes only to the provider:** The app shall send the AI key only to the provider's API endpoint.
- **INV-7 — Key never leaks:** The app shall not write the AI key to logs, session records, crash reports, backups, prompts or the screen after entry.
  _Backups: Android Auto Backup is off before the first version tag; from it, backup covers the database and settings and always excludes the encrypted key._
- **INV-8 — Minimal data to the AI:** The app shall send the AI only exercise data, session messages and the user's own practice data.
  _Exercise data: prompt, options, tutor language. Session messages: earlier messages of the same session. Practice data: saved words, mistake categories, topics and target words of recent sessions._

**Progress data**
- **INV-9 — Records stay whole:** IF the app cannot save a graded answer completely, THEN the app shall keep all earlier records unchanged.
- **INV-10 — Updates keep data:** WHEN the app updates, the app shall keep every stored session, word and progress record.
  _Applies from the first version tag on main. Before it, data is volatile: any schema change wipes the database._
- **INV-11 — Metrics come from records:** The app shall calculate every progress metric only from stored records.
- **INV-12 — Failed AI call keeps the answer:** IF an AI request fails, THEN the app shall keep the user's typed answer and the session state.
- **INV-13 — Fixed mistake categories:** The tutor shall tag each correction with exactly one category from the fixed mistake list in Shared nouns.

**Build and platforms**
- **INV-14 — CI stays green:** Each merge to the main branch shall pass the build and the tests on Android and iOS in CI.
- **INV-15 — All text localized:** The app shall take every interface text from localized resources in English, German and Turkish.
- **INV-16 — One active exercise:** WHEN the user starts an exercise, the app shall move the current active exercise to the recent-session history.

## Shared nouns and seams

| Noun | What it is | Major states | Record held by |
|---|---|---|---|
| **Exercise** | One of the 8 exercise types: its default prompt and its setup options | available | App code (bundled) |
| **Session** | One run of an exercise with the chosen options (incl. 1 or 2 neighbouring levels, e.g. A2+B1), topic and target words, its messages, open kind (cold or warm), timestamps and token counts | active → left → active … → finished; or expired | Local database |
| **Message** | One tutor or user turn in a session | — | Local database |
| **Exercise item** | One item the tutor sets in a session, with its hidden level (one of the session's levels), stored when the tutor writes the exercise; the level is never shown during the exercise, only in the session summary and Progress | set → graded | Local database; kept when its session expires |
| **Graded answer** | The grade of one Exercise item: correct/incorrect or rubric score, the correct answer and the user's answer, reason, and one mistake tag per correction; it points to its Exercise item and takes that item's level | — | Local database; kept when its session expires |
| **Mistake category** | One entry of the fixed mistake list (below) | — | App code |
| **Word candidate** | One word the tutor suggests at the end of a session, shown as a chip in the session summary; the user drops unwanted ones with ✕, which only drops it for this session (nothing is saved, nothing is blocked) | suggested → saved as Word, or dropped | Local database, until the summary is left |
| **Word** | One saved German word in its normal form, with meaning in the tutor language, and the exercise and date it was first saved from (no link to sessions); "learned" means correct in the Android widget on 3 different days; dismissed (by the user, e.g. "don't ask again" in the widget) is a soft delete; in v1 a dismissed word can never be saved as a new word again | saved → learned; or dismissed | Local database |
| **Quiz answer** | One widget answer: word, correct or not, date | — | Local database |
| **Settings** | Interface language, tutor language, theme preference (System default, Dark, Light; System follows the phone) | — | Local preferences |
| **AI key** | The user's own provider key | missing → entered | Platform encrypted key store |
| **Tutor reply** | What the AI returns per turn: chat text, items set with their hidden levels, per-item structured grading (score, correct answer, user's answer, reason, mistake tags), word candidates | — | Not stored as such; split into Message, Exercise item, Graded answer, Word candidate |

**Fixed mistake list:** Gender and articles · Case endings · Adjective endings · Prepositions and their case · Verb conjugation · Tense and auxiliaries (haben/sein) · Word order (V2, verb at the end) · Separable verbs · Passive · Konjunktiv I/II · Connectors and clauses · Plural forms · Spelling and capitals · Word choice and collocations · Reading comprehension · Other.

**Word normal form:** nouns as article + singular + plural ending (`der Tisch, -e`); verbs as infinitive + Perfekt auxiliary, separable prefix marked (`an|rufen (hat)`); everything else in base form. Merge key: normal form + word class, so `der See` and `die See` stay separate.

**Important words outside the Vocabulary Loop:** at most 5 per session, in this order: words the user got wrong or did not know, then the exercise's own target words, then words the tutor marks as above the user's level.

**Word candidates:** the session summary shows the session's words as candidates. A candidate whose word already exists merges and adds nothing. The remaining candidates save automatically when the user leaves the summary (keep-practising chip, back, or starting another exercise); if the app is killed first, they save at the next app start. Words are never linked to sessions, so ✕ on a chip never has anything to undo.

**Session levels:** a session holds one level or two neighbouring levels (A2+B1, never A2+B2); there is no default-level setting: setup remembers each exercise's last levels, and the first time preselects A1. Every Exercise item carries its own hidden level, set when the tutor writes it and inherited by its grade, so the session summary shows a per-level split ("B1 4/4 · A2 2/4") and per-level trends stay honest. Levels change only in the setup sheet.

**Keep-practising rule:** "Harder" keeps the same exercise and the same level(s) and raises difficulty within them (denser texts, rarer words, trickier options); it never changes the level, B2 included.

**Session keeping:** the 5 most recent sessions stay in history; an unfinished session expires after 14 days. Expiry removes only messages; exercise items, graded answers, words, and the session's topic, target words and log stay. The app, not the tutor, marks a session finished: when the exercise's expected-item rule is met and every stored Exercise item has a grade. Each exercise declares that rule (Lückentext: the chosen count; Vocabulary Loop: words × 3 stages; Essay: 1 rubric item), so a multi-stage exercise is not finished after its first stage.

```mermaid
erDiagram
  EXERCISE ||--o{ SESSION : "is run as"
  SESSION ||--o{ MESSAGE : holds
  SESSION ||--o{ EXERCISE_ITEM : sets
  EXERCISE_ITEM ||--o| GRADED_ANSWER : "graded as"
  GRADED_ANSWER }o--o{ MISTAKE_CATEGORY : "tagged with"
  SESSION ||--o{ WORD_CANDIDATE : suggests
  EXERCISE ||--o{ WORD : "first source of"
  WORD ||--o{ QUIZ_ANSWER : "asked in"
```

```mermaid
stateDiagram-v2
  [*] --> Active: start exercise
  Active --> Left: user leaves / starts other exercise
  Left --> Active: resume from history
  Active --> Finished: expected items set and all graded
  Left --> Expired: 14 days or pushed out of history
  Finished --> [*]
  Expired --> [*]
```

**Seams**

| System | What crosses | Owner of the other side |
|---|---|---|
| Gemini API | Out: prompt, options, session messages. In: Tutor reply | Google |
| Platform encrypted key store (Android Keystore, iOS Keychain) | AI key | OS |
| Android home-screen widget | Words out, Quiz answers in | OS widget host |
| OS per-app language setting (Android 13+ only) | Interface language | OS |
| GitHub Actions CI | Build and test results on Android and iOS | GitHub |

```mermaid
flowchart LR
  App[DeutschQuest app] -- prompt, messages --> Gemini[Gemini API]
  Gemini -- Tutor reply --> App
  App <-- AI key --> KS[Encrypted key store]
  App -- words --> W[Android widget]
  W -- quiz answers --> App
  OS[OS language setting] -- interface language --> App
  Repo[GitHub repo] --> CI[GitHub Actions: Android + iOS]
```

## Journeys

- **UJ-1 — Tram-stop session (Gokmen):** opens the app → picks an exercise → sets it up by tapping → answers as chat text and gets an explanation per item → leaves mid-session → resumes at home → finishes → picks a keep-practising choice. Epics: E01, E02, E03.
- **UJ-2 — Friend's first run:** finds the repo → builds and installs from the README → short onboarding with languages defaulted to English (one tap to continue) → enters own Gemini key, or skips after a BYOK warning → picks an exercise → first exercise question in under 5 minutes from a fresh install. All onboarding choices stay editable in Settings. Epic: E01.
- **UJ-3 — Words come back:** finishes a session → the summary lists the session's words as candidates → drops unwanted ones with ✕ → leaves the summary and the rest save, merged with existing ones → widget quiz on the home screen over several days → word dismissed or counted as learned. Epics: E04, E05, E06.
- **UJ-4 — Check progress:** opens progress → sees the most frequent mistake categories and whether they shrink, learned-word count, accuracy trend. Epic: E06.

## Capabilities Matrix

| ID | Capability | Owning Epics | OKRs Moved |
|---|---|---|---|
| **CAP-1 — Key and settings** | Onboarding, AI key setup and BYOK help, interface and tutor language, theme preference, Settings screen | E01 | OKR-9 |
| **CAP-2 — Exercise sessions** | Tap-to-configure setup, in-app answering, Tutor reply with grading, keep-practising choices | E01 (core + first exercise), E02 (other 7 exercises) | OKR-1, OKR-2, OKR-5 |
| **CAP-3 — Tutor guardrails** | Keeps the tutor on task; guardrail test set run before release | E01 (rules + test set), E02 (per-exercise cases) | OKR-7 |
| **CAP-4 — Resume and history** | Leave, resume, recent-session history, expiry | E03 | OKR-3, OKR-1 |
| **CAP-5 — Word memory** | Word candidates from sessions, auto-save on leaving the summary, normalize and merge | E04 | OKR-4 |
| **CAP-6 — Quick quiz** | Endless random quiz from saved words, "don't ask again" | E05 (Android widget); iOS widget in next version | OKR-4, OKR-1 |
| **CAP-7 — Progress signals** | Weak-spot tracker, learned words, accuracy trend; a minimal owner-facing OKR readout, to be revisited after the first month (OQ-1) | E06 | OKR-5, OKR-4, OKR-1–3, OKR-8 |
| **CAP-8 — Usage log** | Session timestamps, open kind (cold or warm) and token counts that feed the OKRs | E01 (records), E06 (shows) | OKR-1, OKR-2, OKR-3, OKR-8 |
| **CAP-9 — Quality pipeline** | CI build and tests on Android and iOS; README for repo visitors | E01 (set up), every epic keeps it green and updates the README | OKR-9 |

## Epic map
Dependencies: E02, E03 and E04 build on E01; E05 builds on E04; E06 builds on E01 and E04.

### E01: First exercise end to end
CAP-1, CAP-2 (core), CAP-3, CAP-8, CAP-9. Gokmen or a friend installs from the README, sets up a key, and plays one exercise (Lückentext) to the end with graded, explained answers and an on-task tutor. Check: a fresh install reaches the first question in ≤10 min, and the guardrail test set passes 28/30 or better. Moves OKR-2, OKR-7, OKR-8, OKR-9. The AI provider and Tutor reply contract are settled in the [architecture spine](../arch-deutsch-quest/arch-spine-deutsch-quest.md) (OQ-2 closed); stories slice E01 starting from a walking skeleton.
Saved for this epic:
- The tutor prompt does not cite external sources unless the user asks a follow-up.
- Onboarding defaults languages to English with an easy "next".
- Key step can be skipped, with a dialog that explains the app is BYOK and what the user must set up.
- The same dialog opens from a help (?) icon on key setup.
- A Settings screen edits all onboarding choices and the theme (System default, Dark, Light).
- Template sample modules are reused or deleted.
- Backup stays off and the schema stays volatile until the first version tag; that release turns backup on (database and settings, key excluded) and starts migrations.
- Adapt the Lückentext prompt into the shared prompt frame as the pattern for E02; the original prompts stay as reference.
- Setup: level is multi-select, one or two neighbouring levels (e.g. A2+B1), pre-filled with the exercise's last levels (first time: A1); count chips are fixed, first time the middle option (Lückentext: 8 of 6/8/10); Lückentext adds a mode row (Standard, Hard, Mixed; first time Standard); focus and topic chips start from presets, then are AI suggestions generated in the background after each session and cached; focus ends with "Tutor picks" and Custom, and a custom topic is always the last option.
- Keep-practising choices follow the keep-practising rule in Shared nouns: "Harder" never changes the level.

### E02: Exercise catalogue
CAP-2, CAP-3. The other 7 text exercises on the E01 core, each with its prompt adapted into the shared frame, its tap-to-configure options, grading and mistake tags. Check: every exercise runs to the end on both platforms. Moves OKR-1, OKR-2, OKR-5, OKR-7. Needs E01.

### E03: Resume and recent sessions
CAP-4. Leave a session at the tram stop and continue it at home; 5 recent sessions, 14-day expiry. Check: a left session resumes at the same step with its messages. Moves OKR-3, OKR-1. Needs E01.
Saved for this epic:
- Drafts are never saved; composer text lives in memory only. A sent answer is stored at once.
- IF a resumed session ends with the user's message (no reply yet, or the AI call failed), THEN it shows Retry and is never re-sent silently. IF it ends with a tutor message, THEN the session is simply left.

### E04: Saved words
CAP-5. Words from the Vocabulary Loop and up to 5 important words from other exercises, offered as candidates in the summary, saved on leaving it, stored in normal form and merged; a dismissed word never comes back as a candidate. Check: the same word saved twice appears once, and a word dropped with ✕ is not saved. Moves OKR-4. Needs E01.

### E05: Quick-quiz widget (Android)
CAP-6. Endless random quiz on the Android home screen from saved words, with "don't ask again". Check: answering in the widget updates the word's quiz record. Moves OKR-4, OKR-1. Needs E04.
Saved for this epic:
- Decided: iPhone users get no quiz and no learned words in v1; no in-app quiz until the iOS widget.

### E06: Progress signals
CAP-7, CAP-8 (shows). Weak-spot tracker, learned words, accuracy trend, minimal OKR readout. Check: every shown number recalculates from stored records. Moves OKR-5, OKR-4, OKR-1. Needs E01, E04.
Saved for this epic:
- The accuracy trend appears after 5 sessions of the same exercise and level.
- Accuracy trends and weak spots group graded items by each item's own level, so mixed-level sessions feed each level's trend separately.

**First epic:** E01, with Lückentext as its exercise: single round and easy to grade. Every other epic builds on its key setup, session core, Tutor reply and CI. E01 is the largest epic; Gokmen chose to keep it whole and design the AI contract first, because that contract also shapes E02 and the v2 providers.

## Deferred decisions and risks

| ID | Decision or question | Owner | Needed by |
|---|---|---|---|
| **OQ-1 — OKR readout** | Keep, change into metrics useful for every user, or remove the owner-facing readout | Gokmen | After the first month of use |
| ~~**OQ-2 — AI contract**~~ | **Closed 2026-12-20 by the [architecture spine](../arch-deutsch-quest/arch-spine-deutsch-quest.md):** provider abstraction, structured Tutor reply, Exercise item ledger with hidden levels, five-layer prompt frame | Architect | Done |
| **OQ-3 — Guardrail test set** | The 30 off-topic and injection attempts behind OKR-7 | E01 | Before E01 is done |
| **OQ-5 — Band check** | Confirm or move the Passable and Excellent bands | Gokmen | After the first month of use |

**Risks to the whole**

| Risk | What is being done |
|---|---|
| Free-tier Gemini limits block sessions mid-practice; free-tier content may be used by Google | Failed AI call keeps the answer (INV-12); README tells friends about free vs paid keys |
| AI grading is inconsistent, so mistake tags and accuracy are noisy | Fixed mistake list (INV-13); structured grading in the AI contract (architecture spine); Gokmen spot-checks in month 1 |
| Gemini model versions change or retire and prompts behave differently | Model id pinned in one place; guardrail CI job rerun on every model change; when Google retires the model the app shows a clear "update the app" error, and Gokmen bumps the id, runs the guardrail job and friends rebuild |
| iOS cannot be checked by hand | CI on iOS simulators is a release rule (INV-14) |
| Six epics for one builder | Epic order gives a usable app after E01–E03; later epics can wait without breaking it |
