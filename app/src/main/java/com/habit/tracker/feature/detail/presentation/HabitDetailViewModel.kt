package com.habit.tracker.feature.detail.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habit.tracker.core.common.DateUtils
import com.habit.tracker.core.common.StatsUtils
import com.habit.tracker.data.model.Habit
import com.habit.tracker.data.model.HabitRecord
import com.habit.tracker.data.repository.HabitRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HabitDetailViewModel(
    private val habitId: Long,
    private val habitRepository: HabitRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HabitDetailUiState(habitId = habitId))
    val uiState: StateFlow<HabitDetailUiState> = _uiState.asStateFlow()
    
    init {
        loadHabitAndRecords()
    }
    
    private fun loadHabitAndRecords() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                // 加载习惯信息
                val habit = habitRepository.getHabitById(habitId)
                
                // 加载打卡记录
                val records = habitRepository.getRecordsByHabitId(habitId).first()
                
                // 计算统计数据
                val totalChecked = records.count { it.status == 1 }
                val streak = StatsUtils.calculateStreak(records)
                val longestStreak = StatsUtils.calculateLongestStreak(records)
                
                // 获取日历数据
                val calendarData = generateCalendarData(records)
                
                _uiState.update {
                    it.copy(
                        habit = habit,
                        records = records,
                        totalChecked = totalChecked,
                        currentStreak = streak,
                        longestStreak = longestStreak,
                        calendarData = calendarData,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }
    
    private fun generateCalendarData(records: List<HabitRecord>): List<CalendarDay> {
        val calendar = java.util.Calendar.getInstance()
        val year = calendar.get(java.util.Calendar.YEAR)
        val month = calendar.get(java.util.Calendar.MONTH) + 1
        
        val daysInMonth = DateUtils.getDaysInMonth(year, month)
        val firstDayOfWeek = DateUtils.getFirstDayOfMonth(year, month)
        
        val days = mutableListOf<CalendarDay>()
        
        // 添加空白填充（月初）
        for (i in 0 until firstDayOfWeek - 1) {
            days.add(CalendarDay(day = 0, isToday = false, status = 0))
        }
        
        // 添加日期
        val today = DateUtils.getStartOfDay()
        for (day in 1..daysInMonth) {
            val dateMillis = DateUtils.parseDate("$year-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}")
            val record = records.find { DateUtils.isSameDay(it.date, dateMillis) }
            val status = record?.status ?: 0
            val isToday = DateUtils.isSameDay(dateMillis, today)
            
            days.add(
                CalendarDay(
                    day = day,
                    isToday = isToday,
                    status = status
                )
            )
        }
        
        return days
    }
    
    fun checkIn() {
        viewModelScope.launch {
            val todayStart = DateUtils.getStartOfDay()
            val existingRecord = habitRepository.getRecordByDate(habitId, todayStart)
            
            if (existingRecord != null) {
                habitRepository.updateRecord(existingRecord.copy(status = 1))
            } else {
                habitRepository.insertRecord(
                    HabitRecord(
                        habitId = habitId,
                        date = todayStart,
                        status = 1
                    )
                )
            }
            
            loadHabitAndRecords()
        }
    }
    
    fun skip() {
        viewModelScope.launch {
            val todayStart = DateUtils.getStartOfDay()
            val existingRecord = habitRepository.getRecordByDate(habitId, todayStart)
            
            if (existingRecord != null) {
                habitRepository.updateRecord(existingRecord.copy(status = 2))
            } else {
                habitRepository.insertRecord(
                    HabitRecord(
                        habitId = habitId,
                        date = todayStart,
                        status = 2
                    )
                )
            }
            
            loadHabitAndRecords()
        }
    }
    
    fun onMonthChange(delta: Int) {
        // TODO: 实现月份切换
    }
}

data class CalendarDay(
    val day: Int,
    val isToday: Boolean,
    val status: Int // 0=未打卡，1=已打卡，2=已跳过
)
