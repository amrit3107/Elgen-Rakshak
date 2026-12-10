# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this app does

Elgen Rakshak is an Android loyalty app for carpenters. Carpenters scan QR codes on Elgen wood products to earn points, view scan history, manage a wallet, and raise reimbursement requests (redeeming points as INR). New users go through OTP login → registration → bank account setup before reaching the main app. The admin portal lives in a separate repository.

## Build commands

**The Gradle wrapper is checked in** (`gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`, `gradle/wrapper/gradle-wrapper.properties` are all tracked) — use `./gradlew`. The wrapper is Gradle `8.13`. The commands below use `gradle` as a fallback (available at `/usr/bin/gradle`); substitute `./gradlew` normally.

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

`BASE_URL` (both debug and release) now points to `https://elgenrakshak.com/api/v1/`. `android:usesCleartextTraffic="true"` is still set in `AndroidManifest.xml` from an earlier `http://`-only backend; neither the main API nor the pincode client (`https://api.postalpincode.in/`) requires it anymore, but it hasn't been removed.

**Backend refresh contract** (implemented in the separate `elgen-backend-node` repo): login/OTP responses return both `accessToken` and `refreshToken`; the backend stores a *hash* of the refresh token and **rotates** it on every refresh (each `POST auth/refresh` returns a new refresh token — always persist both via `sessionManager.saveTokens`). The endpoint is `POST /api/v1/auth/refresh` with body `{ "refreshToken": "<jwt>" }`. There is no `/admin/auth/refresh`; the single `/auth/refresh` route serves both carpenter and admin tokens, dispatching on the JWT payload.

Paginated list endpoints return `PaginatedResponse<T>`. The server sends pagination metadata inside a nested `pagination` object (`{page, limit, total}`); flat top-level `total`/`page`/`perPage` fields serve as fallbacks for older API shapes. The computed properties on `PaginatedResponse` transparently resolve whichever is present. **Exception**: `WalletSummary` uses a different shape — it has a `stats` field (JSON key `"summary"`) of type `WalletStats` for point totals, and a `credits` field (JSON key `"creditHistory"`) of type `List<WalletCredit>`. Use `walletSummary.totalPoints` and `walletSummary.inrEquivalent` (both computed from `stats.accumulatedPoints`) rather than reading raw fields. `NetworkModule` registers a custom `AnyToStringAdapterFactory` on the Gson instance that coerces JSON numbers and booleans to `String` — needed because the server sometimes sends numeric IDs as integers (e.g. `"id": 1`). Do not remove it. Note: this factory only coerces present values — fields missing from the JSON response will still be null even if the Kotlin property is declared non-nullable.

Many models use `@SerializedName(alternate = [...])` to handle inconsistent casing from the server (e.g. `productName` vs `product_name`). When adding new models that could have this issue, use `alternate` rather than picking one form.

**Notable model quirk — `Notification.isRead`**: The server sends `is_read` as an integer (0 or 1). `AnyToStringAdapterFactory` coerces it to the string `"0"` or `"1"`. The computed `isRead` property on `Notification` handles both `"true"` and `"1"` to cover both the real API and mock data.

**Mock API**: `MockInterceptor` in `di/MockInterceptor.kt` matches on URL path and returns hardcoded JSON. To enable it: (1) set `USE_MOCK_API` to `true` in `app/build.gradle.kts` under the `debug` block, and (2) add `MockInterceptor` to the `OkHttpClient` in `NetworkModule.provideOkHttpClient()` guarded by `if (BuildConfig.USE_MOCK_API)` — this wiring is not yet present. The mock `SEND_OTP` response includes `"devOtp": "123456"` as a convenience. The mock `VERIFY_OTP` response has `registrationRequired: false` (returns an existing ACTIVE user). To test the new-user registration flow in mock mode, change `registrationRequired` to `true` in `MockInterceptor.VERIFY_OTP`. Note: `MockInterceptor` also contains dead stubs for admin endpoints (`admin/auth/login`, `admin/dashboard`, etc.) left over from a removed admin portal — these are harmless but unused.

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

   `ElgenNavGraph` also overlays a blocking update dialog independent of the above routing: `AppViewModel` combines `SessionManager`'s cached `latestVersionCode`/`minimumSupportedVersionCode`/`forceUpdate` (populated once per app start by `SplashViewModel.fetchVersionConfig()` from `GET` version-config, see below) against `BuildConfig.VERSION_CODE` via `resolveUpdateSeverity()` in `AppViewModel.kt`. Below `minimumSupportedVersionCode` → `UpdateSeverity.FORCE` (non-dismissable `ForceUpdateDialog`, deep-links to the Play Store) regardless of the server's `forceUpdate` flag; below `latestVersionCode` but still ≥ minimum → `FORCE` only if the server sets `forceUpdate`, otherwise a dismissable `FlexibleUpdateDialog`.

2. **Carpenter inner** (`MainScreen` in `ui/screens/main/MainScreen.kt`): a bottom-nav shell with four tabs using the route strings `"home"`, `"scan"`, `"history"`, `"profile"`, plus non-tab routes `"wallet"`, `"reimbursement"`, `"notifications"`, and `"profile/edit"`. Notifications are reachable from both `HomeScreen` (notification bell) and `ProfileScreen`; `"profile/edit"` is pushed only from `ProfileScreen`. Uses plain string literals (no sealed class).

## Key flows

- **OTP auth**: `AuthViewModel` is shared across `LoginScreen`, `OtpVerificationScreen`, and `RegistrationScreen` — all three are scoped to the Login back-stack entry via `hiltViewModel(loginEntry)`. `BankSetupScreen` gets a **fresh** `AuthViewModel` because the Login entry is already popped by then. A single `AuthUiState` holds form fields for all auth screens. After OTP verify, `registrationRequired` on the response determines whether to go to Registration or Main/BankSetup.
- **QR scan**: `ScanScreen` uses CameraX + ML Kit Barcode Scanning with Accompanist Permissions. A successful scan posts to `POST qr/scan` with optional lat/lng and city.
- **Reimbursement**: User specifies points to redeem; server converts at 1 point = ₹1. The minimum redeemable amount (`minReimbursementPoints`) and the support WhatsApp number shown on `ProfileScreen` both come from the same server-driven version-config fetched once at splash (see Navigation above) and cached in `SessionManager`, falling back to `SessionManager.DEFAULT_MIN_REIMBURSEMENT_POINTS` if it hasn't loaded yet.
- **Profile editing**: `EditProfileScreen`/`EditProfileViewModel` (route `"profile/edit"`, pushed from `ProfileScreen`) call `MainRepository.updateProfile()`, which does a **direct** update — it reuses `RegisterCarpenterRequest` and hits the same endpoint as registration, with no approval step. `MainRepository.submitChangeRequest()` / `ApiService.submitChangeRequest()` (`POST change-requests`) also exist and would model an approval-based edit flow, but no screen calls them — they're unused, same as `getHomeStats()`.
- **Home stats**: `HomeViewModel` does **not** call `GET carpenters/me/stats` — that endpoint does not exist on the server. Instead, for the selected period filter (`"This Month"` / `"Last 3 Months"` / `"All"`), it fetches `getWallet()`, `getScanHistory(fromDate, toDate, page=1, limit=100)`, and `getNotifications(unreadOnly=true)` in parallel; it synthesises a `HomeStats` object from the wallet/scan results and reads `.total` from the notifications page for the unread-count badge. `"All"` uses `walletResult.stats.totalEarnedPoints` (an exact lifetime total) instead of summing the fetched scan page, since 100 rows may not cover a carpenter's whole history. `MainRepository.getHomeStats()` and `ApiService.getHomeStats()` exist but are unused. `walletPoints` for the top-bar badge also comes from the wallet response. If `getBanners()` fails, or succeeds with an empty list, `HomeViewModel.defaultBanners()` falls back to two locally-bundled creatives referenced via an `android.resource://` URI (so they flow through the same Coil `AsyncImage` path as a real network banner) — **currently broken**: `defaultBanners()` still points at `banner_guru_purnima_1`/`_2`, but those drawables were deleted from `res/drawable-xxxhdpi/` in the working tree without updating the fallback, so this path will fail to render until it's pointed at real assets again.
- **Home banner carousel**: `Banner` (in `Models.kt`) carries a nullable `imageUrl` and an optional `videoUrl`/`video_url` — `HomeScreen` renders whichever is present (`BannerCard` checks `videoUrl` first, falling back to `imageUrl`, and renders neither if both are null/blank), so the carousel is mixed image/video, not image-only. `imageUrl` is nullable despite being required for image banners because `AnyToStringAdapterFactory` (see Networking below) only coerces *present* fields — a video-only banner that omits `imageUrl` from the JSON leaves it genuinely `null` at runtime, so code reading it must null-check rather than trust the non-null-looking server contract. Video banners play through a private `BannerVideoPlayer` (ExoPlayer + `AndroidView`/`PlayerView`): only the currently-focused carousel page actually plays (`playWhenReady`) and restarts from 0 when it regains focus; off-page videos stay prepared but paused. Playback is muted and `REPEAT_MODE_OFF` — reaching `STATE_ENDED` is what advances the carousel to the next banner. All instances share one disk-backed `SimpleCache` (`BannerVideoCache`, 100MB LRU, singleton object) because ExoPlayer throws if two `SimpleCache`s point at the same cache directory.
- **OTP autofill**: `LoginScreen` offers to prefill the mobile number via Play Services' phone-number-hint flow (`Identity.getSignInClient(context).getPhoneNumberHintIntent`) — no permission required, falls back silently to manual entry if Play Services or a hint is unavailable. `OtpVerificationScreen` separately uses the SMS User Consent API (`SmsRetriever.startSmsUserConsent` + a `BroadcastReceiver` on `SMS_RETRIEVED_ACTION`) to autofill the 6-digit code once the user approves the system consent sheet — no `READ_SMS` permission needed. The receiver is re-registered on every OTP resend (keyed on `resendTrigger`) so a resent code is still caught.
- **Address form**: `RegistrationScreen` and `EditProfileScreen` both render address fields via the shared `AddressDetailsFields` composable (`ui/components/AddressFields.kt`), driven by `PincodeRepository.lookup()`. On a successful PIN lookup, State/District are locked to the resolved values and City becomes a dropdown of that PIN's post-office names (with an "Other" option to type manually); on failure, all three fall back to manual entry — State/District as cascading dropdowns sourced from the bundled `indianStates`/`districtsByState` maps in `ui/components/IndianLocations.kt`, City as free text (no bundled per-city list).
- **Notifications**: `NotificationsScreen` and `NotificationsViewModel` are fully implemented and wired into `MainScreen` at route `"notifications"`. Calls `GET notifications` and `PATCH notifications/{id}/read` via `MainRepository`.
- **Seasonal app icon**: `VersionConfigResponse.iconTheme` (same splash-time version-config fetch used for update checks and reimbursement/support config) carries an occasion key (`"DIWALI"`, `"HOLI"`, `"CHRISTMAS"`, `"NEW_YEAR"`, or `null`/unrecognized for default) that `AppIconTheme.fromKey()` resolves to an enum. `SplashViewModel.applyIconThemeIfChanged()` compares it against `SessionManager.appliedIconTheme` (the last theme actually applied, persisted via `saveAppliedIconTheme`) and only calls `AppIconManager.applyTheme()` on a real change. Android has no API to swap a launcher icon bitmap at runtime, so `AppIconManager` instead toggles which of five `<activity-alias>` entries in `AndroidManifest.xml` (`MainActivityIconDefault`/`Diwali`/`Holi`/`Christmas`/`NewYear`, all targeting `MainActivity`) is enabled — exactly one is enabled at a time, each with its own `android:icon`/`roundIcon`. `MainActivity` itself now has no `LAUNCHER` intent-filter; the aliases own the home-screen entry point. All five aliases currently point at the same placeholder default mipmap — swap in real per-occasion `mipmap-*/ic_launcher_<theme>.webp` assets and update `android:icon`/`roundIcon` on each alias once they exist.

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
| `ErrorBanner` | Inline error message banner; used in `EditProfileScreen`, `WalletScreen`, `ReimbursementScreen` |
| `ElgenDivider` | Thin horizontal rule in `ElgenOutlineVariant` |

## Theme

Brand colours are defined in `ui/theme/Color.kt` using the `Elgen*` prefix (e.g. `ElgenNavy`, `ElgenAmber`). Always use these tokens rather than raw `Color(0xFF…)` values in UI code. Key tokens: `ElgenNavy` (primary), `ElgenAmber` (accent/points), `ElgenBackground` (screen bg), `ElgenSurface` (card bg), `ElgenSubText` (secondary text), `ElgenError`/`ElgenSuccess`/`ElgenWarning` (status). Note: `ElgenNavy`/`ElgenAmber` and their `*Dark`/`*Light`/`*Container` variants now hold the Elgen logo's olive-green and brown tones (not literal navy/amber) — the original token names were kept to avoid touching every screen, but the *values* were rebranded to match `res/drawable-xxxhdpi/logo_elgen.png`.

The Elgen logo (`res/drawable-xxxhdpi/logo_elgen.png`) is shown on `SplashScreen` and `LoginScreen` in place of the old "ER" text placeholder.

Typography uses **Poppins** (via Google Fonts / `ui-text-google-fonts`) for all text styles — defined in `ui/theme/Typography.kt` as `ElgenTypography` and applied in `ElgenTheme`. Use Material3 `MaterialTheme.typography.*` tokens in composables rather than constructing `TextStyle` directly.