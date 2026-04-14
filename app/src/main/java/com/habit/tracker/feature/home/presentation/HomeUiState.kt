package com.habit.tracker.feature.home.presentation

import androidx.compose.runtime.Immutable

/**
 * 首页 UI 状态
 */
@Immutable
data class HomeUiState(
    val habits: List<HabitItem> = emptyList(),
    val todayCompletionRate: Float = 0f,
    val isLoading: Boolean = false,
    val error: String? = null
)

/**
 * 习惯项
 */
@Immutable
data class HabitItem(
    val id: Long,
    val name: String,
    val icon: Int,
    val color: String,
    val isCheckedToday: Boolean,
    val statusText: String,
    val progress: Float, // 0-1 之间的进度
    val isCompleted: Boolean = false // 是否已完成周期
)
