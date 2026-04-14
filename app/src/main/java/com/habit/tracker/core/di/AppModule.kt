package com.habit.tracker.core.di

import android.content.Context
import com.habit.tracker.data.local.HabitDatabase
import com.habit.tracker.data.repository.HabitRepository
import com.habit.tracker.data.repository.HabitRepositoryImpl
import com.habit.tracker.datastore.SettingsRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

/**
 * 数据层模块
 */
val dataModule = module {
    single { HabitDatabase.getInstance(androidContext()) }
    single { get<HabitDatabase>().habitDao() }
    single { get<HabitDatabase>().habitRecordDao() }
    
    single<HabitRepository> { 
        HabitRepositoryImpl(
            habitDao = get(),
            recordDao = get()
        ) 
    }
    
    single { SettingsRepository(androidContext()) }
}
