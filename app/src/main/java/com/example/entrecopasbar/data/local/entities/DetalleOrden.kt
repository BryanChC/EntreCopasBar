package com.example.entrecopasbar.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

// He creado esta entidad para desglosar los productos incluidos en cada orden, implementando una relación de muchos a muchos.
@Entity(
    tableName = "detalle_orden",
    primaryKeys = ["idOrden", "idProducto"],
    foreignKeys = [
        ForeignKey(
            entity = Orden::class,
            parentColumns = ["id"],
            childColumns = ["idOrden"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Producto::class,
            parentColumns = ["id"],
            childColumns = ["idProducto"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["idOrden"]), Index(value = ["idProducto"])]
)
data class DetalleOrden(
    val idOrden: Int,
    val idProducto: Int,
    val cantidad: Int
)