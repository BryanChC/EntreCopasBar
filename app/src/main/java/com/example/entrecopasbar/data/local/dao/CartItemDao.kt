package com.example.entrecopasbar.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.entrecopasbar.data.local.entities.CartItem
import com.example.entrecopasbar.data.local.model.CartItemWithProduct
import kotlinx.coroutines.flow.Flow

// En este DAO gestiono el carrito de compras, incluyendo una lógica de 'upsert' personalizada para controlar el stock.
@Dao
interface CartItemDao {
    @Transaction
    @Query("SELECT * FROM carritos WHERE idUsuario = :userId")
    fun getCartItemsWithProducts(userId: Int): Flow<List<CartItemWithProduct>>
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(item: CartItem)
    @Update
    suspend fun update(item: CartItem)
    @Query("DELETE FROM carritos WHERE idUsuario = :userId AND idProducto = :productId")
    suspend fun deleteItem(userId: Int, productId: Int)
    @Query("DELETE FROM carritos WHERE idUsuario = :userId")
    suspend fun clearCart(userId: Int)
    @Query("SELECT * FROM carritos WHERE idUsuario = :userId")
    fun getCartItems(userId: Int): LiveData<List<CartItem>>
    @Query("SELECT * FROM carritos WHERE idUsuario = :userId AND idProducto = :productId LIMIT 1")
    suspend fun getCartItem(userId: Int, productId: Int): CartItem?
    @Query("SELECT COUNT(idProducto) FROM carritos WHERE idUsuario = :userId")
    fun getCartItemCount(userId: Int): LiveData<Int>
    @Transaction
    suspend fun upsert(
        userId: Int,
        productId: Int,
        stockDisponible: Int
    ): Boolean {
        val item = getCartItem(userId, productId)
        return if (item == null) {
            if (stockDisponible > 0) {
                insert(
                    CartItem(
                        idUsuario = userId,
                        idProducto = productId,
                        quantity = 1
                    )
                )
                true
            } else {
                false
            }
        } else {
            if (item.quantity < stockDisponible) {
                update(
                    item.copy(
                        quantity = item.quantity + 1
                    )
                )
                true
            } else {
                false
            }
        }
    }
}