package com.example.entrecopasbar.data.local.entities

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

// Con esta entidad administro el catálogo de productos disponibles, asegurando que cada uno pertenezca a un establecimiento.
@Parcelize
@Entity(
    tableName = "productos",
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
data class Producto (
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    var nombre: String,
    val descProducto: String,
    val marca: String,
    val precio: Double,
    var imagen: String,
    var stock: Int,
    val idEstablecimiento: Int
) : Parcelable