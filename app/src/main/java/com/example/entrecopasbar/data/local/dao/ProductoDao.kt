package com.example.entrecopasbar.data.local.dao

import androidx.room.*
import com.example.entrecopasbar.data.local.entities.Producto
import kotlinx.coroutines.flow.Flow

// He implementado este DAO para administrar el stock y la disponibilidad de los productos en tiempo real.
@Dao
interface ProductoDao {
    @Query("SELECT * FROM productos ORDER BY nombre ASC")
    fun getAll(): Flow<List<Producto>>
    @Query("SELECT * FROM productos WHERE id = :id")
    suspend fun getById(id: Int): Producto?
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(producto: Producto)
    @Update
    suspend fun update(producto: Producto)
    @Delete
    suspend fun delete(producto: Producto)
    @Query("SELECT COUNT(*) FROM productos")
    suspend fun countProducts(): Int
    @Query("""
    UPDATE productos 
    SET stock = stock - :cantidad 
    WHERE id = :idProducto 
    AND stock >= :cantidad
    """)
    suspend fun reduceStock(idProducto: Int, cantidad: Int): Int
}