package com.habit.tracker.feature.editor.presentation

import androidx.compose.runtime.Immutable

/**
 * 习惯编辑页 UI 状态
 */
@Immutable
data class HabitEditorUiState(
    val habitId: Long? = null,
    val name: String = "",
    val selectedIcon: Int = 1,
    val selectedColor: String = "4CAF50",
    val repeatType: String = "每天",
    val repeatDays: List<Int> = listOf(1, 2, 3, 4, 5, 6, 7),
    val remindEnabled: Boolean = false,
    val remindTime: String = "08:00",
    val targetDays: String = "",
    val rewardName: String = "",
    val rewardDescription: String = "",
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)
