package com.habit.tracker.core.navigation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.habit.tracker.core.designsystem.HabitTrackerTheme
import com.habit.tracker.datastore.SettingsRepository
import com.habit.tracker.feature.home.presentation.HomeScreen
import com.habit.tracker.feature.settings.presentation.SettingsScreen
import com.habit.tracker.feature.statistics.presentation.StatisticsScreen
import com.habit.tracker.feature.detail.presentation.HabitDetailViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import org.koin.java.KoinJavaComponent.getKoin
import kotlinx.coroutines.flow.map
import androidx.compose.ui.Modifier

@Composable
fun AppNavigation(
    navController: NavHostController,
    startDestination: String = Screen.Home.route
) {
    val settingsRepository = remember {
        getKoin().get<SettingsRepository>()
    }

    val darkModeState by settingsRepository.settingsFlow
        .map { settings -> settings.darkMode }
        .collectAsStateWithLifecycle(initialValue = "system")

    val isDarkTheme = when (darkModeState) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

    HabitTrackerTheme(darkTheme = isDarkTheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            NavHost(
                navController = navController,
                startDestination = startDestination
            ) {
                composable(Screen.Home.route) {
                    HomeScreen(
                        onNavigateToDetail = { habitId ->
                            navController.navigate(Screen.HabitDetail.createRoute(habitId))
                        },
                        onNavigateToEditor = { habitId ->
                            if (habitId == null) {
                                navController.navigate(Screen.HabitEditor.route)
                            } else {
                                navController.navigate("${Screen.HabitEditor.route}/$habitId")
                            }
                        },
                        onNavigateToStatistics = {
                            navController.navigate(Screen.Statistics.route)
                        },
                        onNavigateToSettings = {
                            navController.navigate(Screen.Settings.route)
                        }
                    )
                }
        
        composable(
            route = "${Screen.HabitEditor.route}/{habitId}",
            arguments = listOf(navArgument("habitId") { type = NavType.LongType })
        ) { backStackEntry ->
            val habitId = backStackEntry.arguments?.getLong("habitId")
            val viewModel: com.habit.tracker.feature.editor.presentation.HabitEditorViewModel = koinViewModel(parameters = { parametersOf(habitId) })
            com.habit.tracker.feature.editor.presentation.HabitEditorScreen(
                habitId = habitId,
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.HabitEditor.route) {
            val viewModel: com.habit.tracker.feature.editor.presentation.HabitEditorViewModel = koinViewModel(parameters = { parametersOf(null as Long?) })
            com.habit.tracker.feature.editor.presentation.HabitEditorScreen(
                habitId = null,
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(
            route = Screen.HabitDetail.route,
            arguments = listOf(navArgument("habitId") { type = NavType.LongType })
        ) { backStackEntry ->
            val habitId = backStackEntry.arguments?.getLong("habitId") ?: 0L
            val viewModel: HabitDetailViewModel = koinViewModel(parameters = { parametersOf(habitId) })
            com.habit.tracker.feature.detail.presentation.HabitDetailScreen(
                habitId = habitId,
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToEditor = {
                    navController.navigate("${Screen.HabitEditor.route}/$habitId")
                }
            )
        }
        
        composable(Screen.Statistics.route) {
            StatisticsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
            }
        }
    }
}
