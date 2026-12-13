package com.esgi.citymood.ui.screens.map

import android.location.Location
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.esgi.citymood.data.repository.PlaceRepository
import com.esgi.citymood.model.Budget
import com.esgi.citymood.model.Mood
import com.esgi.citymood.model.Place
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "CityMoodMap"
private const val DEFAULT_LATITUDE = 48.8566
private const val DEFAULT_LONGITUDE = 2.3522
private const val DEFAULT_RADIUS_METERS = 4000
private const val MIN_MOVE_DISTANCE_METERS = 700f

data class MapUiState(
    val userLatitude: Double = DEFAULT_LATITUDE,
    val userLongitude: Double = DEFAULT_LONGITUDE,
    val searchLatitude: Double = DEFAULT_LATITUDE,
    val searchLongitude: Double = DEFAULT_LONGITUDE,
    val searchRadiusMeters: Int = DEFAULT_RADIUS_METERS,
    val showSearchThisArea: Boolean = false,
    val hasLocationPermission: Boolean = false,
    val selectedMood: Mood? = null,
    val selectedBudget: Budget? = null,
    val places: List<Place> = emptyList(),
    val selectedPlace: Place? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val filteredPlaces: List<Place>
        get() = selectedBudget?.let { budget ->
            places.filter { it.budget == budget }
        } ?: places
}

class MapViewModel(
    private val placeRepository: PlaceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    init {
        loadPlaces()
    }

    fun onLocationPermissionResult(granted: Boolean) {
        _uiState.update { it.copy(hasLocationPermission = granted) }
    }

    fun onLocationUpdated(latitude: Double, longitude: Double) {
        Log.d(TAG, "Position GPS mise à jour : ($latitude, $longitude)")
        _uiState.update {
            it.copy(
                userLatitude = latitude,
                userLongitude = longitude,
                searchLatitude = latitude,
                searchLongitude = longitude,
                searchRadiusMeters = DEFAULT_RADIUS_METERS,
                showSearchThisArea = false
            )
        }
        loadPlaces()
    }

    fun onCameraIdle(centerLatitude: Double, centerLongitude: Double) {
        val state = _uiState.value
        val results = FloatArray(1)
        Location.distanceBetween(
            state.searchLatitude,
            state.searchLongitude,
            centerLatitude,
            centerLongitude,
            results
        )
        val hasMovedEnough = results[0] > MIN_MOVE_DISTANCE_METERS
        if (state.showSearchThisArea != hasMovedEnough) {
            _uiState.update { it.copy(showSearchThisArea = hasMovedEnough) }
        }
    }

    fun onSearchInArea(centerLatitude: Double, centerLongitude: Double, radiusMeters: Int) {
        val clampedRadius = radiusMeters.coerceIn(1500, 10000)
        _uiState.update {
            it.copy(
                searchLatitude = centerLatitude,
                searchLongitude = centerLongitude,
                searchRadiusMeters = clampedRadius,
                showSearchThisArea = false,
                selectedPlace = null
            )
        }
        loadPlaces()
    }

    fun onMoodSelected(mood: Mood) {
        val nextMood = if (_uiState.value.selectedMood == mood) null else mood
        _uiState.update {
            it.copy(
                selectedMood = nextMood,
                selectedPlace = null
            )
        }
        loadPlaces()
    }

    fun onBudgetSelected(budget: Budget) {
        val nextBudget = if (_uiState.value.selectedBudget == budget) null else budget
        _uiState.update { state ->
            val keepSelected = state.selectedPlace?.takeIf {
                nextBudget == null || it.budget == nextBudget
            }
            state.copy(
                selectedBudget = nextBudget,
                selectedPlace = keepSelected
            )
        }
    }

    fun onPlaceSelected(place: Place?) {
        _uiState.update { it.copy(selectedPlace = place) }
    }

    fun retry() {
        loadPlaces()
    }

    private fun loadPlaces() {
        val snapshot = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = placeRepository.fetchPlaces(
                latitude = snapshot.searchLatitude,
                longitude = snapshot.searchLongitude,
                mood = snapshot.selectedMood,
                radiusMeters = snapshot.searchRadiusMeters
            )

            result.fold(
                onSuccess = { places ->
                    Log.d(
                        TAG,
                        "${places.size} lieux chargés (mood=${snapshot.selectedMood}, rayon=${snapshot.searchRadiusMeters}m)"
                    )
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            places = places,
                            errorMessage = null
                        )
                    }
                },
                onFailure = { error ->
                    Log.e(TAG, "Échec chargement lieux : ${error.message}", error)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Impossible de charger les lieux."
                        )
                    }
                }
            )
        }
    }

    companion object {
        fun provideFactory(placeRepository: PlaceRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MapViewModel(placeRepository) as T
                }
            }
    }
}
