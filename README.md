# Money Management — Android Client

Android frontend for the Salary & Money Management App. Built with Kotlin, Jetpack Compose, and Clean Architecture (MVVM).

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose (Material Design 3) |
| Architecture | MVVM + Clean Architecture |
| DI | Hilt (Dagger) |
| Local Cache | Room Database |
| Session Storage | Preferences DataStore |
| Networking | Retrofit 2 + OkHttp (auto JWT refresh interceptor) |
| Async | Coroutines + Flow |

## Requirements

- Android Studio Hedgehog or newer
- JDK 17
- Android SDK: `compileSdk = 34`, `minSdk = 26`
- A running instance of the [backend API](../backend/README.md)

## Setup

1. Open the `money-management-fe/` folder in Android Studio.
2. Let Gradle sync finish.
3. Set the backend base URL in `app/src/main/java/.../data/remote/NetworkModule.kt` (or wherever `BASE_URL` is defined).

> `android:usesCleartextTraffic="true"` is enabled in `AndroidManifest.xml` for local HTTP during development. Update to HTTPS for production builds.

## Build & Run

```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Run unit tests
./gradlew test

# Run instrumented tests (requires connected device/emulator)
./gradlew connectedAndroidTest

# Lint
./gradlew lint

# Clean
./gradlew clean
```

---

## Architecture

Three strict layers — dependencies only flow inward:

```
Presentation  →  Domain  ←  Data
```

| Layer | Location | Responsibility |
|---|---|---|
| Domain | `domain/` | Repository interfaces + domain models. Pure Kotlin, zero Android imports. |
| Data | `data/` | Retrofit DTOs, Room entities, mappers, repository implementations. |
| Presentation | `presentation/` | Compose screens, `@HiltViewModel` ViewModels, navigation. |

### Key Conventions

- **Mappers**: extension functions — `DTO.toDomain()`, `Entity.toDomain()`, `DTO.toEntity()`
- **State**: exposed from ViewModels via `StateFlow`
- **Error propagation**: repositories return `Result<T>`; callers use `.onSuccess()` / `.onFailure()`
- **Navigation**: routes defined as a sealed class in `Screen.kt`; `NavHost` in `NavGraph.kt`
- **Session**: `SessionManager` (DataStore singleton via Hilt) stores tokens, user profile, currency, and dark mode preference

### Dependency Injection Modules (`di/`)

| Module | Provides |
|---|---|
| `DatabaseModule` | Room DB + DAOs |
| `NetworkModule` | Retrofit, OkHttpClient, `AuthInterceptor` |
| `RepositoryModule` | Binds domain interfaces to data implementations |

### Auth Interceptor

`AuthInterceptor` in `data/remote/` automatically injects the `Bearer` token on every request. On a `401` response it performs a synchronized token refresh and retries the original request.

### Local Caching

Only `TransactionEntity` is currently cached in Room. Other data (salary, budget, saving goals, reports) is remote-only. The DB uses destructive migration fallback — bump `version` in `MoneyDatabase` when adding entities or changing schema.
