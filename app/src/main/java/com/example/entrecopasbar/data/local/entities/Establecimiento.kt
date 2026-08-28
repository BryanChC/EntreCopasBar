package com.example.entrecopasbar.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

// En esta entidad gestiono la información básica de cada establecimiento o local de 'EntreCopasBar'.
@Entity(tableName = "establecimientos")
data class Establecimiento(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val descEstablecimiento: String,
    val direccion: String,
    val aforo: Int
)