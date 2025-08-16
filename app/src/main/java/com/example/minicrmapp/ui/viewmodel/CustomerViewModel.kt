package com.example.minicrmapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.minicrmapp.data.entity.Customer
import com.example.minicrmapp.data.repository.CrmRepository
import kotlinx.coroutines.launch

class CustomerViewModel(private val repository: CrmRepository) : ViewModel() {
    
    private val _customers = MutableLiveData<List<Customer>>()
    val customers: LiveData<List<Customer>> = _customers
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage
    
    init {
        loadCustomers()
    }
    
    fun loadCustomers() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val customerList = repository.getAllCustomers()
                _customers.value = customerList
            } catch (e: Exception) {
                _errorMessage.value = "Failed to load customers: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun getCustomerById(id: Long): Customer? {
        return _customers.value?.find { it.id == id }
    }
    
    fun addCustomer(customer: Customer) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.insertCustomer(customer)
                loadCustomers() // Reload the list
                _errorMessage.value = "Customer added successfully"
            } catch (e: Exception) {
                _errorMessage.value = "Failed to add customer: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun updateCustomer(customer: Customer) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.updateCustomer(customer)
                loadCustomers() // Reload the list
                _errorMessage.value = "Customer updated successfully"
            } catch (e: Exception) {
                _errorMessage.value = "Failed to update customer: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun deleteCustomer(customer: Customer) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.deleteCustomer(customer)
                loadCustomers() // Reload the list
                _errorMessage.value = "Customer deleted successfully"
            } catch (e: Exception) {
                _errorMessage.value = "Failed to delete customer: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun addRandomCompanyAsCustomer() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val randomCustomer = repository.addRandomCompanyAsCustomer()
                repository.insertCustomer(randomCustomer)
                loadCustomers() // Reload the list
                _errorMessage.value = "Random company added successfully"
            } catch (e: Exception) {
                _errorMessage.value = "Failed to add random company: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun syncWithFirebase() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.syncWithFirebase()
                loadCustomers() // Reload the list
                _errorMessage.value = "Synced with Firebase successfully"
            } catch (e: Exception) {
                _errorMessage.value = "Failed to sync with Firebase: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun clearErrorMessage() {
        _errorMessage.value = ""
    }
} 