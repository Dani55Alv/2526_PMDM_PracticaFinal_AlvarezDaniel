package com.budgetnest.Lumen

import android.app.Application
import androidx.room.Room
import com.budgetnest.Lumen.data.di.dataModule
import com.budgetnest.Lumen.data.di.domainModule
import com.budgetnest.Lumen.data.di.presentationModule
import com.budgetnest.Lumen.data.local.AppDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
class LumenApp : Application() {
    companion object {
        lateinit var database: AppDatabase
            private set
    }

    override fun onCreate() {
        super.onCreate()
        // Inicialización de la base de datos como Singleton
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "lumen_sqlite.db"
        )
            .build()


    startKoin {
        // Logger de Koin (ERROR en producción, DEBUG en desarrollo)
        androidLogger(Level.ERROR)

        // Contexto de Android
        androidContext(this@LumenApp)

        // Módulos de dependencias organizados por capas
        modules(
            dataModule,
            presentationModule,
            domainModule
        )
    }
    }

}