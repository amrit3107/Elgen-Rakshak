# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this app does

Elgen Rakshak is an Android loyalty app for carpenters. Carpenters scan QR codes on Elgen wood products to earn points, view scan history, manage a wallet, and raise reimbursement requests (redeeming points as INR). New users go through OTP login → registration → bank account setup before reaching the main app.

## Build commands

```bash
# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease

# Install on connected device
./gradlew installDebug

# Run unit tests
./gradlew test

# Run a single test class
./gradlew test --tests "com.elgen.rakshak.ClassName"

# Run instrumented tests
./gradlew connectedAndroidTest

# Lint
./gradlew lint
```

## Architecture

**Pattern**: MVVM with Unidirectional Data Flow. Compose UI observes `StateFlow<UiState>` from HiltViewModels; all mutations go through ViewModel functions; repositories handle data-fetching and session writes.

**SDK targets**: `compileSdk = 35`, `minSdk = 26`, `targetSdk = 35`, Java 17 / Kotlin JVM target 17.

**DI**: Hilt throughout. `NetworkModule` in `di/` provides the Retrofit/OkHttp singleton graph. ViewModels are injected via `hiltViewModel()` in composables.

**Repositories**: There are two repositories. `AuthRepository` owns the pre-session flows (send OTP, verify OTP, register, submit bank account, refresh tokens, logout) and handles errors inline per method. `MainRepository` owns all authenticated endpoints after login and uses a top-level `private suspend fun safeCall()` (defined at the bottom of `MainRepository.kt`, outside the class) to reduce boilerplate. New main-app endpoints belong in `MainRepository` using `safeCall`; new auth-flow endpoints belong in `AuthRepository`.

**Networking**: Retrofit + OkHttp. All API calls return `Response<ApiResponse<T>>` where `ApiResponse` is the envelope `{ success, data, error, message }`. Repositories unwrap this into a local `Result<T>` sealed class (`Success`, `Error`, `Loading`). `Result` is defined in `data/repository/AuthRepository.kt` and imported by all other repositories. Auth tokens are passed per-request as `@Header("Authorization") token: String` — repositories prepend `"Bearer "` before the stored token value; there is no auth interceptor. Paginated list endpoints return `PaginatedResponse<T>` with `items`, `total`, `page`, and `perPage` — **exception**: `WalletSummary` embeds `credits: List<WalletCredit>` directly rather than using `PaginatedResponse`. `NetworkModule` registers a custom `AnyToStringAdapterFactory` on the Gson instance that coerces JSON numbers and booleans to `String` — needed because the server sometimes sends numeric IDs as integers (e.g. `"id": 1`). Do not remove it.

**Mock API**: `MockInterceptor` in `di/MockInterceptor.kt` matches on URL path and returns hardcoded JSON. To enable it: (1) set `USE_MOCK_API` to `true` in `app/build.gradle.kts` under the `debug` block, and (2) add `MockInterceptor` to the `OkHttpClient` in `NetworkModule.provideOkHttpClient()` guarded by `if (BuildConfig.USE_MOCK_API)` — this wiring is not yet present. The base URL for both debug and release is `http://15.207.59.196/api/v1/`. The mock `SEND_OTP` response includes `"devOtp": "123456"` as a convenience. The mock `VERIFY_OTP` response has `registrationRequired: false` (returns an existing ACTIVE user). To test the new-user registration flow in mock mode, change `registrationRequired` to `true` in `MockInterceptor.VERIFY_OTP`.

**Session**: `SessionManager` wraps Jetpack DataStore Preferences and stores `auth_token`, `refresh_token`, `user_id`, `user_mobile`, `user_name`, and `account_status`. It is injected as a `@Singleton`. Use `sessionAuthState` (a single atomic `Flow<Pair<String?, String?>>`) for routing decisions — avoid reading `authToken` and `accountStatus` separately. During new-user registration, `saveTemporaryToken` stores the `otpToken` so `registerCarpenter` can use it before a full session exists.

## Navigation

There are two nested `NavHost`s:

1. **Outer** (`ElgenNavGraph` in `ui/navigation/NavGraph.kt`): handles the auth flow — `Splash → Login → OtpVerify → Register → BankSetup → Main`. The `SplashViewModel` reads `SessionManager` and routes based on `AccountStatus`:
   - No session → Login
   - `PENDING_BANK` → BankSetup
   - Otherwise (`PENDING_APPROVAL`, `ACTIVE`, `SUSPENDED`) → Main

2. **Inner** (`MainScreen` in `ui/screens/main/MainScreen.kt`): a bottom-nav shell with four tabs using the route strings `"home"`, `"scan"`, `"history"`, `"profile"`, plus non-tab routes `"wallet"` and `"reimbursement"` reachable from Home.

Route strings for the outer graph come from the `Screen` sealed class in `ui/navigation/Routes.kt`. The inner graph uses plain string literals.

## Key flows

- **OTP auth**: `AuthViewModel` is shared across `LoginScreen`, `OtpVerificationScreen`, and `RegistrationScreen` — all three are scoped to the Login back-stack entry via `hiltViewModel(loginEntry)`. `BankSetupScreen` gets a **fresh** `AuthViewModel` because the Login entry is already popped by then. A single `AuthUiState` holds form fields for all auth screens. After OTP verify, `registrationRequired` on the response determines whether to go to Registration or Main/BankSetup.
- **QR scan**: `ScanScreen` uses CameraX + ML Kit Barcode Scanning with Accompanist Permissions. A successful scan posts to `POST qr/scan` with optional lat/lng and city.
- **Reimbursement**: User specifies points to redeem; server converts at 1 point = ₹1.
- **Wallet balance shortcut**: `CarpenterProfile.walletPoints` carries the current balance, so Home screen stats (`GET carpenters/me/stats`) can show balance without a separate `GET wallet` call.
- **Admin login**: `AdminLoginScreen` is a UI shell (email + password form) that is not yet wired to an API; the submit handler has a `// TODO: call admin login API` placeholder.

## Shared UI components

`ui/components/CommonComponents.kt` contains the shared composable library. Always prefer these over rolling custom widgets:

| Composable | Purpose |
|---|---|
| `ElgenTopBar` | App bar with optional wallet badge and back navigation |
| `GradientButton` | Primary CTA button with loading state |
| `ElgenTextField` | Outlined text field with error display |
| `KpiCard` | Stat card with icon, value, and label |
| `SectionHeader` | Row title with optional action link |
| `StatusBadge` | Coloured pill for `ReimbursementStatus` |
| `PointsDisplay` | Inline points + optional INR equivalent |
| `LoadingOverlay` | Full-screen dimmed loading spinner |
| `EmptyState` | Centred icon + title + subtitle for empty lists |
| `ElgenDivider` | Thin horizontal rule in `ElgenOutlineVariant` |

## Theme

Brand colours are defined in `ui/theme/Color.kt` using the `Elgen*` prefix (e.g. `ElgenNavy`, `ElgenAmber`). Always use these tokens rather than raw `Color(0xFF…)` values in UI code. Key tokens: `ElgenNavy` (primary), `ElgenAmber` (accent/points), `ElgenBackground` (screen bg), `ElgenSurface` (card bg), `ElgenSubText` (secondary text), `ElgenError`/`ElgenSuccess`/`ElgenWarning` (status).