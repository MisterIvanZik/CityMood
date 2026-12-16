package com.esgi.citymood.ui.screens.declic

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.esgi.citymood.data.repository.PlaceRepository
import com.esgi.citymood.model.Budget
import com.esgi.citymood.model.Mood
import com.esgi.citymood.model.Place
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val DEFAULT_LATITUDE = 48.8566
private const val DEFAULT_LONGITUDE = 2.3522
private const val ROLL_ANIMATION_DELAY_MS = 650L

data class DeclicUiState(
    val selectedMood: Mood = Mood.FOOD,
    val selectedBudget: Budget = Budget.MODERATE,
    val isRolling: Boolean = false,
    val pickedPlace: Place? = null,
    val errorMessage: String? = null
)

class DeclicViewModel(
    private val placeRepository: PlaceRepository,
    private val rollDelayMs: Long = ROLL_ANIMATION_DELAY_MS
) : ViewModel() {

    private val _uiState = MutableStateFlow(DeclicUiState())
    val uiState: StateFlow<DeclicUiState> = _uiState.asStateFlow()

    private var userLatitude = DEFAULT_LATITUDE
    private var userLongitude = DEFAULT_LONGITUDE
    private var cachedMood: Mood? = null
    private var cachedPlaces: List<Place> = emptyList()

    fun selectMood(mood: Mood) {
        _uiState.update { it.copy(selectedMood = mood, errorMessage = null) }
    }

    fun selectBudget(budget: Budget) {
        _uiState.update { it.copy(selectedBudget = budget, errorMessage = null) }
    }

    fun updateLocation(latitude: Double, longitude: Double) {
        userLatitude = latitude
        userLongitude = longitude
        cachedMood = null
    }

    fun launchDeclic() {
        val current = _uiState.value
        if (current.isRolling) return

        viewModelScope.launch {
            _uiState.update { it.copy(isRolling = true, errorMessage = null) }

            val placesResult = loadPlacesForMood(current.selectedMood)
            if (rollDelayMs > 0L) delay(rollDelayMs)

            placesResult.fold(
                onSuccess = { places ->
                    val picked = pickRandomPlace(
                        places = places,
                        budget = current.selectedBudget,
                        previousPlaceId = current.pickedPlace?.id
                    )
                    if (picked != null) {
                        _uiState.update {
                            it.copy(isRolling = false, pickedPlace = picked)
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isRolling = false,
                                pickedPlace = null,
                                errorMessage = "Aucun lieu trouvé autour de toi pour ce mood."
                            )
                        }
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isRolling = false,
                            errorMessage = error.message ?: "Impossible de charger les lieux."
                        )
                    }
                }
            )
        }
    }

    private suspend fun loadPlacesForMood(mood: Mood): Result<List<Place>> {
        if (cachedMood == mood && cachedPlaces.isNotEmpty()) {
            return Result.success(cachedPlaces)
        }
        return placeRepository.fetchPlaces(
            latitude = userLatitude,
            longitude = userLongitude,
            mood = mood
        ).onSuccess { places ->
            cachedMood = mood
            cachedPlaces = places
        }
    }

    private fun pickRandomPlace(
        places: List<Place>,
        budget: Budget,
        previousPlaceId: String?
    ): Place? {
        if (places.isEmpty()) return null
        val budgetMatches = places.filter { it.budget == budget }.ifEmpty { places }
        val pool = budgetMatches.filter { it.id != previousPlaceId }.ifEmpty { budgetMatches }
        return pool.random()
    }

    companion object {
        fun provideFactory(placeRepository: PlaceRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return DeclicViewModel(placeRepository) as T
                }
            }
    }
}
