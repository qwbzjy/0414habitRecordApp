package com.habit.tracker.core.common

import com.habit.tracker.data.model.HabitRecord

/**
 * 统计工具类
 */
object StatsUtils {
    
    /**
     * 计算连续打卡天数
     */
    fun calculateStreak(records: List<HabitRecord>): Int {
        if (records.isEmpty()) return 0
        
        val sortedRecords = records
            .filter { it.status == 1 } // 只统计已打卡的记录
            .sortedByDescending { it.date }
        
        if (sortedRecords.isEmpty()) return 0
        
        var streak = 1
        var previousDate = DateUtils.getStartOfDay(sortedRecords[0].date)
        
        for (i in 1 until sortedRecords.size) {
            val currentDate = DateUtils.getStartOfDay(sortedRecords[i].date)
            val diffDays = (previousDate - currentDate) / (24 * 60 * 60 * 1000)
            
            if (diffDays == 1L) {
                streak++
                previousDate = currentDate
            } else if (diffDays > 1L) {
                break
            }
        }
        
        return streak
    }
    
    /**
     * 计算最长连续打卡天数
     */
    fun calculateLongestStreak(records: List<HabitRecord>): Int {
        val sortedRecords = records
            .filter { it.status == 1 }
            .sortedBy { it.date }
        
        if (sortedRecords.isEmpty()) return 0
        
        var maxStreak = 1
        var currentStreak = 1
        
        for (i in 1 until sortedRecords.size) {
            val currentDate = DateUtils.getStartOfDay(sortedRecords[i].date)
            val previousDate = DateUtils.getStartOfDay(sortedRecords[i - 1].date)
            val diffDays = (currentDate - previousDate) / (24 * 60 * 60 * 1000)
            
            if (diffDays == 1L) {
                currentStreak++
                maxStreak = maxOf(maxStreak, currentStreak)
            } else if (diffDays > 1L) {
                currentStreak = 1
            }
        }
        
        return maxStreak
    }
    
    /**
     * 计算完成率
     */
    fun calculateCompletionRate(totalDays: Int, checkedDays: Int): Double {
        if (totalDays == 0) return 0.0
        return (checkedDays.toDouble() / totalDays) * 100
    }
    
    /**
     * 计算本周完成率
     */
    fun calculateWeekCompletionRate(records: List<HabitRecord>): Double {
        val now = System.currentTimeMillis()
        val startOfWeek = DateUtils.getStartOfDay(now) - (DateUtils.getDayOfWeek(now) - 1) * 24 * 60 * 60 * 1000L
        
        val weekRecords = records.filter { it.date >= startOfWeek }
        val checkedCount = weekRecords.count { it.status == 1 }
        
        return calculateCompletionRate(DateUtils.getDayOfWeek(now), checkedCount)
    }
    
    /**
     * 计算本月完成率
     */
    fun calculateMonthCompletionRate(records: List<HabitRecord>): Double {
        val calendar = java.util.Calendar.getInstance()
        val year = calendar.get(java.util.Calendar.YEAR)
        val month = calendar.get(java.util.Calendar.MONTH) + 1
        val dayOfMonth = calendar.get(java.util.Calendar.DAY_OF_MONTH)
        
        val startOfMonth = DateUtils.parseDate("$year-${month.toString().padStart(2, '0')}-01")
        val monthRecords = records.filter { it.date >= startOfMonth }
        val checkedCount = monthRecords.count { it.status == 1 }
        
        return calculateCompletionRate(dayOfMonth, checkedCount)
    }
}
