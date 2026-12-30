# AI Agent Instructions (AGENTS.md)

Welcome! If you are an AI coding assistant (Claude Code or Antigravity) working on this repository, you **MUST** read and adhere to these guidelines.

---

# Project Overview

This project is a modern Compose Multiplatform (CMP) application targeting **Android** and **iOS**, built with Kotlin Multiplatform, Jetpack Compose Multiplatform, Material 3, Clean Architecture, and Unidirectional Data Flow (UDF).

The primary goal is maintainability, readability, scalability, and strict separation of concerns. Code should prioritize simplicity over cleverness.

---

# Tech Stack

- **Language:** Kotlin 2.4 / Kotlin Multiplatform
- **UI:** Compose Multiplatform (JetBrains 1.12.x) & Material 3 (adhering to `docs/DESIGN.md` if retained)
- **Architecture:** Clean Architecture & MVI-style StateFlow (Feature-based Multiplatform Multi-Module)
- **Dependency Injection:** Koin (`koin-compose`, `koin-compose-viewmodel`, `koin-core`)
- **Concurrency:** Kotlin Coroutines & Flow (StateFlow, SharedFlow, Channels)
- **Navigation:** Jetpack Navigation Compose for Multiplatform (`androidx.navigation:navigation-compose`) with Type-Safe Routes (`@Serializable`)
- **Serialization:** Kotlinx Serialization
- **Resources:** Compose Multiplatform Resources (`composeResources/` generating type-safe `Res`)
- **Optional Libraries Available in Catalog:** Ktor Client, Room KMP, DataStore KMP

---

# General Principles

- Follow SOLID principles strictly:
  - **Single Responsibility:** Each class must have one reason to change.
  - **Open/Closed:** Prefer composition and extension over modifying working abstractions.
  - **Liskov Substitution:** Test fakes and subclasses must adhere to contract behaviors without throwing unexpected exceptions.
  - **Interface Segregation:** Keep interfaces cohesive; do not force clients or fakes to implement unneeded methods.
  - **Dependency Inversion:** Depend on abstractions, not concrete implementations. ViewModels depend on Use Cases, Use Cases depend on Repository interfaces.
- Prefer composition over inheritance.
- Keep classes focused and avoid large, bloated classes.
- Avoid unnecessary abstractions.
- Prefer immutable data structures.
- Favor readability and simplicity over clever optimizations.
- Do not introduce new libraries unless explicitly requested.
- **YAGNI & No Dead Code:** Do not write speculative functions, unused parameters, or placeholder abstractions. Never use `@Suppress("UnusedParameter")` or suppressions to preserve dead code—delete it instead.

---

# Architecture & Modularization

The project is organized into multiplatform feature modules alongside foundational core modules and platform entry runners:

```
├── build-logic/                        # Included build: `deutschquest.*` Gradle convention plugins
├── androidApp/                         # Android application entrypoint (MainActivity, DeutschQuestApplication)
├── iosApp/                             # Xcode project (SwiftUI ContentView, iOSApp)
├── shared/                             # Shared framework & root UI aggregator (hosts App, NavHost, Koin init)
├── core/
│   └── ui/                             # KMP library: Theme tokens, Color, Shape, Spacing, Type, @StandardPreviews
└── feature/
    └── <name>/                         # KMP library: Feature domain, data, presentation, navigation, di
```

A new KMP module applies `deutschquest.kmp.library` (and `deutschquest.kmp.compose` for UI)
instead of repeating target, SDK, JVM or detekt setup.

### Feature Module Structure

Each feature owns its own:
- `data/` (data sources, repository implementations, mappers, DTOs)
- `domain/` (models, repository interfaces, use cases)
- `presentation/` (screens, viewmodels, UI state, UI events, components)
- `navigation/` (type-safe route definitions)
- `di/` (Koin module definitions)

```
feature_x/
    data/
        datasource/
        repository/
        mapper/

    domain/
        model/
        repository/
        usecase/

    presentation/
        components/
        Screen.kt
        ViewModel.kt
        UiState.kt
        UiEvent.kt
        Actions.kt

    navigation/
        Route.kt

    di/
        Module.kt
```

- Repository interfaces belong inside: `domain/repository/`
- Repository implementations belong inside: `data/repository/`
- Feature modules communicate through navigation routes or shared domain contracts.

---

# Core Modules

Core modules contain reusable functionality shared by multiple features:
- `:core:ui` - Shared design tokens, theme, typography, shapes, spacing, and preview annotations (`@StandardPreviews`).
- Additional core modules (e.g., `:core:network`, `:core:database`, `:core:datastore`, `:core:domain`) can be added when capabilities are shared across multiple features.

Never place feature-specific business logic inside core.

---

# Data Layer Rules

The data layer is responsible for:
- Data sources (local storage, in-memory, or remote API communication via Ktor)
- DTOs and entity mapping
- Repository implementations

Rules:
- Remote models (DTOs) and Database entities must never reach Presentation.
- Convert DTOs and Entities into Domain models using mappers.
- Keep network and database implementations isolated from business logic.
- Always cleanly close I/O and network resources.
- **Atomic Multi-Field Persistence:** When persisting related data, execute changes in a single atomic transaction.
- **Resilient Network & Rate Limiting:** When integrating network clients, pace requests politely, handle transient errors with exponential backoff, and never catch or swallow `CancellationException`.

---

# Domain Layer Rules

The domain layer contains pure business logic.

Rules:
- **Zero Platform Framework Dependencies:** The domain layer must NEVER import platform-specific packages (`android.*`, `platform.UIKit.*`, etc.). Domain contracts must use platform-neutral types (e.g., `String` for URLs, pure Kotlin classes).
- **Zero Framework Leakage:** Domain must not depend on Ktor, Room, SQLDelight, or Compose.
- **No Presentation Callbacks in Domain:** Never pass UI callbacks into repository or use case methods. Operations with intermediate statuses or progress must return reactive streams like `Flow<Result<T>>`, preserving clean unidirectional data flow.
- Domain contains: Models, Repository interfaces, and Use Cases.
- Use cases should represent a single business action with an `operator fun invoke(...)`.

---

# Presentation & ViewModel Rules

Presentation uses:
- Compose Multiplatform (Material 3)
- AndroidX Lifecycle `ViewModel` (multiplatform)
- `StateFlow` for state
- `Channel` or `SharedFlow` for one-time events

Rules:
- **MVI Contract:** ViewModels must expose a single immutable `StateFlow<UiState>` per screen.
- **State vs. Event Distinction:** `UiState` must strictly represent continuous visual states (e.g., `Idle`, `Loading`, `Content`, `Error`). Transient actions (navigation, snackbars, alerts) must be emitted as one-time events via buffered Channels / Flows (e.g., `Channel<UiEvent>(Channel.BUFFERED)`), never as UI state properties that could re-trigger on recomposition.
- **Lifecycle-Aware State Collection:** Always use `collectAsStateWithLifecycle()` (from `androidx.lifecycle.compose`) in composable screens instead of plain `collectAsState()` to prevent background collection and resource leaks.
- **Reactive UI:** Composable functions should only render UI from state. No business logic in composables.
- **Never Block Main Thread:** Never call `runBlocking` inside ViewModels or Composable handlers. All asynchronous work must be executed via `viewModelScope.launch` using suspend functions.
- **No Direct Data/Infra in ViewModels:** ViewModels must strictly interact with Domain Use Cases. Never inject raw DataSources, Room DAOs, or Ktor HTTP clients directly into ViewModels.
- Avoid passing ViewModels deep into the UI hierarchy; hoist state and pass lambdas via dedicated `Actions` data classes.
- **Stateful vs. Stateless Screen Split:** Always split screens into an internal/private stateful composable (which injects the ViewModel via `koinViewModel()`) and a public stateless composable (which only receives state and event callbacks). Previews must render the stateless composable.

---

# Navigation

- Use Jetpack Navigation Compose for Multiplatform with **Type-Safe Routes** (Kotlinx Serialization `@Serializable`).
- Always use `NavDestination.hasRoute(KClass)` to check active route hierarchy.
- Do not use string matching or class qualified name matching for route determination.

---

# UI & Design System

- Follow `docs/DESIGN.md` as the canonical design-system specification. Its initial "Soft & Modern" draft is a starter baseline—Phase 1 UX planning (`bmad-agent-ux-designer`) may evolve or replace it to fit the application before UI implementation begins.
- **Theme-First Rule:** All design tokens, colors, shapes, spacing, and typography reside exclusively in `:core:ui`. Never hardcode raw hex colors or arbitrary padding dimensions in feature composables.
- **Strict Localization:** Extract all user-facing strings to Compose Multiplatform Resources (`src/commonMain/composeResources/values/strings.xml`). Hardcoding user-facing strings in Compose functions, ViewModels, or preview providers is strictly forbidden.
- **Visual Previews:** Apply `@Preview` or `@StandardPreviews` to composable UI components for validation.
- Keep composables modular, small, and stateless where possible.

---

# Concurrency & Coroutines

- Follow structured concurrency.
- Never block the Main thread.
- Prefer suspend functions for one-shot operations and `Flow` for streams of data.
- Use Dispatchers appropriately (`Dispatchers.IO` or `Dispatchers.Default` for background processing).

---

# Dependency Injection (Koin)

- Use Koin for all dependency injection across Android and iOS.
- Feature modules define their own Koin module (`val <name>FeatureModule = module { ... }`).
- ViewModels are declared via `viewModelOf(::MyViewModel)`.
- UseCases are declared via `factoryOf(::MyUseCase)`.
- Repositories and DataSources are declared via `singleOf(::MyRepositoryImpl) { bind<MyRepository>() }`.
- Modules are aggregated in `:shared` via `appModules` and initialized in `:androidApp`'s `DeutschQuestApplication` and `:shared`'s `MainViewController`.

---

# Testing & Code Quality

- Write testable code with constructor injection and interface-based boundaries.
- Domain Use Cases and ViewModels must have accompanying unit tests using `kotlinx-coroutines-test` and test fakes.
- Test fakes must implement interface contracts cleanly without throwing arbitrary exceptions.
- **Multiplatform Tests:** Tests live in `src/commonTest/` and use `kotlin.test.*` annotations (`@Test`, `@BeforeTest`, `@AfterTest`, `assertEquals`, etc.).
- **CMP / iOS Smoke UI Tests:** Because primary local testing happens on Android/Windows, user-facing stories must include lightweight multiplatform Compose UI smoke tests so macOS CI (GitHub Actions) can verify iOS rendering/navigation without slowing down local iterations.
- **Static Analysis & Formatting Compliance:** All code MUST pass:
  - `./gradlew test` (100% tests pass)
  - `./gradlew detekt` (0 violations, strictly respecting the 100-character line length limit)
  - `./gradlew assembleDebug`
- **Detekt Structural Rules & Modularity:** Comply strictly with Detekt metrics:
  - Composable functions must not exceed 60 lines (`LongMethod`).
  - Source files must not exceed 10 functions (`TooManyFunctions`). Split helper composables, preview providers, and components into dedicated files.
  - Parameter lists must not exceed 6 parameters (`LongParameterList`).
- **Zero Trailing Whitespace:** Git commits must never introduce trailing whitespace or empty line formatting anomalies. Always verify changes with `git diff --check` prior to finalizing.

---

# Planning Artifacts & Documentation (BMAD)

- **BMAD Output (`_bmad-output/`):** Phase 1 blueprints (brief, PRD, UX spec, architecture), epics, and sharded story files live in `_bmad-output/` and are managed by BMAD workflows.
- **Canonical Repo Docs (`docs/`):** Keep repo-wide specs here (such as `docs/DESIGN.md` and any ADRs or living architecture summaries). Do not duplicate BMAD story specs into `docs/` unless explicitly requested.

---

# Agent Behavior

When implementing features or refactoring:
- Modify existing architecture instead of inventing new patterns.
- Reuse existing components whenever possible.
- Do not duplicate code.
- Keep changes minimal, focused, and well-verified.
- Preserve architectural consistency.
- Ask before introducing new dependencies.

---

# Agentic Workflow & Session Discipline

- **BMAD Two-Phase Lifecycle:**
  - **Phase 1 (Planning & Design):** Use BMAD discovery/planning agents (`bmad-agent-analyst`, `bmad-agent-pm`, `bmad-agent-ux-designer`, `bmad-agent-architect`, `bmad-agent-po`) paired with `grill-me` to settle requirements, design, and boundaries before coding.
  - **Phase 2 (Sharded Execution):** Work from sharded stories/specs in fresh sessions (`/clear` or a new chat window between planning/grilling, Dev, BMAD QA, and pre-push review). Run `grill-me` on complex stories before implementation.
- **Zero-MCP Tooling:** Operate without external MCP servers. Use native CLI tools (`./gradlew`, `git`, `adb`) and repository skills in `.claude/skills/` and `.agents/skills/`.
- **Strict Review & Push Gate:** Agents must never push to remote. After Dev passes local checks and BMAD QA, and the user tests on device, Antigravity runs a holistic pre-push commit `review` (and `compose-audit` / `sec-audit` when UI, persistence, or LLM prompt boundaries change) before pushing.
