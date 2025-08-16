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
import com.example.minicrmapp.data.repository.CrmRepository
import com.example.minicrmapp.databinding.ActivityCustomerListBinding
import com.example.minicrmapp.ui.adapter.CustomerAdapter
import com.example.minicrmapp.ui.viewmodel.CustomerViewModel
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class CustomerListActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityCustomerListBinding
    private lateinit var customerViewModel: CustomerViewModel
    private lateinit var customerAdapter: CustomerAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCustomerListBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupToolbar()
        setupRecyclerView()
        setupViewModel()
        setupViews()
        observeViewModel()
    }
    
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(false)
    }
    
    private fun setupRecyclerView() {
        customerAdapter = CustomerAdapter(
            onCustomerClick = { customer -> openCustomerDetails(customer) },
            onEditClick = { customer -> openCustomerForm(customer) },
            onDeleteClick = { customer -> showDeleteConfirmation(customer) }
        )
        
        binding.rvCustomers.apply {
            layoutManager = LinearLayoutManager(this@CustomerListActivity)
            adapter = customerAdapter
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
        binding.fabAddCustomer.setOnClickListener {
            openCustomerForm(null)
        }
    }
    
    private fun observeViewModel() {
        customerViewModel.customers.observe(this) { customers ->
            customerAdapter.submitList(customers)
            updateEmptyState(customers.isEmpty())
        }
        
        customerViewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
        
        customerViewModel.errorMessage.observe(this) { message ->
            if (message.isNotEmpty()) {
                showSnackbar(message)
                customerViewModel.clearErrorMessage()
            }
        }
    }
    
    private fun updateEmptyState(isEmpty: Boolean) {
        binding.tvEmptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.rvCustomers.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }
    
    private fun openCustomerDetails(customer: Customer) {
        val intent = Intent(this, CustomerDetailsActivity::class.java)
        intent.putExtra("customer_id", customer.id)
        startActivity(intent)
    }
    
    private fun openCustomerForm(customer: Customer?) {
        val intent = Intent(this, CustomerFormActivity::class.java)
        customer?.let { intent.putExtra("customer", it) }
        startActivity(intent)
    }
    
    private fun showDeleteConfirmation(customer: Customer) {
        AlertDialog.Builder(this)
            .setTitle("Delete Customer")
            .setMessage("Are you sure you want to delete ${customer.name}? This action cannot be undone.")
            .setPositiveButton("Delete") { _, _ ->
                customerViewModel.deleteCustomer(customer)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    
    private fun showSnackbar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
    }
    
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_customer_list, menu)
        return true
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_sync -> {
                customerViewModel.syncWithFirebase()
                true
            }
            R.id.action_add_random -> {
                customerViewModel.addRandomCompanyAsCustomer()
                true
            }
            R.id.action_sign_out -> {
                signOut()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    
    private fun signOut() {
        FirebaseAuth.getInstance().signOut()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
} 