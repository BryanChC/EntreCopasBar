package com.example.entrecopasbar.data.local.model

import androidx.room.Embedded
import androidx.room.Relation
import com.example.entrecopasbar.data.local.entities.DetalleOrden
import com.example.entrecopasbar.data.local.entities.Producto

// He definido esta relación para facilitar la visualización de los productos dentro del detalle de una orden específica.
data class DetalleOrdenWithProduct(
    @Embedded val detalle: DetalleOrden,
    @Relation(
        parentColumn = "idProducto",
        entityColumn = "id"
    )
    val producto: Producto
)