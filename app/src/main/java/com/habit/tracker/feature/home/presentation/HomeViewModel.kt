package com.habit.tracker.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habit.tracker.core.common.DateUtils
import com.habit.tracker.core.common.StatsUtils
import com.habit.tracker.data.model.Habit
import com.habit.tracker.data.model.HabitRecord
import com.habit.tracker.data.repository.HabitRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HomeViewModel(
    private val habitRepository: HabitRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    init {
        loadHabits()
    }
    
    private fun loadHabits() {
        viewModelScope.launch {
            habitRepository.getAllHabits()
                .combine(getTodayRecords()) { habits, records ->
                    mapToUiState(habits, records)
                }
                .catch { e ->
                    _uiState.value = HomeUiState(error = e.message)
                }
                .collect { state ->
                    _uiState.value = state
                }
        }
    }
    
    private fun getTodayRecords(): Flow<List<HabitRecord>> {
        return flow {
            // 获取今日所有打卡记录
            val allRecords = mutableListOf<HabitRecord>()
            val habits = habitRepository.getAllHabits().first()
            for (habit in habits) {
                val records = habitRepository.getRecordsByHabitId(habit.id).first()
                val todayRecords = records.filter { 
                    DateUtils.isSameDay(it.date, System.currentTimeMillis()) 
                }
                allRecords.addAll(todayRecords)
            }
            emit(allRecords)
        }
    }
    
    private fun mapToUiState(habits: List<Habit>, todayRecords: List<HabitRecord>): HomeUiState {
        val todayStart = DateUtils.getStartOfDay()
        
        val habitItems = habits.map { habit ->
            val todayRecord = todayRecords.find { it.habitId == habit.id }
            val isCheckedToday = todayRecord?.status == 1
            
            // 获取该习惯的所有记录来计算进度
            val allRecords = runCatching {
                runBlocking { habitRepository.getRecordsByHabitId(habit.id).first() }
            }.getOrDefault(emptyList())
            
            val totalChecked = allRecords.count { it.status == 1 }
            val progress = if (habit.targetDays > 0) {
                (totalChecked.toFloat() / habit.targetDays).coerceIn(0f, 1f)
            } else {
                if (totalChecked > 0) 0.5f else 0f
            }
            
            val statusText = when {
                isCheckedToday -> "今日完成打卡"
                habit.targetDays > 0 -> "$totalChecked/${habit.targetDays} 天"
                else -> "已完成 $totalChecked 天"
            }
            
            HabitItem(
                id = habit.id,
                name = habit.name,
                icon = habit.icon,
                color = habit.color,
                isCheckedToday = isCheckedToday,
                statusText = statusText,
                progress = progress
            )
        }
        
        // 计算今日完成率
        val completedCount = todayRecords.count { it.status == 1 }
        val todayCompletionRate = if (habits.isNotEmpty()) {
            completedCount.toFloat() / habits.size
        } else {
            0f
        }
        
        return HomeUiState(
            habits = habitItems,
            todayCompletionRate = todayCompletionRate,
            isLoading = false
        )
    }
    
    fun onEvent(event: HomeUiEvent) {
        when (event) {
            is HomeUiEvent.CheckInHabit -> checkInHabit(event.habitId, status = 1)
            is HomeUiEvent.SkipHabit -> checkInHabit(event.habitId, status = 2)
            is HomeUiEvent.NavigateToDetail -> { /* 由 UI 处理导航 */ }
            is HomeUiEvent.NavigateToEditor -> { /* 由 UI 处理导航 */ }
            HomeUiEvent.NavigateToStatistics -> { /* 由 UI 处理导航 */ }
            HomeUiEvent.NavigateToSettings -> { /* 由 UI 处理导航 */ }
            HomeUiEvent.Refresh -> loadHabits()
        }
    }
    
    private fun checkInHabit(habitId: Long, status: Int) {
        viewModelScope.launch {
            val todayStart = DateUtils.getStartOfDay()
            val existingRecord = habitRepository.getRecordByDate(habitId, todayStart)
            
            if (existingRecord != null) {
                // 更新现有记录
                habitRepository.updateRecord(existingRecord.copy(status = status))
            } else {
                // 创建新记录
                habitRepository.insertRecord(
                    HabitRecord(
                        habitId = habitId,
                        date = todayStart,
                        status = status
                    )
                )
            }
        }
    }
}

import kotlinx.coroutines.runBlocking
