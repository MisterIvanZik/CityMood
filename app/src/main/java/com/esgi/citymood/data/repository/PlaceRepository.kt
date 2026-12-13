package com.esgi.citymood.data.repository

import android.util.Log
import com.esgi.citymood.BuildConfig
import com.esgi.citymood.data.remote.GeoapifyApiService
import com.esgi.citymood.data.remote.dto.GeoapifyProperties
import com.esgi.citymood.model.Budget
import com.esgi.citymood.model.Mood
import com.esgi.citymood.model.Place
import kotlin.math.abs

class PlaceRepository(
    private val apiService: GeoapifyApiService = GeoapifyApiService.create()
) {
    suspend fun fetchPlaces(
        latitude: Double,
        longitude: Double,
        mood: Mood? = null,
        radiusMeters: Int = DEFAULT_RADIUS_METERS
    ): Result<List<Place>> {
        if (BuildConfig.GEOAPIFY_API_KEY.isBlank()) {
            return Result.failure(
                IllegalStateException("Clé API Geoapify manquante dans local.properties")
            )
        }

        val categories = mood?.geoapifyCategories ?: allGeoapifyCategories()

        return runCatching {
            val response = apiService.searchPlaces(
                categories = categories,
                filter = "circle:$longitude,$latitude,$radiusMeters",
                bias = "proximity:$longitude,$latitude"
            )
            response.features
                .mapNotNull { it.properties?.toPlace(requestedMood = mood) }
                .distinctBy { it.id }
        }.onFailure { error ->
            Log.e(TAG, "Erreur lors de l'appel Geoapify", error)
        }
    }

    private fun allGeoapifyCategories(): String =
        Mood.entries
            .flatMap { it.geoapifyCategories.split(",") }
            .distinct()
            .joinToString(",")

    private fun GeoapifyProperties.toPlace(requestedMood: Mood?): Place? {
        val validId = placeId ?: return null
        val validName = name?.takeIf { it.isNotBlank() } ?: return null
        val validLat = lat ?: return null
        val validLon = lon ?: return null

        val resolvedMood = requestedMood ?: inferMood(categories)
        val resolvedAddress = addressLine2?.takeIf { it.isNotBlank() }
            ?: formatted?.takeIf { it.isNotBlank() }
            ?: "Adresse non renseignée"

        return Place(
            id = validId,
            name = validName,
            mood = resolvedMood,
            budget = inferBudget(validId, resolvedMood),
            address = resolvedAddress,
            latitude = validLat,
            longitude = validLon,
            openingHours = openingHours?.takeIf { it.isNotBlank() }
        )
    }

    private fun inferMood(categories: List<String>): Mood = when {
        categories.any { it.startsWith("leisure.park") } -> Mood.OUTDOOR
        categories.any { it.startsWith("entertainment.cinema") } -> Mood.DATE
        categories.any { it.startsWith("catering.bar") || it.startsWith("catering.pub") } -> Mood.PARTY
        categories.any { it.startsWith("catering.cafe") } -> Mood.CHILL
        else -> Mood.FOOD
    }

    private fun inferBudget(placeId: String, mood: Mood): Budget {
        if (mood == Mood.OUTDOOR) return Budget.ECO
        val budgets = Budget.entries
        return budgets[abs(placeId.hashCode()) % budgets.size]
    }

    companion object {
        private const val TAG = "CityMoodPlaces"
        private const val DEFAULT_RADIUS_METERS = 4000
    }
}
