package com.esgi.citymood.data.repository

import com.esgi.citymood.data.remote.GeoapifyApiService
import com.esgi.citymood.data.remote.dto.GeoapifyFeature
import com.esgi.citymood.data.remote.dto.GeoapifyProperties
import com.esgi.citymood.data.remote.dto.GeoapifyResponse
import com.esgi.citymood.model.Mood
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class PlaceRepositoryTest {

    private val sampleResponse = GeoapifyResponse(
        features = listOf(
            GeoapifyFeature(
                properties = GeoapifyProperties(
                    placeId = "place_1",
                    name = "Le Petit Bistrot",
                    formatted = "12 Rue de Rivoli, Paris",
                    lat = 48.8566,
                    lon = 2.3522,
                    categories = listOf("catering.restaurant")
                )
            ),
            // Lieu sans nom : doit être ignoré par le Repository
            GeoapifyFeature(
                properties = GeoapifyProperties(
                    placeId = "place_invalid",
                    name = "",
                    lat = 48.85,
                    lon = 2.35
                )
            )
        )
    )

    @Test
    fun fetchPlaces_failsWhenApiKeyIsBlank() = runTest {
        val apiService: GeoapifyApiService = mock()
        val repository = PlaceRepository(apiService = apiService, apiKey = "")

        val result = repository.fetchPlaces(48.8566, 2.3522, Mood.FOOD)

        assertTrue(result.isFailure)
    }

    @Test
    fun fetchPlaces_mapsValidDtosAndIgnoresInvalidOnes() = runTest {
        val apiService: GeoapifyApiService = mock()
        whenever(apiService.searchPlaces(any(), any(), any(), any(), any(), any()))
            .thenReturn(sampleResponse)
        val repository = PlaceRepository(apiService = apiService, apiKey = "fake_key")

        val result = repository.fetchPlaces(48.8566, 2.3522, Mood.FOOD)

        assertTrue(result.isSuccess)
        val places = result.getOrThrow()
        assertEquals(1, places.size)
        assertEquals("Le Petit Bistrot", places.first().name)
        assertEquals(Mood.FOOD, places.first().mood)
    }

    @Test
    fun fetchPlaces_returnsCachedResultWithinTtl() = runTest {
        val apiService: GeoapifyApiService = mock()
        whenever(apiService.searchPlaces(any(), any(), any(), any(), any(), any()))
            .thenReturn(sampleResponse)
        var fakeTime = 1_000L
        val repository = PlaceRepository(
            apiService = apiService,
            apiKey = "fake_key",
            clock = { fakeTime }
        )

        repository.fetchPlaces(48.8566, 2.3522, Mood.FOOD)
        fakeTime += 60_000L // +1 minute (toujours dans le TTL de 5 min)
        val secondResult = repository.fetchPlaces(48.8566, 2.3522, Mood.FOOD)

        assertTrue(secondResult.isSuccess)
        verify(apiService, times(1)).searchPlaces(any(), any(), any(), any(), any(), any())
    }

    @Test
    fun fetchPlaces_callsApiAgainAfterCacheExpires() = runTest {
        val apiService: GeoapifyApiService = mock()
        whenever(apiService.searchPlaces(any(), any(), any(), any(), any(), any()))
            .thenReturn(sampleResponse)
        var fakeTime = 1_000L
        val repository = PlaceRepository(
            apiService = apiService,
            apiKey = "fake_key",
            clock = { fakeTime }
        )

        repository.fetchPlaces(48.8566, 2.3522, Mood.FOOD)
        fakeTime += 6 * 60_000L // +6 minutes (cache expiré)
        repository.fetchPlaces(48.8566, 2.3522, Mood.FOOD)

        verify(apiService, times(2)).searchPlaces(any(), any(), any(), any(), any(), any())
    }
}
