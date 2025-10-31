package com.example.shivshambhu.presentation.detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.shivshambhu.R
import com.example.shivshambhu.app.CHECKOUT_ROUTE
import com.example.shivshambhu.app.ui.components.Accordion
import com.example.shivshambhu.app.ui.components.AccordionView
import com.example.shivshambhu.app.ui.components.ErrorView
import com.example.shivshambhu.app.ui.components.DetailScreenSkeleton
import com.example.shivshambhu.app.ui.components.ProductQuantitySectionView
import com.example.shivshambhu.data.model.FavoriteEntity
import com.example.shivshambhu.data.model.Product
import com.example.shivshambhu.data.model.Rating
import com.example.shivshambhu.utils.ImageUtils
import kotlin.math.roundToInt
import android.graphics.BitmapFactory
import androidx.palette.graphics.Palette
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt as kRoundToInt
 

@Composable
fun DetailScreen(
    detailViewModel: DetailViewModel = hiltViewModel(),
    navController: NavHostController,
    productId: Int
) {
    val detailState = detailViewModel.detailState.collectAsStateWithLifecycle()
    val quantity = detailViewModel.itemQuantity.collectAsStateWithLifecycle()

    when (val state = detailState.value) {
        is DetailState.Error -> ErrorView(state.errorMessage) {
            detailViewModel.getSingleProduct()
        }

        DetailState.Loading -> DetailScreenSkeleton()
        is DetailState.Success -> MainView(state.product,
            quantity = quantity.value ?: 0,
            addOrIncrementProduct = {
                detailViewModel.addOrIncrementProduct(state.product!!)
            },
            removeOrDecrementProduct = {
                detailViewModel.removeOrDecrementProduct(
                    product = state.product!!
                )
            },
            removeFromCart = {
                detailViewModel.removeFromCart(state.product!!)
            },
            backClickHandler = {
                navController.navigateUp()
            },
            isFavorite = {
                val isFavorite by detailViewModel.isFavorite(it).collectAsStateWithLifecycle(false)

                isFavorite
            },
            toggleFavorite = {
                detailViewModel.toggleFavorite(it)
            },
            goToCheckout = {
                if ((quantity.value ?: 0) == 0) {
                    detailViewModel.addOrIncrementProduct(state.product!!)
                }
                navController.navigate(CHECKOUT_ROUTE)
            },
            errorHandler = {
                detailViewModel.getSingleProduct()
            }
        )
    }
}

@Composable
private fun MainView(
    product: Product?,
    quantity: Int,
    addOrIncrementProduct: () -> Unit,
    removeOrDecrementProduct: () -> Unit,
    removeFromCart: () -> Unit,
    backClickHandler: () -> Unit,
    isFavorite: @Composable (Int) -> Boolean,
    toggleFavorite: (FavoriteEntity) -> Unit,
    errorHandler: () -> Unit,
    goToCheckout: () -> Unit
) {
    if (product == null) {
        ErrorView(errorMessage = null) {
            errorHandler()
        }
    } else {
        DetailView(
            product,
            quantity,
            addOrIncrementProduct,
            removeOrDecrementProduct,
            removeFromCart = removeFromCart,
            isFavorite = isFavorite,
            toggleFavorite = toggleFavorite,
            backClickHandler,
            goToCheckout = goToCheckout
        )
    }
}

@Composable
private fun DetailView(
    product: Product,
    quantity: Int,
    addOrIncrementProduct: () -> Unit,
    removeOrDecrementProduct: () -> Unit,
    removeFromCart: () -> Unit,
    isFavorite: @Composable (Int) -> Boolean,
    toggleFavorite: (FavoriteEntity) -> Unit,
    backClickHandler: () -> Unit,
    goToCheckout: () -> Unit
) {
    // Premium selectors state
    val availableSizes = remember { listOf("S", "M", "L", "XL") }
    val availableColors = remember { listOf("Red", "Black", "White") }
    var selectedSize by remember { mutableStateOf<String?>(null) }
    var selectedColor by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val imageResId = ImageUtils.getDrawableResourceId(context, product.image)

    // Confetti animation when item first added to cart
    var showCelebration by remember { mutableStateOf(false) }
    var previousQuantity by remember { mutableStateOf(quantity) }
    LaunchedEffect(quantity) {
        if (quantity > previousQuantity && previousQuantity == 0) {
            showCelebration = true
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        previousQuantity = quantity
    }

    val celebrationComposition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.offer)
    )

    // Dynamic gradient derived from image dominant color
    var headerColors by remember {
        mutableStateOf(listOf(Color(0xFFFF7E5F), Color(0xFFFBD3E9)))
    }
    LaunchedEffect(imageResId) {
        runCatching {
            val input = context.resources.openRawResource(imageResId)
            val bitmap = BitmapFactory.decodeStream(input)
            val palette = Palette.from(bitmap).clearFilters().generate()
            val base = Color((palette.getDominantColor(0xFFFF7E5F.toInt())))
            val lighter = androidx.compose.ui.graphics.lerp(base, Color.White, 0.6f)
            headerColors = listOf(base, lighter)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
        ) {
            // Top gradient header and actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = headerColors,
                            startY = 0f,
                            endY = 300f
                        )
                    )
                    .graphicsLayer { translationY = -scrollState.value * 0.15f },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = backClickHandler) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "back"
                    )
                }
                Text(
                    text = stringResource(R.string.productDetail),
                    fontSize = 20.sp,
                    color = Color(0xFF222222)
                )
                IconButton(onClick = {
                    toggleFavorite(
                        FavoriteEntity(
                            id = product.id,
                            image = product.image,
                            price = product.price,
                            title = product.title,
                            ratingCount = product.rating.count,
                            ratingRate = product.rating.rate,
                            category = product.category,
                        )
                    )
                }) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = "like",
                        tint = if (isFavorite(product.id)) Color(0xFFDB3022) else Color.Gray
                    )
                }
            }
            // Elevated image card for premium look with zoom/pan
            androidx.compose.material3.Card(
                shape = RoundedCornerShape(20.dp),
                colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = Color.White),
                elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .height(420.dp)
                    .fillMaxWidth()
            ) {
                var scale by remember { mutableStateOf(1f) }
                var offsetX by remember { mutableStateOf(0f) }
                var offsetY by remember { mutableStateOf(0f) }
                val transformState = rememberTransformableState { zoomChange, panChange, _ ->
                    scale = (scale * zoomChange).coerceIn(1f, 3f)
                    if (scale > 1f) {
                        offsetX += panChange.x
                        offsetY += panChange.y
                    } else {
                        offsetX = 0f
                        offsetY = 0f
                    }
                }
                val imageModifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = offsetX
                        translationY = offsetY
                    }
                    .transformable(transformState)

                AsyncImage(
                    model = imageResId,
                    contentDescription = product.description,
                        modifier = imageModifier,
                    contentScale = ContentScale.Fit
                )
            }
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Text(
                    text = product.title,
                    color = Color(0xFF1B1B1B),
                    fontSize = 20.sp,
                )
                // Badges row (category + discount if any)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    androidx.compose.material3.Surface(
                        color = Color(0xFFF5F7FA),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = product.category,
                            color = Color(0xFF4A4A4A),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            fontSize = 12.sp
                        )
                    }
                    if (product.hasDiscount) {
                        androidx.compose.material3.Surface(
                            color = Color(0xFFEFFAF1),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFB7E4C7))
                        ) {
                            Text(
                                text = "-${product.discountPercentage}%",
                                color = Color(0xFF2E7D32),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = product.category, fontSize = 12.sp, color = Color(0xFF9B9B9B))
                        RatingStars(rating = product.rating)
                    }
                    
                    // Price with discount (premium styling)
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        // Discounted Price
                        Text(
                            text = "₹${String.format("%.0f", product.discountedPrice)}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFDB3022)
                        )
                        
                        // Original Price with discount badge
                        if (product.hasDiscount) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "₹${String.format("%.0f", product.price)}",
                                    fontSize = 14.sp,
                                    color = Color.Gray,
                                    textDecoration = TextDecoration.LineThrough
                                )
                                Text(
                                    text = "-${product.discountPercentage}%",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF4CAF50)
                                )
                            }
                        }
                    }
                }
                Text(text = product.description, fontSize = 12.sp, color = Color(0xFF838383))

                // Size selector chips
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = stringResource(R.string.size), fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        availableSizes.forEach { size ->
                            val selected = selectedSize == size
                            androidx.compose.material3.Surface(
                                onClick = { selectedSize = size },
                                shape = RoundedCornerShape(100),
                                color = if (selected) Color(0xFFDB3022) else Color(0xFFF5F5F5),
                                contentColor = if (selected) Color.White else Color(0xFF333333),
                                border = if (selected) null else BorderStroke(1.dp, Color(0xFFE6E6E6))
                            ) {
                                Text(
                                    text = size,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                // Color selector swatches
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = stringResource(R.string.color), fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        availableColors.forEach { colorName ->
                            val selected = selectedColor == colorName
                            val swatchColor = when (colorName.lowercase()) {
                                "red" -> Color(0xFFE53935)
                                "black" -> Color(0xFF1F1F1F)
                                else -> Color(0xFFFFFFFF)
                            }
                            androidx.compose.material3.Surface(
                                onClick = { selectedColor = colorName },
                                shape = RoundedCornerShape(100),
                                color = Color.Transparent,
                                border = BorderStroke(2.dp, if (selected) Color(0xFFDB3022) else Color(0xFFE0E0E0))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .padding(4.dp)
                                ) {
                                    androidx.compose.material3.Surface(
                                        color = swatchColor,
                                        shape = RoundedCornerShape(100),
                                        border = if (colorName.equals("white", true)) BorderStroke(1.dp, Color(0xFFBDBDBD)) else null,
                                        modifier = Modifier.fillMaxSize()
                                    ) {}
                                }
                            }
                        }
                    }
                }

                AccordionView(
                    accordionItems = listOf(Accordion(title = {
                        Text(
                            text = stringResource(
                                R.string.accordion_item_details_title
                            )
                        )
                    },
                        desc = { Text(text = stringResource(R.string.accordion_item_details_desc)) }),
                        Accordion(title = { Text(text = stringResource(R.string.accordion_shipping_info_title)) },
                            desc = { Text(text = stringResource(R.string.accordion_shipping_info_desc)) }),
                        Accordion(title = { Text(text = stringResource(R.string.accordion_support_title)) },
                            desc = { Text(text = stringResource(R.string.accordion_support_desc)) })
                    )
                )



                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = stringResource(R.string.shipping_returns_title))

                    Text(
                        text = stringResource(R.string.shipping_returns_desc),
                        color = Color(0xFF838383)
                    )
                }
            }

        }

        // Sticky dual-CTA bottom bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedVisibility(
                visible = quantity > 0,
            ) {
                Row(modifier = Modifier.padding(horizontal = 8.dp)) {
                    ProductQuantitySectionView(
                        quantity = quantity,
                        onIncrement = addOrIncrementProduct,
                        onDecrement = removeOrDecrementProduct
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                var bounce by remember { mutableStateOf(false) }
                val bounceScale by animateFloatAsState(
                    targetValue = if (bounce) 0.96f else 1f,
                    animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
                    label = "cta_bounce"
                )
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        bounce = true
                        if (quantity > 0) removeFromCart() else addOrIncrementProduct()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .scale(bounceScale),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDB3022), contentColor = Color.White
                    )
                ) {
                    AnimatedContent(
                        targetState = quantity > 0,
                        label = "cta_text"
                    ) { removing ->
                        Text(
                            text = if (removing) stringResource(R.string.remove_from_cart)
                            else stringResource(R.string.add_to_cart),
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
                Button(
                    onClick = {
                        // Ensure item present in cart then navigate to checkout
                        if (quantity == 0) addOrIncrementProduct() else haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        goToCheckout()
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF111111), contentColor = Color.White
                    )
                ) {
                    Text(
                        text = stringResource(R.string.buyNow),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                }
            }
        }

        // Celebration overlay
        AnimatedVisibility(visible = showCelebration) {
            Box(modifier = Modifier
                .fillMaxSize(), contentAlignment = Alignment.Center) {
                LottieAnimation(composition = celebrationComposition)
            }
        }
    }
}

@Composable
fun RatingStars(rating: Rating) {
    val roundedRating = rating.rate.roundToInt()

    Row(verticalAlignment = Alignment.CenterVertically) {
        repeat(5) { index ->
            val isFilled = index < roundedRating
            Star(filled = isFilled)
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = "(${rating.count})", fontSize = 10.sp, color = Color(0xFF9B9B9B))
    }
}

@Composable
private fun Star(filled: Boolean) {
    Icon(
        imageVector = if (filled) Icons.Filled.Star else Icons.Outlined.Star,
        contentDescription = null,
        tint = if (filled) Color(0xFFFFBA49) else Color.Gray,
        modifier = Modifier.size(24.dp)
    )
}