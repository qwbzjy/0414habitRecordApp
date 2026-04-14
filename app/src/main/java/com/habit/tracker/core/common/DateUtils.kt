package com.habit.tracker.core.common

import java.text.SimpleDateFormat
import java.util.*

/**
 * 日期工具类
 */
object DateUtils {
    
    private const val DATE_FORMAT = "yyyy-MM-dd"
    private const val TIME_FORMAT = "HH:mm"
    private const val DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss"
    
    /**
     * 获取当天的开始时间戳（00:00:00）
     */
    fun getStartOfDay(timestamp: Long = System.currentTimeMillis()): Long {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
    
    /**
     * 获取指定日期是星期几（1-7，1=周一）
     */
    fun getDayOfWeek(timestamp: Long = System.currentTimeMillis()): Int {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        // Calendar.SUNDAY = 1, 转换为 7
        return if (dayOfWeek == Calendar.SUNDAY) 7 else dayOfWeek - 1
    }
    
    /**
     * 格式化日期
     */
    fun formatDate(timestamp: Long, pattern: String = DATE_FORMAT): String {
        val sdf = SimpleDateFormat(pattern, Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
    
    /**
     * 解析日期字符串
     */
    fun parseDate(dateString: String, pattern: String = DATE_FORMAT): Long {
        val sdf = SimpleDateFormat(pattern, Locale.getDefault())
        return sdf.parse(dateString)?.time ?: System.currentTimeMillis()
    }
    
    /**
     * 判断两个时间戳是否是同一天
     */
    fun isSameDay(timestamp1: Long, timestamp2: Long): Boolean {
        return getStartOfDay(timestamp1) == getStartOfDay(timestamp2)
    }
    
    /**
     * 获取两个日期之间的所有日期
     */
    fun getDaysBetween(startDate: Long, endDate: Long): List<Long> {
        val days = mutableListOf<Long>()
        var current = getStartOfDay(startDate)
        val end = getStartOfDay(endDate)
        
        while (current <= end) {
            days.add(current)
            current += 24 * 60 * 60 * 1000
        }
        
        return days
    }
    
    /**
     * 获取月份的天数
     */
    fun getDaysInMonth(year: Int, month: Int): Int {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.YEAR, year)
        calendar.set(Calendar.MONTH, month - 1)
        return calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    }
    
    /**
     * 获取月份第一天是星期几
     */
    fun getFirstDayOfMonth(year: Int, month: Int): Int {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.YEAR, year)
        calendar.set(Calendar.MONTH, month - 1)
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        return if (dayOfWeek == Calendar.SUNDAY) 7 else dayOfWeek - 1
    }
}
