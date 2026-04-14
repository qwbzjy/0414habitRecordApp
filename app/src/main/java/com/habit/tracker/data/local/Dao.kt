package com.habit.tracker.data.local

import androidx.room.*
import com.habit.tracker.data.model.Habit
import com.habit.tracker.data.model.HabitRecord
import kotlinx.coroutines.flow.Flow

/**
 * 习惯 DAO
 */
@Dao
interface HabitDao {
    
    @Query("SELECT * FROM habits ORDER BY createTime DESC")
    fun getAllHabits(): Flow<List<Habit>>
    
    @Query("SELECT * FROM habits WHERE id = :habitId")
    suspend fun getHabitById(habitId: Long): Habit?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: Habit): Long
    
    @Update
    suspend fun updateHabit(habit: Habit)
    
    @Delete
    suspend fun deleteHabit(habit: Habit)
    
    @Query("DELETE FROM habits")
    suspend fun deleteAllHabits()

    @Query("SELECT * FROM habits ORDER BY createTime DESC")
    suspend fun getAllHabitsSync(): List<Habit>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabits(habits: List<Habit>): List<Long>
}

/**
 * 打卡记录 DAO
 */
@Dao
interface HabitRecordDao {
    
    @Query("SELECT * FROM habit_records WHERE habitId = :habitId ORDER BY date DESC")
    fun getRecordsByHabitId(habitId: Long): Flow<List<HabitRecord>>
    
    @Query("SELECT * FROM habit_records WHERE habitId = :habitId AND date = :date")
    suspend fun getRecordByDate(habitId: Long, date: Long): HabitRecord?
    
    @Query("SELECT * FROM habit_records WHERE habitId = :habitId ORDER BY date DESC LIMIT :limit")
    suspend fun getRecentRecords(habitId: Long, limit: Int): List<HabitRecord>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: HabitRecord): Long
    
    @Update
    suspend fun updateRecord(record: HabitRecord)
    
    @Delete
    suspend fun deleteRecord(record: HabitRecord)
    
    @Query("DELETE FROM habit_records WHERE habitId = :habitId")
    suspend fun deleteRecordsByHabitId(habitId: Long)
    
    @Query("DELETE FROM habit_records")
    suspend fun deleteAllRecords()
    
    @Query("SELECT COUNT(*) FROM habit_records WHERE habitId = :habitId AND status = 1")
    suspend fun getTotalCheckedCount(habitId: Long): Int
    
    @Query("SELECT * FROM habit_records WHERE habitId = :habitId AND status = 1 ORDER BY date DESC")
    suspend fun getCheckedRecords(habitId: Long): List<HabitRecord>

    @Query("SELECT * FROM habit_records ORDER BY date DESC")
    suspend fun getAllRecordsSync(): List<HabitRecord>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecords(records: List<HabitRecord>): List<Long>
}
