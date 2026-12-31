package com.distriba.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

enum class DistribaDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    HOME("home", "Home", Icons.Filled.Home),
    ALERTS("alerts", "Disasters", Icons.Filled.NotificationsActive),
    SUPPLIES("supplies", "Supplies", Icons.Filled.Inventory2),
    CENTERS("centers", "Centers", Icons.Filled.LocationOn),
    PROFILE("profile", "Profile", Icons.Filled.Person)
}
