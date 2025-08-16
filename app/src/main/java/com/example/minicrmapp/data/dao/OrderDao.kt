package com.example.minicrmapp.data.dao

import androidx.room.*
import com.example.minicrmapp.data.entity.Order

@Dao
interface OrderDao {
    
    @Query("SELECT * FROM orders WHERE customerId = :customerId ORDER BY orderDate DESC")
    fun getOrdersByCustomerId(customerId: Long): List<Order>
    
    @Query("SELECT * FROM orders WHERE id = :orderId")
    fun getOrderById(orderId: Long): Order?
    
    @Query("SELECT * FROM orders WHERE firebaseId = :firebaseId")
    fun getOrderByFirebaseId(firebaseId: String): Order?
    
    @Query("SELECT * FROM orders WHERE isSynced = 0")
    fun getUnsyncedOrders(): List<Order>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrder(order: Order): Long
    
    @Update
    fun updateOrder(order: Order)
    
    @Delete
    fun deleteOrder(order: Order)
    
    @Query("DELETE FROM orders WHERE id = :orderId")
    fun deleteOrderById(orderId: Long)
    
    @Query("DELETE FROM orders WHERE customerId = :customerId")
    fun deleteOrdersByCustomerId(customerId: Long)
} 