package com.example.entrecopasbar.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// He estructurado esta entidad para registrar las órdenes de compra, vinculando tanto el local como el usuario que la realiza.
@Entity(
    tableName = "ordenes",
    foreignKeys = [
        ForeignKey(
            entity = Establecimiento::class,
            parentColumns = ["id"],
            childColumns = ["idEstablecimiento"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["id"],
            childColumns = ["idUsuario"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["idEstablecimiento"]), Index(value = ["idUsuario"])]
)
data class Orden (
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nroOrden: String,
    val fechaOrden: String,
    val horaOrden: String,
    val total: Double,
    val metodoPago: String,
    val fechaVencimientoTarjeta: String,
    val idEstablecimiento: Int,
    val idUsuario: Int
)