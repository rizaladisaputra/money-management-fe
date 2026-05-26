# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build Commands

```bash
./gradlew assembleDebug          # Build debug APK
./gradlew assembleRelease        # Build release APK
./gradlew test                   # Run unit tests
./gradlew testDebugUnitTest      # Run debug unit tests only
./gradlew connectedAndroidTest   # Run instrumented tests (requires device/emulator)
./gradlew lint                   # Run lint checks
./gradlew clean                  # Clean build artifacts
```

**Targets:** `compileSdk = 34`, `minSdk = 26`, Java/Kotlin `sourceCompatibility = VERSION_17`

## Architecture

Clean Architecture with MVVM. Three strict layers — never import across layer boundaries in the wrong direction:

```
Presentation  →  Domain  →  Data
```

- **Domain** (`domain/`): Pure Kotlin. Contains repository interfaces and domain models. No Android or framework imports.
- **Data** (`data/`): Implements domain interfaces. Contains Retrofit DTOs, Room entities, and mappers. Mappers are extension functions (`DTO.toDomain()`, `Entity.toDomain()`, `DTO.toEntity()`).
- **Presentation** (`presentation/`): Compose screens + `@HiltViewModel` ViewModels. State exposed via `StateFlow`. No business logic here.

## Key Libraries

| Purpose | Library |
|---|---|
| UI | Jetpack Compose + Material3 |
| Navigation | `navigation-compose` |
| DI | Hilt (Dagger) |
| Networking | Retrofit 2 + OkHttp |
| Local DB | Room |
| Preferences | DataStore |
| Async | Coroutines + Flow |

## Dependency Injection

All DI lives in `di/` with three Hilt modules:
- `DatabaseModule` — Room DB and DAOs
- `NetworkModule` — Retrofit, OkHttpClient, `AuthInterceptor`
- `RepositoryModule` — Binds domain interfaces to data implementations

ViewModels use `@HiltViewModel` + `@Inject constructor`. Activities/Fragments use `@AndroidEntryPoint`.

## Networking & Auth

`AuthInterceptor` in `data/remote/` automatically:
1. Injects `Bearer` token from `SessionManager` (DataStore) into every request
2. On `401`, performs a synchronized token refresh and retries the original request

All API responses are wrapped in `BaseResponse<T>` (fields: `success`, `message`, `data`, `errors`).

Error propagation uses Kotlin `Result<T>` — repository functions return `Result<T>`, and callers use `.onSuccess()` / `.onFailure()`.

## Navigation

`Screen.kt` defines routes as a sealed class. `NavGraph.kt` sets up `NavHost`. The start destination is determined dynamically from `AuthViewModel.isUserLoggedIn` (a `StateFlow`), guarding against back-stack issues via `popUpTo()`.

## Session Management

`SessionManager` (DataStore-backed) stores access token, refresh token, user profile fields, currency, and dark mode preference. It is injected as a singleton via Hilt. Prefer reading from `SessionManager` over passing data through navigation arguments.

## Local Caching

Only `TransactionEntity` is currently cached in Room. Other data (salary, budget, saving goals, reports) is remote-only. The DB uses destructive migration fallback — bump `version` in `MoneyDatabase` and test locally when adding entities or changing schema.

## Cleartext Traffic

`android:usesCleartextTraffic="true"` is set in `AndroidManifest.xml` to allow HTTP during development. The base URL must be updated for production builds.
