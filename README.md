# DeutschQuest

A Compose Multiplatform (Android & iOS) application for practicing German through interactive, prompt-driven AI exercises, saved vocabulary, and quick quiz widgets using Bring-Your-Own-Key (BYOK) LLM providers.

> **Status:** Initial project setup. Requirements, feature modules, and architecture details are being refined before full implementation.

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
│   ├── security/                       # KMP library: encrypted API key store (Android Keystore, iOS Keychain)
│   └── database/                       # KMP library: the one Room 3 database, entities and DAOs
└── feature/
    ├── onboarding/                     # KMP library: Gemini key screen
    └── practice/                       # KMP library: Practice screen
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

CI (`.github/workflows/ci.yml`) runs the same three checks on Linux and the iOS simulator tests on macOS for every pull request and push.
