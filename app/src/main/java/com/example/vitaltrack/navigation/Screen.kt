
package com.example.vitaltrack.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    data object Sensor : Screen(
        route = "sensor",
        title = "Monitoreo",
        icon = Icons.Default.MonitorHeart
    )

    data object Pacientes : Screen(
        route = "pacientes",
        title = "Pacientes",
        icon = Icons.Default.People
    )

    data object Reportes : Screen(
        route = "reportes",
        title = "Reportes",
        icon = Icons.Default.Cloud
    )
}
