package com.rique.gramap.di

import androidx.room.Room
import androidx.room.RoomDatabase
import com.rique.gramap.core.data.local.database.AppDatabase
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSHomeDirectory

actual val platformModule: Module = module {
    single<RoomDatabase.Builder<AppDatabase>> {
        Room.databaseBuilder<AppDatabase>(name = NSHomeDirectory() + "/gramap.db")
    }
}
