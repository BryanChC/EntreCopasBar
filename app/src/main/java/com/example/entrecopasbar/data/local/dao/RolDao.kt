package com.example.entrecopasbar.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import com.example.entrecopasbar.data.local.entities.Rol

// En este DAO gestiono la inserción masiva de los roles permitidos en la aplicación.
@Dao
interface RolDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(roles: List<Rol>)
}