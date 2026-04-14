package com.habit.tracker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * 习惯实体类
 */
@Serializable
@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val icon: Int,
    val color: String,
    val repeatType: String,
    val repeatDays: List<Int> = emptyList(),
    val remindEnabled: Boolean = false,
    val remindTime: String = "08:00",
    val createTime: Long = System.currentTimeMillis(),
    val targetDays: Int = 0,
    val rewardName: String = "", // 物质奖励名称
    val rewardDescription: String = "" // 奖励描述
)

/**
 * Room 类型转换器
 */
class Converters {
    @TypeConverter
    fun fromRepeatDaysList(value: List<Int>): String {
        return Json.encodeToString(value)
    }

    @TypeConverter
    fun toRepeatDaysList(value: String): List<Int> {
        return try {
            Json.decodeFromString(value)
        } catch (e: Exception) {
            emptyList()
        }
    }
}
