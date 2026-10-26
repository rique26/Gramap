package com.rique.gramap

import android.app.Application
import androidx.room.RoomDatabase
import com.rique.gramap.di.initKoin
import org.koin.android.ext.koin.androidContext

class GramapApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@GramapApplication)
        }
    }
}
