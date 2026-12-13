package com.esgi.citymood.ui.screens.map

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.esgi.citymood.model.Budget
import com.esgi.citymood.model.Mood
import com.esgi.citymood.model.Place
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState

private const val DEFAULT_ZOOM = 14f
private const val DEFAULT_RADIUS_METERS = 4000
private const val MIN_RADIUS_METERS = 1500
private const val MAX_RADIUS_METERS = 10000

@Composable
fun MapScreen(
    uiState: MapUiState,
    userName: String,
    onMoodSelected: (Mood) -> Unit,
    onBudgetSelected: (Budget) -> Unit,
    onPlaceSelected: (Place?) -> Unit,
    onPlaceDetailClick: (Place) -> Unit,
    onLocationPermissionResult: (Boolean) -> Unit,
    onLocationUpdated: (Double, Double) -> Unit,
    onCameraIdle: (Double, Double) -> Unit,
    onSearchInArea: (Double, Double, Int) -> Unit,
    onRetryClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        onLocationPermissionResult(granted)
        if (granted) {
            fetchLastLocation(context, onLocationUpdated)
        }
    }

    LaunchedEffect(Unit) {
        if (hasLocationPermission(context)) {
            onLocationPermissionResult(true)
            fetchLastLocation(context, onLocationUpdated)
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(
            LatLng(uiState.userLatitude, uiState.userLongitude),
            DEFAULT_ZOOM
        )
    }

    LaunchedEffect(uiState.userLatitude, uiState.userLongitude) {
        cameraPositionState.animate(
            update = CameraUpdateFactory.newLatLngZoom(
                LatLng(uiState.userLatitude, uiState.userLongitude),
                DEFAULT_ZOOM
            )
        )
    }

    LaunchedEffect(cameraPositionState.isMoving) {
        if (!cameraPositionState.isMoving) {
            val target = cameraPositionState.position.target
            onCameraIdle(target.latitude, target.longitude)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(isMyLocationEnabled = uiState.hasLocationPermission),
            uiSettings = MapUiSettings(
                myLocationButtonEnabled = false,
                zoomControlsEnabled = false,
                mapToolbarEnabled = false
            ),
            onMapClick = { onPlaceSelected(null) }
        ) {
            uiState.filteredPlaces.forEach { place ->
                key(place.id) {
                    val markerState = rememberMarkerState(
                        key = place.id,
                        position = LatLng(place.latitude, place.longitude)
                    )
                    Marker(
                        state = markerState,
                        title = place.name,
                        icon = BitmapDescriptorFactory.defaultMarker(place.mood.toMarkerHue()),
                        onClick = {
                            onPlaceSelected(place)
                            true
                        }
                    )
                }
            }
        }

        MapTopOverlay(
            userName = userName,
            selectedMood = uiState.selectedMood,
            selectedBudget = uiState.selectedBudget,
            showSearchThisArea = uiState.showSearchThisArea && !uiState.isLoading,
            onMoodSelected = onMoodSelected,
            onBudgetSelected = onBudgetSelected,
            onSearchThisAreaClick = {
                val target = cameraPositionState.position.target
                val radiusMeters = computeVisibleRadiusMeters(
                    center = target,
                    farLeft = cameraPositionState.projection?.visibleRegion?.farLeft
                )
                onSearchInArea(target.latitude, target.longitude, radiusMeters)
            },
            onLogoutClick = onLogoutClick,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        if (uiState.isLoading) {
            LoadingPill(modifier = Modifier.align(Alignment.Center))
        }

        uiState.errorMessage?.let { message ->
            ErrorBanner(
                message = message,
                onRetryClick = onRetryClick,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            )
        }

        uiState.selectedPlace?.let { place ->
            PlacePreviewCard(
                place = place,
                onClick = { onPlaceDetailClick(place) },
                onCloseClick = { onPlaceSelected(null) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            )
        }
    }
}

@Composable
private fun MapTopOverlay(
    userName: String,
    selectedMood: Mood?,
    selectedBudget: Budget?,
    showSearchThisArea: Boolean,
    onMoodSelected: (Mood) -> Unit,
    onBudgetSelected: (Budget) -> Unit,
    onSearchThisAreaClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (userName.isNotBlank()) "Bonjour $userName" else "CityMood",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Choisis ton mood et ton budget",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onLogoutClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = "Se déconnecter",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(Mood.entries) { mood ->
                val isSelected = selectedMood == mood
                FilterChip(
                    selected = isSelected,
                    onClick = { onMoodSelected(mood) },
                    label = { Text(text = mood.label) },
                    leadingIcon = {
                        Icon(
                            imageVector = mood.icon,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                        selectedContainerColor = mood.color,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White
                    )
                )
            }
        }

        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Budget.entries.forEach { budget ->
                val isSelected = selectedBudget == budget
                FilterChip(
                    selected = isSelected,
                    onClick = { onBudgetSelected(budget) },
                    label = { Text(text = "${budget.symbol} ${budget.label}") },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        if (showSearchThisArea) {
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onSearchThisAreaClick,
                modifier = Modifier.align(Alignment.CenterHorizontally),
                shape = RoundedCornerShape(24.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Rechercher dans cette zone",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun LoadingPill(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Recherche des lieux...",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun ErrorBanner(
    message: String,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        shadowElevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onRetryClick) {
                Text(text = "Réessayer")
            }
        }
    }
}

private fun hasLocationPermission(context: Context): Boolean {
    val fineGranted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    val coarseGranted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    return fineGranted || coarseGranted
}

@SuppressLint("MissingPermission")
private fun fetchLastLocation(
    context: Context,
    onLocationUpdated: (Double, Double) -> Unit
) {
    val fusedClient = LocationServices.getFusedLocationProviderClient(context)
    fusedClient.lastLocation.addOnSuccessListener { location ->
        if (location != null) {
            onLocationUpdated(location.latitude, location.longitude)
        }
    }
}

private fun computeVisibleRadiusMeters(
    center: LatLng,
    farLeft: LatLng?
): Int {
    if (farLeft == null) return DEFAULT_RADIUS_METERS
    val results = FloatArray(1)
    Location.distanceBetween(
        center.latitude,
        center.longitude,
        farLeft.latitude,
        farLeft.longitude,
        results
    )
    return results[0].toInt().coerceIn(MIN_RADIUS_METERS, MAX_RADIUS_METERS)
}

private fun Mood.toMarkerHue(): Float = when (this) {
    Mood.FOOD -> BitmapDescriptorFactory.HUE_ORANGE
    Mood.PARTY -> BitmapDescriptorFactory.HUE_VIOLET
    Mood.CHILL -> BitmapDescriptorFactory.HUE_CYAN
    Mood.DATE -> BitmapDescriptorFactory.HUE_ROSE
    Mood.OUTDOOR -> BitmapDescriptorFactory.HUE_GREEN
}
