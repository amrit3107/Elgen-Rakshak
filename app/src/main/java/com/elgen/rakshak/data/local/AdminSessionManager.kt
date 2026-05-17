package com.elgen.rakshak.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.adminDataStore: DataStore<Preferences> by preferencesDataStore(name = "admin_session_prefs")

@Singleton
class AdminSessionManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val AUTH_TOKEN = stringPreferencesKey("admin_auth_token")
        val REFRESH_TOKEN = stringPreferencesKey("admin_refresh_token")
        val ADMIN_ID = stringPreferencesKey("admin_id")
        val ADMIN_NAME = stringPreferencesKey("admin_name")
        val ADMIN_EMAIL = stringPreferencesKey("admin_email")
        val ADMIN_ROLES = stringPreferencesKey("admin_roles")
    }

    val authToken: Flow<String?> = context.adminDataStore.data.map { it[Keys.AUTH_TOKEN] }
    val refreshToken: Flow<String?> = context.adminDataStore.data.map { it[Keys.REFRESH_TOKEN] }
    val adminId: Flow<String?> = context.adminDataStore.data.map { it[Keys.ADMIN_ID] }
    val adminName: Flow<String?> = context.adminDataStore.data.map { it[Keys.ADMIN_NAME] }
    val adminEmail: Flow<String?> = context.adminDataStore.data.map { it[Keys.ADMIN_EMAIL] }
    val adminRoles: Flow<List<String>> = context.adminDataStore.data.map { prefs ->
        prefs[Keys.ADMIN_ROLES]?.split(",")?.filter { it.isNotBlank() } ?: emptyList()
    }

    suspend fun saveSession(
        accessToken: String,
        refreshToken: String,
        adminId: String,
        name: String,
        email: String,
        roles: List<String>,
    ) {
        context.adminDataStore.edit { prefs ->
            prefs[Keys.AUTH_TOKEN] = accessToken
            prefs[Keys.REFRESH_TOKEN] = refreshToken
            prefs[Keys.ADMIN_ID] = adminId
            prefs[Keys.ADMIN_NAME] = name
            prefs[Keys.ADMIN_EMAIL] = email
            prefs[Keys.ADMIN_ROLES] = roles.joinToString(",")
        }
    }

    suspend fun saveTokens(accessToken: String, refreshToken: String) {
        context.adminDataStore.edit { prefs ->
            prefs[Keys.AUTH_TOKEN] = accessToken
            prefs[Keys.REFRESH_TOKEN] = refreshToken
        }
    }

    suspend fun clearSession() {
        context.adminDataStore.edit { it.clear() }
    }
}
