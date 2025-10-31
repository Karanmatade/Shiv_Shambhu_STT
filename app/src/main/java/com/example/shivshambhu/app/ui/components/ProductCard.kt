package com.example.shivshambhu.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import androidx.compose.animation.ExperimentalSharedTransitionApi
 
import com.example.shivshambhu.data.model.FavoriteEntity
import com.example.shivshambhu.data.model.Rating
import com.example.shivshambhu.utils.DiscountUtils
import com.example.shivshambhu.utils.ImageUtils

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ProductCard(
    id: Int,
    title: String,
    image: String,
    rating: Rating,
    price: Double,
    category: String,
    isFavorite: Boolean,
    toggleFavorite: (FavoriteEntity) -> Unit,
    clickHandler: (Int) -> Unit,
    onBuyNow: ((Int) -> Unit)? = null // Add buy now callback
) {
    val context = LocalContext.current
    val imageResId = ImageUtils.getDrawableResourceId(context, image)
    
    Column(modifier = Modifier
        .width(180.dp)
        .fillMaxHeight()
        .clickable {
            clickHandler(id)
        }) {

        Box(
            modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopEnd
        ) {
            val imageModifier = Modifier
                .width(160.dp)
                .height(170.dp)
                .align(Alignment.Center)
            AsyncImage(
                model = imageResId,
                contentDescription = title,
                modifier = imageModifier
            )
            
            // Discount Badge
            val discountPercentage = DiscountUtils.getDiscountPercentage(category)
            if (discountPercentage > 0) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    color = Color(0xFFDB3022),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "-$discountPercentage%",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }

            IconButton(
                onClick = {
                    toggleFavorite(
                        FavoriteEntity(
                            id = id,
                            image = image,
                            price = price,
                            title = title,
                            ratingCount = rating.count,
                            ratingRate = rating.rate,
                            category = category,
                        )
                    )
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
                    .background(color = Color(0xFF292526), shape = CircleShape)
                    .width(36.dp)
                    .height(36.dp)
                    .clip(CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "heart",
                    modifier = Modifier.size(24.dp),
                    tint = if (isFavorite) Color(0xFFDB3022) else Color.White
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        Text(
            text = title, color = Color(0xFF121111), fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))

        Text(text = category, color = Color(0xFF787676), fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))

        // Price Section with Discount
        val discountedPrice = DiscountUtils.getDiscountedPrice(price, category)
        val hasDiscount = DiscountUtils.hasDiscount(category)
        
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Column {
                if (hasDiscount) {
                    // Discounted Price
                    Text(
                        text = DiscountUtils.formatPrice(discountedPrice),
                        color = Color(0xFFDB3022),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    // Original Price (Strikethrough)
                    Text(
                        text = DiscountUtils.formatPrice(price),
                        color = Color(0xFF9B9B9B),
                        fontSize = 12.sp,
                        textDecoration = TextDecoration.LineThrough
                    )
                } else {
                    Text(
                        text = DiscountUtils.formatPrice(price),
                        color = Color(0xFF292526),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "star",
                    tint = Color(0xFFFFD33C),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))

                Text(text = rating.rate.toString(), fontSize = 12.sp)
            }
        }
        
        // Add Buy Now button if callback is provided
        if (onBuyNow != null) {
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { onBuyNow(id) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFDB3022),
                    contentColor = Color.White
                ),
                contentPadding = ButtonDefaults.ContentPadding
            ) {
                Text(text = "Buy Now", fontSize = 12.sp)
            }
        }
    }
}