package com.habit.tracker.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habit.tracker.data.repository.HabitRepository
import com.habit.tracker.datastore.AppSettings
import com.habit.tracker.datastore.SettingsRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val habitRepository: HabitRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()
    
    init {
        loadSettings()
    }
    
    private fun loadSettings() {
        viewModelScope.launch {
            settingsRepository.settingsFlow
                .catch { e ->
                    _uiState.update { it.copy(error = e.message) }
                }
                .collect { settings ->
                    _uiState.update {
                        it.copy(
                            darkMode = settings.darkMode,
                            remindEnabled = settings.globalRemindEnabled,
                            remindTime = settings.defaultRemindTime,
                            isLoading = false
                        )
                    }
                }
        }
    }
    
    fun onDarkModeChange(enabled: Boolean) {
        viewModelScope.launch {
            val mode = if (enabled) "dark" else "light"
            settingsRepository.updateDarkMode(mode)
        }
    }
    
    fun onRemindEnabledChange(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateGlobalRemindEnabled(enabled)
        }
    }
    
    fun onRemindTimeChange(time: String) {
        viewModelScope.launch {
            settingsRepository.updateDefaultRemindTime(time)
        }
    }
    
    fun exportData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true) }
            try {
                // TODO: 实现数据导出逻辑
                _uiState.update { 
                    it.copy(
                        isExporting = false,
                        showMessage = "导出成功"
                    ) 
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isExporting = false,
                        error = e.message
                    ) 
                }
            }
        }
    }
    
    fun importData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isImporting = true) }
            try {
                // TODO: 实现数据导入逻辑
                _uiState.update { 
                    it.copy(
                        isImporting = false,
                        showMessage = "导入成功"
                    ) 
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isImporting = false,
                        error = e.message
                    ) 
                }
            }
        }
    }
    
    fun clearData() {
        viewModelScope.launch {
            try {
                habitRepository.deleteAllHabits()
                _uiState.update { it.copy(showMessage = "数据已清空") }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }
    
    fun clearMessage() {
        _uiState.update { it.copy(showMessage = null) }
    }
    
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
