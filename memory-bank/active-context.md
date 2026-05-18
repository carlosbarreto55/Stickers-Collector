# Active Context

## Current Phase

**Phase 1: Core Tracking (MVP)** — In Progress

The three core screens (All Cards, Missing Cards, Repeated Cards) are implemented with functional sticker quantity management. The app is structurally complete but lacks tests and the "Add Sticker" flow.

## What Just Finished

- Initial commit (`3160e2c`) with full project scaffolding: Room database, JSON seeding, 3 screens with bottom navigation, paging, bottom sheet update, confirm-remove dialog, collection stats, dark mode, Hilt DI.
- All 980 stickers from `album_config.json` seed correctly (2 special sections + 48 national teams).
- Memory bank protocol established (these files).

## What's Next (Priority Order)

1. **Add Sticker Flow** — Implement the FAB-driven flow. A dialog or sheet where the user picks a category then a sticker number, then sets quantity. Currently only `NavigateToAddSticker` effect is emitted but no route is registered in `NavHost`.

2. **Tests** — Zero real tests exist. Per `AGENTS.md` Section 10, need:
   - JVM tests for `StickerRepositoryImpl` (with fake DAO / in-memory Room)
   - JVM tests for all ViewModels (Turbine for flows)
   - Compose UI tests for `*Content` composables
   - Room migration tests (once migrations are needed)
   - JSON parser tests

3. **Domain Layer Cleanup** — `StickerRepository.kt` imports `androidx.paging.PagingData`, violating the no-Android-dependencies rule. Need to extract paging behind a domain-friendly abstraction or accept the tradeoff explicitly.

4. **Room Schema Export** — `exportSchema = true` is set but `app/schemas/` is empty. Schema JSONs should be generated and committed.

5. **Post-MVP** (not yet planned): export/import, sharing missing lists, dark mode toggle (current auto-detect only), tablet layout, cloud backup.

## Active Decisions

- Source lives under `app/src/main/java/` (not `kotlin/`) — Android Studio default, kept as-is.
- `StickerListItem` is a sealed interface combining `CategoryHeader` and `StickerItem` for paging list display. This introduces a `PagingData` dependency in the domain layer; needs resolution.
- Gson is used for JSON parsing (not kotlinx.serialization). Already configured and working.

## Known Issues

- **Navigation gap**: `NavigateToAddSticker` effect has no destination registered in `NavHost`.
- **Domain purity violation**: `androidx.paging.PagingData` imported in `domain/repository/StickerRepository.kt`.
- **No tests**: Only template placeholders from Android Studio exist.
- **Missing schema exports**: `app/schemas/` directory is empty despite `exportSchema = true`.
- **No `AllCardsContentPreview`**: Unlike MissingCards and RepeatedCards screens, All Cards has no stateless content preview.
