package com.example.minicrmapp.data.dao

import androidx.room.*
import com.example.minicrmapp.data.entity.Customer

@Dao
interface CustomerDao {
    
    @Query("SELECT * FROM customers ORDER BY createdAt DESC")
    fun getAllCustomers(): List<Customer>
    
    @Query("SELECT * FROM customers WHERE id = :customerId")
    fun getCustomerById(customerId: Long): Customer?
    
    @Query("SELECT * FROM customers WHERE firebaseId = :firebaseId")
    fun getCustomerByFirebaseId(firebaseId: String): Customer?
    
    @Query("SELECT * FROM customers WHERE isSynced = 0")
    fun getUnsyncedCustomers(): List<Customer>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertCustomer(customer: Customer): Long
    
    @Update
    fun updateCustomer(customer: Customer)
    
    @Delete
    fun deleteCustomer(customer: Customer)
    
    @Query("DELETE FROM customers WHERE id = :customerId")
    fun deleteCustomerById(customerId: Long)
} 