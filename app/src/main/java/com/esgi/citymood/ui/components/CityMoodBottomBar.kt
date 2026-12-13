package com.esgi.citymood.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import com.esgi.citymood.ui.navigation.Routes
import com.esgi.citymood.ui.theme.CityMoodTheme

enum class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    MAP(route = Routes.MAP, label = "Carte", icon = Icons.Rounded.Map),
    NOTEBOOKS(route = Routes.NOTEBOOKS, label = "Carnets", icon = Icons.Rounded.Bookmarks),
    DECLIC(route = Routes.DECLIC, label = "Le Déclic", icon = Icons.Rounded.Casino),
    PLANNER(route = Routes.PLANNER, label = "Soirée", icon = Icons.AutoMirrored.Rounded.EventNote)
}

@Composable
fun CityMoodBottomBar(
    currentRoute: String?,
    onItemSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        BottomNavItem.entries.forEach { item ->
            val isSelected = currentRoute == item.route
            NavigationBarItem(
                selected = isSelected,
                onClick = { onItemSelected(item.route) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                label = { Text(text = item.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CityMoodBottomBarPreview() {
    CityMoodTheme {
        CityMoodBottomBar(
            currentRoute = Routes.MAP,
            onItemSelected = {}
        )
    }
}
