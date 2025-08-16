package com.example.minicrmapp.ui.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel : ViewModel() {
    
    private val TAG = "AuthViewModel"
    
    private val _currentUser = MutableLiveData<FirebaseUser?>()
    val currentUser: LiveData<FirebaseUser?> = _currentUser
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> = _errorMessage
    
    private lateinit var auth: FirebaseAuth
    
    init {
        Log.d(TAG, "AuthViewModel initialized")
        try {
            auth = FirebaseAuth.getInstance()
            Log.d(TAG, "Firebase Auth instance created successfully")
            Log.d(TAG, "Firebase project ID: ${auth.app.options.projectId}")
            Log.d(TAG, "Firebase app name: ${auth.app.name}")
            
            _currentUser.value = auth.currentUser
            auth.addAuthStateListener { firebaseAuth ->
                Log.d(TAG, "Auth state changed: ${firebaseAuth.currentUser?.email ?: "No user"}")
                _currentUser.value = firebaseAuth.currentUser
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize Firebase Auth: ${e.message}")
            Log.e(TAG, "Exception type: ${e.javaClass.simpleName}")
            e.printStackTrace()
        }
    }
    
    fun checkFirebaseAuthStatus(): String {
        return if (::auth.isInitialized) {
            try {
                val projectId = auth.app.options.projectId
                val appName = auth.app.name
                "Firebase Auth is initialized. Project: $projectId, App: $appName"
            } catch (e: Exception) {
                "Firebase Auth initialized but configuration error: ${e.message}"
            }
        } else {
            "Firebase Auth not initialized"
        }
    }
    
    fun signIn(email: String, password: String) {
        if (!::auth.isInitialized) {
            Log.e(TAG, "Firebase Auth not initialized")
            _errorMessage.value = "Authentication service not available"
            return
        }
        
        Log.d(TAG, "Attempting sign in for email: $email")
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = auth.signInWithEmailAndPassword(email, password).await()
                Log.d(TAG, "Sign in successful for user: ${result.user?.email}")
                _errorMessage.value = "Signed in successfully"
            } catch (e: FirebaseAuthInvalidUserException) {
                Log.e(TAG, "Sign in failed - Invalid user: ${e.message}")
                _errorMessage.value = "Account not found. Please check your email or sign up."
            } catch (e: FirebaseAuthInvalidCredentialsException) {
                Log.e(TAG, "Sign in failed - Invalid credentials: ${e.message}")
                _errorMessage.value = "Invalid password. Please try again."
            } catch (e: com.google.firebase.auth.FirebaseAuthException) {
                Log.e(TAG, "Sign in failed - Firebase Auth Exception: ${e.errorCode} - ${e.message}")
                when (e.errorCode) {
                    "ERROR_USER_NOT_FOUND" -> _errorMessage.value = "Account not found. Please sign up first."
                    "ERROR_WRONG_PASSWORD" -> _errorMessage.value = "Incorrect password. Please try again."
                    "ERROR_USER_DISABLED" -> _errorMessage.value = "This account has been disabled."
                    "ERROR_TOO_MANY_REQUESTS" -> _errorMessage.value = "Too many failed attempts. Try again later."
                    "ERROR_OPERATION_NOT_ALLOWED" -> _errorMessage.value = "Sign in is not allowed for this app."
                    else -> _errorMessage.value = "Sign in failed: ${e.message}"
                }
            } catch (e: Exception) {
                Log.e(TAG, "Sign in failed with exception: ${e.javaClass.simpleName} - ${e.message}")
                _errorMessage.value = "Sign in failed: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun signUp(email: String, password: String) {
        if (!::auth.isInitialized) {
            Log.e(TAG, "Firebase Auth not initialized")
            _errorMessage.value = "Authentication service not available"
            return
        }
        
        Log.d(TAG, "Attempting sign up for email: $email")
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                Log.d(TAG, "Sign up successful for user: ${result.user?.email}")
                _errorMessage.value = "Account created successfully"
            } catch (e: FirebaseAuthWeakPasswordException) {
                Log.e(TAG, "Sign up failed - Weak password: ${e.message}")
                _errorMessage.value = "Password is too weak. Please use at least 6 characters."
            } catch (e: FirebaseAuthInvalidUserException) {
                Log.e(TAG, "Sign up failed - Invalid user: ${e.message}")
                _errorMessage.value = "Invalid email format. Please check your email."
            } catch (e: com.google.firebase.auth.FirebaseAuthException) {
                Log.e(TAG, "Sign up failed - Firebase Auth Exception: ${e.errorCode} - ${e.message}")
                when (e.errorCode) {
                    "ERROR_EMAIL_ALREADY_IN_USE" -> _errorMessage.value = "An account with this email already exists. Please sign in instead."
                    "ERROR_WEAK_PASSWORD" -> _errorMessage.value = "Password is too weak. Please use at least 6 characters."
                    "ERROR_INVALID_EMAIL" -> _errorMessage.value = "Invalid email format. Please check your email."
                    "ERROR_OPERATION_NOT_ALLOWED" -> _errorMessage.value = "Sign up is not allowed for this app."
                    "ERROR_TOO_MANY_REQUESTS" -> _errorMessage.value = "Too many failed attempts. Try again later."
                    else -> _errorMessage.value = "Sign up failed: ${e.message}"
                }
            } catch (e: Exception) {
                Log.e(TAG, "Sign up failed with exception: ${e.javaClass.simpleName} - ${e.message}")
                _errorMessage.value = "Sign up failed: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun signOut() {
        if (!::auth.isInitialized) {
            Log.e(TAG, "Firebase Auth not initialized")
            return
        }
        
        Log.d(TAG, "Signing out user")
        auth.signOut()
        _errorMessage.value = "Signed out successfully"
    }
    
    fun isUserLoggedIn(): Boolean {
        if (!::auth.isInitialized) {
            Log.e(TAG, "Firebase Auth not initialized")
            return false
        }
        
        val isLoggedIn = auth.currentUser != null
        Log.d(TAG, "User logged in status: $isLoggedIn")
        return isLoggedIn
    }
    
    fun clearErrorMessage() {
        _errorMessage.value = ""
    }
} 