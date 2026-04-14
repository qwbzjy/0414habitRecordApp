package com.habit.tracker.core.di

import android.content.Context
import com.habit.tracker.core.common.DataBackupManager
import com.habit.tracker.data.local.HabitDatabase
import com.habit.tracker.data.repository.HabitRepository
import com.habit.tracker.data.repository.HabitRepositoryImpl
import com.habit.tracker.datastore.SettingsRepository
import com.habit.tracker.feature.detail.presentation.HabitDetailViewModel
import com.habit.tracker.feature.editor.presentation.HabitEditorViewModel
import com.habit.tracker.feature.home.presentation.HomeViewModel
import com.habit.tracker.feature.settings.presentation.SettingsViewModel
import com.habit.tracker.feature.statistics.presentation.StatisticsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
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
    
    single { DataBackupManager(androidContext()) }
}

/**
 * ViewModel 模块
 */
val viewModelModule = module {
    viewModel { HomeViewModel(get()) }
    viewModel { (habitId: Long) -> HabitDetailViewModel(habitId = habitId, habitRepository = get()) }
    viewModel { (habitId: Long?) -> HabitEditorViewModel(habitRepository = get(), habitId = habitId) }
    viewModel { StatisticsViewModel(get()) }
    viewModel { SettingsViewModel(application = get(), habitRepository = get(), settingsRepository = get(), dataBackupManager = get()) }
}
