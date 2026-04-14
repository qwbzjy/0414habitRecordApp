package com.habit.tracker.feature.detail.presentation

import androidx.compose.runtime.Immutable
import com.habit.tracker.data.model.Habit
import com.habit.tracker.data.model.HabitRecord

@Immutable
data class HabitDetailUiState(
    val habitId: Long,
    val habit: Habit? = null,
    val records: List<HabitRecord> = emptyList(),
    val recordsByMonth: Map<String, List<HabitRecord>> = emptyMap(),
    val totalChecked: Int = 0,
    val totalSkipped: Int = 0,
    val monthChecked: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val calendarData: List<CalendarDay> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedYear: Int = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR),
    val selectedMonth: Int = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH) + 1
)
