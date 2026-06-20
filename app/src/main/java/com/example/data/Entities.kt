package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cakes")
data class CakeEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val description: String,
    val price: Double, // in PKR
    val rating: Double,
    val category: String,
    val imageResName: String
)

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cakeId: Int,
    val username: String,
    val rating: Int, // 1 to 5 stars
    val reviewText: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cakeNames: String, // comma-separated or dynamic
    val totalAmount: Double,
    val paymentMethod: String, // JazzCash or EasyPaisa
    val paymentAccountNumber: String,
    val deliveryAddress: String,
    val timestamp: Long = System.currentTimeMillis(),
    val trackingStatus: String = "PLACED", // PLACED, PREPARING, BAKED, DELIVERY_ON_THE_WAY, DELIVERED
    val trackingUpdateTime: Long = System.currentTimeMillis(),
    val chefName: String = "Pastry Chef Ahmed",
    val riderName: String = "Rider Zaman"
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val cakeId: Int,
    val quantity: Int = 1
)
