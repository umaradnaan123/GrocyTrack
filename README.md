# GrocyTrack — Grocery & Vegetable Log

GrocyTrack is a native, offline-first Android application built with Kotlin and Jetpack Compose for tracking daily grocery, vegetable, fruit, dairy, and household purchases.

---

## Features

- **Monthly Calendar Dashboard**
  - Interactive monthly calendar with previous/next month navigation and today highlight.
  - Visual dot markers on dates with recorded purchases.
  - Selected day and monthly spending overview cards.
  - Quick-add Floating Action Button and recent purchases list.

- **Add & Edit Purchases**
  - Item name input with autocomplete suggestions from previous purchases.
  - Categories: *Vegetables*, *Fruits*, *Groceries*, *Dairy Products*, *Household Items*, and *Other*.
  - Decimal quantity support with units (*kg*, *g*, *L*, *ml*, *pc*, *pkt*, *dz*).
  - Configurable currency symbol with zero-price support.
  - 4-tier quality rating (*Poor*, *Average*, *Good*, *Excellent*).
  - Optional multiline notes and optional photo attachment via Android Photo Picker or CameraX (stored privately in internal app storage).

- **Daily Purchase Details & Centralized Deletion**
  - View all purchases for any selected date with daily total and item count.
  - Copy/duplicate any purchase to another date via a date picker.
  - Centralized deletion with confirmation dialog that immediately updates all screens via reactive `Flow`.

- **Search & Filtering**
  - Real-time search by item name with persisted search history.
  - Filter by category, quality rating, and min/max price range.

- **Monthly Summary & Analytics**
  - Month-over-month selector with total spending, item count, daily average, peak day, and lowest day.
  - Category breakdown donut/pie chart and daily spending bar chart.
  - Top 5 most frequently purchased items.
  - UTF-8 CSV export and native Android sharing via `FileProvider`.

- **Settings & Privacy**
  - Currency selection (INR `₹`, USD `$`, EUR `€`, GBP `£`, or custom symbol).
  - Default unit selection and Light / Dark / System theme support.
  - 100% offline — no account, no cloud database, and no internet connection required.

---

## Tech Stack

- **Language:** Kotlin 2.0.0
- **UI:** Jetpack Compose + Material 3
- **Architecture:** MVVM + Repository Pattern
- **Database:** Room (SQLite) with indexed queries and reactive `Flow`
- **Dependency Injection:** Dagger Hilt
- **Preferences:** Jetpack DataStore
- **Navigation:** Navigation Compose
- **Media:** CameraX, Android Photo Picker, Coil
- **Testing:** JUnit 4, Room In-Memory Database, Robolectric, Coroutines Test

---

## Project Structure

```text
GrocyTrack/
 ├── .github/workflows/android-release.yml
 ├── build.gradle.kts
 ├── settings.gradle.kts
 ├── gradle.properties
 └── app/
     ├── build.gradle.kts
     └── src/
         ├── main/
         │   ├── AndroidManifest.xml
         │   ├── java/com/example/grocytrack/
         │   │   ├── GrocyTrackApp.kt
         │   │   ├── MainActivity.kt
         │   │   ├── data/           # Room DB, DAO, Entity, Repositories
         │   │   ├── di/             # Hilt DI modules
         │   │   ├── domain/model/   # Domain models & enums
         │   │   ├── ui/             # Compose screens, components, theme, navigation
         │   │   ├── utils/          # DateUtils, FileUtils, CsvExporter
         │   │   └── viewmodel/      # StateFlow ViewModels
         │   └── res/
         └── test/
             └── java/com/example/grocytrack/PurchaseRepositoryTest.kt
```

---

## Getting Started

### Prerequisites
- Android Studio (Ladybug or newer)
- Android SDK 35 (Minimum SDK 26 / Android 8.0)
- JDK 17 or 21

### Build & Run
```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew clean test assembleRelease
```

---

## Automated Releases

Pushing a version tag matching `v*` (for example, `v1.0.0`) triggers [android-release.yml](.github/workflows/android-release.yml), which runs unit tests, builds the release APK, renames it to `GrocyTrack-<tag>.apk`, and publishes it to GitHub Releases.
