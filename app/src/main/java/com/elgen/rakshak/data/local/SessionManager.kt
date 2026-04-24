package com.elgen.rakshak.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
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
        val USER_ID = stringPreferencesKey("user_id")
        val USER_MOBILE = stringPreferencesKey("user_mobile")
        val USER_NAME = stringPreferencesKey("user_name")
        val ACCOUNT_STATUS = stringPreferencesKey("account_status")
        val OTP_SESSION_ID = stringPreferencesKey("otp_session_id")
    }

    val authToken: Flow<String?> = context.dataStore.data.map { it[Keys.AUTH_TOKEN] }
    val userId: Flow<String?> = context.dataStore.data.map { it[Keys.USER_ID] }
    val userMobile: Flow<String?> = context.dataStore.data.map { it[Keys.USER_MOBILE] }
    val userName: Flow<String?> = context.dataStore.data.map { it[Keys.USER_NAME] }
    val accountStatus: Flow<String?> = context.dataStore.data.map { it[Keys.ACCOUNT_STATUS] }

    suspend fun saveSession(
        token: String,
        userId: String,
        mobile: String,
        name: String,
        status: String,
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AUTH_TOKEN] = token
            prefs[Keys.USER_ID] = userId
            prefs[Keys.USER_MOBILE] = mobile
            prefs[Keys.USER_NAME] = name
            prefs[Keys.ACCOUNT_STATUS] = status
        }
    }

    suspend fun updateStatus(status: String) {
        context.dataStore.edit { it[Keys.ACCOUNT_STATUS] = status }
    }

    suspend fun updateName(name: String) {
        context.dataStore.edit { it[Keys.USER_NAME] = name }
    }

    suspend fun saveOtpSessionId(sessionId: String) {
        context.dataStore.edit { it[Keys.OTP_SESSION_ID] = sessionId }
    }

    suspend fun getOtpSessionId(): String? =
        context.dataStore.data.first()[Keys.OTP_SESSION_ID]

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }

    suspend fun isLoggedIn(): Boolean =
        !context.dataStore.data.first()[Keys.AUTH_TOKEN].isNullOrBlank()
}
