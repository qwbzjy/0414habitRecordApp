package com.habit.tracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.habit.tracker.data.model.Converters
import com.habit.tracker.data.model.Habit
import com.habit.tracker.data.model.HabitRecord

/**
 * Room 数据库
 */
@Database(
    entities = [Habit::class, HabitRecord::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class HabitDatabase : RoomDatabase() {
    
    abstract fun habitDao(): HabitDao
    abstract fun habitRecordDao(): HabitRecordDao
    
    companion object {
        private const val DATABASE_NAME = "habit_database"
        
        @Volatile
        private var INSTANCE: HabitDatabase? = null
        
        fun getInstance(context: Context): HabitDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    HabitDatabase::class.java,
                    DATABASE_NAME
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
