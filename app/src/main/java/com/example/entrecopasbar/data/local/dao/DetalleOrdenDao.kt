package com.example.entrecopasbar.data.local.dao

import androidx.room.*
import com.example.entrecopasbar.data.local.entities.DetalleOrden
import com.example.entrecopasbar.data.local.model.DetalleOrdenWithProduct

// Con este DAO controlo los detalles específicos de cada orden, permitiendo recuperar los productos asociados.
@Dao
interface DetalleOrdenDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(detalle: DetalleOrden)
    @Delete
    suspend fun delete(detalle: DetalleOrden)
    @Transaction
    @Query("SELECT * FROM detalle_orden WHERE idOrden = :idOrden")
    suspend fun getByOrdenIdWithProduct(idOrden: Int): List<DetalleOrdenWithProduct>
}