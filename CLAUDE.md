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

**DI**: Hilt throughout. `NetworkModule` in `di/` provides the Retrofit/OkHttp singleton graph. ViewModels are injected via `hiltViewModel()` in composables.

**Networking**: Retrofit + OkHttp. All API calls return `Response<ApiResponse<T>>` where `ApiResponse` is the envelope `{ success, data, error, message }`. Repositories unwrap this into a local `Result<T>` sealed class (`Success`, `Error`, `Loading`). `Result` is defined in `data/repository/AuthRepository.kt` and imported by all other repositories. Auth tokens are passed per-request as `@Header("Authorization") token: String` — repositories prepend `"Bearer "` before the stored token value; there is no auth interceptor. Paginated list endpoints return `PaginatedResponse<T>` with `items`, `total`, `page`, and `perPage`.

**Mock API**: `MockInterceptor` in `di/MockInterceptor.kt` matches on URL path and returns hardcoded JSON. To enable it, set `USE_MOCK_API` to `true` in `app/build.gradle.kts` under the `debug` block (it defaults to `false`). The base URL for both debug and release is `http://15.207.59.196/api/v1/`. The mock `SEND_OTP` response includes `"devOtp": "123456"` as a convenience. The mock `VERIFY_OTP` response has `registrationRequired: false` (returns an existing ACTIVE user). To test the new-user registration flow in mock mode, change `registrationRequired` to `true` in `MockInterceptor.VERIFY_OTP`.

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