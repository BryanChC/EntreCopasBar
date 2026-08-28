package com.example.entrecopasbar.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Ignore
import androidx.room.Index
import androidx.room.PrimaryKey
import java.io.Serializable 
import java.util.Date

/**
 * Esta es la entidad que representa a los usuarios en mi sistema.
 * He configurado llaves foráneas para relacionar a cada usuario con un establecimiento
 * y un rol específico (Admin o Cliente).
 */
@Entity(
    tableName = "usuarios",
    foreignKeys = [
        ForeignKey(
            entity = Establecimiento::class,
            parentColumns = ["id"],
            childColumns = ["idEstablecimiento"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Rol::class,
            parentColumns = ["idRol"],
            childColumns = ["idRol"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index(value = ["idEstablecimiento"]), Index(value = ["idRol"])]
)
data class Usuario (
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0, 

    var nombre: String,
    var apellido: String,
    var email: String,
    var pass: String,

    val fechaNacimiento: Date,
    val genero: String,
    val idEstablecimiento: Int,
    val idRol: Int?

) : Serializable { 
    // Estas propiedades las ignoro para la base de datos ya que solo las uso en memoria
    @Ignore
    var favoriteItemIds: MutableList<Int> = mutableListOf()

    @Ignore
    var edad: Int = 0
}