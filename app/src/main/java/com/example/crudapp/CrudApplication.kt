package com.example.crudapp

import android.app.Application
import com.example.crudapp.data.local.seed.DatabaseSeeder
import com.example.crudapp.di.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class CrudApplication : Application() {

    val appContainer: AppContainer by lazy {
        AppContainer(this)
    }

    private val applicationScope =
        CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()

        // Crea los dos usuarios iniciales la primera vez que se abre la app
        applicationScope.launch {
            DatabaseSeeder.seedInitialData(
                appContainer.userRepository
            )
        }
    }
}
