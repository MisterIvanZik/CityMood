package com.esgi.citymood.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.esgi.citymood.data.local.entity.NotebookEntity
import com.esgi.citymood.data.repository.NotebookRepository
import com.esgi.citymood.model.Place
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PlaceDetailUiState(
    val notebooks: List<NotebookEntity> = emptyList(),
    val savedNotebookIds: Set<Long> = emptySet()
) {
    val isSaved: Boolean get() = savedNotebookIds.isNotEmpty()
}

class PlaceDetailViewModel(
    private val userId: Long,
    private val place: Place,
    private val notebookRepository: NotebookRepository
) : ViewModel() {

    val uiState: StateFlow<PlaceDetailUiState> = combine(
        notebookRepository.observeNotebooks(userId),
        notebookRepository.observeNotebookIdsForPlace(userId, place.id)
    ) { notebooks, savedIds ->
        PlaceDetailUiState(
            notebooks = notebooks,
            savedNotebookIds = savedIds
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PlaceDetailUiState()
    )

    init {
        viewModelScope.launch {
            notebookRepository.ensureDefaultNotebooks(userId)
        }
    }

    fun toggleNotebook(notebookId: Long) {
        viewModelScope.launch {
            val isCurrentlySaved = notebookId in uiState.value.savedNotebookIds
            if (isCurrentlySaved) {
                notebookRepository.removePlaceFromNotebook(notebookId, place.id)
            } else {
                notebookRepository.savePlaceToNotebook(notebookId, place)
            }
        }
    }

    fun createNotebookAndSave(name: String) {
        viewModelScope.launch {
            notebookRepository.createNotebook(userId, name).onSuccess { newId ->
                notebookRepository.savePlaceToNotebook(newId, place)
            }
        }
    }

    companion object {
        fun provideFactory(
            userId: Long,
            place: Place,
            notebookRepository: NotebookRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return PlaceDetailViewModel(userId, place, notebookRepository) as T
            }
        }
    }
}
