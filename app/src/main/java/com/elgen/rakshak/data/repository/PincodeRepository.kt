package com.elgen.rakshak.data.repository

import com.elgen.rakshak.data.api.PincodeApiService
import com.elgen.rakshak.data.models.PincodeLookup
import com.google.firebase.crashlytics.FirebaseCrashlytics
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Resolves state/district/city-options from a 6-digit PIN code via the India
 * Post public API, so registration/edit-profile can autofill those fields.
 * Returns null on any failure (bad network, unknown pincode, malformed
 * response) — callers fall back to manual entry.
 */
@Singleton
class PincodeRepository @Inject constructor(
    private val pincodeApiService: PincodeApiService,
) {
    suspend fun lookup(pinCode: String): PincodeLookup? {
        return try {
            val response = pincodeApiService.lookupPincode(pinCode)
            val result = response.body()?.firstOrNull() ?: return null
            if (result.status != "Success") return null
            val postOffices = result.postOffices?.takeIf { it.isNotEmpty() } ?: return null
            val district = postOffices.first().district ?: return null
            val state = postOffices.first().state ?: return null
            val cityOptions = postOffices.mapNotNull { it.name }.distinct()
            if (cityOptions.isEmpty()) return null
            PincodeLookup(state = state, district = district, cityOptions = cityOptions)
        } catch (e: Exception) {
            FirebaseCrashlytics.getInstance().recordException(e)
            null
        }
    }
}
