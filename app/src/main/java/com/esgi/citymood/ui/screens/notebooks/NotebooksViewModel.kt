package com.esgi.citymood.ui.screens.notebooks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.esgi.citymood.data.local.entity.NotebookEntity
import com.esgi.citymood.data.repository.NotebookRepository
import com.esgi.citymood.model.Place
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NotebooksUiState(
    val notebooks: List<NotebookEntity> = emptyList(),
    val selectedNotebookId: Long? = null,
    val places: List<Place> = emptyList()
) {
    val selectedNotebook: NotebookEntity?
        get() = notebooks.firstOrNull { it.id == selectedNotebookId }
}

@OptIn(ExperimentalCoroutinesApi::class)
class NotebooksViewModel(
    private val userId: Long,
    private val notebookRepository: NotebookRepository
) : ViewModel() {

    private val selectedNotebookId = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<NotebooksUiState> = combine(
        notebookRepository.observeNotebooks(userId),
        selectedNotebookId
    ) { notebooks, currentId ->
        val activeId = currentId?.takeIf { id -> notebooks.any { it.id == id } }
            ?: notebooks.firstOrNull()?.id
        notebooks to activeId
    }.flatMapLatest { (notebooks, activeId) ->
        if (activeId == null) {
            flowOf(NotebooksUiState(notebooks = notebooks))
        } else {
            notebookRepository.observePlacesInNotebook(activeId).map { places ->
                NotebooksUiState(
                    notebooks = notebooks,
                    selectedNotebookId = activeId,
                    places = places
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NotebooksUiState()
    )

    init {
        viewModelScope.launch {
            notebookRepository.ensureDefaultNotebooks(userId)
        }
    }

    fun selectNotebook(notebookId: Long) {
        selectedNotebookId.value = notebookId
    }

    fun createNotebook(name: String) {
        viewModelScope.launch {
            notebookRepository.createNotebook(userId, name).onSuccess { newId ->
                selectedNotebookId.value = newId
            }
        }
    }

    fun deleteNotebook(notebookId: Long) {
        viewModelScope.launch {
            notebookRepository.deleteNotebook(notebookId)
        }
    }

    fun removePlace(placeId: String) {
        val notebookId = uiState.value.selectedNotebookId ?: return
        viewModelScope.launch {
            notebookRepository.removePlaceFromNotebook(notebookId, placeId)
        }
    }

    companion object {
        fun provideFactory(
            userId: Long,
            notebookRepository: NotebookRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return NotebooksViewModel(userId, notebookRepository) as T
            }
        }
    }
}
