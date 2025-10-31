package com.example.bazaaro_admin.ui.screens

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bazaaro_admin.data.repository.AdminAuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AdminAuthRepository
) : ViewModel() {
    
    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState = _loginState.asStateFlow()
    
    fun adminLogin(email: String, password: String) {
        viewModelScope.launch {
            Log.d("LoginViewModel", "Attempting login with email: $email")
            _loginState.value = LoginState.Loading
            
            authRepository.adminSignIn(email, password)
                .onSuccess {
                    Log.d("LoginViewModel", "Login successful for user: ${it.email}")
                    _loginState.value = LoginState.Success
                }
                .onFailure {
                    Log.e("LoginViewModel", "Login failed: ${it.message}")
                    _loginState.value = LoginState.Error(it.message ?: "Login failed")
                }
        }
    }
    
    fun resetState() {
        _loginState.value = LoginState.Idle
    }
}

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    object Success : LoginState()
    data class Error(val message: String) : LoginState()
}