package com.esgi.citymood.ui.screens.planner

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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

@Composable
private fun NoSavedPlacesCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.EventNote,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Enregistre d'abord des lieux",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Ajoute des lieux dans tes Carnets depuis la Carte ou Le Déclic pour pouvoir composer ta soirée ici.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun PlanBuilderCard(
    title: String,
    onTitleChange: (String) -> Unit,
    step1: Place?,
    step2: Place?,
    canSave: Boolean,
    errorMessage: String?,
    onPickStep1: () -> Unit,
    onPickStep2: () -> Unit,
    onSaveClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Nouvelle soirée",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = title,
                onValueChange = onTitleChange,
                label = { Text("Nom (optionnel, ex. Vendredi chill)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            StepPickerSlot(
                stepNumber = 1,
                placeholder = "Choisir l'Étape 1 (ex. Restaurant)",
                selectedPlace = step1,
                onClick = onPickStep1
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.ArrowDownward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            StepPickerSlot(
                stepNumber = 2,
                placeholder = "Choisir l'Étape 2 (ex. Bar)",
                selectedPlace = step2,
                onClick = onPickStep2
            )

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onSaveClick,
                enabled = canSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "Enregistrer la soirée",
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}

@Composable
private fun StepPickerSlot(
    stepNumber: Int,
    placeholder: String,
    selectedPlace: Place?,
    onClick: () -> Unit
) {
    OutlinedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stepNumber.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = selectedPlace?.name ?: placeholder,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (selectedPlace != null) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (selectedPlace != null) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (selectedPlace != null) {
                    Text(
                        text = "${selectedPlace.mood.label} · ${selectedPlace.address}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun EveningPlanCard(
    plan: EveningPlanEntity,
    onDeleteClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = plan.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Supprimer la soirée",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            PlanStepRow(
                stepLabel = "Étape 1",
                placeName = plan.step1PlaceName,
                address = plan.step1PlaceAddress,
                mood = plan.step1Mood
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            PlanStepRow(
                stepLabel = "Étape 2",
                placeName = plan.step2PlaceName,
                address = plan.step2PlaceAddress,
                mood = plan.step2Mood
            )
        }
    }
}

@Composable
private fun PlanStepRow(
    stepLabel: String,
    placeName: String,
    address: String,
    mood: Mood
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            shape = CircleShape,
            color = mood.color.copy(alpha = 0.14f),
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = mood.icon,
                    contentDescription = null,
                    tint = mood.color,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "$stepLabel · ${mood.label}",
                style = MaterialTheme.typography.labelSmall,
                color = mood.color,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = placeName,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = address,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EmptyPlansCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Text(
            text = "Aucune soirée enregistrée pour le moment.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(20.dp)
        )
    }
}

@Composable
private fun PlacePickerSheetContent(
    stepNumber: Int,
    places: List<Place>,
    onPlaceSelected: (Place) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 28.dp)
    ) {
        Text(
            text = "Choisir le lieu — Étape $stepNumber",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))

        places.forEach { place ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPlaceSelected(place) }
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = place.mood.icon,
                    contentDescription = null,
                    tint = place.mood.color,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = place.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = place.address,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
        }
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
