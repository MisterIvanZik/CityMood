package com.esgi.citymood.ui.screens.notebooks

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.esgi.citymood.data.local.entity.NotebookEntity
import com.esgi.citymood.model.Budget
import com.esgi.citymood.model.Mood
import com.esgi.citymood.model.Place
import com.esgi.citymood.ui.theme.CityMoodTheme

@Composable
fun NotebooksScreen(
    uiState: NotebooksUiState,
    onSelectNotebook: (Long) -> Unit,
    onCreateNotebook: (String) -> Unit,
    onDeleteNotebook: (Long) -> Unit,
    onPlaceClick: (Place) -> Unit,
    onRemovePlace: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var notebookToDelete by remember { mutableStateOf<NotebookEntity?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 16.dp)
    ) {
        NotebooksHeader(
            onCreateClick = { showCreateDialog = true },
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (uiState.notebooks.isNotEmpty()) {
            NotebooksTabsRow(
                notebooks = uiState.notebooks,
                selectedNotebookId = uiState.selectedNotebookId,
                onSelectNotebook = onSelectNotebook
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        val activeNotebook = uiState.selectedNotebook
        if (activeNotebook != null) {
            NotebookSectionHeader(
                notebook = activeNotebook,
                placeCount = uiState.places.size,
                onDeleteClick = { notebookToDelete = activeNotebook },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (uiState.places.isEmpty()) {
            EmptyNotebookState(
                hasNotebooks = uiState.notebooks.isNotEmpty(),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items = uiState.places, key = { it.id }) { place ->
                    SavedPlaceCard(
                        place = place,
                        onClick = { onPlaceClick(place) },
                        onRemoveClick = { onRemovePlace(place.id) }
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateNotebookDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { name ->
                onCreateNotebook(name)
                showCreateDialog = false
            }
        )
    }

    notebookToDelete?.let { notebook ->
        DeleteNotebookDialog(
            notebookName = notebook.name,
            onDismiss = { notebookToDelete = null },
            onConfirm = {
                onDeleteNotebook(notebook.id)
                notebookToDelete = null
            }
        )
    }
}

@Composable
private fun NotebooksHeader(
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Mes Carnets",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Accessibles 100 % hors-ligne",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        FilledTonalButton(
            onClick = onCreateClick,
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Nouveau")
        }
    }
}

@Composable
private fun NotebooksTabsRow(
    notebooks: List<NotebookEntity>,
    selectedNotebookId: Long?,
    onSelectNotebook: (Long) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items = notebooks, key = { it.id }) { notebook ->
            val selected = notebook.id == selectedNotebookId
            FilterChip(
                selected = selected,
                onClick = { onSelectNotebook(notebook.id) },
                label = {
                    Text(
                        text = notebook.name,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    }
}

@Composable
private fun NotebookSectionHeader(
    notebook: NotebookEntity,
    placeCount: Int,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "${notebook.name} ($placeCount)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        IconButton(onClick = onDeleteClick) {
            Icon(
                imageVector = Icons.Rounded.DeleteOutline,
                contentDescription = "Supprimer ce carnet",
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun NotebooksScreenPreview() {
    CityMoodTheme {
        NotebooksScreen(
            uiState = NotebooksUiState(
                notebooks = listOf(
                    NotebookEntity(id = 1, userId = 1, name = "Restos"),
                    NotebookEntity(id = 2, userId = 1, name = "Bars avec les potes")
                ),
                selectedNotebookId = 1L,
                places = listOf(
                    Place(
                        id = "1",
                        name = "Le Petit Bistrot",
                        mood = Mood.FOOD,
                        budget = Budget.MODERATE,
                        address = "12 Rue de Rivoli, 75004 Paris",
                        latitude = 48.8566,
                        longitude = 2.3522
                    )
                )
            ),
            onSelectNotebook = {},
            onCreateNotebook = {},
            onDeleteNotebook = {},
            onPlaceClick = {},
            onRemovePlace = {}
        )
    }
}
