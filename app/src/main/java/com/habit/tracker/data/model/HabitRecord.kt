package com.habit.tracker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * 打卡记录实体类
 */
@Entity(tableName = "habit_records")
data class HabitRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val habitId: Long,
    val date: Long,
    val status: Int, // 0=未打卡，1=已打卡，2=已跳过
    val note: String = "",
    val createTime: Long = System.currentTimeMillis()
)
