package com.farm.cattlemanager.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Today
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppDestination(
    val label: String,
    val icon: ImageVector,
) {
    TODAY("Today", Icons.Filled.Today),
    HERD("Herd", Icons.Filled.Pets),
    CALENDAR("Calendar", Icons.Filled.Event),
    FEED("Feed", Icons.Filled.Restaurant),
}
