package com.example.entrecopasbar.data.local.dao

import androidx.room.*
import com.example.entrecopasbar.data.local.entities.Orden
import com.example.entrecopasbar.data.local.entities.DetalleOrden
import com.example.entrecopasbar.data.local.model.OrdenWithUser
import kotlinx.coroutines.flow.Flow

// En este DAO administro el ciclo de vida de las órdenes y permito recuperar información combinada con los usuarios.
@Dao
interface OrdenDao {
    @Transaction
    @Query("SELECT * FROM ordenes ORDER BY fechaOrden DESC, horaOrden DESC")
    fun getAllWithUser(): Flow<List<OrdenWithUser>>
    @Query("SELECT * FROM ordenes WHERE id = :id")
    suspend fun getById(id: Int): Orden?
    @Insert
    suspend fun insert(orden: Orden): Long
    @Delete
    suspend fun delete(orden: Orden)
    @Update
    suspend fun update(orden: Orden)
    @Transaction
    suspend fun saveOrderWithDetails(
        orden: Orden,
        detalles: List<DetalleOrden>,
        productoDao: ProductoDao
    ): Long {
        val id = insert(orden)
        detalles.forEach { detalle ->
            val detalleConId = detalle.copy(idOrden = id.toInt())
            // Nota: Aquí se insertarían los detalles, delegando la lógica según el flujo de la app.
        }
        return id
    }
}