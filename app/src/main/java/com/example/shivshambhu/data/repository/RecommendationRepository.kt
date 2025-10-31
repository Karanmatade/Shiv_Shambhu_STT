package com.example.shivshambhu.data.repository

import com.example.shivshambhu.data.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import kotlin.math.sqrt

class RecommendationRepository @Inject constructor(
    private val productsRepository: ProductsRepository
) {

    /**
     * Get personalized product recommendations based on user behavior
     */
    suspend fun getRecommendations(
        currentProductId: Int? = null,
        viewedProductIds: List<Int> = emptyList(),
        favoriteProductIds: List<Int> = emptyList(),
        limit: Int = 10
    ): Result<List<Product>> {
        return try {
            productsRepository.getAllProducts().map { allProducts ->
                val recommendations = mutableListOf<ScoredProduct>()

                allProducts.forEach { product ->
                    // Skip current product
                    if (product.id == currentProductId) return@forEach

                    var score = 0.0

                    // 1. Category-based recommendations
                    currentProductId?.let { currentId ->
                        val currentProduct = allProducts.find { it.id == currentId }
                        if (currentProduct?.category == product.category) {
                            score += 50.0
                        }
                    }

                    // 2. Based on viewed products
                    viewedProductIds.forEach { viewedId ->
                        val viewedProduct = allProducts.find { it.id == viewedId }
                        if (viewedProduct != null) {
                            // Same category bonus
                            if (viewedProduct.category == product.category) {
                                score += 30.0
                            }
                            // Similar price range bonus
                            if (arePricesSimilar(viewedProduct.price, product.price)) {
                                score += 20.0
                            }
                        }
                    }

                    // 3. Based on favorites
                    favoriteProductIds.forEach { favId ->
                        val favProduct = allProducts.find { it.id == favId }
                        if (favProduct != null) {
                            // Same category gets higher score
                            if (favProduct.category == product.category) {
                                score += 40.0
                            }
                            // Similar price range
                            if (arePricesSimilar(favProduct.price, product.price)) {
                                score += 25.0
                            }
                        }
                    }

                    // 4. Rating boost
                    score += product.rating.rate * 10

                    // 5. Popularity boost
                    score += (product.rating.count / 100.0) * 5

                    recommendations.add(ScoredProduct(product, score))
                }

                // Sort by score and return top recommendations
                recommendations
                    .sortedByDescending { it.score }
                    .take(limit)
                    .map { it.product }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get products from the same category
     */
    suspend fun getSimilarProducts(productId: Int, limit: Int = 6): Result<List<Product>> {
        return try {
            productsRepository.getAllProducts().map { allProducts ->
                val currentProduct = allProducts.find { it.id == productId }
                
                currentProduct?.let { product ->
                    allProducts
                        .filter { it.category == product.category && it.id != productId }
                        .sortedByDescending { it.rating.rate }
                        .take(limit)
                } ?: emptyList()
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get trending products (based on rating count - popularity)
     */
    suspend fun getTrendingProducts(limit: Int = 10): Result<List<Product>> {
        return try {
            productsRepository.getAllProducts().map { allProducts ->
                allProducts
                    .filter { it.rating.rate >= 3.5 } // Only good rated products
                    .sortedByDescending { it.rating.count } // Most reviewed
                    .take(limit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get top rated products
     */
    suspend fun getTopRatedProducts(limit: Int = 10): Result<List<Product>> {
        return try {
            productsRepository.getAllProducts().map { allProducts ->
                allProducts
                    .filter { it.rating.count > 50 } // Minimum reviews for credibility
                    .sortedByDescending { it.rating.rate }
                    .take(limit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get products in similar price range
     */
    suspend fun getProductsInPriceRange(
        targetPrice: Double,
        variance: Double = 0.3, // 30% variance
        limit: Int = 10
    ): Result<List<Product>> {
        return try {
            val minPrice = targetPrice * (1 - variance)
            val maxPrice = targetPrice * (1 + variance)

            productsRepository.getAllProducts().map { allProducts ->
                allProducts
                    .filter { it.price in minPrice..maxPrice }
                    .sortedByDescending { it.rating.rate }
                    .take(limit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get "Frequently Bought Together" recommendations
     * This is a simplified version - in production, this would use purchase history
     */
    suspend fun getFrequentlyBoughtTogether(productId: Int): Result<List<Product>> {
        return try {
            productsRepository.getAllProducts().map { allProducts ->
                val currentProduct = allProducts.find { it.id == productId }
                
                currentProduct?.let { product ->
                    // Recommend products from same or complementary categories
                    allProducts
                        .filter { 
                            it.id != productId && 
                            (it.category == product.category || 
                             areComplementaryCategories(product.category, it.category))
                        }
                        .sortedByDescending { it.rating.rate }
                        .take(3)
                } ?: emptyList()
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get new arrivals (simulated by higher IDs)
     */
    suspend fun getNewArrivals(limit: Int = 10): Result<List<Product>> {
        return try {
            productsRepository.getAllProducts().map { allProducts ->
                allProducts
                    .sortedByDescending { it.id } // Assuming higher ID = newer
                    .take(limit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get deals/offers (products with good rating and lower price in category)
     */
    suspend fun getDealsAndOffers(limit: Int = 10): Result<List<Product>> {
        return try {
            productsRepository.getAllProducts().map { allProducts ->
                val categoryAveragePrices = allProducts
                    .groupBy { it.category }
                    .mapValues { entry -> entry.value.map { it.price }.average() }

                allProducts
                    .filter { product ->
                        val avgPrice = categoryAveragePrices[product.category] ?: 0.0
                        product.price < avgPrice && product.rating.rate >= 3.0
                    }
                    .sortedBy { it.price }
                    .take(limit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Helper functions
    private fun arePricesSimilar(price1: Double, price2: Double, threshold: Double = 0.4): Boolean {
        val diff = kotlin.math.abs(price1 - price2)
        val avg = (price1 + price2) / 2
        return diff / avg <= threshold
    }

    private fun areComplementaryCategories(cat1: String, cat2: String): Boolean {
        val complementaryPairs = mapOf(
            "men's clothing" to listOf("electronics", "jewelery"),
            "women's clothing" to listOf("jewelery", "electronics"),
            "electronics" to listOf("men's clothing", "women's clothing"),
            "jewelery" to listOf("men's clothing", "women's clothing")
        )
        return complementaryPairs[cat1.lowercase()]?.contains(cat2.lowercase()) == true
    }

    private data class ScoredProduct(
        val product: Product,
        val score: Double
    )
}
