package com.example.shivshambhu.data.repository

import com.example.shivshambhu.data.local.AddressDao
import com.example.shivshambhu.data.model.SavedAddress
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AddressRepository @Inject constructor(
    private val addressDao: AddressDao,
    private val auth: FirebaseAuth
) {
    
    /**
     * Get all addresses for the current user
     */
    fun getUserAddresses(): Flow<List<SavedAddress>> = flow {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            addressDao.getUserAddresses(userId).collect { addresses ->
                emit(addresses)
            }
        } else {
            emit(emptyList())
        }
    }
    
    /**
     * Get the default address for the current user
     */
    fun getDefaultAddress(): Flow<SavedAddress?> = flow {
        val userId = auth.currentUser?.uid
        if (userId != null) {
            addressDao.getUserAddresses(userId).collect { addresses ->
                emit(addresses.firstOrNull { it.isDefault })
            }
        } else {
            emit(null)
        }
    }
    
    /**
     * Save a new address
     */
    suspend fun saveAddress(address: SavedAddress): Result<Unit> {
        return try {
            val userId = auth.currentUser?.uid
            if (userId == null) {
                return Result.failure(Exception("User not logged in"))
            }
            
            // If this is the first address, make it default
            val existingAddresses = addressDao.getUserAddresses(userId).first()
            
            val isFirstAddress = existingAddresses.isEmpty()
            val addressToSave = address.copy(
                userId = userId,
                isDefault = isFirstAddress || address.isDefault
            )
            
            // If setting as default, clear other defaults first
            if (addressToSave.isDefault) {
                addressDao.clearDefaultAddresses(userId)
            }
            
            addressDao.insertAddress(addressToSave)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Update an existing address
     */
    suspend fun updateAddress(address: SavedAddress): Result<Unit> {
        return try {
            val userId = auth.currentUser?.uid
            if (userId == null) {
                return Result.failure(Exception("User not logged in"))
            }
            
            // If setting as default, clear other defaults first
            if (address.isDefault) {
                addressDao.clearDefaultAddresses(userId)
            }
            
            addressDao.updateAddress(address)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Set an address as default
     */
    suspend fun setDefaultAddress(addressId: Int): Result<Unit> {
        return try {
            val userId = auth.currentUser?.uid
            if (userId == null) {
                return Result.failure(Exception("User not logged in"))
            }
            
            addressDao.clearDefaultAddresses(userId)
            addressDao.setDefaultAddress(addressId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Delete an address
     */
    suspend fun deleteAddress(address: SavedAddress): Result<Unit> {
        return try {
            addressDao.deleteAddress(address)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get current user ID
     */
    fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }
}
