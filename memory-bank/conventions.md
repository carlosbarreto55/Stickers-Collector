# Conventions

Coding rules distilled from `AGENTS.md`. These apply to every code change. This file is a quick-reference summary; `AGENTS.md` is authoritative.

---

## Architecture

```
ui/          ← Compose screens & components
presentation/ ← ViewModels (StateFlow, Action, Effect, UiState)
domain/      ← Pure Kotlin. ZERO Android dependencies.
data/        ← Repository implementations, Room, JSON parsing
di/          ← Hilt modules
```

---

## State Management (Every Screen)

```kotlin
class XViewModel {
    val state: StateFlow<XUiState>     // single data class, everything the screen renders
    val effects: Flow<XEffect>         // one-shot: navigation, snackbars, toasts
    fun onAction(action: XAction)       // single entry point, sealed interface
}
```

- `UiState` = one `data class` with `isLoading: Boolean` + `error: String?`
- `Action` = `sealed interface`, one per UI event, no lambdas
- `Effect` = `sealed interface`, `Channel<Effect>(BUFFERED)`, `receiveAsFlow()`
- Collect state: `collectAsStateWithLifecycle()` (never `collectAsState`)
- Collect effects: `LaunchedEffect(Unit) { vm.effects.collect { ... } }` in `*Screen` only

---

## Screen Pattern

```kotlin
@Composable
fun XScreen(viewModel: XViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.effects.collect { ... } }
    XContent(state, viewModel::onAction)
}

@Composable
fun XContent(state: XUiState, onAction: (XAction) -> Unit) {
    // Stateless, previewable
}

@Preview
@Composable
fun XContentPreview() {
    FWC2026Theme { XContent(fakeState, {}) }
}
```

- `*Screen`: wires ViewModel, never previewed
- `*Content`: takes `(state, onAction)`, always previewed

---

## Domain Layer Rules

1. **Zero Android dependencies** — no `androidx.*`, `android.*`, `io.ktor.*`, `androidx.room.*`, `androidx.compose.*`
2. **Immutable data classes** — `val` only, `.copy()` for updates
3. No `runBlocking` in production
4. Repository interfaces only (implementation in `data/`)

---

## Data Layer Rules

1. Ktor calls only in `Source` implementations or repositories (N/A currently — no network)
2. Repositories let exceptions propagate (no `Result<T>` wrapping)
3. JSON parser in `data/`, not `domain/` or `ui/`
4. Room DAOs are `suspend` or `Flow`-returning; don't wrap in `withContext(Dispatchers.IO)`

---

## Error Handling

1. Repositories: let exceptions propagate
2. ViewModels: catch at boundary, map to `UiState.error`, emit `ShowError` effect if user notification needed
3. Never swallow silently — log and surface
4. Room exceptions: wrap with context before rethrowing

---

## Compose Rules

1. Material 3 only (no Material 2)
2. Theme tokens: `MaterialTheme.colorScheme` / `.typography` — no hardcoded colors/fonts outside `ui/theme/`
3. Lists: `LazyColumn` / `LazyVerticalGrid` with stable `key`s
4. No business logic in composables — `if` on domain enums belongs in ViewModel
5. Shared components in `ui/components/`

### Color Semantics

- Green `Color(0xFF4CAF50)`: sticker owned (`quantity > 0`)
- Grey `Color(0xFF9E9E9E)`: sticker missing (`quantity == 0`)
- Primary: FIFA Blue `Color(0xFF1976D2)`

---

## Database Changes

1. Bump `AppDatabase.version`
2. Write explicit `Migration` (no `fallbackToDestructiveMigration` in release)
3. Update mapper (entity ↔ domain)
4. Update/add tests
5. `exportSchema = true` — schemas in `app/schemas/` checked into git

---

## Coroutines

- ViewModel work: `viewModelScope`
- Room DAO calls: already on `Dispatchers.IO` internally, no extra wrapping
- No `runBlocking` in production (tests only)

---

## Testing

| Add | Test type |
|-----|-----------|
| Repository | JVM + fake DAO / in-memory Room |
| ViewModel | JVM + fake repo + Turbine |
| `*Content` | Compose UI test (`createComposeRule()`) |
| Migration | `MigrationTestHelper` |
| JSON parser | JVM + fixture files |

- Fakes in `src/test/kotlin/.../fakes/`
- No Mockito/MockK for interfaces we control
- Feature without tests = incomplete

---

## Build Verification (PowerShell only)

```powershell
.\gradlew :app:assembleDebug
.\gradlew :app:lintDebug
.\gradlew :app:testDebugUnitTest
```

---

*Last updated: 2026-05-17*
