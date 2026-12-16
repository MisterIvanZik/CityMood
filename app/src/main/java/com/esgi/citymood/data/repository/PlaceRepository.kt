package com.esgi.citymood.data.repository

import android.util.Log
import com.esgi.citymood.BuildConfig
import com.esgi.citymood.data.remote.GeoapifyApiService
import com.esgi.citymood.data.remote.dto.GeoapifyProperties
import com.esgi.citymood.model.Budget
import com.esgi.citymood.model.Mood
import com.esgi.citymood.model.Place
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.roundToInt

class PlaceRepository(
    private val apiService: GeoapifyApiService = GeoapifyApiService.create(),
    private val apiKey: String = BuildConfig.GEOAPIFY_API_KEY,
    private val clock: () -> Long = System::currentTimeMillis,
    private val cacheTtlMs: Long = DEFAULT_CACHE_TTL_MS
) {
    private val cache = ConcurrentHashMap<CacheKey, CacheEntry>()

    suspend fun fetchPlaces(
        latitude: Double,
        longitude: Double,
        mood: Mood? = null,
        radiusMeters: Int = DEFAULT_RADIUS_METERS
    ): Result<List<Place>> {
        if (apiKey.isBlank()) {
            return Result.failure(
                IllegalStateException("Clé API Geoapify manquante dans local.properties")
            )
        }

        val cacheKey = CacheKey(
            mood = mood,
            latKey = (latitude * COORD_PRECISION).roundToInt(),
            lonKey = (longitude * COORD_PRECISION).roundToInt(),
            radiusMeters = radiusMeters
        )

        val now = clock()
        cache[cacheKey]?.let { entry ->
            if (now - entry.cachedAtMs < cacheTtlMs) {
                Log.d(TAG, "Cache hit pour $cacheKey (${entry.places.size} lieux)")
                return Result.success(entry.places)
            }
            cache.remove(cacheKey)
        }

        val categories = mood?.geoapifyCategories ?: allGeoapifyCategories()

        return runCatching {
            val response = apiService.searchPlaces(
                categories = categories,
                filter = "circle:$longitude,$latitude,$radiusMeters",
                bias = "proximity:$longitude,$latitude",
                apiKey = apiKey
            )
            response.features
                .mapNotNull { it.properties?.toPlace(requestedMood = mood) }
                .distinctBy { it.id }
        }.onSuccess { places ->
            cache[cacheKey] = CacheEntry(places = places, cachedAtMs = clock())
        }.onFailure { error ->
            Log.e(TAG, "Erreur lors de l'appel Geoapify", error)
        }
    }

    fun clearCache() {
        cache.clear()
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

    private data class CacheKey(
        val mood: Mood?,
        val latKey: Int,
        val lonKey: Int,
        val radiusMeters: Int
    )

    private data class CacheEntry(
        val places: List<Place>,
        val cachedAtMs: Long
    )

    companion object {
        private const val TAG = "CityMoodPlaces"
        private const val DEFAULT_RADIUS_METERS = 4000
        private const val DEFAULT_CACHE_TTL_MS = 5 * 60 * 1000L
        private const val COORD_PRECISION = 1000.0
    }
}
