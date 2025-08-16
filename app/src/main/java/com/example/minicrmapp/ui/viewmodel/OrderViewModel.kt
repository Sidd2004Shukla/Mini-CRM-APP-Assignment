package com.example.minicrmapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.minicrmapp.data.entity.Order
import com.example.minicrmapp.data.repository.CrmRepository
import kotlinx.coroutines.launch

class OrderViewModel(private val repository: CrmRepository) : ViewModel() {
    
    private val _orders = MutableLiveData<List<Order>>()
    val orders: LiveData<List<Order>> = _orders
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage
    
    fun loadOrdersForCustomer(customerId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val orderList = repository.getOrdersByCustomerId(customerId)
                _orders.value = orderList
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load orders: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun addOrder(order: Order) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.insertOrder(order)
                loadOrdersForCustomer(order.customerId) // Reload the list
                _errorMessage.value = "Order added successfully"
            } catch (e: Exception) {
                _errorMessage.value = "Failed to add order: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun updateOrder(order: Order) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.updateOrder(order)
                loadOrdersForCustomer(order.customerId) // Reload the list
                _errorMessage.value = "Order updated successfully"
            } catch (e: Exception) {
                _errorMessage.value = "Failed to update order: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun deleteOrder(order: Order) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.deleteOrder(order)
                loadOrdersForCustomer(order.customerId) // Reload the list
                _errorMessage.value = "Order deleted successfully"
            } catch (e: Exception) {
                _errorMessage.value = "Failed to delete order: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun clearErrorMessage() {
        _errorMessage.value = ""
    }
} 