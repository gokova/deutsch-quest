# Deferred work

- source_plan: story-lay-the-app-foundation-plan / summary: AppNavHost navigation UI test and Koin appModules resolution test in :shared / evidence: verified manually on emulator only
- source_plan: story-lay-the-app-foundation-plan / summary: iOS Keychain extra tests (nothing stored returns null, accessibility attribute) / evidence: iOS not buildable locally
- source_plan: story-lay-the-app-foundation-plan / summary: iOS database path to Application Support with backup exclusion; Keychain survives uninstall / evidence: review finding
- source_plan: story-lay-the-app-foundation-plan / summary: gate destructive migration before first post-v1 release (AD-11) / evidence: buildAppDatabase uses fallbackToDestructiveMigration
- source_plan: story-lay-the-app-foundation-plan / summary: FK cascade/expiry tests, graded_answer to exercise_item composite FK, @Transaction multi-row DAO method / evidence: review finding
- source_plan: story-lay-the-app-foundation-plan / summary: key form scroll/imePadding; CI push+pull_request trigger dedupe; theme remember; MaskedApiKey placement; AGENTS.md catalog list drift; Keychain read non-success distinction / evidence: review nits

## Deferred from: code review of story-lay-the-app-foundation-plan (2026-12-21)
- AGENTS.md still lists Ktor, Room KMP, DataStore, Coil 3 and Kotlinx DateTime as catalog libraries, but the catalog no longer carries them; the fix edits an agent-context file.

## Deferred from: code review of story-lay-the-app-foundation-plan (2026-12-21)

- `:core:database` declares `room3-runtime` and `sqlite-bundled` as `implementation` while its public API exposes `RoomDatabase` and `SQLiteDriver`; a consumer module may fail to compile. Unconfirmed `low`; settled by story 1b's first consumer.
- Keychain tests run in a plain Kotlin/Native binary and may fail with `errSecMissingEntitlement` (-34018) on the iOS CI job. Unverified `medium`; settled by the first macOS CI run.
- Dark cold start shows a white frame (manifest window theme is `Theme.Material.Light.NoActionBar`) and no test asserts that `StartUiState.Loading` draws neither screen. Deferred by Gokmen to story 2, when the real key screen lands; the reason: cosmetic, and a night-aware window theme adds a second place for colours.

## Deferred from: code review of story-lay-the-app-foundation-plan (2026-12-21, Group 1)
- Android `databaseModule` and `BundledSQLiteDriver` are unverified in automated Android tests (already tracked via `TODO:` in `AndroidDatabaseRoundTripTest.kt` and `AppModulesContract.kt` for story 1b; reason: there is already a todo and/or plan to fix it in next stories).
- CI `ios` job leaves `xcodebuild` for `iosApp` as a `# TODO` in `.github/workflows/ci.yml` until after story 2 (reason: there is already a todo and/or plan to fix it in next stories).
- iOS DB uses `NSDocumentDirectory` (iCloud-backed) instead of `NSApplicationSupportDirectory` with backup exclusion (already tracked in `deferred-work.md` above; reason: there is already a todo and/or plan to fix it in next stories).

## Deferred from: code review of story-lay-the-app-foundation-plan (2026-12-21, Group 2)
- `AppModulesContract` omits `AppDatabase` resolution for `appModules` (already tracked via `TODO:` in `AppModulesContract.kt` and `deferred-work.md` for story 1b; reason: there is already a todo and/or plan to fix it in next stories).
