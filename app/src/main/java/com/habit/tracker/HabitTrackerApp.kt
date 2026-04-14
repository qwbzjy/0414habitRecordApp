package com.habit.tracker

import android.app.Application
import com.habit.tracker.core.di.dataModule
import com.habit.tracker.core.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class HabitTrackerApp : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        startKoin {
            androidLogger()
            androidContext(this@HabitTrackerApp)
            modules(dataModule, viewModelModule)
        }
    }
}
