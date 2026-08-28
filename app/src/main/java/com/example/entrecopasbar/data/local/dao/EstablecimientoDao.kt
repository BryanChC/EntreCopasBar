package com.example.entrecopasbar.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.entrecopasbar.data.local.entities.Establecimiento
import kotlinx.coroutines.flow.Flow

// He definido este DAO para gestionar los establecimientos, permitiendo una visualización fluida de los mismos.
@Dao
interface EstablecimientoDao {
    @Query("SELECT * FROM establecimientos ORDER BY descEstablecimiento ASC")
    fun getAll(): Flow<List<Establecimiento>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(establecimiento: Establecimiento)
    @Update
    suspend fun update(establecimiento: Establecimiento)
    @Delete
    suspend fun delete(establecimiento: Establecimiento)
}