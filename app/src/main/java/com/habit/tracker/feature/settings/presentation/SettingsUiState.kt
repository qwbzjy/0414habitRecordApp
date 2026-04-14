package com.habit.tracker.feature.settings.presentation

import androidx.compose.runtime.Immutable

@Immutable
data class SettingsUiState(
    val darkMode: String = "system",
    val remindEnabled: Boolean = false,
    val remindTime: String = "08:00",
    val isLoading: Boolean = false,
    val isExporting: Boolean = false,
    val isImporting: Boolean = false,
    val showMessage: String? = null,
    val error: String? = null
)
