package com.elgen.rakshak.data.api

import com.elgen.rakshak.data.models.PincodeLookupResult
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

/**
 * India Post's public pincode lookup API (api.postalpincode.in) — unrelated to
 * the Elgen backend, so it gets its own Retrofit/OkHttp client in NetworkModule
 * (no auth headers, no TokenAuthenticator).
 */
interface PincodeApiService {

    @GET("pincode/{pincode}")
    suspend fun lookupPincode(@Path("pincode") pincode: String): Response<List<PincodeLookupResult>>
}
