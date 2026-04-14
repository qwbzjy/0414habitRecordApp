package com.habit.tracker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

/**
 * 打卡记录实体类
 */
@Serializable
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
