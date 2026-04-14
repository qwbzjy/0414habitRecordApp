package com.habit.tracker.feature.home.presentation

/**
 * 首页 UI 事件
 */
sealed class HomeUiEvent {
    data class CheckInHabit(val habitId: Long) : HomeUiEvent()
    data class SkipHabit(val habitId: Long) : HomeUiEvent()
    data class UndoCheckIn(val habitId: Long) : HomeUiEvent()
    data class NavigateToDetail(val habitId: Long) : HomeUiEvent()
    data class NavigateToEditor(val habitId: Long?) : HomeUiEvent()
    object NavigateToStatistics : HomeUiEvent()
    object NavigateToSettings : HomeUiEvent()
    object Refresh : HomeUiEvent()
}
