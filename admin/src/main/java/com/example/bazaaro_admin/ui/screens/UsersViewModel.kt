package com.example.bazaaro_admin.ui.screens

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bazaaro_admin.data.repository.AdminRepository
import com.example.bazaaro_admin.data.repository.AdminUser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UsersViewModel @Inject constructor(
    private val repository: AdminRepository
) : ViewModel() {
    
    private val _activeUsersCount = MutableStateFlow(0)
    val activeUsersCount = _activeUsersCount.asStateFlow()
    
    private val _users = MutableStateFlow<List<AdminUser>>(emptyList())
    val users = _users.asStateFlow()
    private val _selectedUserOrders = MutableStateFlow<List<com.example.bazaaro_admin.data.repository.AdminOrder>>(emptyList())
    val selectedUserOrders = _selectedUserOrders.asStateFlow()
    val expandedUserId = MutableStateFlow<String?>(null)
    
    fun loadActiveUsers() {
        viewModelScope.launch {
            Log.d("UsersViewModel", "Loading active users")
            repository.getActiveUsersCount().collect {
                Log.d("UsersViewModel", "Received active users count: $it")
                _activeUsersCount.value = it
            }
        }
    }
    
    fun loadUsers() {
        viewModelScope.launch {
            Log.d("UsersViewModel", "Loading users from repository")
            repository.getUsers().collect {
                Log.d("UsersViewModel", "Received ${it.size} users from repository")
                _users.value = it
                _activeUsersCount.value = it.size
            }
        }
    }
    
    // Test function to manually fetch users
    fun testFetchUsers() {
        viewModelScope.launch {
            Log.d("UsersViewModel", "Testing manual user fetch")
            try {
                val users = repository.testFetchUsers()
                Log.d("UsersViewModel", "Test fetch returned ${users.size} users")
                _users.value = users
                _activeUsersCount.value = users.size
            } catch (e: Exception) {
                Log.e("UsersViewModel", "Error in test fetch: ${e.message}", e)
            }
        }
    }

    fun loadOrdersForUser(userId: String) {
        viewModelScope.launch {
            repository.getOrdersByUser(userId).collect { orders ->
                _selectedUserOrders.value = orders
            }
        }
    }

    fun deleteUser(userId: String) {
        viewModelScope.launch {
            repository.deleteUser(userId)
        }
    }
}