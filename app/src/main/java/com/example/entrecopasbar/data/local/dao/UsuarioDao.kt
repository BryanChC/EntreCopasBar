package com.example.entrecopasbar.data.local.dao

import androidx.room.*
import com.example.entrecopasbar.data.local.entities.Usuario
import kotlinx.coroutines.flow.Flow

// He diseñado este DAO para gestionar la autenticación y el registro de usuarios en el sistema local.
@Dao
interface UsuarioDao {
    @Query("SELECT * FROM usuarios WHERE email = :email AND pass = :password LIMIT 1")
    suspend fun findByEmailAndPassword(email: String, password: String): Usuario?
    @Query("SELECT * FROM usuarios ORDER BY nombre ASC")
    fun getAll(): Flow<List<Usuario>>
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(usuario: Usuario): Long
    @Update
    suspend fun update(usuario: Usuario)
    @Delete
    suspend fun delete(usuario: Usuario)
    @Query("SELECT * FROM usuarios WHERE id = :id LIMIT 1")
    suspend fun getUsuarioById(id: Int): Usuario?
    @Query("SELECT COUNT(*) FROM usuarios")
    suspend fun countUsers(): Int
    @Query("SELECT * FROM usuarios WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): Usuario?
}