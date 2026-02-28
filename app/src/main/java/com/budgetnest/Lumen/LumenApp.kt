package com.budgetnest.Lumen

import android.app.Application
import androidx.room.Room
import com.budgetnest.Lumen.data.local.AppDatabase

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
            "lumen_data_base"
        ).createFromAsset("lumen_sqlite.db") // 👈 Esto copia la DB del PC al móvil al instalarse
            .build()
    }
}