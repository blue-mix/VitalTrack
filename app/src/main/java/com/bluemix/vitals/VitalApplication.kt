package com.bluemix.vitals

import android.app.Application
import com.bluemix.vitals.core.di.appModule
import com.bluemix.vitals.core.mock.DataSeeder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level


/**
 * Application class for Vitals Tracker
 *
 * Initializes Koin dependency injection
 */
class VitalsApplication : Application() {
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger(Level.ERROR)
            androidContext(this@VitalsApplication)
            modules(appModule)
        }

        applicationScope.launch {
            get<DataSeeder>().seedIfEmpty()
        }
    }
}
