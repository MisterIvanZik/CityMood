package com.esgi.citymood.ui.screens.declic

import com.esgi.citymood.MainDispatcherRule
import com.esgi.citymood.data.repository.PlaceRepository
import com.esgi.citymood.model.Budget
import com.esgi.citymood.model.Mood
import com.esgi.citymood.model.Place
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class DeclicViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val moderateResto = Place(
        id = "1",
        name = "Chez Clara",
        mood = Mood.FOOD,
        budget = Budget.MODERATE,
        address = "Paris",
        latitude = 48.85,
        longitude = 2.35
    )

    @Test
    fun launchDeclic_picksMatchingPlace() = runTest {
        val repository: PlaceRepository = mock()
        whenever(repository.fetchPlaces(any(), any(), anyOrNull(), any()))
            .thenReturn(Result.success(listOf(moderateResto)))

        val viewModel = DeclicViewModel(repository, rollDelayMs = 0L)
        viewModel.selectMood(Mood.FOOD)
        viewModel.selectBudget(Budget.MODERATE)
        viewModel.launchDeclic()

        assertEquals(moderateResto, viewModel.uiState.value.pickedPlace)
    }

    @Test
    fun launchDeclic_showsErrorWhenApiFails() = runTest {
        val repository: PlaceRepository = mock()
        whenever(repository.fetchPlaces(any(), any(), anyOrNull(), any()))
            .thenReturn(Result.failure(RuntimeException("Pas de réseau")))

        val viewModel = DeclicViewModel(repository, rollDelayMs = 0L)
        viewModel.launchDeclic()

        assertNotNull(viewModel.uiState.value.errorMessage)
    }
}
