package com.example.shivshambhu.data.repository

import com.example.shivshambhu.data.LocalProductsData
import com.example.shivshambhu.data.model.Product
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CategoriesRepository @Inject constructor() {
    suspend fun getAllCategories(): Result<List<String>> {
        return try {
            withContext(Dispatchers.IO) {
                val categories = LocalProductsData.getAllCategories()
                Result.success(categories)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getProductsByCategory(categoryName: String): Result<List<Product>?> {
        return try {
            withContext(Dispatchers.IO) {
                val products = LocalProductsData.getProductsByCategory(categoryName)
                Result.success(products)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAllProducts(): Result<List<Product>?> {
        return try {
            withContext(Dispatchers.IO) {
                val products = LocalProductsData.getAllProducts()
                Result.success(products)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}