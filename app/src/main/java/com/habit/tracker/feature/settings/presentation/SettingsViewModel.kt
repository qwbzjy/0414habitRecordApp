package com.habit.tracker.feature.settings.presentation

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.habit.tracker.core.common.DataBackupManager
import com.habit.tracker.data.repository.HabitRepository
import com.habit.tracker.datastore.SettingsRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SettingsViewModel(
    application: Application,
    private val habitRepository: HabitRepository,
    private val settingsRepository: SettingsRepository,
    private val dataBackupManager: DataBackupManager
) : AndroidViewModel(application) {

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

    fun exportData(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true, error = null, showMessage = null) }
            try {
                // 获取所有数据
                val habits = habitRepository.getAllHabitsSync()
                val records = habitRepository.getAllRecordsSync()

                // 导出数据
                dataBackupManager.exportData(habits, records, uri)
                    .onSuccess {
                        _uiState.update {
                            it.copy(
                                isExporting = false,
                                showMessage = "数据导出成功"
                            )
                        }
                    }
                    .onFailure { e ->
                        _uiState.update {
                            it.copy(
                                isExporting = false,
                                error = "导出失败: ${e.message}"
                            )
                        }
                    }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isExporting = false,
                        error = "导出失败: ${e.message}"
                    )
                }
            }
        }
    }

    fun importData(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isImporting = true, error = null, showMessage = null) }
            try {
                // 导入数据
                dataBackupManager.importData(uri)
                    .onSuccess { exportData ->
                        // 恢复到数据库
                        val habitIdMap = mutableMapOf<Long, Long>() // 旧ID -> 新ID

                        // 插入习惯（重置ID）
                        val habitsToInsert = exportData.habits.map { habit ->
                            habit.copy(id = 0) // 重置ID，让数据库自动生成
                        }
                        val newHabitIds = habitRepository.insertHabits(habitsToInsert)

                        // 建立旧ID到新ID的映射
                        exportData.habits.forEachIndexed { index, oldHabit ->
                            habitIdMap[oldHabit.id] = newHabitIds[index]
                        }

                        // 插入打卡记录（更新habitId）
                        val recordsToInsert = exportData.records.map { record ->
                            val newHabitId = habitIdMap[record.habitId] ?: record.habitId
                            record.copy(id = 0, habitId = newHabitId) // 重置ID
                        }
                        habitRepository.insertRecords(recordsToInsert)

                        _uiState.update {
                            it.copy(
                                isImporting = false,
                                showMessage = "数据导入成功: 已导入 ${exportData.habits.size} 个习惯，${exportData.records.size} 条记录"
                            )
                        }
                    }
                    .onFailure { e ->
                        _uiState.update {
                            it.copy(
                                isImporting = false,
                                error = "导入失败: ${e.message}"
                            )
                        }
                    }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isImporting = false,
                        error = "导入失败: ${e.message}"
                    )
                }
            }
        }
    }

    fun clearData() {
        viewModelScope.launch {
            try {
                // 先删除所有打卡记录
                habitRepository.deleteAllHabits()

                _uiState.update {
                    it.copy(
                        showMessage = "数据已清空"
                    )
                }
                
                // 触发首页刷新
                // 由于使用了 Flow，清空数据库后会自动触发 UI 更新
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = "清空数据失败: ${e.message}")
                }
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
