package com.esgi.citymood.ui.screens.detail

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.esgi.citymood.data.local.entity.NotebookEntity
import com.esgi.citymood.model.Budget
import com.esgi.citymood.model.Mood
import com.esgi.citymood.model.Place
import com.esgi.citymood.ui.theme.CityMoodTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceDetailScreen(
    place: Place,
    uiState: PlaceDetailUiState,
    onBackClick: () -> Unit,
    onToggleNotebook: (Long) -> Unit,
    onCreateNotebook: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showNotebookSheet by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .verticalScroll(rememberScrollState())
        ) {
            PlaceHeroBanner(
                place = place,
                onBackClick = onBackClick
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp)
            ) {
                PlaceBadgesRow(place = place)

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = place.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(20.dp))

                PlaceInfoCard(place = place)

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { showNotebookSheet = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = if (uiState.isSaved) {
                            Icons.Rounded.Bookmark
                        } else {
                            Icons.Rounded.BookmarkBorder
                        },
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (uiState.isSaved) {
                            "Enregistré (${uiState.savedNotebookIds.size})"
                        } else {
                            "Ajouter à un carnet"
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { openDirectionsInMaps(context, place) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Directions,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Itinéraire Google Maps",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }

    if (showNotebookSheet) {
        ModalBottomSheet(onDismissRequest = { showNotebookSheet = false }) {
            NotebookPickerContent(
                notebooks = uiState.notebooks,
                savedNotebookIds = uiState.savedNotebookIds,
                onToggleNotebook = onToggleNotebook,
                onCreateNotebook = onCreateNotebook
            )
        }
    }
}

@Composable
private fun PlaceHeroBanner(
    place: Place,
    onBackClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        place.mood.color.copy(alpha = 0.25f),
                        place.mood.color.copy(alpha = 0.08f)
                    )
                )
            )
    ) {
        if (!place.photoUrl.isNullOrBlank()) {
            AsyncImage(
                model = place.photoUrl,
                contentDescription = place.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .align(Alignment.Center)
                    .background(place.mood.color.copy(alpha = 0.16f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = place.mood.icon,
                    contentDescription = null,
                    tint = place.mood.color,
                    modifier = Modifier.size(44.dp)
                )
            }
        }

        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .statusBarsPadding()
                .padding(16.dp)
                .size(42.dp)
                .background(Color.White.copy(alpha = 0.92f), CircleShape)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Retour",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun PlaceBadgesRow(place: Place) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = place.mood.color.copy(alpha = 0.14f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = place.mood.icon,
                    contentDescription = null,
                    tint = place.mood.color,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = place.mood.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = place.mood.color,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
        ) {
            Text(
                text = "${place.budget.symbol} · ${place.budget.label}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun PlaceInfoCard(place: Place) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            InfoRow(
                icon = Icons.Rounded.LocationOn,
                label = "Adresse",
                value = place.address
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            InfoRow(
                icon = Icons.Rounded.Schedule,
                label = "Horaires",
                value = place.openingHours ?: "Horaires non renseignés"
            )
        }
    }
}

@Composable
private fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun NotebookPickerContent(
    notebooks: List<NotebookEntity>,
    savedNotebookIds: Set<Long>,
    onToggleNotebook: (Long) -> Unit,
    onCreateNotebook: (String) -> Unit
) {
    var newNotebookName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 28.dp)
    ) {
        Text(
            text = "Enregistrer dans un carnet",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        notebooks.forEach { notebook ->
            val isChecked = notebook.id in savedNotebookIds
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleNotebook(notebook.id) }
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = isChecked,
                    onCheckedChange = { onToggleNotebook(notebook.id) }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = notebook.name,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = newNotebookName,
                onValueChange = { newNotebookName = it },
                label = { Text("Nouveau carnet") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
            FilledTonalButton(
                onClick = {
                    val trimmed = newNotebookName.trim()
                    if (trimmed.isNotEmpty()) {
                        onCreateNotebook(trimmed)
                        newNotebookName = ""
                    }
                },
                enabled = newNotebookName.isNotBlank(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Créer"
                )
            }
        }
    }
}

private fun openDirectionsInMaps(context: Context, place: Place) {
    val label = Uri.encode(place.name)
    val geoUri = Uri.parse("geo:${place.latitude},${place.longitude}?q=${place.latitude},${place.longitude}($label)")
    val mapsIntent = Intent(Intent.ACTION_VIEW, geoUri).apply {
        setPackage("com.google.android.apps.maps")
    }
    if (mapsIntent.resolveActivity(context.packageManager) != null) {
        context.startActivity(mapsIntent)
    } else {
        val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=${place.latitude},${place.longitude}")
        context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PlaceDetailScreenPreview() {
    CityMoodTheme {
        PlaceDetailScreen(
            place = Place(
                id = "1",
                name = "Le Petit Bistrot",
                mood = Mood.FOOD,
                budget = Budget.MODERATE,
                address = "12 Rue de Rivoli, 75004 Paris",
                latitude = 48.8566,
                longitude = 2.3522,
                openingHours = "Mo-Su 12:00-23:00"
            ),
            uiState = PlaceDetailUiState(
                notebooks = listOf(
                    NotebookEntity(id = 1, userId = 1, name = "Restos"),
                    NotebookEntity(id = 2, userId = 1, name = "À tester")
                ),
                savedNotebookIds = setOf(1L)
            ),
            onBackClick = {},
            onToggleNotebook = {},
            onCreateNotebook = {}
        )
    }
}
