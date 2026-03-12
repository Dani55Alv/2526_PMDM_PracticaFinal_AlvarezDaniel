package com.budgetnest.Lumen.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

@Entity(
    tableName = "grafico", // En el PC es "grafico"
    foreignKeys = [
        ForeignKey(
            entity = UsuarioEntity::class,
            parentColumns = ["ID_usuario"],
            childColumns = ["ID_usuario_FK"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class GraficoEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "ID_grafico") val idGrafico: Int = 0,
    @ColumnInfo(name = "Nombre") val nombre: String,
    @ColumnInfo(name = "Fecha_de_creacion") val fechaCreacion: Date,
    @ColumnInfo(name = "ID_usuario_FK") val idUsuarioFK: Int
)