package com.example.shivshambhu.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shivshambhu.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val message: String) : AuthState()
    data class Error(val message: String) : AuthState()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    init {
        checkAuthStatus()
    }

    private fun checkAuthStatus() {
        _isLoggedIn.value = authRepository.isUserLoggedIn()
    }

    fun signUp(email: String, password: String, displayName: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            
            if (email.isBlank() || password.isBlank() || displayName.isBlank()) {
                _authState.value = AuthState.Error("Please fill all fields")
                return@launch
            }
            
            if (password.length < 6) {
                _authState.value = AuthState.Error("Password must be at least 6 characters")
                return@launch
            }
            
            authRepository.signUp(email, password, displayName).onSuccess {
                _authState.value = AuthState.Success("Account created successfully!")
                _isLoggedIn.value = true
            }.onFailure { error ->
                _authState.value = AuthState.Error(error.message ?: "Sign up failed")
            }
        }
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            
            if (email.isBlank() || password.isBlank()) {
                _authState.value = AuthState.Error("Please fill all fields")
                return@launch
            }
            
            authRepository.signIn(email, password).onSuccess {
                _authState.value = AuthState.Success("Signed in successfully!")
                _isLoggedIn.value = true
            }.onFailure { error ->
                _authState.value = AuthState.Error(error.message ?: "Sign in failed")
            }
        }
    }

    fun signOut() {
        authRepository.signOut()
        _isLoggedIn.value = false
        _authState.value = AuthState.Idle
    }

    fun resetPassword(email: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            
            if (email.isBlank()) {
                _authState.value = AuthState.Error("Please enter your email")
                return@launch
            }
            
            authRepository.resetPassword(email).onSuccess {
                _authState.value = AuthState.Success("Password reset email sent!")
            }.onFailure { error ->
                _authState.value = AuthState.Error(error.message ?: "Failed to send reset email")
            }
        }
    }

    fun resetAuthState() {
        _authState.value = AuthState.Idle
    }

    fun getUserDisplayName(): String {
        return authRepository.getUserDisplayName()
    }

    fun getUserEmail(): String {
        return authRepository.getUserEmail()
    }
    
    fun getUserId(): String {
        return authRepository.getUserId()
    }
}
