package com.example.entrecopasbar.data.local.entities

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import kotlinx.parcelize.Parcelize

// He definido esta entidad para manejar los elementos temporales del carrito de compras de cada usuario.
@Parcelize
@Entity(
    tableName = "carritos",
    primaryKeys = ["idUsuario", "idProducto"],
    foreignKeys = [
        ForeignKey(
            entity = Producto::class,
            parentColumns = ["id"],
            childColumns = ["idProducto"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Usuario::class,
            parentColumns = ["id"],
            childColumns = ["idUsuario"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["idUsuario"]),
        Index(value = ["idProducto"])
    ]
)
data class CartItem(
    val idUsuario: Int,
    val idProducto: Int,
    var quantity: Int
) : Parcelable