package com.example.minicrmapp.ui.activity

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.minicrmapp.data.entity.Order
import com.example.minicrmapp.data.repository.CrmRepository
import com.example.minicrmapp.databinding.ActivityOrderFormBinding
import com.example.minicrmapp.ui.viewmodel.OrderViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class OrderFormActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityOrderFormBinding
    private lateinit var orderViewModel: OrderViewModel
    private var editingOrder: Order? = null
    private var customerId: Long = 0
    private val calendar = Calendar.getInstance()
    private val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderFormBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        customerId = intent.getLongExtra("customer_id", 0)
        if (customerId == 0L) {
            finish()
            return
        }
        
        setupToolbar()
        setupViewModel()
        setupViews()
        loadOrderData()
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
        
        orderViewModel = OrderViewModel(repository)
    }
    
    private fun setupViews() {
        // Set current date as default
        binding.etOrderDate.setText(dateFormat.format(calendar.time))
        
        // Date picker
        binding.etOrderDate.setOnClickListener {
            showDatePicker()
        }
        
        binding.btnSave.setOnClickListener {
            if (validateInput()) {
                saveOrder()
            }
        }
        
        // Observe ViewModel
        orderViewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnSave.isEnabled = !isLoading
        }
        
        orderViewModel.errorMessage.observe(this) { message ->
            if (message.isNotEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                orderViewModel.clearErrorMessage()
                
                if (message.contains("successfully")) {
                    finish()
                }
            }
        }
    }
    
    private fun loadOrderData() {
        editingOrder = intent.getParcelableExtra("order")
        
        editingOrder?.let { order ->
            // Update toolbar title
            supportActionBar?.title = "Edit Order"
            
            // Populate fields
            binding.etOrderTitle.setText(order.orderTitle)
            binding.etOrderAmount.setText(order.orderAmount.toString())
            binding.etOrderDate.setText(dateFormat.format(order.orderDate))
        }
    }
    
    private fun showDatePicker() {
        val datePickerDialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                binding.etOrderDate.setText(dateFormat.format(calendar.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.show()
    }
    
    private fun validateInput(): Boolean {
        val title = binding.etOrderTitle.text.toString().trim()
        val amount = binding.etOrderAmount.text.toString().trim()
        
        if (title.isEmpty()) {
            binding.tilOrderTitle.error = "Order title is required"
            return false
        }
        
        if (amount.isEmpty()) {
            binding.tilOrderAmount.error = "Order amount is required"
            return false
        }
        
        try {
            val amountValue = amount.toDouble()
            if (amountValue <= 0) {
                binding.tilOrderAmount.error = "Order amount must be greater than 0"
                return false
            }
        } catch (e: NumberFormatException) {
            binding.tilOrderAmount.error = "Please enter a valid amount"
            return false
        }
        
        // Clear errors
        binding.tilOrderTitle.error = null
        binding.tilOrderAmount.error = null
        
        return true
    }
    
    private fun saveOrder() {
        val title = binding.etOrderTitle.text.toString().trim()
        val amount = binding.etOrderAmount.text.toString().trim().toDouble()
        val orderDate = calendar.time
        
        val order = Order(
            id = editingOrder?.id ?: 0,
            customerId = customerId,
            orderTitle = title,
            orderAmount = amount,
            orderDate = orderDate,
            firebaseId = editingOrder?.firebaseId,
            isSynced = editingOrder?.isSynced ?: false
        )
        
        if (editingOrder != null) {
            orderViewModel.updateOrder(order)
        } else {
            orderViewModel.addOrder(order)
        }
    }
} 