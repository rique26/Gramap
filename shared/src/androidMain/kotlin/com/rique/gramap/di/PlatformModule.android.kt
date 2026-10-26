package com.rique.gramap.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import com.rique.gramap.core.data.local.database.AppDatabase
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<RoomDatabase.Builder<AppDatabase>> {
        val context = get<Context>()
        Room.databaseBuilder<AppDatabase>(
            context = context,
            name = context.getDatabasePath("gramap.db").absolutePath,
        )
    }
}
