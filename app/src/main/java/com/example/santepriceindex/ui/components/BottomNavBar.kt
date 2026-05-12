package com.example.santepriceindex.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.santepriceindex.ui.theme.*

data class NavItem(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
fun BottomNavBar(navController: NavController) {
    val c = appColors
    val items = listOf(
        NavItem("price_watch",       "Market",     Icons.Filled.Dashboard),
        NavItem("trends",            "Trends",     Icons.Filled.QueryStats),
        NavItem("alerts",            "Alerts",     Icons.Filled.Notifications),
        NavItem("digital_board",     "Board",      Icons.Filled.Tv),
        NavItem("profile_settings",  "Profile",    Icons.Filled.Person)
    )
    val current by navController.currentBackStackEntryAsState()
    val route    = current?.destination?.route

    NavigationBar(containerColor = c.surface, tonalElevation = 0.dp) {
        items.forEach { item ->
            NavigationBarItem(
                selected = route == item.route,
                onClick  = {
                    if (route != item.route) navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true; restoreState = true
                    }
                },
                icon     = { Icon(item.icon, item.label) },
                label    = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                colors   = NavigationBarItemDefaults.colors(
                    selectedIconColor   = c.primary,
                    selectedTextColor   = c.primary,
                    unselectedIconColor = c.textSecondary,
                    unselectedTextColor = c.textSecondary,
                    indicatorColor      = c.surfaceVariant
                )
            )
        }
    }
}
