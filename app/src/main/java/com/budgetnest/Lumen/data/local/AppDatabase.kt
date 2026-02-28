package com.budgetnest.Lumen.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters // 👈 Importante
import com.budgetnest.Lumen.data.local.dao.UsuarioDao
import com.budgetnest.Lumen.data.local.dao.GraficoDao
import com.budgetnest.Lumen.data.local.dao.ImporteDao
import com.budgetnest.Lumen.data.local.entities.UsuarioEntity
import com.budgetnest.Lumen.data.local.entities.GraficoEntity
import com.budgetnest.Lumen.data.local.entities.ImporteEntity

@Database(
    entities = [
        UsuarioEntity::class,
        GraficoEntity::class,
        ImporteEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(RoomConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun graficoDao(): GraficoDao
    abstract fun importeDao(): ImporteDao
}