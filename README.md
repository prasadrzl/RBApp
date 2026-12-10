# RB Bank – Retail Banking Demo (Android)

A small retail-banking app built with Kotlin and Jetpack Compose: splash, mock login,
an account summary loaded from a public API ([JSONPlaceholder](https://jsonplaceholder.typicode.com/users)),
account details, and a profile with logout.

## Run it

1. Open the project in Android Studio and let Gradle sync (JDK 17).
2. Run the `app` configuration on an emulator or device (Android 7.0 / API 24+).
3. Log in with the demo account: **`testuser` / `Password123`**.

Unit tests: `./gradlew testDebugUnitTest`

## Architecture

Single module, Clean Architecture with MVVM:

```
ui/          Compose screens + ViewModels (one UiState per screen, exposed as StateFlow)
domain/      Models, repository interfaces, use cases (no Android dependencies)
data/        Retrofit API, DTOs + mappers, repository implementations, mock data, session
di/          Hilt modules (network, dispatchers, repository bindings)
navigation/  Type-safe routes, root graph (Login ↔ Main) and the bottom-navigation graph
util/        Result/ErrorType, currency and date formatting, shared UI components
```

## Security notes

- Mock authentication only: credentials are compared in memory and **never stored**.
  The session lives in memory and is gone when the process dies.
- Release builds are shrunk and obfuscated with R8. HTTP logging is enabled in debug builds only.

## Tech stack

Kotlin 2.4 · Jetpack Compose (Material 3, BOM 2026.09) · Hilt · Retrofit 3 + OkHttp 5 +
kotlinx.serialization · Coroutines/Flow · Navigation Compose (type-safe routes) ·
JUnit 4 · MockK · kotlinx-coroutines-test

## Tests

JVM unit tests covering the login use case, repositories (mapping, caching, error
mapping), all ViewModels (loading, error, retry, refresh, logout) and the formatters.
ViewModel tests use fakes or MockK for dependencies and a test main dispatcher.

## Known limitations

- Login, accounts and transactions are mocked; only the customer comes from a real API.
- Data is cached in memory only (no offline storage).
- Payments and Cards are placeholders.
- No instrumented UI tests yet.
