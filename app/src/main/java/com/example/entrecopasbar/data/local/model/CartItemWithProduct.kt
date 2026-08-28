package com.example.entrecopasbar.data.local.model

import android.os.Parcelable
import androidx.room.Embedded
import androidx.room.Relation
import com.example.entrecopasbar.data.local.entities.CartItem
import com.example.entrecopasbar.data.local.entities.Producto
import kotlinx.parcelize.Parcelize

// He creado este modelo para vincular los elementos del carrito con la información detallada de los productos.
@Parcelize
data class CartItemWithProduct(
    @Embedded
    val cartItem: CartItem,
    @Relation(
        parentColumn = "idProducto",
        entityColumn = "id"
    )
    val producto: Producto
) : Parcelable