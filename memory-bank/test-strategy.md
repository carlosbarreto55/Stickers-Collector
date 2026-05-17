# Test Strategy

## Overview

The project currently has **zero real tests** — only Android Studio template placeholders (`ExampleUnitTest`, `ExampleInstrumentedTest`). This strategy defines the testing approach per `AGENTS.md` Section 10.

---

## Phase 1: Foundation Tests (Must Have)

### 1. JSON Parser Tests

**Location**: `app/src/test/java/com/example/fwc_2026/`

**What**: Parse `album_config.json` (sample or full) and verify:
- Correct number of special sections (2)
- Correct number of teams (48)
- Total sticker count = 980
- Foil detection rules applied correctly

**Test type**: JVM unit test (no Android dependencies needed for JSON parsing if we extract parsing logic from `JsonParser`'s `Context` dependency).

**Fixtures**: Sample JSON with 1-2 sections + 1-2 teams for targeted tests.

### 2. Repository Tests

**Location**: `app/src/test/java/com/example/fwc_2026/data/repository/`

**What**: Test `StickerRepositoryImpl` with an in-memory Room database (or fake DAO).

**Test type**: JVM unit test.

**Approach**: 
- Use `Room.inMemoryDatabaseBuilder()` for true integration, OR
- Write a `FakeStickerDao` that implements `StickerDao` interface with in-memory storage.
- Prefer fake DAO for speed; in-memory Room for migration tests.

**Key scenarios**:
- `getAllStickers()` returns all seeded stickers
- `incrementStickerQuantity()` updates quantity and returns updated sticker
- `decrementStickerQuantity()` decreases quantity (min 0)
- `setStickerQuantity()` sets exact quantity
- `getMissingStickers()` returns only quantity=0 stickers
- `getRepeatedStickers()` returns only quantity>1 stickers
- `getCollectionStats()` computes correct stats
- Seeding guard: second call to `seedDatabaseIfNeeded()` is a no-op

### 3. ViewModel Tests

**Location**: `app/src/test/java/com/example/fwc_2026/presentation/<screen>/`

**What**: Test each ViewModel with fake repository, using Turbine for Flow assertions.

**Test type**: JVM unit test.

**Pattern**:
```kotlin
class AllCardsViewModelTest {
    private val repo = FakeStickerRepository()
    // ... create use cases with fake repo
    private val viewModel = AllCardsViewModel(getAllPaged, getStats, getById, increment, setQty, seed)
    
    @Test
    fun `initial state has isLoading true`() = runTest {
        viewModel.state.test {
            assertThat(awaitItem().isLoading).isTrue()
        }
    }
}
```

**Key scenarios per ViewModel**:

| ViewModel | Scenarios |
|-----------|-----------|
| `AllCardsViewModel` | Initial loading state, stats update, sticker click selects sticker, quantity change updates selected, add button emits effect, dismiss sheet clears selection, error state |
| `MissingCardsViewModel` | Loads missing stickers, sticker click shows sheet, quantity change updates, dismiss sheet |
| `RepeatedCardsViewModel` | Loads repeated stickers, confirm decrement dialog, decrement removes one copy, dismiss dialog |

### 4. Compose UI Tests

**Location**: `app/src/androidTest/java/com/example/fwc_2026/ui/screens/<screen>/`

**What**: Test `*Content` composables with `createComposeRule()`.

**Test type**: Instrumented (Android) test.

**Key scenarios**:
- `StickerSlot`: Renders green when `quantity > 0`, grey when `quantity == 0`, foil border, quantity badge at `> 1`
- `CategorySection`: Renders header title and grid of slots
- `UpdateStickerSheet`: Shows sticker info, +/- buttons enabled/disabled at min/max
- `ConfirmRemoveDialog`: Shows correct title, confirm/dismiss buttons work
- `MissingCardsContent`: Groups stickers by category
- `RepeatedCardsContent`: Shows repeated sticker cards with quantity

---

## Phase 2: Database Tests (When Migrations Needed)

### Migration Tests

**Location**: `app/src/androidTest/java/com/example/fwc_2026/data/local/`

**What**: Test Room migrations with `MigrationTestHelper`.

**When**: As soon as `AppDatabase` version is bumped above 1.

---

## Test Dependencies (Already Configured)

From `gradle/libs.versions.toml`:
- `junit: 4.13.2`
- `kotlinx-coroutines-test: 1.10.1`
- `turbine: 1.2.0`
- `androidx.test.ext:junit: 1.3.0`
- `androidx.test.espresso:espresso-core: 3.7.0`
- `compose-ui-test-junit4` (via BOM)

Additional utilities to consider:
- `truth` (Google Truth assertions) — not yet in catalog
- `mockk` — not needed per AGENTS.md (use hand-rolled fakes)

---

## Fake/Mock Policy

Per `AGENTS.md` Section 10:
- **Hand-rolled fakes** for interfaces we control (`StickerRepository`, `StickerDao`)
- **No Mockito/MockK** for project-owned interfaces
- Mock only third-party types that cannot be replaced
- Fakes live in `app/src/test/java/com/example/fwc_2026/fakes/`

---

## What NOT to Test (per MVP scope)

- Navigation (Compose Navigation tested by framework)
- Hilt wiring (DI tested by compilation)
- Theme/tokens (visual, not logic)
- Third-party library behavior (Room, Paging, Hilt — assume correct)

---

## Running Tests

All via PowerShell (per `AGENTS.md` Section 11):

```powershell
.\gradlew :app:testDebugUnitTest     # JVM tests
.\gradlew :app:connectedAndroidTest  # Instrumented tests
```

---

*Last updated: 2026-05-17*
