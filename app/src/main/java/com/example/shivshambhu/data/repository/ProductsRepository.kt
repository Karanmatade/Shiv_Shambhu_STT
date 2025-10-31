package com.example.shivshambhu.data.repository

import com.example.shivshambhu.data.LocalProductsData
import com.example.shivshambhu.data.model.Product
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ProductsRepository @Inject constructor() {

    suspend fun getAllProducts(): Result<List<Product>> {
        return try {
            withContext(Dispatchers.IO) {
                val products = LocalProductsData.getAllProducts()
                Result.success(products)
            }
        } catch (err: Exception) {
            Result.failure(err)
        }
    }

    suspend fun getSingleProduct(productId: Int): Result<Product?> {
        return try {
            withContext(Dispatchers.IO) {
                val product = LocalProductsData.getProductById(productId)
                Result.success(product)
            }
        } catch (err: Exception) {
            Result.failure(err)
        }
    }

}