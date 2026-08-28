package com.thept.app

import android.app.Application
import com.thept.app.core.di.appModule
import com.thept.app.core.di.databaseModule
import com.thept.app.core.di.networkModule
import com.thept.app.core.di.viewModelModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

/**
 * Application class that initializes Koin dependency injection.
 */
class ThePTApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger(Level.ERROR) // Use ERROR to avoid verbose logs in production
            androidContext(this@ThePTApplication)
            modules(
                databaseModule,
                networkModule,
                appModule,
                viewModelModule
            )
        }
    }
}
