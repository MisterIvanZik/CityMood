package com.esgi.citymood.data.remote

import com.esgi.citymood.BuildConfig
import com.esgi.citymood.data.remote.dto.GeoapifyResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface GeoapifyApiService {

    @GET("v2/places")
    suspend fun searchPlaces(
        @Query("categories") categories: String,
        @Query("filter") filter: String,
        @Query("bias") bias: String,
        @Query("limit") limit: Int = 40,
        @Query("lang") lang: String = "fr",
        @Query("apiKey") apiKey: String = BuildConfig.GEOAPIFY_API_KEY
    ): GeoapifyResponse

    companion object {
        private const val BASE_URL = "https://api.geoapify.com/"

        fun create(): GeoapifyApiService = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GeoapifyApiService::class.java)
    }
}
