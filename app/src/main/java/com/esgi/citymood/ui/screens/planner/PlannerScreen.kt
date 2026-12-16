package com.esgi.citymood.ui.screens.planner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.esgi.citymood.data.local.entity.EveningPlanEntity
import com.esgi.citymood.model.Budget
import com.esgi.citymood.model.Mood
import com.esgi.citymood.model.Place
import com.esgi.citymood.ui.theme.CityMoodTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerScreen(
    uiState: PlannerUiState,
    onSelectStep1: (Place) -> Unit,
    onSelectStep2: (Place) -> Unit,
    onSavePlan: (String) -> Unit,
    onDeletePlan: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var planTitle by remember { mutableStateOf("") }
    var pickingStepNumber by remember { mutableStateOf<Int?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { PlannerHeader() }

        item {
            if (uiState.savedPlaces.isEmpty()) {
                NoSavedPlacesCard()
            } else {
                PlanBuilderCard(
                    title = planTitle,
                    onTitleChange = { planTitle = it },
                    step1 = uiState.selectedStep1,
                    step2 = uiState.selectedStep2,
                    canSave = uiState.canSave,
                    errorMessage = uiState.errorMessage,
                    onPickStep1 = { pickingStepNumber = 1 },
                    onPickStep2 = { pickingStepNumber = 2 },
                    onSaveClick = {
                        onSavePlan(planTitle)
                        planTitle = ""
                    }
                )
            }
        }

        item {
            Text(
                text = "Mes soirées enregistrées (${uiState.plans.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (uiState.plans.isEmpty()) {
            item { EmptyPlansCard() }
        } else {
            items(items = uiState.plans, key = { it.id }) { plan ->
                EveningPlanCard(
                    plan = plan,
                    onDeleteClick = { onDeletePlan(plan.id) }
                )
            }
        }
    }

    pickingStepNumber?.let { stepNumber ->
        ModalBottomSheet(onDismissRequest = { pickingStepNumber = null }) {
            PlacePickerSheetContent(
                stepNumber = stepNumber,
                places = uiState.savedPlaces,
                onPlaceSelected = { place ->
                    if (stepNumber == 1) onSelectStep1(place) else onSelectStep2(place)
                    pickingStepNumber = null
                }
            )
        }
    }
}

@Composable
private fun PlannerHeader() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Planificateur",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Assemble ta soirée en 2 étapes à partir de tes lieux favoris.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PlannerScreenPreview() {
    val samplePlace1 = Place(
        id = "1",
        name = "Le Petit Bistrot",
        mood = Mood.FOOD,
        budget = Budget.MODERATE,
        address = "12 Rue de Rivoli, Paris",
        latitude = 48.8566,
        longitude = 2.3522
    )
    val samplePlace2 = Place(
        id = "2",
        name = "Le Perchoir Marais",
        mood = Mood.PARTY,
        budget = Budget.MODERATE,
        address = "33 Rue de la Verrerie, Paris",
        latitude = 48.8575,
        longitude = 2.3532
    )

    CityMoodTheme {
        PlannerScreen(
            uiState = PlannerUiState(
                savedPlaces = listOf(samplePlace1, samplePlace2),
                selectedStep1 = samplePlace1,
                plans = listOf(
                    EveningPlanEntity(
                        id = 1,
                        userId = 1,
                        title = "Soirée de vendredi",
                        step1PlaceName = samplePlace1.name,
                        step1PlaceAddress = samplePlace1.address,
                        step1MoodName = Mood.FOOD.name,
                        step2PlaceName = samplePlace2.name,
                        step2PlaceAddress = samplePlace2.address,
                        step2MoodName = Mood.PARTY.name
                    )
                )
            ),
            onSelectStep1 = {},
            onSelectStep2 = {},
            onSavePlan = {},
            onDeletePlan = {}
        )
    }
}
