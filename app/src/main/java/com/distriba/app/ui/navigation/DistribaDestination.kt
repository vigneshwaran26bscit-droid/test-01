package com.distriba.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

enum class DistribaDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    HOME("home", "Home", Icons.Filled.Home),
    LEARN("learn", "Learn", Icons.Filled.MenuBook),
    ACTIVITIES("activities", "Activities", Icons.Filled.Extension),
    PROGRESS("progress", "Progress", Icons.Filled.BarChart),
    PROFILE("profile", "Profile", Icons.Filled.Person)
}
