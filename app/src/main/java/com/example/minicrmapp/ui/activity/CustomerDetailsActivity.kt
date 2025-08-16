package com.example.minicrmapp.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.minicrmapp.R
import com.example.minicrmapp.data.entity.Customer
import com.example.minicrmapp.data.entity.Order
import com.example.minicrmapp.data.repository.CrmRepository
import com.example.minicrmapp.databinding.ActivityCustomerDetailsBinding
import com.example.minicrmapp.ui.adapter.OrderAdapter
import com.example.minicrmapp.ui.viewmodel.CustomerViewModel
import com.example.minicrmapp.ui.viewmodel.OrderViewModel
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Locale

class CustomerDetailsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityCustomerDetailsBinding
    private lateinit var customerViewModel: CustomerViewModel
    private lateinit var orderViewModel: OrderViewModel
    private lateinit var orderAdapter: OrderAdapter
    private var customerId: Long = 0
    private var customer: Customer? = null
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCustomerDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        customerId = intent.getLongExtra("customer_id", 0)
        if (customerId == 0L) {
            finish()
            return
        }
        
        setupToolbar()
        setupRecyclerView()
        setupViewModels()
        setupViews()
        observeViewModels()
        loadCustomerData()
    }
    
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }
    
    private fun setupRecyclerView() {
        orderAdapter = OrderAdapter(
            onOrderClick = { order -> openOrderForm(order) },
            onEditClick = { order -> openOrderForm(order) },
            onDeleteClick = { order -> showDeleteOrderConfirmation(order) }
        )
        
        binding.rvOrders.apply {
            layoutManager = LinearLayoutManager(this@CustomerDetailsActivity)
            adapter = orderAdapter
        }
    }
    
    private fun setupViewModels() {
        val repository = CrmRepository(
            customerDao = (application as com.example.minicrmapp.MiniCrmApplication).database.customerDao(),
            orderDao = (application as com.example.minicrmapp.MiniCrmApplication).database.orderDao(),
            apiService = (application as com.example.minicrmapp.MiniCrmApplication).apiService,
            firestore = FirebaseFirestore.getInstance(),
            auth = FirebaseAuth.getInstance()
        )
        
        customerViewModel = CustomerViewModel(repository)
        orderViewModel = OrderViewModel(repository)
    }
    
    private fun setupViews() {
        binding.fabAddOrder.setOnClickListener {
            openOrderForm(null)
        }
        
        binding.btnAddOrder.setOnClickListener {
            openOrderForm(null)
        }
    }
    
    private fun observeViewModels() {
        orderViewModel.orders.observe(this) { orders ->
            orderAdapter.submitList(orders)
            updateOrdersEmptyState(orders.isEmpty())
        }
        
        orderViewModel.isLoading.observe(this) { isLoading ->
            // Handle loading state if needed
        }
        
        orderViewModel.errorMessage.observe(this) { message ->
            if (message.isNotEmpty()) {
                showSnackbar(message)
                orderViewModel.clearErrorMessage()
            }
        }
    }
    
    private fun loadCustomerData() {
        // Load customer details
        customerViewModel.getCustomerById(customerId)?.let { customer ->
            this.customer = customer
            displayCustomerInfo(customer)
        }
        
        // Load orders
        orderViewModel.loadOrdersForCustomer(customerId)
    }
    
    private fun displayCustomerInfo(customer: Customer) {
        binding.tvCustomerName.text = customer.name
        binding.tvCustomerEmail.text = customer.email
        binding.tvCustomerPhone.text = customer.phone
        binding.tvCustomerCompany.text = customer.company
        
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        binding.tvCustomerCreatedAt.text = dateFormat.format(customer.createdAt)
    }
    
    private fun updateOrdersEmptyState(isEmpty: Boolean) {
        binding.tvNoOrders.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.rvOrders.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }
    
    private fun openOrderForm(order: Order?) {
        val intent = Intent(this, OrderFormActivity::class.java)
        order?.let { intent.putExtra("order", it) }
        intent.putExtra("customer_id", customerId)
        startActivity(intent)
    }
    
    private fun showDeleteOrderConfirmation(order: Order) {
        AlertDialog.Builder(this)
            .setTitle("Delete Order")
            .setMessage("Are you sure you want to delete this order? This action cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                orderViewModel.deleteOrder(order)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showSnackbar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
    }
    
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_customer_details, menu)
        return true
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_edit_customer -> {
                customer?.let { openCustomerForm(it) }
                true
            }
            R.id.action_delete_customer -> {
                customer?.let { showDeleteCustomerConfirmation(it) }
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    
    private fun openCustomerForm(customer: Customer) {
        val intent = Intent(this, CustomerFormActivity::class.java)
        intent.putExtra("customer", customer)
        startActivity(intent)
    }
    
    private fun showDeleteCustomerConfirmation(customer: Customer) {
        AlertDialog.Builder(this)
            .setTitle("Delete Customer")
            .setMessage("Are you sure you want to delete ${customer.name}? This will also delete all associated orders. This action cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                customerViewModel.deleteCustomer(customer)
                finish()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    override fun onResume() {
        super.onResume()
        // Refresh data when returning from other activities
        loadCustomerData()
    }
} 