package com.habit.tracker.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habit.tracker.core.common.DateUtils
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
                .flatMapLatest { habits ->
                    // 为每个习惯获取今日记录
                    combine(
                        habits.map { habit ->
                            habitRepository.getRecordsByHabitId(habit.id).map { records ->
                                habit to records
                            }
                        }
                    ) { habitRecords ->
                        habits to habitRecords.toList()
                    }
                }
                .map { (habits, habitRecords) ->
                    val todayRecords = habitRecords.flatMap { it.second }
                        .filter { DateUtils.isSameDay(it.date, System.currentTimeMillis()) }
                    mapToUiState(habits, todayRecords, habitRecords)
                }
                .catch { e ->
                    _uiState.value = HomeUiState(error = e.message)
                }
                .collect { state ->
                    _uiState.value = state
                }
        }
    }
    
    private fun mapToUiState(
        habits: List<Habit>,
        todayRecords: List<HabitRecord>,
        allHabitRecords: List<Pair<Habit, List<HabitRecord>>>
    ): HomeUiState {
        val habitItems = habits.map { habit ->
            val todayRecord = todayRecords.find { it.habitId == habit.id }
            val isCheckedToday = todayRecord?.status == 1

            val habitRecords = allHabitRecords.find { it.first.id == habit.id }?.second ?: emptyList()
            val totalChecked = habitRecords.count { it.status == 1 }

            // 判断是否已完成周期
            val isCompleted = habit.targetDays > 0 && totalChecked >= habit.targetDays

            val progress = if (habit.targetDays > 0) {
                (totalChecked.toFloat() / habit.targetDays).coerceIn(0f, 1f)
            } else {
                if (totalChecked > 0) 0.5f else 0f
            }

            val statusText = when {
                isCompleted -> "🎉 已完成周期"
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
                progress = progress,
                isCompleted = isCompleted
            )
        }
        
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
            is HomeUiEvent.UndoCheckIn -> undoCheckIn(event.habitId)
            HomeUiEvent.Refresh -> loadHabits()
            else -> { /* 导航事件由 UI 处理 */ }
        }
    }

    private fun checkInHabit(habitId: Long, status: Int) {
        viewModelScope.launch {
            val todayStart = DateUtils.getStartOfDay()
            val existingRecord = habitRepository.getRecordByDate(habitId, todayStart)

            if (existingRecord != null) {
                habitRepository.updateRecord(existingRecord.copy(status = status))
            } else {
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

    private fun undoCheckIn(habitId: Long) {
        viewModelScope.launch {
            val todayStart = DateUtils.getStartOfDay()
            val existingRecord = habitRepository.getRecordByDate(habitId, todayStart)

            // 如果今天有记录且状态是已打卡或已跳过，则删除该记录
            if (existingRecord != null && (existingRecord.status == 1 || existingRecord.status == 2)) {
                habitRepository.deleteRecord(existingRecord)
            }
        }
    }
}
