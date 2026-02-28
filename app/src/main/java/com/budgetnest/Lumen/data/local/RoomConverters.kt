package com.budgetnest.Lumen.data.local

import androidx.room.TypeConverter
import com.budgetnest.Lumen.domain.model.TransactionCategory
import java.util.Date

class RoomConverters {

    // --- CONVERSOR PARA CATEGORÍAS (ENUM) ---
    // Convierte el Enum a String para guardarlo en la base de datos
    @TypeConverter
    fun fromCategory(category: TransactionCategory): String = category.name

    // Convierte el String de la base de datos de vuelta al Enum de Kotlin
    @TypeConverter
    fun toCategory(value: String): TransactionCategory = TransactionCategory.valueOf(value)


    // --- CONVERSOR PARA FECHAS (DATE) ---
    // Convierte la Fecha a un número Long (milisegundos) para SQLite

    @TypeConverter
    fun fromDate(date: Date?): Long? = date?.time

    // Convierte el número Long de la base de datos de vuelta a un objeto Date
    @TypeConverter
    fun toDate(millis: Long?): Date? = millis?.let { Date(it) }
}