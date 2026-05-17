# Progress

Feature implementation tracking, organized by screen/area and phase.

---

## Phase 1: Core Tracking (MVP)

### All Cards Screen

| Feature | Status | Notes |
|---------|--------|-------|
| Grid display (5 columns, LazyVerticalGrid) | Done | Uses `collectAsLazyPagingItems()` |
| Category headers between teams | Done | Via `insertSeparators` in `StickerRepositoryImpl` |
| Sticker slot (color-coded, foil border, quantity badge) | Done | `StickerSlot` composable |
| Collection progress bar | Done | `CollectionStatsBar` with owned/missing breakdown |
| Stats display (owned unique, owned total, missing, repeated, completion %) | Done | `CollectionStats` domain model |
| On-click: bottom sheet with sticker details | Done | `UpdateStickerSheet` with +/- controls |
| Increment/decrement from bottom sheet | Done | Live quantity updates via Room Flow |
| Pull-to-refresh | Not implemented | Not in MVP scope; Room Flow is reactive |
| Search/filter | Not implemented | Post-MVP |
| **Add Sticker (FAB)** | **Incomplete** | `NavigateToAddSticker` effect emitted, but no destination in NavHost |
| `AllCardsContentPreview` | Missing | Needed for Compose preview compliance |

### Missing Cards Screen

| Feature | Status | Notes |
|---------|--------|-------|
| Grouped by category | Done | `LazyColumn` with `CategorySection` per group |
| Color-coded slots | Done | Reuses `StickerSlot` |
| On-click: bottom sheet to mark as owned | Done | Shares `UpdateStickerSheet` |
| Empty state | Not implemented | Shows blank when all stickers owned |
| `MissingCardsContentPreview` | Done | Has `@Preview` |

### Repeated Cards Screen

| Feature | Status | Notes |
|---------|--------|-------|
| List of repeated stickers | Done | `LazyColumn` with `RepeatedStickerCard` |
| Quantity display (e.g., "x3") | Done | Badge on card |
| Confirm remove dialog | Done | `ConfirmRemoveDialog` with "Remove 1 copy?" |
| Decrement action | Done | Via `DecrementStickerUseCase` |
| Empty state | Not implemented | Shows blank when no repeats |
| `RepeatedCardsContentPreview` | Done | Has `@Preview` |

### Data Layer

| Feature | Status | Notes |
|---------|--------|-------|
| Room database (version 1) | Done | `StickerEntity`, `StickerDao` (13 queries) |
| JSON seeding (980 stickers) | Done | From `assets/album_config.json` |
| Seed-once guard (SharedPreferences) | Done | `DatabaseSeedPreferences` |
| Entity ↔ domain mapper | Done | `StickerMapper` |
| Repository implementation | Done | `StickerRepositoryImpl` |
| Room schema export | **Missing** | `exportSchema = true` but `app/schemas/` empty |
| Migrations | N/A | Version 1 only; needed when schema changes |

### DI / Infrastructure

| Feature | Status | Notes |
|---------|--------|-------|
| Hilt modules | Done | `RepositoryModule`, `DatabaseModule` |
| Application class | Done | `StickerTrackerApplication` |
| Navigation (3 tabs) | Done | Bottom nav bar + NavHost |
| Dark mode | Done | Auto-detect via `isSystemInDarkTheme()` |
| Edge-to-edge | Done | `enableEdgeToEdge()` |

### Testing

| Area | Status | Notes |
|------|--------|-------|
| ViewModel tests | **Not started** | 0 tests |
| Repository tests | **Not started** | 0 tests |
| DAO tests | **Not started** | 0 tests |
| Compose UI tests | **Not started** | 0 tests |
| Migration tests | **Not started** | 0 tests |
| JSON parser tests | **Not started** | 0 tests |
| Fakes | **Not started** | No fake implementations exist |

---

## Phase 2: Post-MVP (Not Started)

| Feature | Priority | Notes |
|---------|----------|-------|
| Data export/import | Medium | Share sticker list |
| Share missing list | Low | Text/share intent |
| Manual dark mode toggle | Low | Currently auto-detect only |
| Tablet layout | Low | Currently portrait-focused |
| Cloud backup | Low | Would require backend/auth |
| Barcode scanning | Not planned | Out of MVP scope |
| Image assets for stickers | Not planned | Out of MVP scope |

---

## Known Technical Debt

1. **Domain layer imports `androidx.paging.PagingData`** — violates AGENTS.md Rule 1
2. **`JsonParser` has Android `Context` dependency** — located in `utils/` but should be in `data/`
3. **`NavigateToAddSticker` not wired** — effect has no route registration
4. **No real tests** — only Android Studio template placeholders
5. **No `AllCardsContentPreview`** — inconsistent with other screens
6. **Empty `app/schemas/`** — schema JSON not checked in
7. **Source under `java/` not `kotlin/`** — cosmetic, low priority

---

*Last updated: 2026-05-17*
