# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this app does

Elgen Rakshak is an Android loyalty app for carpenters. Carpenters scan QR codes on Elgen wood products to earn points, view scan history, manage a wallet, and raise reimbursement requests (redeeming points as INR). New users go through OTP login → registration → bank account setup before reaching the main app. The admin portal lives in a separate repository.

## Build commands

**No Gradle wrapper is checked in.** Only `gradle/wrapper/gradle-wrapper.properties` is tracked by git — `gradlew`, `gradlew.bat`, and `gradle-wrapper.jar` are gitignored/untracked. They may already exist in your working copy (e.g. from a previous `gradle wrapper` run — check with `git status` before regenerating); if not, use the system `gradle` (available at `/usr/bin/gradle`), or generate the wrapper once with `gradle wrapper` and then use `./gradlew`. The commands below use `gradle`; substitute `./gradlew` if the wrapper is present.

**`app/google-services.json` is required to build at all** (any variant) — the `com.google.gms.google-services` plugin reads it for Firebase Cloud Messaging and fails the build if it's missing. It is untracked/gitignored; obtain it from the Firebase console for the `com.elgenrakshak` app.

```bash
# Debug build
gradle assembleDebug

# Release build
gradle assembleRelease

# Install on connected device
gradle installDebug

# Lint
gradle lint
```

Note: `app/keystore.jks` exists locally but no `signingConfig` is currently wired up in `app/build.gradle.kts` — `assembleRelease` produces an **unsigned** release APK today.

**There are no tests.** The project has no `test`/`androidTest` source sets — `gradle test` and `connectedAndroidTest` currently run nothing. If you add tests, create `app/src/test/java/...` (unit) or `app/src/androidTest/java/...` (instrumented) first; run a single unit test class with `gradle test --tests "com.elgen.rakshak.ClassName"`.

**`app/build/` is gitignored**, along with `.kotlin/` (Kotlin compiler daemon session files). `app/build/` previously had ~5,800 generated Hilt/KSP sources (e.g. `DaggerElgenApplication_HiltComponents_SingletonC.java`) tracked in git by mistake — these are build output, not hand-written code; don't hand-edit anything under `app/build/` (a clean build regenerates it).

## Architecture

**Pattern**: MVVM with Unidirectional Data Flow. Compose UI observes `StateFlow<UiState>` from HiltViewModels; all mutations go through ViewModel functions; repositories handle data-fetching and session writes.

**SDK targets**: `compileSdk = 36`, `minSdk = 26`, `targetSdk = 36`, Java 17 / Kotlin JVM target 17. AGP is `8.13.0` (root `build.gradle.kts`) and the Gradle wrapper is `8.13` — both required minimums for `compileSdk`/`targetSdk` 36 (Android 16), needed to meet Google Play's Aug 31 target-API deadline.

**DI**: Hilt throughout, using KSP (not KAPT) for annotation processing. `NetworkModule` in `di/` provides the Retrofit/OkHttp singleton graph. ViewModels are injected via `hiltViewModel()` in composables. `ElgenApplication` is the `@HiltAndroidApp` entry point.

**Data layer**: All data models are defined in a single file `data/models/Models.kt`. All Retrofit endpoint declarations for the Elgen backend are in `data/api/ApiService.kt`. When adding new endpoints, add the model there and the interface method there.

**Repositories**: There are three repositories.
- `AuthRepository` — pre-session flows (send OTP, verify OTP, register, submit bank account, refresh tokens, logout); handles errors inline per method.
- `MainRepository` — all authenticated carpenter endpoints after login; uses a file-private `safeCall()` at the bottom of `MainRepository.kt` to reduce boilerplate.
- `PincodeRepository` — a narrow, single-method repository (`lookup(pinCode)`) that resolves state/district/city-options from a 6-digit PIN via `PincodeApiService`, used to autofill address fields in `RegistrationScreen`/`EditProfileScreen`. Returns `null` on any failure and lets callers fall back to manual entry rather than surfacing an error.

New auth-flow endpoints belong in `AuthRepository`; all other (post-login) carpenter endpoints belong in `MainRepository` using `safeCall`.

**Second network client — pincode lookups**: `PincodeApiService` hits India Post's public API (`api.postalpincode.in`), not the Elgen backend, so `NetworkModule` gives it its own `OkHttpClient`/`Retrofit` pair qualified with a private `@PincodeApi` annotation — no auth headers, no `TokenAuthenticator`, no mock interception. Don't route pincode calls through the main `ApiService`/`OkHttpClient`, and don't add `@PincodeApi` to anything that talks to the Elgen backend.

**Crash/performance observability**: Firebase Crashlytics and Firebase Performance Monitoring are wired via the `com.google.firebase.crashlytics` and `com.google.firebase.firebase-perf` Gradle plugins. `ElgenApplication.configureObservability()` disables collection for both in debug builds (`!BuildConfig.DEBUG`) so local development doesn't pollute dashboards. Repositories (`AuthRepository`, `MainRepository`, `PincodeRepository`) call `FirebaseCrashlytics.getInstance().recordException(e)` in their catch blocks — follow this same pattern for new repository methods that swallow exceptions into a `Result.Error`/`null`, rather than silently dropping them.

**Networking**: Retrofit + OkHttp. All API calls return `Response<ApiResponse<T>>` where `ApiResponse` is the envelope `{ success, data, error, message }`. Repositories unwrap this into a local `Result<T>` sealed class (`Success`, `Error`, `Loading`). `Result` is defined in `data/repository/AuthRepository.kt` and imported by `MainRepository`.

Auth tokens are passed per-request as `@Header("Authorization") token: String` — repositories prepend `"Bearer "` before the stored token value. `MainRepository` centralises this in a private `token()` helper. There is no request-injection interceptor; tokens are always added explicitly. The sole exception is `getBanners()`, which is unauthenticated (no `Authorization` header). `TokenAuthenticator` in `di/TokenAuthenticator.kt` is an OkHttp `Interceptor` (not an `Authenticator`) that catches 401 responses and retries with refreshed tokens. The Authorization header from the original request is only used within the synchronized block to detect whether another thread already rotated the token (in which case the fresh token is reused without a network call). The refresh call itself is retried up to 3 times with a 1s delay between attempts before giving up and forcing logout — a transient network blip on refresh does not immediately log the user out.

The release `BASE_URL` is still `http://` (not `https://`), so `android:usesCleartextTraffic="true"` is set in `AndroidManifest.xml`; removing it as a "lint fix" would break all networking until the backend serves TLS.

**Backend refresh contract** (implemented in the separate `elgen-backend-node` repo): login/OTP responses return both `accessToken` and `refreshToken`; the backend stores a *hash* of the refresh token and **rotates** it on every refresh (each `POST auth/refresh` returns a new refresh token — always persist both via `sessionManager.saveTokens`). The endpoint is `POST /api/v1/auth/refresh` with body `{ "refreshToken": "<jwt>" }`. There is no `/admin/auth/refresh`; the single `/auth/refresh` route serves both carpenter and admin tokens, dispatching on the JWT payload.

Paginated list endpoints return `PaginatedResponse<T>`. The server sends pagination metadata inside a nested `pagination` object (`{page, limit, total}`); flat top-level `total`/`page`/`perPage` fields serve as fallbacks for older API shapes. The computed properties on `PaginatedResponse` transparently resolve whichever is present. **Exception**: `WalletSummary` uses a different shape — it has a `stats` field (JSON key `"summary"`) of type `WalletStats` for point totals, and a `credits` field (JSON key `"creditHistory"`) of type `List<WalletCredit>`. Use `walletSummary.totalPoints` and `walletSummary.inrEquivalent` (both computed from `stats.accumulatedPoints`) rather than reading raw fields. `NetworkModule` registers a custom `AnyToStringAdapterFactory` on the Gson instance that coerces JSON numbers and booleans to `String` — needed because the server sometimes sends numeric IDs as integers (e.g. `"id": 1`). Do not remove it. Note: this factory only coerces present values — fields missing from the JSON response will still be null even if the Kotlin property is declared non-nullable.

Many models use `@SerializedName(alternate = [...])` to handle inconsistent casing from the server (e.g. `productName` vs `product_name`). When adding new models that could have this issue, use `alternate` rather than picking one form.

**Notable model quirk — `Notification.isRead`**: The server sends `is_read` as an integer (0 or 1). `AnyToStringAdapterFactory` coerces it to the string `"0"` or `"1"`. The computed `isRead` property on `Notification` handles both `"true"` and `"1"` to cover both the real API and mock data.

**Mock API**: `MockInterceptor` in `di/MockInterceptor.kt` matches on URL path and returns hardcoded JSON. To enable it: (1) set `USE_MOCK_API` to `true` in `app/build.gradle.kts` under the `debug` block, and (2) add `MockInterceptor` to the `OkHttpClient` in `NetworkModule.provideOkHttpClient()` guarded by `if (BuildConfig.USE_MOCK_API)` — this wiring is not yet present. The base URL for both debug and release is `http://15.207.59.196/api/v1/`. The mock `SEND_OTP` response includes `"devOtp": "123456"` as a convenience. The mock `VERIFY_OTP` response has `registrationRequired: false` (returns an existing ACTIVE user). To test the new-user registration flow in mock mode, change `registrationRequired` to `true` in `MockInterceptor.VERIFY_OTP`. Note: `MockInterceptor` also contains dead stubs for admin endpoints (`admin/auth/login`, `admin/dashboard`, etc.) left over from a removed admin portal — these are harmless but unused.

**Session**: `SessionManager` (`session_prefs`) is a DataStore-backed singleton that stores `auth_token`, `refresh_token`, `user_id`, `user_mobile`, `user_name`, and `account_status`. Use `sessionAuthState` (a single atomic `Flow<Pair<String?, String?>>`) for routing decisions — avoid reading `authToken` and `accountStatus` separately. During new-user registration, `saveTemporaryToken` stores the `otpToken` so `registerCarpenter` can use it before a full session exists.

**Force-logout pipeline**: When `TokenAuthenticator` fails to refresh a token it calls `sessionManager.triggerLogout()`, which emits on a `MutableSharedFlow<Unit>`. `AppViewModel` (`ui/navigation/AppViewModel.kt`) exposes this as `carpenterLogoutEvent`. `ElgenNavGraph` collects it in a `LaunchedEffect` and navigates to Login clearing the entire back stack. This is the only mechanism that handles session expiry across the whole app.

**Push notifications**: `ElgenFirebaseMessagingService` in `service/` is a Hilt-injected `FirebaseMessagingService`. On `onNewToken` it registers the device token with the backend via `MainRepository.registerDeviceToken()` if a session exists. On `onMessageReceived` it posts a high-priority system notification that deep-links back to `MainActivity`. The notification channel is created at app startup in `ElgenApplication`.

**Notification deep-links**: `AppViewModel.onNotificationDeepLink(eventType)` maps FCM event type strings to inner-nav routes (`"wallet"`, `"reimbursement"`, `"profile"`) and sets `deepLinkRoute`. `MainScreen` collects `deepLinkRoute` in a `LaunchedEffect` and navigates accordingly, then calls `clearDeepLink()`. Known event types: `QR_SCAN_POINTS_CREDITED` → wallet, `REIMBURSEMENT_UPDATED` → reimbursement, `CHANGE_REQUEST_UPDATED`/`CARPENTER_STATUS_UPDATED` → profile.

## Navigation

There are two nested `NavHost`s:

1. **Outer** (`ElgenNavGraph` in `ui/navigation/NavGraph.kt`): handles the top-level flow — `Splash → Login → OtpVerify → Register → BankSetup → Main`. The `SplashViewModel` reads `SessionManager` and routes based on `AccountStatus`:
   - No session → Login
   - `PENDING_BANK` → BankSetup
   - Otherwise (`PENDING_APPROVAL`, `ACTIVE`, `SUSPENDED`) → Main

   Route strings come from the `Screen` sealed class in `ui/navigation/Routes.kt`. Note: `OtpVerify` uses a query parameter — the actual registered route is `"auth/otp?mobile={mobile}"`. `Routes.kt` also defines sealed objects for all inner-nav destinations (`Screen.Home`, `Screen.Scan`, etc.) but `MainScreen` does not use them — it uses plain string literals.

2. **Carpenter inner** (`MainScreen` in `ui/screens/main/MainScreen.kt`): a bottom-nav shell with four tabs using the route strings `"home"`, `"scan"`, `"history"`, `"profile"`, plus non-tab routes `"wallet"`, `"reimbursement"`, `"notifications"`, and `"profile/edit"`. Notifications are reachable from both `HomeScreen` (notification bell) and `ProfileScreen`; `"profile/edit"` is pushed only from `ProfileScreen`. Uses plain string literals (no sealed class).

## Key flows

- **OTP auth**: `AuthViewModel` is shared across `LoginScreen`, `OtpVerificationScreen`, and `RegistrationScreen` — all three are scoped to the Login back-stack entry via `hiltViewModel(loginEntry)`. `BankSetupScreen` gets a **fresh** `AuthViewModel` because the Login entry is already popped by then. A single `AuthUiState` holds form fields for all auth screens. After OTP verify, `registrationRequired` on the response determines whether to go to Registration or Main/BankSetup.
- **QR scan**: `ScanScreen` uses CameraX + ML Kit Barcode Scanning with Accompanist Permissions. A successful scan posts to `POST qr/scan` with optional lat/lng and city.
- **Reimbursement**: User specifies points to redeem; server converts at 1 point = ₹1.
- **Profile editing**: `EditProfileScreen`/`EditProfileViewModel` (route `"profile/edit"`, pushed from `ProfileScreen`) call `MainRepository.updateProfile()`, which does a **direct** update — it reuses `RegisterCarpenterRequest` and hits the same endpoint as registration, with no approval step. `MainRepository.submitChangeRequest()` / `ApiService.submitChangeRequest()` (`POST change-requests`) also exist and would model an approval-based edit flow, but no screen calls them — they're unused, same as `getHomeStats()`.
- **Home stats**: `HomeViewModel` does **not** call `GET carpenters/me/stats` — that endpoint does not exist on the server. Instead it fetches `getWallet()`, `getScanHistory(page=1, limit=1)`, and `getNotifications(unreadOnly=true)` in parallel; it synthesises a `HomeStats` object from the wallet/scan results and reads `.total` from the notifications page for the unread-count badge. `MainRepository.getHomeStats()` and `ApiService.getHomeStats()` exist but are unused. `walletPoints` for the top-bar badge also comes from the wallet response. If `getBanners()` fails, `HomeViewModel` falls back to a hardcoded `mockBanners()` list.
- **Notifications**: `NotificationsScreen` and `NotificationsViewModel` are fully implemented and wired into `MainScreen` at route `"notifications"`. Calls `GET notifications` and `PATCH notifications/{id}/read` via `MainRepository`.

## Shared UI components

`ui/components/CommonComponents.kt` contains the shared composable library. Always prefer these over rolling custom widgets:

| Composable | Purpose |
|---|---|
| `ElgenTopBar` | App bar with optional wallet badge and back navigation |
| `WalletBadge` | Points pill with wallet icon and overflow ("99+"); used inside `ElgenTopBar` |
| `NotificationBell` | Bell icon with unread-count badge; links Home/Profile to `"notifications"` |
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

Brand colours are defined in `ui/theme/Color.kt` using the `Elgen*` prefix (e.g. `ElgenNavy`, `ElgenAmber`). Always use these tokens rather than raw `Color(0xFF…)` values in UI code. Key tokens: `ElgenNavy` (primary), `ElgenAmber` (accent/points), `ElgenBackground` (screen bg), `ElgenSurface` (card bg), `ElgenSubText` (secondary text), `ElgenError`/`ElgenSuccess`/`ElgenWarning` (status). Note: `ElgenNavy`/`ElgenAmber` and their `*Dark`/`*Light`/`*Container` variants now hold the Elgen logo's olive-green and brown tones (not literal navy/amber) — the original token names were kept to avoid touching every screen, but the *values* were rebranded to match `res/drawable-xxxhdpi/logo_elgen.png`.

The Elgen logo (`res/drawable-xxxhdpi/logo_elgen.png`) is shown on `SplashScreen` and `LoginScreen` in place of the old "ER" text placeholder.

Typography uses **Poppins** (via Google Fonts / `ui-text-google-fonts`) for all text styles — defined in `ui/theme/Typography.kt` as `ElgenTypography` and applied in `ElgenTheme`. Use Material3 `MaterialTheme.typography.*` tokens in composables rather than constructing `TextStyle` directly.