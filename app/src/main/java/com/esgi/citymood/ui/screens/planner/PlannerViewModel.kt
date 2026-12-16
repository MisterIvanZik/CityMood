package com.esgi.citymood.ui.screens.planner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.esgi.citymood.data.local.entity.EveningPlanEntity
import com.esgi.citymood.data.repository.NotebookRepository
import com.esgi.citymood.data.repository.PlannerRepository
import com.esgi.citymood.model.Place
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PlannerUiState(
    val savedPlaces: List<Place> = emptyList(),
    val plans: List<EveningPlanEntity> = emptyList(),
    val selectedStep1: Place? = null,
    val selectedStep2: Place? = null,
    val errorMessage: String? = null
) {
    val canSave: Boolean get() = selectedStep1 != null && selectedStep2 != null
}

private data class PlanDraft(
    val step1: Place? = null,
    val step2: Place? = null,
    val errorMessage: String? = null
)

class PlannerViewModel(
    private val userId: Long,
    private val notebookRepository: NotebookRepository,
    private val plannerRepository: PlannerRepository
) : ViewModel() {

    private val draft = MutableStateFlow(PlanDraft())

    val uiState: StateFlow<PlannerUiState> = combine(
        notebookRepository.observeAllSavedPlaces(userId),
        plannerRepository.observePlans(userId),
        draft
    ) { savedPlaces, plans, currentDraft ->
        PlannerUiState(
            savedPlaces = savedPlaces,
            plans = plans,
            selectedStep1 = currentDraft.step1,
            selectedStep2 = currentDraft.step2,
            errorMessage = currentDraft.errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PlannerUiState()
    )

    fun selectStep1(place: Place) {
        draft.update { it.copy(step1 = place, errorMessage = null) }
    }

    fun selectStep2(place: Place) {
        draft.update { it.copy(step2 = place, errorMessage = null) }
    }

    fun savePlan(title: String) {
        val current = draft.value
        val step1 = current.step1
        val step2 = current.step2
        if (step1 == null || step2 == null) {
            draft.update { it.copy(errorMessage = "Choisis un lieu pour chaque étape.") }
            return
        }

        viewModelScope.launch {
            plannerRepository.createPlan(
                userId = userId,
                title = title,
                step1 = step1,
                step2 = step2
            )
            draft.value = PlanDraft()
        }
    }

    fun deletePlan(planId: Long) {
        viewModelScope.launch {
            plannerRepository.deletePlan(planId)
        }
    }

    companion object {
        fun provideFactory(
            userId: Long,
            notebookRepository: NotebookRepository,
            plannerRepository: PlannerRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return PlannerViewModel(userId, notebookRepository, plannerRepository) as T
            }
        }
    }
}
