package com.example.minicrmapp.ui.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.minicrmapp.R
import com.example.minicrmapp.databinding.ActivityLoginBinding
import com.example.minicrmapp.ui.viewmodel.AuthViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

class LoginActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityLoginBinding
    private lateinit var authViewModel: AuthViewModel
    private val TAG = "LoginActivity"
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Initialize ViewModel
        authViewModel = ViewModelProvider(this)[AuthViewModel::class.java]
        
        setupViews()
        observeViewModel()
        
        // Check if user is already logged in
        if (authViewModel.isUserLoggedIn()) {
            Log.d(TAG, "User already logged in, navigating to CustomerList")
            navigateToCustomerList()
        } else {
            Log.d(TAG, "No user logged in, showing login form")
        }
    }
    
    private fun setupViews() {
        binding.btnSignIn.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            
            Log.d(TAG, "Sign In button clicked for email: $email")
            
            if (validateInput(email, password)) {
                authViewModel.signIn(email, password)
            }
        }
        
        binding.btnSignUp.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            
            Log.d(TAG, "Sign Up button clicked for email: $email")
            
            if (validateInput(email, password)) {
                authViewModel.signUp(email, password)
            }
        }
        
        // Add test button for debugging
        binding.btnTestConnection.setOnClickListener {
            testFirebaseConnection()
        }
    }
    
    private fun observeViewModel() {
        authViewModel.currentUser.observe(this) { user ->
            if (user != null) {
                Log.d(TAG, "User authenticated successfully: ${user.email}")
                navigateToCustomerList()
            }
        }
        
        authViewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnSignIn.isEnabled = !isLoading
            binding.btnSignUp.isEnabled = !isLoading
            
            if (isLoading) {
                Log.d(TAG, "Authentication in progress...")
            }
        }
        
        authViewModel.errorMessage.observe(this) { message ->
            if (message.isNotEmpty()) {
                Log.e(TAG, "Authentication error: $message")
                showErrorToast(message)
                authViewModel.clearErrorMessage()
            }
        }
    }
    
    private fun showErrorToast(message: String) {
        // Show error in both toast and text view for better visibility
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        binding.tvMessage.text = message
        binding.tvMessage.setTextColor(resources.getColor(android.R.color.holo_red_dark, null))
        binding.tvMessage.visibility = View.VISIBLE
    }
    
    private fun validateInput(email: String, password: String): Boolean {
        var isValid = true
        
        if (email.isEmpty()) {
            binding.tilEmail.error = "Email is required"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Please enter a valid email"
            isValid = false
        } else {
            binding.tilEmail.error = null
        }
        
        if (password.isEmpty()) {
            binding.tilPassword.error = "Password is required"
            isValid = false
        } else if (password.length < 6) {
            binding.tilPassword.error = "Password must be at least 6 characters"
            isValid = false
        } else {
            binding.tilPassword.error = null
        }
        
        // Clear message when validation passes
        if (isValid) {
            binding.tvMessage.visibility = View.GONE
        }
        
        return isValid
    }
    
    private fun navigateToCustomerList() {
        Log.d(TAG, "Navigating to CustomerListActivity")
        val intent = Intent(this, CustomerListActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun testFirebaseConnection() {
        try {
            // Test basic Firebase connection
            val auth = FirebaseAuth.getInstance()
            Log.d(TAG, "Firebase Auth instance: ${auth.app.name}")
            Log.d(TAG, "Firebase project ID: ${auth.app.options.projectId}")
            Log.d(TAG, "Firebase API Key: ${auth.app.options.apiKey?.take(10)}...")
            
            // Test if we can access Firebase services
            if (auth.app.options.projectId != null) {
                Toast.makeText(this, "Firebase connection successful!", Toast.LENGTH_LONG).show()
                Log.d(TAG, "Firebase connection test: SUCCESS")
                
                // Also check ViewModel status
                val viewModelStatus = authViewModel.checkFirebaseAuthStatus()
                Log.d(TAG, "ViewModel Firebase status: $viewModelStatus")
                
                // Show detailed status in the message area
                binding.tvMessage.text = "Firebase: Connected\n$viewModelStatus"
                binding.tvMessage.setTextColor(resources.getColor(android.R.color.holo_green_dark, null))
                binding.tvMessage.visibility = View.VISIBLE
            } else {
                Toast.makeText(this, "Firebase configuration incomplete", Toast.LENGTH_LONG).show()
                Log.e(TAG, "Firebase connection test: FAILED - Missing project ID")
                
                binding.tvMessage.text = "Firebase: Configuration incomplete"
                binding.tvMessage.setTextColor(resources.getColor(android.R.color.holo_red_dark, null))
                binding.tvMessage.visibility = View.VISIBLE
            }
        } catch (e: Exception) {
            Log.e(TAG, "Firebase connection test failed: ${e.message}")
            Toast.makeText(this, "Firebase connection failed: ${e.message}", Toast.LENGTH_LONG).show()
            
            binding.tvMessage.text = "Firebase: Connection failed\n${e.message}"
            binding.tvMessage.setTextColor(resources.getColor(android.R.color.holo_red_dark, null))
            binding.tvMessage.visibility = View.VISIBLE
        }
    }
} 