package com.elgen.rakshak.data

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
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "elgen_prefs")

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val USER_ID = stringPreferencesKey("user_id")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_PHONE = stringPreferencesKey("user_phone")
        val USER_DOB = stringPreferencesKey("user_dob")
        val USER_AADHAR = stringPreferencesKey("user_aadhar")
        val USER_PAN = stringPreferencesKey("user_pan")
        val USER_ADDRESS = stringPreferencesKey("user_address")
        val WALLET_POINTS = intPreferencesKey("wallet_points")
        val BANK_ACCOUNT = stringPreferencesKey("bank_account")
        val IFSC_CODE = stringPreferencesKey("ifsc_code")
        val ACCOUNT_HOLDER_NAME = stringPreferencesKey("account_holder_name")
    }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { it[IS_LOGGED_IN] ?: false }
    val userName: Flow<String> = context.dataStore.data.map { it[USER_NAME] ?: "" }
    val userPhone: Flow<String> = context.dataStore.data.map { it[USER_PHONE] ?: "" }
    val userDob: Flow<String> = context.dataStore.data.map { it[USER_DOB] ?: "" }
    val userAadhar: Flow<String> = context.dataStore.data.map { it[USER_AADHAR] ?: "" }
    val userPan: Flow<String> = context.dataStore.data.map { it[USER_PAN] ?: "" }
    val userAddress: Flow<String> = context.dataStore.data.map { it[USER_ADDRESS] ?: "" }
    val walletPoints: Flow<Int> = context.dataStore.data.map { it[WALLET_POINTS] ?: 0 }
    val bankAccount: Flow<String> = context.dataStore.data.map { it[BANK_ACCOUNT] ?: "" }
    val ifscCode: Flow<String> = context.dataStore.data.map { it[IFSC_CODE] ?: "" }
    val accountHolderName: Flow<String> = context.dataStore.data.map { it[ACCOUNT_HOLDER_NAME] ?: "" }

    suspend fun saveLoginSession(
        userId: String,
        name: String,
        phone: String,
        dob: String = "",
        aadhar: String = "",
        pan: String = "",
        address: String = ""
    ) {
        context.dataStore.edit { prefs ->
            prefs[IS_LOGGED_IN] = true
            prefs[USER_ID] = userId
            prefs[USER_NAME] = name
            prefs[USER_PHONE] = phone
            if (dob.isNotEmpty()) prefs[USER_DOB] = dob
            if (aadhar.isNotEmpty()) prefs[USER_AADHAR] = aadhar
            if (pan.isNotEmpty()) prefs[USER_PAN] = pan
            if (address.isNotEmpty()) prefs[USER_ADDRESS] = address
        }
    }

    suspend fun addPoints(points: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[WALLET_POINTS] ?: 0
            prefs[WALLET_POINTS] = current + points
        }
    }

    suspend fun deductPoints(points: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[WALLET_POINTS] ?: 0
            prefs[WALLET_POINTS] = (current - points).coerceAtLeast(0)
        }
    }

    suspend fun saveBankDetails(account: String, ifsc: String, holderName: String) {
        context.dataStore.edit { prefs ->
            prefs[BANK_ACCOUNT] = account
            prefs[IFSC_CODE] = ifsc
            prefs[ACCOUNT_HOLDER_NAME] = holderName
        }
    }

    suspend fun logout() {
        context.dataStore.edit { it.clear() }
    }
}
