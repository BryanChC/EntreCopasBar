package com.example.entrecopasbar.data.local.model

import androidx.room.Embedded
import androidx.room.Relation
import com.example.entrecopasbar.data.local.entities.Orden
import com.example.entrecopasbar.data.local.entities.Usuario

// He definido esta relación para obtener una orden junto con los datos del usuario que la realizó en una sola consulta.
data class OrdenWithUser(
    @Embedded val orden: Orden,
    @Relation(
        parentColumn = "idUsuario",
        entityColumn = "id"
    )
    val usuario: Usuario
)