package com.habit.tracker.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.habit.tracker.feature.home.presentation.HomeScreen
import com.habit.tracker.feature.settings.presentation.SettingsScreen
import com.habit.tracker.feature.statistics.presentation.StatisticsScreen

@Composable
fun AppNavigation(
    navController: NavHostController,
    startDestination: String = Screen.Home.route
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
            com.habit.tracker.feature.editor.presentation.HabitEditorScreen(
                habitId = habitId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.HabitEditor.route) {
            com.habit.tracker.feature.editor.presentation.HabitEditorScreen(
                habitId = null,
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
            com.habit.tracker.feature.detail.presentation.HabitDetailScreen(
                habitId = habitId,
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
