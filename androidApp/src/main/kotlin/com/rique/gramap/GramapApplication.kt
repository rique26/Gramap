package com.rique.gramap

import android.app.Application
import com.rique.gramap.di.initKoin
import org.koin.android.ext.koin.androidContext

class GramapApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val koinApplication = initKoin {
            androidContext(this@GramapApplication)
        }
        koinApplication.koin.setProperty("correctionBaseUrl", BuildConfig.CORRECTION_BASE_URL)
    }
}
