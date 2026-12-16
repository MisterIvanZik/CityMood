package com.esgi.citymood.ui.screens.map

import com.esgi.citymood.MainDispatcherRule
import com.esgi.citymood.data.repository.PlaceRepository
import com.esgi.citymood.model.Budget
import com.esgi.citymood.model.Mood
import com.esgi.citymood.model.Place
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class MapViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val ecoPlace = Place(
        id = "1",
        name = "Parc Floral",
        mood = Mood.OUTDOOR,
        budget = Budget.ECO,
        address = "Paris 12",
        latitude = 48.83,
        longitude = 2.44
    )

    private val chicPlace = Place(
        id = "2",
        name = "Le Gourmet",
        mood = Mood.FOOD,
        budget = Budget.CHIC,
        address = "Paris 8",
        latitude = 48.87,
        longitude = 2.31
    )

    @Test
    fun init_loadsPlacesAndFiltersByBudget() = runTest {
        val repository: PlaceRepository = mock()
        whenever(repository.fetchPlaces(any(), any(), anyOrNull(), any()))
            .thenReturn(Result.success(listOf(ecoPlace, chicPlace)))

        val viewModel = MapViewModel(repository)

        assertEquals(2, viewModel.uiState.value.filteredPlaces.size)

        viewModel.onBudgetSelected(Budget.ECO)
        assertEquals(listOf(ecoPlace), viewModel.uiState.value.filteredPlaces)

        // Recliquer sur le même budget enlève le filtre
        viewModel.onBudgetSelected(Budget.ECO)
        assertEquals(2, viewModel.uiState.value.filteredPlaces.size)
    }

    @Test
    fun onPlaceSelected_updatesAndClearsSelectedPlace() = runTest {
        val repository: PlaceRepository = mock()
        whenever(repository.fetchPlaces(any(), any(), anyOrNull(), any()))
            .thenReturn(Result.success(listOf(ecoPlace)))

        val viewModel = MapViewModel(repository)
        viewModel.onPlaceSelected(ecoPlace)
        assertEquals(ecoPlace, viewModel.uiState.value.selectedPlace)

        viewModel.onPlaceSelected(null)
        assertNull(viewModel.uiState.value.selectedPlace)
    }
}
