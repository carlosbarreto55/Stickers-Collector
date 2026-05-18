# Decision Log

Record of architectural and tooling choices, with rationale. Ordered chronologically.

---

## D-001: MVVM with single-state per screen

**Decision**: Each screen has one ViewModel exposing `StateFlow<XUiState>`, `Flow<XEffect>`, and `fun onAction(XAction)`.

**Rationale**: Single source of truth avoids state synchronization bugs. Sealed actions prevent untraceable lambdas. Effects via `Channel` ensure one-shot events (snackbars, navigation) aren't replayed on config change.

**Trade-offs**: More boilerplate per screen (4 files: Action, Effect, UiState, ViewModel). Accepted for predictability.

---

## D-002: Room for local storage (no network)

**Decision**: Room as the sole persistence layer. No remote API, no cloud sync.

**Rationale**: MVP is personal utility. Local-only avoids auth, network error handling, and backend infrastructure. Room provides compile-time SQL verification and Flow-based observability.

**Trade-offs**: No multi-device sync. Acceptable for MVP scope.

---

## D-003: JSON seeding from assets

**Decision**: Album structure defined in `assets/album_config.json`. On first launch, parse JSON and insert 980 stickers into Room with `quantity = 0`.

**Rationale**: Declarative config is easier to maintain than hardcoded Kotlin. JSON can be edited without recompilation (by developers). Seeding flag in SharedPreferences prevents re-seeding.

**Trade-offs**: Crash-fast on parse failure (fatal startup error). Accepted because a corrupted or missing config means the app cannot function.

---

## D-004: Gson over kotlinx.serialization

**Decision**: Use Gson for JSON parsing.

**Rationale**: Gson was already in the dependency catalog. No multi-platform requirement. Works reliably for read-only asset parsing.

**Trade-offs**: kotlinx.serialization would be more Kotlin-idiomatic and type-safe. Could migrate if multi-platform becomes a need.

---

## D-005: Hilt for DI

**Decision**: Hilt (Dagger-based) for dependency injection.

**Rationale**: Standard for modern Android projects. Compile-time verification. Singleton scoping for database and repository. `@HiltViewModel` integrates with Navigation Compose.

**Trade-offs**: KSP annotation processing adds build time. Accepted for type-safety and ecosystem support.

---

## D-006: Material 3 with dark mode

**Decision**: Material 3 theming with `isSystemInDarkTheme()` auto-detection. No manual toggle.

**Rationale**: Material 3 is current standard. System-following dark mode requires zero UI and satisfies most users. Manual toggle is post-MVP.

**Trade-offs**: Users can't override system theme in-app. Accepted for MVP.

---

## D-007: Paging 3 for All Cards screen

**Decision**: Use `androidx.paging3` via Room's `PagingSource` for the All Cards grid.

**Rationale**: 980 stickers + 50 category headers = 1030 items. Paging avoids loading everything into a single list, especially with Flow-based updates from Room.

**Trade-offs**: Paging introduces `PagingData` type into `StickerRepository` interface, violating domain-layer no-Android-dependencies rule. Needs resolution (see D-008).

---

## D-008: `StickerListItem` sealed interface in domain

**Decision**: Create a `StickerListItem` sealed interface (with `CategoryHeader` and `StickerItem` subtypes) in the domain layer to represent paged list items.

**Rationale**: The All Cards screen needs category headers interleaved with sticker items. Using a sealed type in the list model is cleaner than parallel lists or index-based logic.

**Trade-offs**: This couples `StickerRepository.kt` to `androidx.paging.PagingData`. This is a known violation of AGENTS.md Rule 1. Resolution options:
- Move `StickerListItem` and paging types to a shared/common module
- Accept the violation with documented justification
- Refactor paging to not use PagingData at the repository boundary
**Status: Unresolved.**

---

## D-009: Source under `java/` directory

**Decision**: All Kotlin source files live under `app/src/main/java/com/example/fwc_2026/` (not `kotlin/`).

**Rationale**: Android Studio project creation default. No functional difference; both directories compile Kotlin. Moving to `kotlin/` would be cosmetic.

**Trade-offs**: Non-standard convention. Could confuse new contributors expecting `kotlin/` source set. Low priority to change.

---

## D-010: Sticker ID format `"{CODE}_{NUMBER}"`

**Decision**: Composite primary key format `"ARG_13"`, `"FWC_5"`, `"00_1"`.

**Rationale**: Single string key is simpler for Room queries and Compose keys than compound keys. Parsable for display and grouping. Unambiguous.

**Trade-offs**: String keys are slightly less efficient than integers. Negligible for 980 records.

---

## D-011: Foil detection logic

**Decision**: Foil stickers detected by rule during seeding:
- Team stickers: `number == 1` (first sticker in each team is foil)
- Special `"00"` (Panini Logo): always foil
- Special `"FWC"`: numbers ≤ 5 are foil

**Rationale**: Derived from Panini album conventions. Encoded in `StickerRepositoryImpl` seeding logic rather than in JSON to keep config simple.

**Trade-offs**: Rule change requires code change. If foil patterns change in future albums, a config-based approach might be better.

---

*Last updated: 2026-05-17*
