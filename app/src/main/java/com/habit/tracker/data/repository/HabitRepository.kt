package com.habit.tracker.data.repository

import com.habit.tracker.data.local.HabitDao
import com.habit.tracker.data.local.HabitRecordDao
import com.habit.tracker.data.model.Habit
import com.habit.tracker.data.model.HabitRecord
import kotlinx.coroutines.flow.Flow

class HabitRepositoryImpl(
    private val habitDao: HabitDao,
    private val recordDao: HabitRecordDao
) : HabitRepository {
    
    override fun getAllHabits(): Flow<List<Habit>> {
        return habitDao.getAllHabits()
    }
    
    override suspend fun getHabitById(habitId: Long): Habit? {
        return habitDao.getHabitById(habitId)
    }
    
    override suspend fun insertHabit(habit: Habit): Long {
        return habitDao.insertHabit(habit)
    }
    
    override suspend fun updateHabit(habit: Habit) {
        habitDao.updateHabit(habit)
    }
    
    override suspend fun deleteHabit(habit: Habit) {
        habitDao.deleteHabit(habit)
        recordDao.deleteRecordsByHabitId(habit.id)
    }
    
    override suspend fun deleteAllHabits() {
        habitDao.deleteAllHabits()
        recordDao.deleteAllRecords()
    }
    
    override fun getRecordsByHabitId(habitId: Long): Flow<List<HabitRecord>> {
        return recordDao.getRecordsByHabitId(habitId)
    }
    
    override suspend fun getRecordByDate(habitId: Long, date: Long): HabitRecord? {
        return recordDao.getRecordByDate(habitId, date)
    }
    
    override suspend fun getRecentRecords(habitId: Long, limit: Int): List<HabitRecord> {
        return recordDao.getRecentRecords(habitId, limit)
    }
    
    override suspend fun insertRecord(record: HabitRecord): Long {
        return recordDao.insertRecord(record)
    }
    
    override suspend fun updateRecord(record: HabitRecord) {
        recordDao.updateRecord(record)
    }
    
    override suspend fun deleteRecord(record: HabitRecord) {
        recordDao.deleteRecord(record)
    }
    
    override suspend fun getTotalCheckedCount(habitId: Long): Int {
        return recordDao.getTotalCheckedCount(habitId)
    }

    override suspend fun getCheckedRecords(habitId: Long): List<HabitRecord> {
        return recordDao.getCheckedRecords(habitId)
    }

    override suspend fun getAllHabitsSync(): List<Habit> {
        return habitDao.getAllHabitsSync()
    }

    override suspend fun getAllRecordsSync(): List<HabitRecord> {
        return recordDao.getAllRecordsSync()
    }

    override suspend fun insertHabits(habits: List<Habit>): List<Long> {
        return habitDao.insertHabits(habits)
    }

    override suspend fun insertRecords(records: List<HabitRecord>): List<Long> {
        return recordDao.insertRecords(records)
    }
}

interface HabitRepository {
    fun getAllHabits(): Flow<List<Habit>>
    suspend fun getHabitById(habitId: Long): Habit?
    suspend fun insertHabit(habit: Habit): Long
    suspend fun updateHabit(habit: Habit)
    suspend fun deleteHabit(habit: Habit)
    suspend fun deleteAllHabits()

    fun getRecordsByHabitId(habitId: Long): Flow<List<HabitRecord>>
    suspend fun getRecordByDate(habitId: Long, date: Long): HabitRecord?
    suspend fun getRecentRecords(habitId: Long, limit: Int): List<HabitRecord>
    suspend fun insertRecord(record: HabitRecord): Long
    suspend fun updateRecord(record: HabitRecord)
    suspend fun deleteRecord(record: HabitRecord)
    suspend fun getTotalCheckedCount(habitId: Long): Int
    suspend fun getCheckedRecords(habitId: Long): List<HabitRecord>
    
    // 批量操作（用于导入导出）
    suspend fun getAllHabitsSync(): List<Habit>
    suspend fun getAllRecordsSync(): List<HabitRecord>
    suspend fun insertHabits(habits: List<Habit>): List<Long>
    suspend fun insertRecords(records: List<HabitRecord>): List<Long>
}
