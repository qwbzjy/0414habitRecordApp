package com.habit.tracker.feature.statistics.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.habit.tracker.core.common.DateUtils
import com.habit.tracker.core.common.StatsUtils
import com.habit.tracker.data.model.Habit
import com.habit.tracker.data.model.HabitRecord
import com.habit.tracker.data.repository.HabitRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class StatisticsViewModel(
    private val habitRepository: HabitRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(StatisticsUiState())
    val uiState: StateFlow<StatisticsUiState> = _uiState.asStateFlow()
    
    init {
        loadStatistics()
    }
    
    private fun loadStatistics() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            try {
                val habits = habitRepository.getAllHabits().first()
                val allRecords = mutableListOf<HabitRecord>()
                
                for (habit in habits) {
                    val records = habitRepository.getRecordsByHabitId(habit.id).first()
                    allRecords.addAll(records)
                }
                
                // 计算全局统计
                val totalHabits = habits.size
                val totalChecked = allRecords.count { it.status == 1 }
                
                // 计算本周数据
                val weekData = calculateWeekData(habits, allRecords)
                val weekRate = if (weekData.totalDays > 0) {
                    (weekData.checkedDays.toFloat() / weekData.totalDays) * 100
                } else 0f
                
                // 计算本月数据
                val monthData = calculateMonthData(habits, allRecords)
                val monthRate = if (monthData.totalDays > 0) {
                    (monthData.checkedDays.toFloat() / monthData.totalDays) * 100
                } else 0f
                
                _uiState.update {
                    it.copy(
                        totalHabits = totalHabits,
                        totalChecked = totalChecked,
                        weekCompletionRate = weekRate,
                        monthCompletionRate = monthRate,
                        barChartData = weekData.dailyRates,
                        lineChartData = calculateMonthlyTrend(habits, allRecords),
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }
    
    private fun calculateWeekData(habits: List<Habit>, records: List<HabitRecord>): WeekData {
        val now = System.currentTimeMillis()
        val dayOfWeek = DateUtils.getDayOfWeek(now)
        val startOfWeek = now - (dayOfWeek - 1) * 24 * 60 * 60 * 1000L
        
        val weekRecords = records.filter { it.date >= startOfWeek }
        val checkedDays = weekRecords.count { it.status == 1 }
        val totalDays = habits.size * dayOfWeek
        
        val dailyRates = mutableListOf<Float>()
        for (day in 1..dayOfWeek) {
            val dayStart = startOfWeek + (day - 1) * 24 * 60 * 60 * 1000L
            val dayEnd = dayStart + 24 * 60 * 60 * 1000L
            val dayRecords = records.filter { it.date >= dayStart && it.date < dayEnd }
            val dayChecked = dayRecords.count { it.status == 1 }
            val rate = if (habits.isNotEmpty()) {
                (dayChecked.toFloat() / habits.size) * 100
            } else 0f
            dailyRates.add(rate)
        }
        
        return WeekData(
            totalDays = totalDays,
            checkedDays = checkedDays,
            dailyRates = dailyRates
        )
    }
    
    private fun calculateMonthData(habits: List<Habit>, records: List<HabitRecord>): MonthData {
        val calendar = java.util.Calendar.getInstance()
        val dayOfMonth = calendar.get(java.util.Calendar.DAY_OF_MONTH)
        
        val startOfMonth = DateUtils.parseDate(
            "${calendar.get(java.util.Calendar.YEAR)}-${(calendar.get(java.util.Calendar.MONTH) + 1).toString().padStart(2, '0')}-01"
        )
        
        val monthRecords = records.filter { it.date >= startOfMonth }
        val checkedDays = monthRecords.count { it.status == 1 }
        val totalDays = habits.size * dayOfMonth
        
        return MonthData(
            totalDays = totalDays,
            checkedDays = checkedDays
        )
    }
    
    private fun calculateMonthlyTrend(habits: List<Habit>, records: List<HabitRecord>): List<Float> {
        val calendar = java.util.Calendar.getInstance()
        val trend = mutableListOf<Float>()
        
        // 过去6个月
        for (i in 5 downTo 0) {
            val monthCalendar = calendar.clone() as java.util.Calendar
            monthCalendar.add(java.util.Calendar.MONTH, -i)
            
            val year = monthCalendar.get(java.util.Calendar.YEAR)
            val month = monthCalendar.get(java.util.Calendar.MONTH) + 1
            val daysInMonth = DateUtils.getDaysInMonth(year, month)
            
            val startOfMonth = DateUtils.parseDate("$year-${month.toString().padStart(2, '0')}-01")
            val endOfMonth = startOfMonth + (daysInMonth - 1) * 24 * 60 * 60 * 1000L
            
            val monthRecords = records.filter { it.date >= startOfMonth && it.date <= endOfMonth }
            val checkedDays = monthRecords.count { it.status == 1 }
            val rate = if (habits.isNotEmpty()) {
                (checkedDays.toFloat() / (habits.size * daysInMonth)) * 100
            } else 0f
            
            trend.add(rate)
        }
        
        return trend
    }
    
    fun onTimeRangeChange(range: TimeRange) {
        _uiState.update { it.copy(selectedTimeRange = range) }
        // 根据选择的时间范围重新加载数据
        loadStatistics()
    }
}

data class WeekData(
    val totalDays: Int,
    val checkedDays: Int,
    val dailyRates: List<Float>
)

data class MonthData(
    val totalDays: Int,
    val checkedDays: Int
)

enum class TimeRange {
    WEEK, MONTH, YEAR
}
