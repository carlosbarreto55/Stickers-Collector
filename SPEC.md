# World Cup 2026 Sticker Tracker - Software Specification

## 1. Project Overview

**Project Name**: World Cup 2026 Sticker Tracker  
**Platform**: Android (Native)  
**Architecture**: MVVM (Model-View-ViewModel)  
**UI Toolkit**: Jetpack Compose  
**Data Storage**: Room Database (SQLite)  
**Dependency Injection**: Hilt  
**Language**: Kotlin

**Purpose**: A personal utility application to track sticker collection progress for the Panini FIFA World Cup 2026 album.

---

## 2. Data Model

### 2.1 Album Configuration (Source of Truth)
The application ships with a hardcoded JSON configuration file (`assets/album_config.json`) containing the complete master list of all 980 stickers in the official Panini FIFA World Cup 2026 album.

**Album Structure**:
- **Total Stickers**: 980
- **National Teams**: 48 (expanded 48-team tournament format)
- **Stickers per Team**: Exactly 20
  - `#1`: Team Logo (FOIL)
  - `#2-#12`: Player Portraits (11 players)
  - `#13`: Team Photo
  - `#14-#20`: Player Portraits (7 players)
- **Special Sections**:
  - `00` (1 sticker): Panini Logo (FOIL)
  - `FWC` (19 stickers): FIFA World Cup History, Host Cities, Official Emblem, Mascot, Trophy

### 2.2 Database Entity

```kotlin
@Entity(tableName = "stickers")
data class Sticker(
    @PrimaryKey val id: String, // Format: "{CODE}_{NUMBER}" e.g., "ARG_13", "FWC_5", "00_1"
    val categoryCode: String,   // e.g., "ARG", "FWC", "00"
    val categoryName: String,   // e.g., "Argentina", "FIFA World Cup History", "Panini Logo"
    val number: Int,            // 1-20 for teams, 1-19 for FWC, 1 for 00
    val quantity: Int = 0,      // Number of copies owned (0 = missing)
    val isFoil: Boolean = false // true for #1 team logos and special FOIL stickers
)
```

**Primary Key Strategy**: Composite string `"{CODE}_{NUMBER}"` to guarantee uniqueness and enable fast lookups.

### 2.3 First-Launch Seeding
On first launch, the application:
1. Reads `album_config.json` from assets
2. Generates all 980 sticker records with `quantity = 0`
3. Inserts them into the Room database
4. Sets a `SharedPreferences` flag `is_database_seeded = true` to prevent re-seeding

---

## 3. Navigation Structure

The application uses a **Bottom Navigation Bar** with three primary destinations:

| Tab | Route | Description |
|-----|-------|-------------|
| **All Cards** | `all_cards` | Complete album view with all 48 teams + special sections |
| **Missing Cards** | `missing_cards` | Filtered view showing only stickers with `quantity == 0` |
| **Repeated Cards** | `repeated_cards` | Filtered view showing only stickers with `quantity > 1` |

---

## 4. Screen Specifications

### 4.1 All Cards Screen

**Layout**:
- Vertical `LazyColumn` containing all categories (special sections + 48 teams)
- Each category is a collapsible/expandable section with:
  - **Header**: Category name and flag/icon (e.g., "🇦🇷 Argentina")
  - **Grid**: 4-column grid of all 20 sticker slots

**Card Slot UI**:
- A square composable displaying the sticker number (1-20)
- **Color coding**:
  - **Green** (`quantity > 0`): Owned
  - **Grey** (`quantity == 0`): Missing
- **Quantity badge**: Small circular badge in the top-right corner displaying the exact quantity when `quantity > 1`
- **Tap interaction**: Opens the **Update Sticker Bottom Sheet**

**Floating Action Button (FAB)**:
- Positioned bottom-right
- Icon: `+` (Add)
- Action: Opens the **Add Sticker Flow**

**Add Sticker Flow**:
1. **Step 1**: Category selection (dropdown/searchable list of all 48 teams + special sections)
2. **Step 2**: Number selection (1-20 for teams, 1-19 for FWC, 1 for 00)
3. **Step 3**: Confirmation → Increments `quantity` by 1 → Updates database → Screen refreshes

### 4.2 Missing Cards Screen

**Layout**:
- Identical structure to **All Cards Screen**
- Filtered to display ONLY stickers where `quantity == 0`
- Categories with zero missing stickers are hidden

**Interaction**:
- Tap any missing sticker → Opens **Update Sticker Bottom Sheet**
- User can increment quantity to mark as owned

### 4.3 Repeated Cards Screen

**Layout**:
- List (`LazyColumn`) or grid of all stickers where `quantity > 1`
- Each item displays:
  - Category code + number (e.g., "RSA 13")
  - Category name
  - Current quantity (e.g., "x3")

**Interaction**:
- Tap any repeated sticker → **Confirmation Dialog** appears:
  - Title: "Remove 1 copy?"
  - Message: "You have {quantity} copies of {CODE} {number}. Remove 1?"
  - Actions: "Cancel" / "Confirm"
- On confirm: Decrements `quantity` by 1
- If `quantity` drops to 1, the item disappears from this screen

### 4.4 Update Sticker Bottom Sheet (Shared)

**Trigger**: Tap on any sticker in All Cards or Missing Cards screens.

**Content**:
- Header: Sticker identifier (e.g., "ARG 13 - Team Photo")
- Current quantity display
- **Quantity Controls**:
  - `-` button (decrement, disabled if quantity == 0)
  - `+` button (increment)
  - Direct number input (optional, for bulk entry)
- **Save Button**: Persists changes to Room database
- **Cancel Button**: Dismisses without saving

---

## 5. Business Logic (ViewModel)

### 5.1 Core Operations

```kotlin
// Increment sticker quantity (Add/Own a sticker)
fun incrementSticker(stickerId: String)

// Decrement sticker quantity (Trade away/remove a copy)
fun decrementSticker(stickerId: String)

// Set exact quantity
fun setStickerQuantity(stickerId: String, quantity: Int)

// Get all stickers grouped by category
fun getAllStickersGrouped(): Flow<Map<String, List<Sticker>>>

// Get missing stickers only
fun getMissingStickers(): Flow<List<Sticker>>

// Get repeated stickers only (quantity > 1)
fun getRepeatedStickers(): Flow<List<Sticker>>

// Get collection statistics
fun getCollectionStats(): Flow<CollectionStats>
```

### 5.2 Collection Statistics

```kotlin
data class CollectionStats(
    val totalStickers: Int = 980,
    val ownedUnique: Int,        // Count of stickers with quantity > 0
    val ownedTotal: Int,         // Sum of all quantities
    val missingCount: Int,       // Count of stickers with quantity == 0
    val repeatedCount: Int,      // Count of stickers with quantity > 1
    val completionPercentage: Float // (ownedUnique / 980) * 100
)
```

---

## 6. UI/UX Design Guidelines

### 6.1 Color Palette
- **Owned (Green)**: `Color(0xFF4CAF50)` or Material Green 500
- **Missing (Grey)**: `Color(0xFF9E9E9E)` or Material Grey 500
- **Background**: `MaterialTheme.colorScheme.background`
- **Surface**: `MaterialTheme.colorScheme.surface`
- **Primary**: `Color(0xFF1976D2)` (FIFA Blue)

### 6.2 Typography
- Category headers: `titleLarge` (bold)
- Sticker numbers: `bodyLarge` (bold, centered in slot)
- Quantity badge: `labelSmall` (white on colored background)

### 6.3 Layout Constants
- Sticker slot size: 64dp x 64dp
- Grid spacing: 8dp
- Section padding: 16dp horizontal, 12dp vertical
- Quantity badge size: 20dp diameter

---

## 7. Database Schema

### 7.1 Room Entities

```kotlin
@Entity(tableName = "stickers")
data class StickerEntity(
    @PrimaryKey val id: String,
    val categoryCode: String,
    val categoryName: String,
    val number: Int,
    val quantity: Int,
    val isFoil: Boolean
)
```

### 7.2 DAO Interface

```kotlin
@Dao
interface StickerDao {
    @Query("SELECT * FROM stickers ORDER BY categoryCode, number")
    fun getAllStickers(): Flow<List<StickerEntity>>

    @Query("SELECT * FROM stickers WHERE quantity = 0 ORDER BY categoryCode, number")
    fun getMissingStickers(): Flow<List<StickerEntity>>

    @Query("SELECT * FROM stickers WHERE quantity > 1 ORDER BY categoryCode, number")
    fun getRepeatedStickers(): Flow<List<StickerEntity>>

    @Query("UPDATE stickers SET quantity = quantity + 1 WHERE id = :stickerId")
    suspend fun incrementQuantity(stickerId: String)

    @Query("UPDATE stickers SET quantity = quantity - 1 WHERE id = :stickerId AND quantity > 0")
    suspend fun decrementQuantity(stickerId: String)

    @Query("UPDATE stickers SET quantity = :quantity WHERE id = :stickerId")
    suspend fun setQuantity(stickerId: String, quantity: Int)

    @Query("SELECT COUNT(*) FROM stickers WHERE quantity > 0")
    fun getOwnedUniqueCount(): Flow<Int>

    @Query("SELECT SUM(quantity) FROM stickers")
    fun getOwnedTotalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM stickers WHERE quantity = 0")
    fun getMissingCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM stickers WHERE quantity > 1")
    fun getRepeatedCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(stickers: List<StickerEntity>)
}
```

---

## 8. File Structure

```
app/src/main/
├── assets/
│   └── album_config.json          # Master album configuration
├── java/com/example/fwc_2026/
│   ├── data/
│   │   ├── local/
│   │   │   ├── AppDatabase.kt
│   │   │   ├── StickerDao.kt
│   │   │   └── StickerEntity.kt
│   │   ├── repository/
│   │   │   └── StickerRepository.kt
│   │   └── model/
│   │       ├── Sticker.kt
│   │       ├── Category.kt
│   │       └── CollectionStats.kt
│   ├── di/
│   │   └── AppModule.kt
│   ├── domain/
│   │   └── usecase/
│   │       ├── GetAllStickersUseCase.kt
│   │       ├── GetMissingStickersUseCase.kt
│   │       ├── GetRepeatedStickersUseCase.kt
│   │       ├── UpdateStickerQuantityUseCase.kt
│   │       └── GetCollectionStatsUseCase.kt
│   ├── ui/
│   │   ├── navigation/
│   │   │   └── AppNavigation.kt
│   │   ├── screens/
│   │   │   ├── allcards/
│   │   │   │   ├── AllCardsScreen.kt
│   │   │   │   └── AllCardsViewModel.kt
│   │   │   ├── missingcards/
│   │   │   │   ├── MissingCardsScreen.kt
│   │   │   │   └── MissingCardsViewModel.kt
│   │   │   ├── repeatedcards/
│   │   │   │   ├── RepeatedCardsScreen.kt
│   │   │   │   └── RepeatedCardsViewModel.kt
│   │   │   └── components/
│   │   │       ├── StickerGrid.kt
│   │   │       ├── StickerSlot.kt
│   │   │       ├── CategoryHeader.kt
│   │   │       ├── UpdateStickerSheet.kt
│   │   │       ├── AddStickerDialog.kt
│   │   │       └── QuantityBadge.kt
│   │   ├── theme/
│   │   │   ├── Color.kt
│   │   │   ├── Theme.kt
│   │   │   └── Type.kt
│   │   └── MainActivity.kt
│   └── utils/
│       └── JsonParser.kt
└── res/
    └── (standard Android resources)
```

---

## 9. Dependencies

```kotlin
// build.gradle.kts (Module: app)
dependencies {
    // Core
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.activity:activity-compose:1.8.2")

    // Compose
    implementation(platform("androidx.compose:compose-bom:2024.02.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // Room
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")

    // Hilt
    implementation("com.google.dagger:hilt-android:2.50")
    kapt("com.google.dagger:hilt-compiler:2.50")
    implementation("androidx.hilt:hilt-navigation-compose:1.1.0")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // JSON Parsing
    implementation("com.google.code.gson:gson:2.10.1")

    // Testing
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.02.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
```

---

## 10. Acceptance Criteria

### 10.1 Functional Requirements
- [ ] App seeds all 980 stickers from JSON on first launch
- [ ] User can view all stickers organized by category
- [ ] Owned stickers display in green; missing stickers display in grey
- [ ] Quantity badge appears when `quantity > 1`
- [ ] User can add a sticker via FAB (+) → Category → Number → Confirm
- [ ] User can tap any sticker to open bottom sheet and adjust quantity
- [ ] Missing Cards screen shows only stickers with `quantity == 0`
- [ ] Repeated Cards screen shows only stickers with `quantity > 1`
- [ ] Removing a repeated sticker shows confirmation dialog first
- [ ] Decrementing repeated sticker removes it from screen when `quantity == 1`
- [ ] Collection statistics update in real-time

### 10.2 Non-Functional Requirements
- [ ] App compiles and runs on Android API 26+ (Android 8.0)
- [ ] Target SDK: API 34 (Android 14)
- [ ] All database operations run on background threads (coroutines/Dispatchers.IO)
- [ ] UI remains responsive during database updates
- [ ] No hardcoded strings in composables (use `strings.xml`)
- [ ] Follow Material Design 3 guidelines

---

## 11. Future Enhancements (Post-MVP)

- Export/Import collection data (JSON backup)
- Share missing stickers list for trading
- Search/filter by category or sticker number
- Dark mode support
- Widget showing collection completion percentage
- Push notifications for trading reminders

---

**Document Version**: 1.0  
**Last Updated**: 2026-05-11  
**Status**: Approved for Development
