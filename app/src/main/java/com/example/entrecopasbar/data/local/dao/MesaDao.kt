package com.example.entrecopasbar.data.local.dao

import androidx.room.*
import com.example.entrecopasbar.data.local.entities.Mesa
import kotlinx.coroutines.flow.Flow

// He implementado este DAO para realizar el mantenimiento completo de las mesas, permitiendo consultas reactivas con Flow.
@Dao
interface MesaDao {
    @Query("SELECT * FROM mesas ORDER BY numeroMesa ASC")
    fun getAll(): Flow<List<Mesa>>
    @Query("SELECT * FROM mesas WHERE id = :id")
    suspend fun getById(id: Int): Mesa?
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(mesa: Mesa)
    @Update
    suspend fun update(mesa: Mesa)
    @Delete
    suspend fun delete(mesa: Mesa)
    @Query("SELECT * FROM mesas WHERE id = :idMesa")
    fun getMesaFlow(idMesa: Int): Flow<Mesa?>
}