# Golf Performance Tracker 🏌️

A professional Android application built for the **Rapsodo Senior Software Developer (Android) Assignment**. The app retrieves and displays golf player performance data, including shot metrics, statistics visualization, and a performance leaderboard — aligned with Rapsodo's mobile development standards.

---

## Screenshots

### Light Mode
| Player List | Filter | Player Detail | Statistics | Statistics 2 |
|-------------|--------|---------------|------------|--------------|
| ![list](screenshots/light_list.png) | ![filter](screenshots/light_filter.png) | ![detail](screenshots/light_detail.png) | ![stats](screenshots/light_stats.png) | ![stats2](screenshots/light_stats2.png) |

### Dark Mode
| Player List | Filter | Player Detail | Statistics | Statistics 2 |
|-------------|--------|---------------|------------|--------------|
| ![list](screenshots/dark_list.png) | ![filter](screenshots/dark_filter.png) | ![detail](screenshots/dark_detail.png) | ![stats](screenshots/dark_stats.png) | ![stats2](screenshots/dark_stats2.png) |

---

## Architecture

The project follows **Clean Architecture** with strict separation of concerns across three layers:

```
app/
├── data/
│   ├── local/          ← Room database (entities, DAOs)
│   ├── remote/         ← Retrofit API (DTOs, service)
│   ├── mapper/         ← DTO ↔ Entity ↔ Domain mappers
│   ├── repository/     ← Repository implementation
│   └── paging/         ← Paging 3 source
├── domain/
│   ├── model/          ← Pure Kotlin domain models
│   └── repository/     ← Repository interface
└── ui/
    ├── players/        ← Player list screen + ViewModel
    ├── detail/         ← Player detail screen + ViewModel
    ├── stats/          ← Statistics screen + ViewModel
    ├── components/     ← Reusable Compose components
    ├── navigation/     ← Navigation graph
    ├── theme/          ← Material 3 theme
    └── utils/          ← Helpers (flags, tier, colors)
```

### Key Design Decisions

**Single Source of Truth**
Room database is the single source of truth. The UI always reads from Room, never directly from the API. The repository syncs API data into Room, and the UI reactively updates via Flow.

**Offline-First**
The app works without an internet connection by serving cached data from Room. When connectivity is restored, the app automatically syncs fresh data from the API and refreshes the UI.

**Repository Pattern**
`GolfRepositoryImpl` mediates between the remote API and local Room database. It exposes clean domain models to the UI layer, hiding all data source complexity.

**Paging 3**
Players are loaded using Paging 3 with a custom `PlayerPagingSource` that:
- Fetches from API when online
- Falls back to Room cache when offline
- Sorts by performance score
- Assigns leaderboard ranks before filtering

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Clean Architecture |
| DI | Hilt |
| Networking | Retrofit2 + Moshi |
| Local DB | Room |
| Async | Coroutines + Flow + StateFlow |
| Pagination | Paging 3 |
| Image Loading | Coil |
| Logging | Timber |
| Testing | JUnit4 + MockK + Turbine |

---

## Features

### Core
-  **Player List** — paginated leaderboard ranked by performance score
-  **Search** — real-time search by player name or club type
-  **Filter** — filter players by club type (Driver, Iron, Wedge, Putter, Hybrid)
-  **Player Detail** — full performance profile with shot history
-  **Statistics Screen** — charts and performance analytics

### Performance Ranking
Players are ranked using a weighted performance score:
```
score = (normCarry × 0.6) + (normSpeed × 0.4)
```
- 🥇 **Rank 1** → Gold (Elite)
- 🥈 **Rank 2** → Silver (Good)
- 🥉 **Rank 3** → Bronze (Rising)
- **#4+** → Ranked with leaderboard number

### Statistics Visualization
- **Summary cards** — avg speed, carry, launch, smash
- **Performance rating** — overall score with tier classification
- **Performance radar** — 5-axis shot profile chart
- **Metric breakdown** — animated progress bars per metric
- **Line charts** — ball speed + carry distance trends over shots

### Offline-First
- Room caches all player and shot data
- Automatic sync when network connectivity is restored
- `NetworkConnectivityObserver` monitors connection state
- Falls back to cached data seamlessly when offline

### Bonus Features 
-  **Paging 3** — pagination with offline fallback
-  **Statistics visualization** — radar, line charts, progress indicators
-  **Jetpack Compose** — entire UI in Compose
-  **Unit tests** — 35+ tests across ViewModel, Repository, PagingSource

---

##  Setup & Build

### Prerequisites
- Android Studio Hedgehog or later
- JDK 17
- Android SDK 35
- Minimum device: API 26 (Android 8.0)

### Steps

1. **Clone the repository**
```bash
git clone https://github.com/Ananthakkumaran/golf-performance-tracker.git
cd golf-performance-tracker
```

2. **Open in Android Studio**
```
File → Open → Select project folder
```

3. **Sync Gradle**
```
File → Sync Project with Gradle Files
```

4. **Run the app**
```
Run → Run 'app' (or press Shift+F10)
```

### Mock API
The app uses [MockAPI](https://mockapi.io) for the backend:
```
Base URL: https://6a2a866bb687a7d5cbc3ea2a.mockapi.io/api/v1/
Endpoints:
  GET /players          ← all players
  GET /players/:id      ← single player
  GET /players/:id/shots ← shots for player
```

---

## Running Tests

```bash
./gradlew test
```

Test coverage includes:
- `PlayerListViewModelTest` — search, filter, sync, UI state
- `GolfRepositoryImplTest` — data mapping, sync, error handling
- `PlayerPagingSourceTest` — pagination, offline fallback, ranking, filtering

---

## Architecture Decisions

### Why Hilt over Koin?
Hilt is Google's recommended DI solution for Android, integrates natively with Jetpack components, and provides compile-time verification — more aligned with production-grade Android development.

### Why StateFlow over LiveData?
StateFlow is Kotlin-native, works seamlessly with coroutines, and integrates better with Jetpack Compose's `collectAsStateWithLifecycle`.

### Why Paging 3 with custom PagingSource?
Using a custom `PlayerPagingSource` allows full control over the data pipeline — API fetch, Room fallback, sorting, rank assignment, and filtering — all in one place with proper offline support.

### Why Canvas charts over a library?
Custom Canvas charts (radar, line, progress) demonstrate deeper Android knowledge and avoid external dependencies. They're also fully theme-aware with light/dark support.

---

## Design

The app follows **Material Design 3** principles with a custom theme generated from Rapsodo's brand color (`#E31837`):
- Premium card designs with tier-colored borders
- Consistent icon system per club type
- Smooth animations using `Animatable` and `AnimatedVisibility`
- Full light and dark theme support
- Status bar adapts to current theme

---

## Project Structure

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/rapsodo/golftracker/
│   │   │   ├── data/
│   │   │   ├── domain/
│   │   │   ├── ui/
│   │   │   ├── utils/
│   │   │   ├── GolfTrackerApp.kt
│   │   │   └── MainActivity.kt
│   │   └── res/
│   └── test/
│       └── java/com/rapsodo/golftracker/
│           ├── data/
│           └── ui/
├── build.gradle.kts
└── README.md
```

---

## Author

Built with ❤️ for the Rapsodo Senior Android Developer Assignment

---

## References

- [Rapsodo Official Website](https://rapsodo.com)
- [Guide to App Architecture](https://developer.android.com/topic/architecture)
- [Jetpack Components](https://developer.android.com/jetpack)
- [MockAPI](https://mockapi.io)
