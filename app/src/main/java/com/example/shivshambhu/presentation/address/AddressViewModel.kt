package com.example.shivshambhu.presentation.address

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shivshambhu.data.model.SavedAddress
import com.example.shivshambhu.data.repository.AddressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddressUiState(
    val addresses: List<SavedAddress> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class AddressViewModel @Inject constructor(
    private val addressRepository: AddressRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddressUiState())
    val uiState: StateFlow<AddressUiState> = _uiState.asStateFlow()
    
    val addresses: Flow<List<SavedAddress>> = addressRepository.getUserAddresses()
    val defaultAddress: Flow<SavedAddress?> = addressRepository.getDefaultAddress()

    init {
        loadAddresses()
    }
    
    private fun loadAddresses() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                addressRepository.getUserAddresses().collect { addressList ->
                    _uiState.update { 
                        it.copy(
                            addresses = addressList,
                            isLoading = false,
                            error = null
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load addresses"
                    )
                }
            }
        }
    }

    fun saveAddress(address: SavedAddress) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = addressRepository.saveAddress(address)
            result.fold(
                onSuccess = {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            successMessage = "Address saved successfully"
                        )
                    }
                    clearSuccessMessage()
                },
                onFailure = { error ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Failed to save address"
                        )
                    }
                }
            )
        }
    }

    fun updateAddress(address: SavedAddress) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = addressRepository.updateAddress(address)
            result.fold(
                onSuccess = {
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            successMessage = "Address updated successfully"
                        )
                    }
                    clearSuccessMessage()
                },
                onFailure = { error ->
                    _uiState.update { 
                        it.copy(
                            isLoading = false,
                            error = error.message ?: "Failed to update address"
                        )
                    }
                }
            )
        }
    }

    fun setDefaultAddress(addressId: Int) {
        viewModelScope.launch {
            val result = addressRepository.setDefaultAddress(addressId)
            result.fold(
                onSuccess = {
                    _uiState.update { 
                        it.copy(successMessage = "Default address updated")
                    }
                    clearSuccessMessage()
                },
                onFailure = { error ->
                    _uiState.update { 
                        it.copy(error = error.message ?: "Failed to set default address")
                    }
                }
            )
        }
    }

    fun deleteAddress(address: SavedAddress) {
        viewModelScope.launch {
            val result = addressRepository.deleteAddress(address)
            result.fold(
                onSuccess = {
                    _uiState.update { 
                        it.copy(successMessage = "Address deleted successfully")
                    }
                    clearSuccessMessage()
                },
                onFailure = { error ->
                    _uiState.update { 
                        it.copy(error = error.message ?: "Failed to delete address")
                    }
                }
            )
        }
    }
    
    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
    
    private fun clearSuccessMessage() {
        viewModelScope.launch {
            kotlinx.coroutines.delay(2000)
            _uiState.update { it.copy(successMessage = null) }
        }
    }
}
