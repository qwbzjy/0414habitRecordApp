package com.habit.tracker.core.navigation

/**
 * 应用路由
 */
sealed class Screen(val route: String) {
    object Home : Screen("home")
    object HabitEditor : Screen("habit_editor")
    object HabitDetail : Screen("habit_detail/{habitId}") {
        fun createRoute(habitId: Long) = "habit_detail/$habitId"
    }
    object Statistics : Screen("statistics")
    object Settings : Screen("settings")
}
