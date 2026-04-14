package com.habit.tracker.feature.statistics.presentation

import androidx.compose.runtime.Immutable

@Immutable
data class StatisticsUiState(
    val totalHabits: Int = 0,
    val totalChecked: Int = 0,
    val weekCompletionRate: Float = 0f,
    val monthCompletionRate: Float = 0f,
    val barChartData: List<Float> = emptyList(),
    val lineChartData: List<Float> = emptyList(),
    val selectedTimeRange: TimeRange = TimeRange.WEEK,
    val isLoading: Boolean = false,
    val error: String? = null
)
