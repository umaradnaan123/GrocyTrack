# Grocery & Vegetable Log (GrocyTrack)

A native, offline-first Android application designed to track and manage daily purchases of groceries, vegetables, fruits, dairy, and household items.

---

## Key Features

- **Monthly Calendar Dashboard**
  - Full monthly calendar navigation (previous/next month, today highlight).
  - Dot indicator markers for days containing recorded items.
  - Quick summary cards for selected date's total spending and item count.
  - Overall monthly expenditure tracker.
  - Instant purchase logging via Floating Action Button.

- **Add & Edit Purchase**
  - Autocomplete name suggestions based on past purchases.
  - Category classification: *Vegetables*, *Fruits*, *Groceries*, *Dairy Products*, *Household Items*, and *Other*.
  - Quantity with decimal support and configurable units (*kg*, *g*, *L*, *ml*, *pc*, *pkt*, *dz*).
  - Price input with customizable currency symbol (₹, $, €, £, or custom).
  - 4-Tier quality rating with star indicators: *Poor*, *Average*, *Good*, *Excellent*.
  - Optional multiline notes.
  - Optional photo attachment via Android Photo Picker or CameraX capture, scaled and saved to internal app storage.

- **Daily Purchases & Centralized Deletion**
  - Grouped view of all purchases for any chosen date.
  - Daily expense total and item count.
  - Duplicate/copy purchase to another date with date picker (creates new record with unique ID and timestamps).
  - Deletion with confirmation dialog that updates the calendar, daily view, search results, and monthly statistics instantly via reactive Flow queries.

- **Search & Multi-criteria Filtering**
  - Real-time search by item name.
  - Search history chips with clear capability.
  - Filter bottom sheet by Category, Quality rating, and Min/Max Price range.
  - Clear all filters in one tap.

- **Monthly Summary & Visual Analytics**
  - Month-over-month selector.
  - Key metrics: Total Spending, Total Items, Average Daily Spending, Peak Day, Lowest Day.
  - Interactive Donut / Pie Chart for category expense distribution with percentages.
  - Daily Spending Trend Bar Chart for every day of the month.
  - Top 5 most frequently purchased items.

- **CSV Export & Sharing**
  - Monthly purchase log export to RFC-compliant CSV with UTF-8 encoding.
  - Includes: `ID`, `Date`, `Item Name`, `Category`, `Quantity`, `Unit`, `Price`, `Quality`, `Notes`, `Photo Available`.
  - Android native share sheet via FileProvider.

- **Settings & Preferences**
  - Currency selection: INR (₹), USD ($), EUR (€), GBP (£), or custom symbol.
  - Default unit for new items.
  - Theme selection: System Default, Light, Dark Mode (Emerald Green + Deep Charcoal).
  - Local database cleanup and search history reset.
  - 100% offline and private.

---

## Architecture & Technology Stack

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose (Material 3)
- **Architecture:** MVVM + Clean Repository Pattern
- **Dependency Injection:** Dagger Hilt
- **Local Database:** Room Database with indexes (`date`, `name`, `category`, `quality`)
- **Reactive Streams:** Kotlin Coroutines & `StateFlow`
- **Preferences:** Jetpack DataStore Preferences
- **Camera & Images:** CameraX, Android Photo Picker, Coil
- **Export:** FileProvider & Android Share Sheet

---

## Project Structure

```
app/src/
 ├── main/
 │   ├── java/com/example/grocytrack/
 │   │   ├── GrocyTrackApp.kt              # Application class with @HiltAndroidApp
 │   │   ├── MainActivity.kt               # Entry point with edge-to-edge Compose theme
 │   │   ├── data/
 │   │   │   ├── database/AppDatabase.kt   # Room database definition
 │   │   │   ├── dao/PurchaseDao.kt        # Reactive SQL queries and transactions
 │   │   │   ├── entity/PurchaseItemEntity.kt # Indexed database entity
 │   │   │   └── repository/               # PurchaseRepository and SettingsRepository
 │   │   ├── domain/model/PurchaseModels.kt# PurchaseItem, Category, Unit, Quality
 │   │   ├── ui/
 │   │   │   ├── components/               # PurchaseCard, QualityBadge, Charts
 │   │   │   ├── navigation/               # AppNavigation, Screen routes, BottomNavBar
 │   │   │   ├── screens/
 │   │   │   │   ├── calendar/CalendarScreen.kt
 │   │   │   │   ├── daily/DailyScreen.kt
 │   │   │   │   ├── addedit/AddEditScreen.kt
 │   │   │   │   ├── search/SearchScreen.kt
 │   │   │   │   ├── summary/SummaryScreen.kt
 │   │   │   │   └── settings/SettingsScreen.kt
 │   │   │   └── theme/                    # Color, Theme, Type (Emerald Green palette)
 │   │   ├── utils/                        # DateUtils, FileUtils, CsvExporter
 │   │   └── viewmodel/                    # Calendar, Daily, AddEdit, Search, Summary, Settings
 │   └── res/                              # Vectors, drawables, strings, file_paths.xml
 └── test/
     └── java/com/example/grocytrack/      # 11 Unit tests covering CRUD, Search, Analytics
```

---

## Development Setup

1. **Prerequisites:**
   - Android Studio Ladybug / Meerkat or later.
   - Android SDK 35 (minimum SDK 26).
   - JDK 17 or JDK 21.

2. **Open & Sync:**
   - Clone or open `GrocyTrack` in Android Studio.
   - Gradle will sync using the Gradle wrapper (`./gradlew`).

3. **Running on Emulator or Physical Device:**
   - Select an Android Virtual Device (API 26+) or connect your phone via USB with USB Debugging enabled.
   - Click **Run** (`Shift + F10`) or run from terminal:
     ```bash
     ./gradlew installDebug
     ```

---

## Building the APK

### Debug APK
Run:
```bash
./gradlew assembleDebug
```
Output location:
`app/build/outputs/apk/debug/app-debug.apk`

### Installing on Device via ADB
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## Automated Unit Testing

All unit tests run using Room in-memory database and Robolectric:
```bash
./gradlew testDebugUnitTest
```

### Verified Test Cases:
1. `test1_addPurchase`: Validates insertion and entity retrieval.
2. `test2_updatePurchase`: Tests updating price and quantity.
3. `test3_deletePurchase`: Verifies complete removal from database.
4. `test4_fetchPurchasesByDate`: Tests date-specific reactive queries.
5. `test5_searchPurchases`: Tests filtering by name, category, and quality.
6. `test6_copyPurchase`: Verifies duplicating to another date with new ID.
7. `test7_calculateDailySpending`: Verifies daily total and count calculations.
8. `test8_calculateMonthlySpending`: Tests monthly total aggregations.
9. `test9_categoryWiseExpenses`: Verifies category breakdowns.
10. `test10_emptyDatabaseResults`: Handles empty state without crashes.
11. `test11_zeroPricePurchase`: Validates items with ₹0.00 price.
