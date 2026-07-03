package com.example.ananya.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ananya.ui.screens.EmergencyScreen
import com.example.ananya.ui.screens.MapScreen
import com.example.ananya.ui.screens.RoutePlannerScreen
import com.example.ananya.ui.theme.*
import com.example.ananya.viewmodel.MapViewModel
import com.example.ananya.viewmodel.RouteViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Map : Screen("map", "Map", Icons.Filled.Map)
    data object Route : Screen("route", "Route", Icons.Filled.Directions)
    data object Emergency : Screen("emergency", "SOS", Icons.Filled.Security)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnanyaApp(
    mapViewModel: MapViewModel,
    routeViewModel: RouteViewModel
) {
    val navController = rememberNavController()
    val screens = listOf(Screen.Map, Screen.Route, Screen.Emergency)

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = DarkSurface,
                tonalElevation = 0.dp
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                screens.forEach { screen ->
                    val isSelected = currentDestination?.hierarchy?.any {
                        it.route == screen.route
                    } == true

                    NavigationBarItem(
                        icon = {
                            Icon(
                                imageVector = screen.icon,
                                contentDescription = screen.title
                            )
                        },
                        label = {
                            Text(
                                text = screen.title,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        selected = isSelected,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = if (screen is Screen.Emergency) EmergencyRed else NeonGreen,
                            selectedTextColor = if (screen is Screen.Emergency) EmergencyRed else NeonGreen,
                            unselectedIconColor = TextSecondaryDark,
                            unselectedTextColor = TextSecondaryDark,
                            indicatorColor = if (screen is Screen.Emergency)
                                EmergencyRed.copy(alpha = 0.15f) else NeonGreen.copy(alpha = 0.15f)
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Map.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.Map.route) {
                MapScreen(mapViewModel)
            }
            composable(Screen.Route.route) {
                RoutePlannerScreen(routeViewModel, mapViewModel)
            }
            composable(Screen.Emergency.route) {
                EmergencyScreen(mapViewModel)
            }
        }
    }
}
