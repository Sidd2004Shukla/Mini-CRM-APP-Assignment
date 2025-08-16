package com.example.minicrmapp.ui.activity

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.minicrmapp.data.entity.Customer
import com.example.minicrmapp.data.repository.CrmRepository
import com.example.minicrmapp.databinding.ActivityCustomerFormBinding
import com.example.minicrmapp.ui.viewmodel.CustomerViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CustomerFormActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityCustomerFormBinding
    private lateinit var customerViewModel: CustomerViewModel
    private var editingCustomer: Customer? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCustomerFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupToolbar()
        setupViewModel()
        setupViews()
        loadCustomerData()
    }
    
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }
    
    private fun setupViewModel() {
        val repository = CrmRepository(
            customerDao = (application as com.example.minicrmapp.MiniCrmApplication).database.customerDao(),
            orderDao = (application as com.example.minicrmapp.MiniCrmApplication).database.orderDao(),
            apiService = (application as com.example.minicrmapp.MiniCrmApplication).apiService,
            firestore = FirebaseFirestore.getInstance(),
            auth = FirebaseAuth.getInstance()
        )
        
        customerViewModel = CustomerViewModel(repository)
    }
    
    private fun setupViews() {
        binding.btnSave.setOnClickListener {
            if (validateInput()) {
                saveCustomer()
            }
        }
        
        // Observe ViewModel
        customerViewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnSave.isEnabled = !isLoading
        }
        
        customerViewModel.errorMessage.observe(this) { message ->
            if (message.isNotEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                customerViewModel.clearErrorMessage()
                
                if (message.contains("successfully")) {
                    finish()
                }
            }
        }
    }
    
    private fun loadCustomerData() {
        editingCustomer = intent.getParcelableExtra("customer")
        
        editingCustomer?.let { customer ->
            // Update toolbar title
            supportActionBar?.title = "Edit Customer"
            
            // Populate fields
            binding.etName.setText(customer.name)
            binding.etEmail.setText(customer.email)
            binding.etPhone.setText(customer.phone)
            binding.etCompany.setText(customer.company)
        }
    }
    
    private fun validateInput(): Boolean {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val company = binding.etCompany.text.toString().trim()
        
        if (name.isEmpty()) {
            binding.tilName.error = "Name is required"
            return false
        }
        
        if (email.isEmpty()) {
            binding.tilEmail.error = "Email is required"
            return false
        }
        
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Please enter a valid email"
            return false
        }
        
        if (phone.isEmpty()) {
            binding.tilPhone.error = "Phone is required"
            return false
        }
        
        if (company.isEmpty()) {
            binding.tilCompany.error = "Company is required"
            return false
        }
        
        // Clear errors
        binding.tilName.error = null
        binding.tilEmail.error = null
        binding.tilPhone.error = null
        binding.tilCompany.error = null
        
        return true
    }
    
    private fun saveCustomer() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val company = binding.etCompany.text.toString().trim()
        
        val customer = Customer(
            id = editingCustomer?.id ?: 0,
            name = name,
            email = email,
            phone = phone,
            company = company,
            createdAt = editingCustomer?.createdAt ?: java.util.Date(),
            firebaseId = editingCustomer?.firebaseId,
            isSynced = editingCustomer?.isSynced ?: false
        )
        
        if (editingCustomer != null) {
            customerViewModel.updateCustomer(customer)
        } else {
            customerViewModel.addCustomer(customer)
        }
    }
} 