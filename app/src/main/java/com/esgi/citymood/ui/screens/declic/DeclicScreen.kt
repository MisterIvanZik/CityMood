package com.esgi.citymood.ui.screens.declic

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.esgi.citymood.model.Budget
import com.esgi.citymood.model.Mood
import com.esgi.citymood.model.Place
import com.esgi.citymood.ui.theme.CityMoodTheme
import com.google.android.gms.location.LocationServices

@Composable
fun DeclicScreen(
    uiState: DeclicUiState,
    onMoodSelected: (Mood) -> Unit,
    onBudgetSelected: (Budget) -> Unit,
    onLocationUpdated: (Double, Double) -> Unit,
    onLaunchClick: () -> Unit,
    onPlaceDetailClick: (Place) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        fetchLastKnownLocationIfPermitted(context, onLocationUpdated)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp)
    ) {
        DeclicHeader(modifier = Modifier.padding(horizontal = 20.dp))

        Spacer(modifier = Modifier.height(20.dp))

        SectionLabel(
            text = "1. Choisis ton ambiance",
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        MoodSelectorRow(
            selectedMood = uiState.selectedMood,
            onMoodSelected = onMoodSelected
        )

        Spacer(modifier = Modifier.height(18.dp))

        SectionLabel(
            text = "2. Choisis ton budget",
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        BudgetSelectorRow(
            selectedBudget = uiState.selectedBudget,
            onBudgetSelected = onBudgetSelected,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        DeclicLaunchButton(
            isRolling = uiState.isRolling,
            onLaunchClick = onLaunchClick,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        DeclicResultSection(
            uiState = uiState,
            onRerollClick = onLaunchClick,
            onPlaceDetailClick = onPlaceDetailClick,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
    }
}

@Composable
private fun DeclicHeader(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Le Déclic",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Tu ne sais pas où sortir ? On tire un lieu pertinent au sort autour de toi.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier
    )
}

@Composable
private fun MoodSelectorRow(
    selectedMood: Mood,
    onMoodSelected: (Mood) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(Mood.entries) { mood ->
            val selected = mood == selectedMood
            FilterChip(
                selected = selected,
                onClick = { onMoodSelected(mood) },
                leadingIcon = {
                    Icon(
                        imageVector = mood.icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                label = { Text(mood.label) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = mood.color,
                    selectedLabelColor = Color.White,
                    selectedLeadingIconColor = Color.White
                )
            )
        }
    }
}

@Composable
private fun BudgetSelectorRow(
    selectedBudget: Budget,
    onBudgetSelected: (Budget) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Budget.entries.forEach { budget ->
            val selected = budget == selectedBudget
            FilterChip(
                selected = selected,
                onClick = { onBudgetSelected(budget) },
                label = {
                    Text(
                        text = "${budget.symbol} ${budget.label}",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                },
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    }
}

@Composable
private fun DeclicLaunchButton(
    isRolling: Boolean,
    onLaunchClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "diceSpin")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 550, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "diceAngle"
    )

    Button(
        onClick = onLaunchClick,
        enabled = !isRolling,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Casino,
            contentDescription = null,
            modifier = Modifier
                .size(22.dp)
                .rotate(if (isRolling) rotation else 0f)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = if (isRolling) "Tirage en cours..." else "Lancer Le Déclic",
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@SuppressLint("MissingPermission")
private fun fetchLastKnownLocationIfPermitted(
    context: Context,
    onLocationUpdated: (Double, Double) -> Unit
) {
    val fineGranted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    val coarseGranted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    if (!fineGranted && !coarseGranted) return

    LocationServices.getFusedLocationProviderClient(context)
        .lastLocation
        .addOnSuccessListener { location ->
            if (location != null) {
                onLocationUpdated(location.latitude, location.longitude)
            }
        }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun DeclicScreenPreview() {
    CityMoodTheme {
        DeclicScreen(
            uiState = DeclicUiState(
                pickedPlace = Place(
                    id = "1",
                    name = "Le Perchoir Marais",
                    mood = Mood.PARTY,
                    budget = Budget.MODERATE,
                    address = "33 Rue de la Verrerie, 75004 Paris",
                    latitude = 48.8575,
                    longitude = 2.3532,
                    openingHours = "Mo-Su 18:00-02:00"
                )
            ),
            onMoodSelected = {},
            onBudgetSelected = {},
            onLocationUpdated = { _, _ -> },
            onLaunchClick = {},
            onPlaceDetailClick = {}
        )
    }
}
