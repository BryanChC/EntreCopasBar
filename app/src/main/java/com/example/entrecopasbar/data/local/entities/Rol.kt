package com.example.entrecopasbar.data.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// He definido esta entidad para representar los diferentes roles que pueden tener los usuarios en el sistema.
@Entity(
    tableName = "roles",
    indices = [Index(value = ["nombreRol"], unique = true)]
)
data class Rol(
    @PrimaryKey(autoGenerate = true)
    val idRol: Int = 0,
    val nombreRol: String
)