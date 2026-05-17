# Project Instructions: World Cup 2026 Sticker Tracker

## 0. Memory Bank

**At the beginning of every task, the agent MUST consult the memory bank.** The memory bank is the single source of truth for project context: current phase, what's done, what remains, conventions, architecture, and test strategy.

Read files in this order:
1. `memory-bank/active-context.md` — What phase we're in, what just finished, what's next. **Read first.**
2. Any other memory-bank files relevant to the task (`decision-log.md`, `progress.md`, `test-strategy.md`, `conventions.md`, `directory-map.md`).

These files are kept up to date as the project evolves. If a file looks stale or conflicts with the codebase, flag it before proceeding.

---

## 1. Non-negotiables

These rules are absolute. Do not violate them. If a user request would require violating one, push back and propose an alternative.

1. **Domain layer has zero Android dependencies.** Code under `domain/` must compile against plain JVM. No imports from `androidx.*`, `android.*`, `io.ktor.*`, `androidx.room.*`, or `androidx.compose.*`.
2. **Ktor calls live only inside `Source` implementations or repositories.** Never call `HttpClient` from a ViewModel, use case, or composable.
3. **Domain models are immutable `data class`es.** No `var`, no mutable collections. Update via `.copy(...)`.
4. **No `runBlocking` in production code.** Tests only.
5. **Compose previews target stateless `*Content` composables, not `*Screen`.** `*Screen` wires the ViewModel; `*Content` takes `(state, onAction)`.
6. **No `fallbackToDestructiveMigration()` in release builds.** Write explicit Room migrations. See section 6.
7. **No business logic in composables.** If-statements on domain enums to decide what to render belong in the ViewModel.
8. **Never swallow exceptions silently.** Log and surface to the user.

---

## 2. Project Context

**App**: Panini FIFA World Cup 2026 Sticker Tracker  
**Type**: Personal utility / MVP  
**Stack**: Android native, Kotlin, Jetpack Compose, Room, Hilt, MVVM  
**Data**: Local-only (Room). No network calls. Album data seeded from `assets/album_config.json`.

**Purpose**: Track ownership and duplicates of all 980 stickers in the official Panini FIFA World Cup 2026 album across 48 national teams + special sections.

**Key domain concepts**:
- `Sticker` — identified by composite ID `"{CODE}_{NUMBER}"` (e.g. `"ARG_13"`, `"FWC_5"`, `"00_1"`)
- `quantity` — exact count owned (0 = missing, 1 = owned, >1 = repeated)
- `Category` — a team or special section (e.g. Argentina, FWC History, Panini Logo)
- Screens: All Cards, Missing Cards, Repeated Cards

---

## 3. Architecture

```
ui/          ← Compose screens & components (Android framework)
├── *Screen.kt      (wires ViewModel, collects effects)
├── *Content.kt     (stateless, previewable)
└── components/

presentation/ ← ViewModels (Android framework)
├── XViewModel.kt
├── XUiState.kt
├── XAction.kt
└── XEffect.kt

domain/      ← Pure Kotlin. ZERO Android dependencies.
├── model/          (immutable data classes)
├── repository/     (interfaces only)
└── usecase/

data/        ← Repository implementations, Room, JSON parsing
├── local/          (Room entities, DAO, database)
├── repository/     (RepositoryImpl)
└── mapper/         (entity ↔ domain model)

di/          ← Hilt modules
```

---

## 4. State Management

Each screen's ViewModel exposes:

```kotlin
val state: StateFlow<XUiState>          // single source of truth for UI
val effects: Flow<XEffect>              // one-shot side effects
fun onAction(action: XAction)           // single entry point for UI events
```

Rules:

- `UiState` is a single `data class` containing **everything** the screen renders, including `isLoading: Boolean` and `error: String?`. No multiple parallel `StateFlow`s for different parts of the screen.
- `Action` is a sealed interface. Every UI event produces exactly one action. No anonymous lambdas in the ViewModel surface.
- `Effect` is a sealed interface, sent through a `Channel<Effect>(BUFFERED)`, exposed as `receiveAsFlow()`. Use only for things that should happen exactly once: navigation, snackbars, toasts. Never put navigation in `UiState`.
- Compose collects via `collectAsStateWithLifecycle()`. Never `collectAsState`.
- Effects are collected in `LaunchedEffect(Unit) { vm.effects.collect { … } }` inside `*Screen`, never inside `*Content`.

---

## 5. Errors

- Repositories let exceptions propagate. They do not catch and return `Result<T>` unless there is a specific recovery path the caller needs.
- ViewModels catch at the boundary, map to a stable error message in `UiState.error`, and emit a `ShowError` effect if the user needs to be notified actively (e.g., a failed action). Background refresh failures go to `UiState` only.
- Never swallow exceptions silently. If you catch `Exception`, you log it and surface it to the user one way or the other.
- Database errors should be distinguishable in logs. Wrap Room exceptions with context before rethrowing if needed.

---

## 6. Database changes

Adding or changing a Room entity:

1. Bump `AppDatabase.version`.
2. Write an explicit `Migration` from the previous version. **No `fallbackToDestructiveMigration` in any release build configuration.**
3. Update the corresponding mapper between entity and domain model.
4. Update or add tests in the database test source set.
5. If the schema change affects identity (primary keys, FKs), audit every query that joins on the old keys.

`exportSchema = true` on `@Database`. Schemas are checked into `app/schemas/`. Do not delete or hand-edit those files.

---

## 7. JSON Seeding

Album configuration lives in `assets/album_config.json`. On first launch, the app generates all 980 `Sticker` records from this file and inserts them into Room with `quantity = 0`.

Rules:
- The JSON is read-only at runtime. Users do not modify it.
- The JSON parser (Gson or kotlinx.serialization) lives in `data/`.
- If JSON parsing fails during seeding, crash fast with a clear exception. This is a fatal app startup error.
- After successful seeding, set a `SharedPreferences` flag `is_database_seeded = true` to prevent re-seeding.

---

## 8. Compose conventions

- Material 3. No Material 2 imports.
- Theme tokens via `MaterialTheme.colorScheme` / `.typography`. No hardcoded colors or font sizes outside `ui/theme/`.
- `*Screen` composables take `viewModel: XViewModel = hiltViewModel()` and immediately delegate to `*Content(state, onAction)`. `*Screen` is never previewed; `*Content` always is.
- Hoist anything used in more than one screen into `ui/components/`.
- Lists: `LazyColumn` / `LazyVerticalGrid`. Always provide stable `key`s.
- No business logic in composables. If you find yourself writing an `if` on a domain enum inside a composable to decide what to fetch, that decision belongs in the ViewModel.

### UI Color Semantics
- **Green** (`Color(0xFF4CAF50)`): Sticker owned (`quantity > 0`)
- **Grey** (`Color(0xFF9E9E9E)`): Sticker missing (`quantity == 0`)
- **Primary**: FIFA Blue (`Color(0xFF1976D2)`)

---

## 9. Coroutines

- ViewModel work runs on `viewModelScope`.
- DB work uses Room's suspend DAOs (already on `Dispatchers.IO` internally). Don't wrap DAO calls in `withContext(Dispatchers.IO)`.

---

## 10. Testing expectations

When you add code, you add tests. Tests live in `src/test/` (JVM) or `src/androidTest/` (instrumented).

| Adding…              | Test type                                                |
| -------------------- | -------------------------------------------------------- |
| New repository       | JVM tests with fake DAO + in-memory Room                 |
| New ViewModel        | JVM tests with fake repository, using `Turbine` for flow |
| New `*Content`       | Compose UI test (`createComposeRule()`)                  |
| Room migration       | Migration test using `MigrationTestHelper`               |
| JSON parser          | JVM tests with sample JSON fixtures                      |

Fakes go in `src/test/kotlin/.../fakes/`. Do not use Mockito or MockK for interfaces you control; write a hand-rolled fake. Mock only third-party types you cannot replace, and prefer a wrapper interface even then.

A PR that adds a feature without tests is incomplete. Mention this in the summary if you can't add a test for some reason; do not silently skip.

---

## 11. Build & verify

**Important:** All terminal operations for building, testing, and verifying this project must run through **PowerShell** (not WSL/bash). There is a known incompatibility between Windows and WSL in this environment that causes build failures when using WSL. Always use PowerShell to execute Gradle commands.

Before declaring a task done, the agent must run these in PowerShell:

```powershell
.\gradlew :app:assembleDebug         # compiles
.\gradlew :app:lintDebug             # Android lint
.\gradlew :app:testDebugUnitTest     # JVM tests
```

If any of these fail, fix them before handing off. Do not disable lint rules or suppress warnings to make them pass — fix the underlying issue or ask.

When tests are flaky, fix the test. Do not add `@Ignore`.

---

## 12. What this app is not

This is an **MVP personal utility**. It is not:

- A social/sharing platform (no user accounts, no backend, no cloud sync)
- A commercial product (no in-app purchases, no ads, no analytics)
- A trading marketplace (no peer-to-peer exchange, no messaging)
- A general-purpose collection manager (hardcoded to WC 2026 album only)
- A replacement for the official Panini app

**MVP scope means**:
- Local storage only (Room). No cloud backup in MVP.
- No image assets for individual stickers.
- No barcode/QR scanning.
- No push notifications.
- English UI only.
- No tablet-optimized layout (phone portrait primary).

Features like export/import, sharing missing lists, or dark mode are **post-MVP enhancements** and should only be implemented after the core tracking flow is complete and tested.

---

## 13. Git conventions

- Branch per feature: `feature/short-description`
- Commits: imperative mood, present tense, ≤72 chars subject. Body explains **why**, not **what**.
- Each commit should compile and pass tests if practical.
- Never commit `local.properties`, `.idea/` files, or build artifacts.

---

*Last updated: 2026-05-17*  
*Status: Active*
