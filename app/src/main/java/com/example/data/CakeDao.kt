package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CakeDao {

    // Cakes Queries
    @Query("SELECT * FROM cakes")
    fun getAllCakes(): Flow<List<CakeEntity>>

    @Query("SELECT * FROM cakes WHERE id = :id")
    suspend fun getCakeById(id: Int): CakeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCakes(cakes: List<CakeEntity>)

    @Query("UPDATE cakes SET rating = :newRating WHERE id = :id")
    suspend fun updateCakeRating(id: Int, newRating: Double)

    // Reviews Queries
    @Query("SELECT * FROM reviews WHERE cakeId = :cakeId ORDER BY timestamp DESC")
    fun getReviewsForCake(cakeId: Int): Flow<List<ReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: ReviewEntity)

    // Cart Queries
    @Query("SELECT * FROM cart_items")
    fun getCartItems(): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE cakeId = :cakeId")
    suspend fun getCartItemById(cakeId: Int): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(cartItem: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE cakeId = :cakeId")
    suspend fun deleteCartItem(cakeId: Int)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()

    // Orders Queries
    @Query("SELECT * FROM orders ORDER BY timestamp DESC")
    fun getAllOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders ORDER BY timestamp DESC LIMIT 1")
    fun getLatestOrder(): Flow<OrderEntity?>

    @Query("SELECT * FROM orders WHERE id = :id")
    suspend fun getOrderById(id: Int): OrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity): Long

    @Query("UPDATE orders SET trackingStatus = :status, trackingUpdateTime = :updateTime WHERE id = :id")
    suspend fun updateOrderStatus(id: Int, status: String, updateTime: Long)
}
