package com.esgi.citymood.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Nightlife
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.esgi.citymood.ui.theme.CoralTertiary
import com.esgi.citymood.ui.theme.IndigoPrimary
import com.esgi.citymood.ui.theme.MintSecondary

enum class Mood(
    val label: String,
    val color: Color,
    val icon: ImageVector,
    val geoapifyCategories: String
) {
    FOOD(
        label = "Food",
        color = Color(0xFFF97316),
        icon = Icons.Rounded.Restaurant,
        geoapifyCategories = "catering.restaurant"
    ),
    PARTY(
        label = "Fête",
        color = IndigoPrimary,
        icon = Icons.Rounded.Nightlife,
        geoapifyCategories = "catering.bar,catering.pub"
    ),
    CHILL(
        label = "Chill",
        color = MintSecondary,
        icon = Icons.Rounded.LocalCafe,
        geoapifyCategories = "catering.cafe"
    ),
    DATE(
        label = "Date",
        color = CoralTertiary,
        icon = Icons.Rounded.Favorite,
        geoapifyCategories = "catering.restaurant,entertainment.cinema"
    ),
    OUTDOOR(
        label = "Plein air",
        color = Color(0xFF22C55E),
        icon = Icons.Rounded.Park,
        geoapifyCategories = "leisure.park"
    )
}
