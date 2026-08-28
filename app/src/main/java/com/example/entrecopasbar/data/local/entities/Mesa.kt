package com.example.entrecopasbar.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// He diseñado esta entidad para controlar las mesas de cada establecimiento, vinculándolas mediante una clave foránea.
@Entity(
    tableName = "mesas",
    foreignKeys = [
        ForeignKey(
            entity = Establecimiento::class,
            parentColumns = ["id"],
            childColumns = ["idEstablecimiento"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["idEstablecimiento"])]
)
data class Mesa(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val numeroMesa: Int,
    val capacidad: Int,
    var estado: String,
    val idEstablecimiento: Int
)