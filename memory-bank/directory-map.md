# Directory Map

Package layout and what goes where. Source root: `app/src/main/java/com/example/fwc_2026/`.

---

## Source Sets

```
app/src/
├── main/java/com/example/fwc_2026/   ← Production code (all Kotlin)
├── test/java/com/example/fwc_2026/   ← JVM unit tests
├── androidTest/java/com/example/fwc_2026/  ← Instrumented tests
└── main/assets/                      ← Static assets (album_config.json)
```

> Note: Source files are under `java/` directory despite being Kotlin (Android Studio default).

---

## Production Packages

### `domain/` — Pure Kotlin, zero Android dependencies

| Package | Contents | Must NOT import |
|---------|----------|-----------------|
| `domain/model/` | `Sticker`, `Category`, `CollectionStats`, `StickerListItem` | `androidx.*`, `android.*` |
| `domain/repository/` | `StickerRepository` (interface) | `androidx.*` (⚠️ currently violates — imports `PagingData`) |
| `domain/usecase/` | `GetAllStickersUseCase`, `GetAllStickersPagedUseCase`, `GetMissingStickersUseCase`, `GetRepeatedStickersUseCase`, `GetCollectionStatsUseCase`, `GetStickerByIdUseCase`, `IncrementStickerUseCase`, `DecrementStickerUseCase`, `SetStickerQuantityUseCase`, `SeedDatabaseUseCase` | `androidx.*`, `android.*` |

### `data/` — Repository implementations, Room, JSON

| Package | Contents |
|---------|----------|
| `data/local/` | `StickerEntity` (Room `@Entity`), `StickerDao` (Room `@Dao`), `AppDatabase` (Room `@Database`), `AlbumConfig` (Gson model) |
| `data/mapper/` | `StickerMapper` (entity ↔ domain) |
| `data/repository/` | `StickerRepositoryImpl` |

### `di/` — Hilt modules

| Package | Contents |
|---------|----------|
| `di/` | `AppModule` (contains `RepositoryModule` and `DatabaseModule`) |

### `presentation/` — ViewModels

| Package | Contents |
|---------|----------|
| `presentation/allcards/` | `AllCardsViewModel`, `AllCardsUiState`, `AllCardsAction`, `AllCardsEffect` |
| `presentation/missingcards/` | `MissingCardsViewModel`, `MissingCardsUiState`, `MissingCardsAction`, `MissingCardsEffect` |
| `presentation/repeatedcards/` | `RepeatedCardsViewModel`, `RepeatedCardsUiState`, `RepeatedCardsAction`, `RepeatedCardsEffect` |

### `ui/` — Compose screens & components

| Package | Contents |
|---------|----------|
| `ui/` | `MainActivity` (entry point, `@AndroidEntryPoint`) |
| `ui/navigation/` | `Screen` (sealed class, route definitions) |
| `ui/screens/allcards/` | `AllCardsScreen` (wires VM), `AllCardsContent` (stateless), `CategoryHeaderRow`, `CollectionStatsBar` |
| `ui/screens/missingcards/` | `MissingCardsScreen`, `MissingCardsContent` |
| `ui/screens/repeatedcards/` | `RepeatedCardsScreen`, `RepeatedCardsContent`, `RepeatedStickerCard` |
| `ui/components/` | `StickerSlot`, `CategorySection`, `UpdateStickerSheet`, `ConfirmRemoveDialog` |
| `ui/theme/` | `Color` (color constants), `Theme` (Material 3), `Type` (typography) |

### `utils/` — Utilities

| Package | Contents |
|---------|----------|
| `utils/` | `JsonParser` (Gson-based asset parser; has `Context` dependency, should be in `data/`) |

---

## Test Packages (Currently Empty Except Template)

### `test/` — JVM Unit Tests

```
test/java/com/example/fwc_2026/
├── ExampleUnitTest.kt                 ← Template placeholder
└── fakes/                             ← (to create) Fake implementations
```

### `androidTest/` — Instrumented Tests

```
androidTest/java/com/example/fwc_2026/
└── ExampleInstrumentedTest.kt         ← Template placeholder
```

---

## Key Files Outside Source

| Path | Purpose |
|------|---------|
| `app/build.gradle.kts` | Module build config, dependencies, Room schema dir |
| `gradle/libs.versions.toml` | Version catalog (all dependency versions) |
| `app/src/main/AndroidManifest.xml` | Manifest |
| `app/src/main/assets/album_config.json` | Album structure (980 stickers) |
| `app/schemas/` | Room schema exports (⚠️ empty, needs generation) |
| `AGENTS.md` | Authoritative project instructions |
| `memory-bank/` | This directory — project context files |

---

*Last updated: 2026-05-17*
