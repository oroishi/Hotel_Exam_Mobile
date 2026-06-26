package com.example.hotel_exam.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Luggage
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.hotel_exam.ui.screens.SettingsScreen
import com.example.hotel_exam.ui.screens.StatisticsScreen
import com.example.hotel_exam.ui.screens.TripDetailScreen
import com.example.hotel_exam.ui.screens.TripsListScreen
import com.example.hotel_exam.ui.viewmodel.TripsViewModel

sealed class Screen(val route: String) {
    data object TripsList : Screen("trips_list")
    data object Statistics : Screen("statistics")
    data object Settings : Screen("settings")
    data object TripDetail : Screen("trip_detail?tripId={tripId}") {
        fun create(tripId: String? = null) =
            if (tripId == null) "trip_detail?tripId=" else "trip_detail?tripId=$tripId"
    }
}

private data class BottomItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

private val bottomItems = listOf(
    BottomItem(Screen.TripsList, "Поездки", Icons.Default.Luggage),
    BottomItem(Screen.Statistics, "Статистика", Icons.Default.BarChart),
    BottomItem(Screen.Settings, "Настройки", Icons.Default.Settings)
)

@Composable
fun AppNavigation(viewModel: TripsViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottom = currentRoute in bottomItems.map { it.screen.route }

    Scaffold(
        bottomBar = {
            if (showBottom) {
                NavigationBar {
                    bottomItems.forEach { item ->
                        val selected = backStackEntry?.destination?.hierarchy
                            ?.any { it.route == item.screen.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.TripsList.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            composable(Screen.TripsList.route) {
                TripsListScreen(
                    viewModel = viewModel,
                    onTripClick = { id ->
                        navController.navigate(Screen.TripDetail.create(id))
                    },
                    onAddClick = {
                        navController.navigate(Screen.TripDetail.create(null))
                    }
                )
            }
            composable(Screen.Statistics.route) {
                StatisticsScreen(viewModel = viewModel)
            }
            composable(Screen.Settings.route) {
                SettingsScreen(viewModel = viewModel)
            }
            composable(Screen.TripDetail.route) { entry ->
                val tripId = entry.arguments?.getString("tripId")?.takeIf { it.isNotEmpty() }
                TripDetailScreen(
                    viewModel = viewModel,
                    tripId = tripId,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
