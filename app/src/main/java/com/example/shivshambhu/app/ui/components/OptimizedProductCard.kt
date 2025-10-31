package com.example.shivshambhu.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.shivshambhu.data.model.FavoriteEntity
import com.example.shivshambhu.data.model.Product
import com.example.shivshambhu.utils.DiscountUtils
import com.example.shivshambhu.utils.ImageUtils

/**
 * Optimized ProductCard with performance improvements:
 * - Stable keys for recomposition
 * - Optimized image loading
 * - Reduced nested compositions
 * - Efficient state management
 */
@Composable
fun OptimizedProductCard(
    product: Product,
    isFavorite: Boolean,
    onFavoriteClick: (FavoriteEntity) -> Unit,
    onClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // Memoize expensive calculations
    val discountedPrice = remember(product.id, product.price, product.category) {
        DiscountUtils.getDiscountedPrice(product.price, product.category)
    }
    
    val discountPercentage = remember(product.category) {
        DiscountUtils.getDiscountPercentage(product.category)
    }
    
    val hasDiscount = remember(discountPercentage) {
        discountPercentage > 0
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
            .clickable { onClick(product.id) },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Optimized Image Loading
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                ) {
                    val context = LocalContext.current
                    val imageResId = remember(product.image) {
                        ImageUtils.getDrawableResourceId(context, product.image)
                    }
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(imageResId)
                            .crossfade(300)
                            .build(),
                        contentDescription = product.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    // Discount Badge (only if has discount)
                    if (hasDiscount) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFDB3022)
                        ) {
                            Text(
                                text = "-$discountPercentage%",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Favorite Button
                    Surface(
                        onClick = {
                            onFavoriteClick(
                                FavoriteEntity(
                                    id = product.id,
                                    title = product.title,
                                    price = product.price,
                                    image = product.image,
                                    category = product.category,
                                    ratingCount = product.rating.count,
                                    ratingRate = product.rating.rate
                                )
                            )
                        },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(36.dp),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.9f)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) Color(0xFFDB3022) else Color.Gray,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }

                // Product Details
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Title
                    Text(
                        text = product.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF222222),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Price Section
                    if (hasDiscount) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "₹$discountedPrice",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFDB3022)
                            )
                            Text(
                                text = "₹${product.price}",
                                fontSize = 12.sp,
                                color = Color(0xFF9B9B9B),
                                style = LocalTextStyle.current.copy(
                                    textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                                )
                            )
                        }
                    } else {
                        Text(
                            text = "₹${product.price}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF222222)
                        )
                    }

                    // Rating
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = String.format("%.1f", product.rating.rate),
                            fontSize = 13.sp,
                            color = Color(0xFF666666)
                        )
                        Text(
                            text = "(${product.rating.count})",
                            fontSize = 12.sp,
                            color = Color(0xFF999999)
                        )
                    }
                }
            }
        }
    }
}
