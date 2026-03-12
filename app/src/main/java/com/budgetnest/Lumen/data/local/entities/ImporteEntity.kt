package com.budgetnest.Lumen.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.budgetnest.Lumen.domain.model.TransactionCategory
import java.util.Date
import java.util.Locale

@Entity(
    tableName = "importe",
    foreignKeys = [
        ForeignKey(
            entity = GraficoEntity::class,
            parentColumns = ["ID_grafico"],
            childColumns = ["ID_GRAFICO_FK"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ImporteEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "ID_importe") val idImporte: Int = 0,
    @ColumnInfo(name = "Concepto") val concepto: String,
    @ColumnInfo(name = "Fecha") val fechaCreacion: Date, // En el PC se llama "Fecha"
    @ColumnInfo(name = "Importe") val valorImporte: Double, // En el PC se llama "Importe"
    @ColumnInfo(name = "ID_GRAFICO_FK") val graficoId: Int,
    @ColumnInfo(name = "categoria") val categoria: TransactionCategory = TransactionCategory.OTROS
    // ⚠️ OJO: Tu tabla del PC NO tiene columna 'categoria'.
    // Deberías añadirla al SQL del PC o Room fallará.
)