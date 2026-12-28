package com.example.grocytrack.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.grocytrack.ui.screens.addedit.AddEditScreen
import com.example.grocytrack.ui.screens.calendar.CalendarScreen
import com.example.grocytrack.ui.screens.daily.DailyScreen
import com.example.grocytrack.ui.screens.search.SearchScreen
import com.example.grocytrack.ui.screens.settings.SettingsScreen
import com.example.grocytrack.ui.screens.summary.SummaryScreen
import com.example.grocytrack.ui.theme.EmeraldGreen
import com.example.grocytrack.viewmodel.AddEditViewModel
import com.example.grocytrack.viewmodel.CalendarViewModel
import com.example.grocytrack.viewmodel.DailyViewModel
import com.example.grocytrack.viewmodel.SearchViewModel
import com.example.grocytrack.viewmodel.SettingsViewModel
import com.example.grocytrack.viewmodel.SummaryViewModel

sealed class BottomNavItem(val route: String, val label: String, val icon: ImageVector) {
    object Calendar : BottomNavItem(Screen.Calendar.route, "Calendar", Icons.Default.CalendarMonth)
    object Search : BottomNavItem(Screen.Search.route, "Search", Icons.Default.Search)
    object Summary : BottomNavItem(Screen.Summary.route, "Summary", Icons.Default.Equalizer)
    object Settings : BottomNavItem(Screen.Settings.route, "Settings", Icons.Default.Settings)
}

@Composable
fun AppNavigation(
    settingsViewModel: SettingsViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val bottomNavItems = listOf(
        BottomNavItem.Calendar,
        BottomNavItem.Search,
        BottomNavItem.Summary,
        BottomNavItem.Settings
    )

    val showBottomBar = bottomNavItems.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            icon = { Icon(imageVector = item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = selected,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = EmeraldGreen,
                                selectedTextColor = EmeraldGreen,
                                indicatorColor = EmeraldGreen.copy(alpha = 0.15f)
                            ),
                            onClick = {
                                if (currentRoute != item.route) {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Calendar.route,
            modifier = Modifier.padding(padding)
        ) {
            // Calendar Screen
            composable(Screen.Calendar.route) {
                val calendarViewModel: CalendarViewModel = hiltViewModel()
                CalendarScreen(
                    viewModel = calendarViewModel,
                    onNavigateToAddEdit = { itemId, date ->
                        navController.navigate(Screen.AddEdit.createRoute(itemId, date))
                    },
                    onNavigateToDaily = { date ->
                        navController.navigate(Screen.Daily.createRoute(date))
                    }
                )
            }

            // Daily Screen
            composable(
                route = Screen.Daily.route,
                arguments = listOf(navArgument("date") { type = NavType.StringType })
            ) {
                val dailyViewModel: DailyViewModel = hiltViewModel()
                DailyScreen(
                    viewModel = dailyViewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToAddEdit = { itemId, date ->
                        navController.navigate(Screen.AddEdit.createRoute(itemId, date))
                    }
                )
            }

            // Add / Edit Screen
            composable(
                route = Screen.AddEdit.route,
                arguments = listOf(
                    navArgument("itemId") {
                        type = NavType.LongType
                        defaultValue = 0L
                    },
                    navArgument("date") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) {
                val addEditViewModel: AddEditViewModel = hiltViewModel()
                AddEditScreen(
                    viewModel = addEditViewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // Search Screen
            composable(Screen.Search.route) {
                val searchViewModel: SearchViewModel = hiltViewModel()
                SearchScreen(
                    viewModel = searchViewModel,
                    onNavigateToAddEdit = { itemId, date ->
                        navController.navigate(Screen.AddEdit.createRoute(itemId, date))
                    },
                    onNavigateToDaily = { date ->
                        navController.navigate(Screen.Daily.createRoute(date))
                    }
                )
            }

            // Summary Screen
            composable(Screen.Summary.route) {
                val summaryViewModel: SummaryViewModel = hiltViewModel()
                SummaryScreen(viewModel = summaryViewModel)
            }

            // Settings Screen
            composable(Screen.Settings.route) {
                SettingsScreen(viewModel = settingsViewModel)
            }
        }
    }
}
