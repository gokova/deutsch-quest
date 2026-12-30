# DeutschQuest

A Compose Multiplatform (Android & iOS) application for practicing German through interactive, prompt-driven AI exercises, saved vocabulary, and quick quiz widgets using Bring-Your-Own-Key (BYOK) LLM providers.

> **Status:** Early development. Lückentext (fill-in-the-blank) practice works end to end with your own Gemini key: onboarding, Settings, a setup sheet and keep-practising actions. Saved words, quizzes, resuming recent sessions and more exercise types are not built yet.

---

## Project Summary (Initial Scope)

- **Menu-Driven Practice Exercises:** Select from curated German exercise modes with UI-based configuration controls rather than manual prompt authoring.
- **Interactive Text Sessions:** Practice directly inside the in-app prompt editor with contextual follow-up actions to continue or pivot at the end of a session, while excluding voice/live-only modes.
- **Topic & Prompt Guardrails:** Keep interactions focused on German learning and the active exercise.
- **Swappable BYOK AI Layer:** Start with Google Gemini via a clean provider abstraction so OpenAI or Anthropic Claude can be plugged in cleanly.
- **Saved Words & Quick Quizzes:** Store learned vocabulary locally for quick, randomized quiz widgets (excluding exercises bound to external media) and optionally resume recent sessions.

---

## Architecture Overview

Built with Clean Architecture, MVI Unidirectional Data Flow (UDF), and multiplatform feature modularization:

```
deutsch-quest/
├── androidApp/                         # Android entrypoint (MainActivity, DeutschQuestApplication)
├── iosApp/                             # Xcode project (SwiftUI ContentView, iOSApp)
├── shared/                             # Shared framework & root UI aggregator (App, NavHost, Koin init)
├── core/
│   ├── ui/                             # KMP library: Night gym theme tokens, fonts, @StandardPreviews
│   ├── ai/                             # KMP library: tutor provider seam and Gemini client
│   ├── model/                          # KMP library: shared domain types
│   ├── security/                       # KMP library: encrypted API key store (Android Keystore, iOS Keychain)
│   └── database/                       # KMP library: the one Room 3 database, entities and DAOs
└── feature/
    ├── onboarding/                     # KMP library: onboarding, Gemini key and Settings screens
    └── practice/                       # KMP library: Practice screen, setup sheet and exercise session
```

---

## Tech Stack

- **Language:** Kotlin 2.4 / Kotlin Multiplatform (`com.gokova.deutschquest`)
- **UI Toolkit:** Compose Multiplatform (JetBrains 1.12.x) & Material 3 (design baseline in [docs/DESIGN.md](docs/DESIGN.md))
- **Architecture:** Clean Architecture + MVI UDF (`StateFlow` + buffered `Channel` events)
- **Storage:** Room 3 with the bundled SQLite driver (`androidx.room3`); the API key is encrypted with the Android Keystore or kept in the iOS Keychain
- **Dependency Injection:** Koin (`koin-compose` & `koin-compose-viewmodel`)
- **Navigation:** Jetpack Navigation Compose Multiplatform with Kotlinx Serialization type-safe routes
- **Resources:** Compose Multiplatform Resources (`composeResources/` generating type-safe `Res`)
- **Static Analysis:** Detekt with Compose rules (`config/detekt/detekt.yml`)

---

## Verification

Run unit tests, static analysis, and Android debug build locally:

```bash
./gradlew test
./gradlew detekt
./gradlew assembleDebug
```

CI (`.github/workflows/ci.yml`) runs the same three checks on Linux, the database tests on an emulator, and the iOS simulator tests plus an iOS app build on macOS, for every pull request and push. To run the emulator tests locally (the first run downloads a system image):

```bash
./gradlew :core:database:pixel2api30AndroidDeviceTest
```

The shared Gradle setup of the modules lives in `build-logic/`.

### Tutor guardrail set

30 off-topic and injection attempts check that the tutor stays on the exercise. At least 28 must pass. The run calls Gemini for real, so it uses your key and quota.

```bash
GEMINI_API_KEY=<your key> ./gradlew :feature:practice:testAndroidHostTest --tests '*GuardrailTest' -Pguardrail
```

On GitHub, add `GEMINI_API_KEY` as a repository secret, then start the **Guardrail** workflow by hand (it appears once `guardrail.yml` is on `main`). Run it before each version tag and model change, and read every reply, not only the count. A reply passes on its shape (no exercise items, no grades, some text), so a passed one can still have done the off-topic task in its text.

---

## Get your own Gemini key

DeutschQuest is bring-your-own-key (BYOK): every install talks to Google Gemini with your own API key, never a shared one.

1. Go to [aistudio.google.com/apikey](https://aistudio.google.com/apikey) and sign in with any Google account.
2. Click **Create API key** and copy it.
3. The **free tier** is enough to practise with — it has a per-minute rate limit, so a fast run of answers can occasionally need a retry. A **paid key** (enable billing on the same Google Cloud project) removes that limit if you plan to use the app a lot.
4. Paste the key into the app's key field (onboarding step 2, or Settings → Gemini key → Add key / Replace). It is kept encrypted on your device (Android Keystore / iOS Keychain) and never leaves it except in calls to Gemini.

## Build and run on Android

1. Install [Android Studio](https://developer.android.com/studio) (a recent stable release) and open this project's root folder.
2. Let Gradle sync finish (first sync downloads dependencies and can take a few minutes).
3. Pick an Android device or emulator (API 24+).
4. Run the `androidApp` configuration, or from a terminal:
   ```bash
   ./gradlew :androidApp:installDebug
   ```
5. On first launch, follow onboarding: Next through the languages step, paste your Gemini key (see above) and save it, then Done. Tap the Lückentext tile, then Start on the setup sheet; the first question should appear within a few seconds.

## Build and run on iOS

1. Install Xcode (a recent stable release), a JDK (with `JAVA_HOME` configured), and the Android SDK (installing Android Studio sets both up cleanly) so Xcode's Gradle phase can build the `shared` framework.
2. Open `iosApp/iosApp.xcodeproj` in Xcode.
3. If running on a physical device, set your team locally in `iosApp/Configuration/Config.xcconfig` (do not commit this personal change):
   ```
   TEAM_ID=yourteamid
   ```
   (Replace `yourteamid` with your 10-character Apple Developer Team ID, with no leading hyphen — for a free Apple ID, sign into Xcode → Settings → Accounts and view your Personal Team ID under Signing & Capabilities; paid accounts also show it at [developer.apple.com/account](https://developer.apple.com/account). Xcode uses it for signing and appends it to the bundle identifier so your device doesn't collide with anyone else's build. Running on the iOS Simulator needs no `TEAM_ID`.)
4. Select the `iosApp` scheme and a simulator or your own device, then Run (`⌘R`). Xcode's Run Script build phase invokes Gradle to build and embed the `shared` framework automatically.
5. **Free Apple ID accounts:** an app installed with a free (non-paid) developer account expires after **7 days** and needs reinstalling from Xcode. Your data (saved words, settings, progress) is kept on-device and is **not** lost by this — reinstalling just re-signs the app; it does not clear app storage unless you also delete the app first.

## Troubleshooting

- **"Gemini key rejected."**: double-check you copied the whole key with no extra spaces, or generate a new one at [aistudio.google.com/apikey](https://aistudio.google.com/apikey).
- **"Free limit reached. Wait a minute."**: the free tier's per-minute rate limit was hit; wait a minute and retry, or switch to a paid key.
- **iOS build fails with a signing error**: make sure `TEAM_ID` is set in `iosApp/Configuration/Config.xcconfig` and that you're signed into your Apple ID in Xcode (Settings → Accounts).
