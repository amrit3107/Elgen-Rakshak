package com.elgen.rakshak.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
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

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }

    suspend fun isLoggedIn(): Boolean =
        !context.dataStore.data.first()[Keys.AUTH_TOKEN].isNullOrBlank()
}