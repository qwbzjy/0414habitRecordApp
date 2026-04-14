package com.habit.tracker.feature.editor.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habit.tracker.data.model.Habit
import com.habit.tracker.data.repository.HabitRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HabitEditorViewModel(
    private val habitRepository: HabitRepository,
    private val habitId: Long?
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HabitEditorUiState(habitId = habitId))
    val uiState: StateFlow<HabitEditorUiState> = _uiState.asStateFlow()
    
    init {
        if (habitId != null) {
            loadHabit()
        }
    }
    
    private fun loadHabit() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val habit = habitRepository.getHabitById(habitId!!)
                if (habit != null) {
                    _uiState.update {
                        it.copy(
                            name = habit.name,
                            selectedIcon = habit.icon,
                            selectedColor = habit.color,
                            repeatType = habit.repeatType,
                            repeatDays = habit.repeatDays,
                            remindEnabled = habit.remindEnabled,
                            remindTime = habit.remindTime,
                            targetDays = if (habit.targetDays > 0) habit.targetDays.toString() else "",
                            rewardName = habit.rewardName,
                            rewardDescription = habit.rewardDescription,
                            isLoading = false
                        )
                    }
                } else {
                    _uiState.update { it.copy(isLoading = false, error = "习惯不存在") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }
    
    fun onNameChange(name: String) {
        _uiState.update { it.copy(name = name) }
    }
    
    fun onIconSelect(icon: Int) {
        _uiState.update { it.copy(selectedIcon = icon) }
    }
    
    fun onColorSelect(color: String) {
        _uiState.update { it.copy(selectedColor = color) }
    }
    
    fun onRepeatTypeChange(type: String) {
        _uiState.update { it.copy(repeatType = type) }
    }
    
    fun onRepeatDaysChange(days: List<Int>) {
        _uiState.update { it.copy(repeatDays = days) }
    }
    
    fun onRemindEnabledChange(enabled: Boolean) {
        _uiState.update { it.copy(remindEnabled = enabled) }
    }
    
    fun onRemindTimeChange(time: String) {
        _uiState.update { it.copy(remindTime = time) }
    }
    
    fun onTargetDaysChange(days: String) {
        _uiState.update { it.copy(targetDays = days) }
    }

    fun onRewardNameChange(name: String) {
        _uiState.update { it.copy(rewardName = name) }
    }

    fun onRewardDescriptionChange(description: String) {
        _uiState.update { it.copy(rewardDescription = description) }
    }
    
    fun saveHabit() {
        viewModelScope.launch {
            val state = _uiState.value
            
            if (state.name.isBlank()) {
                _uiState.update { it.copy(error = "请输入习惯名称") }
                return@launch
            }
            
            try {
                val habit = Habit(
                    id = state.habitId ?: 0,
                    name = state.name,
                    icon = state.selectedIcon,
                    color = state.selectedColor,
                    repeatType = state.repeatType,
                    repeatDays = state.repeatDays,
                    remindEnabled = state.remindEnabled,
                    remindTime = state.remindTime,
                    targetDays = state.targetDays.toIntOrNull() ?: 0,
                    rewardName = state.rewardName,
                    rewardDescription = state.rewardDescription
                )
                
                if (state.habitId != null) {
                    habitRepository.updateHabit(habit)
                } else {
                    habitRepository.insertHabit(habit)
                }
                
                _uiState.update { it.copy(isSaved = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }
    
    fun deleteHabit() {
        viewModelScope.launch {
            val state = _uiState.value
            if (state.habitId != null) {
                try {
                    val habit = habitRepository.getHabitById(state.habitId)
                    if (habit != null) {
                        habitRepository.deleteHabit(habit)
                        _uiState.update { it.copy(isSaved = true) }
                    }
                } catch (e: Exception) {
                    _uiState.update { it.copy(error = e.message) }
                }
            }
        }
    }
    
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
