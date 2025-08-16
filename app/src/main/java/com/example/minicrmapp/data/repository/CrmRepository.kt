package com.example.minicrmapp.data.repository

import com.example.minicrmapp.data.api.ApiService
import com.example.minicrmapp.data.dao.CustomerDao
import com.example.minicrmapp.data.dao.OrderDao
import com.example.minicrmapp.data.entity.Customer
import com.example.minicrmapp.data.entity.Order
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.*

class CrmRepository(
    private val customerDao: CustomerDao,
    private val orderDao: OrderDao,
    private val apiService: ApiService,
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    
    // Customer operations
    suspend fun getAllCustomers(): List<Customer> = withContext(Dispatchers.IO) {
        customerDao.getAllCustomers()
    }
    
    suspend fun getCustomerById(id: Long): Customer? = withContext(Dispatchers.IO) {
        customerDao.getCustomerById(id)
    }
    
    suspend fun insertCustomer(customer: Customer): Long = withContext(Dispatchers.IO) {
        customerDao.insertCustomer(customer)
    }
    
    suspend fun updateCustomer(customer: Customer) = withContext(Dispatchers.IO) {
        customerDao.updateCustomer(customer)
    }
    
    suspend fun deleteCustomer(customer: Customer) = withContext(Dispatchers.IO) {
        customerDao.deleteCustomer(customer)
    }
    
    suspend fun deleteCustomerById(id: Long) = withContext(Dispatchers.IO) {
        customerDao.deleteCustomerById(id)
    }
    
    // Order operations
    suspend fun getOrdersByCustomerId(customerId: Long): List<Order> = withContext(Dispatchers.IO) {
        orderDao.getOrdersByCustomerId(customerId)
    }
    
    suspend fun getOrderById(id: Long): Order? = withContext(Dispatchers.IO) {
        orderDao.getOrderById(id)
    }
    
    suspend fun insertOrder(order: Order): Long = withContext(Dispatchers.IO) {
        orderDao.insertOrder(order)
    }
    
    suspend fun updateOrder(order: Order) = withContext(Dispatchers.IO) {
        orderDao.updateOrder(order)
    }
    
    suspend fun deleteOrder(order: Order) = withContext(Dispatchers.IO) {
        orderDao.deleteOrder(order)
    }
    
    suspend fun deleteOrderById(id: Long) = withContext(Dispatchers.IO) {
        orderDao.deleteOrderById(id)
    }
    
    suspend fun deleteOrdersByCustomerId(customerId: Long) = withContext(Dispatchers.IO) {
        orderDao.deleteOrdersByCustomerId(customerId)
    }
    
    // Firebase sync operations
    suspend fun syncWithFirebase() = withContext(Dispatchers.IO) {
        try {
            val currentUser = auth.currentUser
            if (currentUser == null) return@withContext
            
            val customerCollection = firestore.collection("users").document(currentUser.uid).collection("customers")
            val orderCollection = firestore.collection("users").document(currentUser.uid).collection("orders")
            
            // Sync customers
            val unsyncedCustomers = customerDao.getUnsyncedCustomers()
            for (customer in unsyncedCustomers) {
                if (customer.firebaseId == null) {
                    // New customer, add to Firebase
                    val docRef = customerCollection.add(customer).await()
                    val updatedCustomer = customer.copy(
                        firebaseId = docRef.id,
                        isSynced = true
                    )
                    customerDao.updateCustomer(updatedCustomer)
                }
            }
            
            // Sync orders
            val unsyncedOrders = orderDao.getUnsyncedOrders()
            for (order in unsyncedOrders) {
                if (order.firebaseId == null) {
                    // New order, add to Firebase
                    val docRef = orderCollection.add(order).await()
                    val updatedOrder = order.copy(
                        firebaseId = docRef.id,
                        isSynced = true
                    )
                    orderDao.updateOrder(updatedOrder)
                }
            }
        } catch (e: Exception) {
            // Handle sync errors
            throw e
        }
    }
    
    // API operations
    suspend fun addRandomCompanyAsCustomer(): Customer = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getRandomCompany()  // returns RandomApiResponse
            val companyResponse = response.results.firstOrNull()
                ?: throw Exception("No company data received")

            val customer = Customer(
                name = companyResponse.name,
                email = "info@${companyResponse.business_name.lowercase().replace(" ", "")}.com",
                phone = companyResponse.phone_number,
                company = companyResponse.business_name,
                createdAt = Date(),
                firebaseId = null,
                isSynced = false
            )
            customer
        } catch (e: Exception) {
            throw e
        }
    }

} 