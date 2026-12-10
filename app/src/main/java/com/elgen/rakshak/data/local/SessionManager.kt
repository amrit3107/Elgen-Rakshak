package com.elgen.rakshak.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "session_prefs")

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val AUTH_TOKEN = stringPreferencesKey("auth_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val USER_ID = stringPreferencesKey("user_id")
        val USER_MOBILE = stringPreferencesKey("user_mobile")
        val USER_NAME = stringPreferencesKey("user_name")
        val ACCOUNT_STATUS = stringPreferencesKey("account_status")
        val SUPPORT_WHATSAPP_NUMBER = stringPreferencesKey("support_whatsapp_number")
        val MIN_REIMBURSEMENT_POINTS = intPreferencesKey("min_reimbursement_points")
        val LATEST_VERSION_CODE = intPreferencesKey("latest_version_code")
        val MINIMUM_SUPPORTED_VERSION_CODE = intPreferencesKey("minimum_supported_version_code")
        val FORCE_UPDATE = booleanPreferencesKey("force_update")
        val APPLIED_ICON_THEME = stringPreferencesKey("applied_icon_theme")
    }

    private val _logoutEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val logoutEvent: SharedFlow<Unit> = _logoutEvent.asSharedFlow()

    /** Called by TokenAuthenticator when a token refresh fails and the session must be force-cleared. */
    fun triggerLogout() { _logoutEvent.tryEmit(Unit) }

    val authToken: Flow<String?> = context.dataStore.data.map { it[Keys.AUTH_TOKEN] }
    val refreshToken: Flow<String?> = context.dataStore.data.map { it[Keys.REFRESH_TOKEN] }
    val userId: Flow<String?> = context.dataStore.data.map { it[Keys.USER_ID] }
    val userMobile: Flow<String?> = context.dataStore.data.map { it[Keys.USER_MOBILE] }
    val userName: Flow<String?> = context.dataStore.data.map { it[Keys.USER_NAME] }
    val accountStatus: Flow<String?> = context.dataStore.data.map { it[Keys.ACCOUNT_STATUS] }

    // Populated from GET version-config at splash startup (see SplashViewModel); fall back to
    // hardcoded defaults until the first successful fetch (e.g. first launch while offline).
    val supportWhatsappNumber: Flow<String> = context.dataStore.data.map {
        it[Keys.SUPPORT_WHATSAPP_NUMBER] ?: DEFAULT_SUPPORT_WHATSAPP_NUMBER
    }
    val minReimbursementPoints: Flow<Int> = context.dataStore.data.map {
        it[Keys.MIN_REIMBURSEMENT_POINTS] ?: DEFAULT_MIN_REIMBURSEMENT_POINTS
    }

    // Null (not yet fetched) is treated by AppViewModel as "no update constraint known" —
    // there is no sensible hardcoded default for version codes.
    val latestVersionCode: Flow<Int?> = context.dataStore.data.map { it[Keys.LATEST_VERSION_CODE] }
    val minimumSupportedVersionCode: Flow<Int?> =
        context.dataStore.data.map { it[Keys.MINIMUM_SUPPORTED_VERSION_CODE] }
    val forceUpdate: Flow<Boolean> = context.dataStore.data.map { it[Keys.FORCE_UPDATE] ?: false }

    // Last launcher-icon theme actually applied via AppIconManager — compared against the
    // server's current iconTheme key each splash fetch so we only re-toggle on a real change.
    val appliedIconTheme: Flow<String?> = context.dataStore.data.map { it[Keys.APPLIED_ICON_THEME] }

    /** Reads token + status in a single atomic DataStore snapshot — use for routing decisions. */
    val sessionAuthState: Flow<Pair<String?, String?>> = context.dataStore.data.map { prefs ->
        prefs[Keys.AUTH_TOKEN] to prefs[Keys.ACCOUNT_STATUS]
    }

    suspend fun saveSession(
        accessToken: String,
        refreshToken: String,
        userId: String,
        mobile: String,
        name: String,
        status: String,
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AUTH_TOKEN] = accessToken
            prefs[Keys.REFRESH_TOKEN] = refreshToken
            prefs[Keys.USER_ID] = userId
            prefs[Keys.USER_MOBILE] = mobile
            prefs[Keys.USER_NAME] = name
            prefs[Keys.ACCOUNT_STATUS] = status
        }
    }

    /** Saves only the access token temporarily (e.g. otpToken during registration). */
    suspend fun saveTemporaryToken(token: String) {
        context.dataStore.edit { it[Keys.AUTH_TOKEN] = token }
    }

    /** Rotates both tokens after a refresh call. */
    suspend fun saveTokens(accessToken: String, refreshToken: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AUTH_TOKEN] = accessToken
            prefs[Keys.REFRESH_TOKEN] = refreshToken
        }
    }

    suspend fun updateStatus(status: String) {
        context.dataStore.edit { it[Keys.ACCOUNT_STATUS] = status }
    }

    suspend fun updateName(name: String) {
        context.dataStore.edit { it[Keys.USER_NAME] = name }
    }

    suspend fun saveVersionConfig(
        supportWhatsappNumber: String?,
        minReimbursementPoints: Int?,
        latestVersionCode: Int?,
        minimumSupportedVersionCode: Int?,
        forceUpdate: Boolean?,
    ) {
        context.dataStore.edit { prefs ->
            supportWhatsappNumber?.let { prefs[Keys.SUPPORT_WHATSAPP_NUMBER] = it }
            minReimbursementPoints?.let { prefs[Keys.MIN_REIMBURSEMENT_POINTS] = it }
            latestVersionCode?.let { prefs[Keys.LATEST_VERSION_CODE] = it }
            minimumSupportedVersionCode?.let { prefs[Keys.MINIMUM_SUPPORTED_VERSION_CODE] = it }
            forceUpdate?.let { prefs[Keys.FORCE_UPDATE] = it }
        }
    }

    suspend fun saveAppliedIconTheme(theme: String) {
        context.dataStore.edit { it[Keys.APPLIED_ICON_THEME] = theme }
    }

    // Clears auth/session data only — app-level config (support number, min reimbursement
    // points, update info) is device-scoped, not user-scoped, and survives logout.
    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.AUTH_TOKEN)
            prefs.remove(Keys.REFRESH_TOKEN)
            prefs.remove(Keys.USER_ID)
            prefs.remove(Keys.USER_MOBILE)
            prefs.remove(Keys.USER_NAME)
            prefs.remove(Keys.ACCOUNT_STATUS)
        }
    }

    suspend fun isLoggedIn(): Boolean =
        !context.dataStore.data.first()[Keys.AUTH_TOKEN].isNullOrBlank()

    companion object {
        const val DEFAULT_SUPPORT_WHATSAPP_NUMBER = "917501857793"
        const val DEFAULT_MIN_REIMBURSEMENT_POINTS = 0
    }
}