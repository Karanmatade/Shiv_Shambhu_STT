package com.example.shivshambhu.presentation.favorite

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.shivshambhu.R
import com.example.shivshambhu.app.DETAIL_SCREEN_ROUTE
import com.example.shivshambhu.app.ui.components.AlertDialogView
import com.example.shivshambhu.app.ui.components.ErrorView
import com.example.shivshambhu.app.ui.components.LoadingView
import com.example.shivshambhu.app.ui.components.ProductCard
import com.example.shivshambhu.app.ui.components.OptimizedProductCard
import com.example.shivshambhu.data.model.FavoriteEntity
import com.example.shivshambhu.data.model.Rating
import com.example.shivshambhu.data.model.Product

@Composable
fun FavoriteScreen(
    favoriteViewModel: FavoriteViewModel = hiltViewModel(),
    navController: NavHostController,
) {
    val favoriteState = favoriteViewModel.favoriteState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Enhanced Header with Gradient Background
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shadowElevation = 4.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFFDB3022),
                                Color(0xFFFF6B6B)
                            )
                        )
                    )
                    .padding(horizontal = 8.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        navController.navigateUp()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "back",
                            tint = Color.White
                        )
                    }
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.favorites),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    IconButton(onClick = {
                        navController.navigate("cart")
                    }) {
                        Icon(
                            Icons.Outlined.ShoppingCart,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                }
            }
        }


        when (val state = favoriteState.value) {
            FavoriteState.Loading -> LoadingView()
            is FavoriteState.Success -> MainView(favorites = state.favorites, isFavorite = {
                val isFavorite by favoriteViewModel.isFavorite(it)
                    .collectAsStateWithLifecycle(false)
                isFavorite
            }, toggleFavorite = {
                favoriteViewModel.toggleFavorite(it)
            }, removeAllFavorites = {
                favoriteViewModel.clearAllFavorites()
            }) { clickedItemId ->
                navController.navigate("$DETAIL_SCREEN_ROUTE/$clickedItemId")
            }

            is FavoriteState.Error -> ErrorView(errorMessage = state.errorMessage) {
                favoriteViewModel.getAllFavorites()
            }

            FavoriteState.EmptyList -> EmptyListView {
                navController.navigate("home")
            }
        }
    }
}

@Composable
fun MainView(
    favorites: List<FavoriteEntity>,
    toggleFavorite: (FavoriteEntity) -> Unit,
    isFavorite: @Composable (Int) -> Boolean,
    removeAllFavorites: () -> Unit,
    onClickHandler: (Int) -> Unit
) {
    val openAlertDialog = remember { mutableStateOf(false) }

    if (openAlertDialog.value) {
        AlertDialogView(
            onDismissRequestText = stringResource(R.string.cancel),
            onDismissRequest = { openAlertDialog.value = false },
            onConfirmationText = stringResource(R.string.confirm),
            onConfirmation = {
                removeAllFavorites()
                openAlertDialog.value = false
            },
            dialogTitle = stringResource(R.string.removeDialogTitle),
            dialogText = stringResource(R.string.removeFavoriteDialogText),
            icon = Icons.Default.Delete
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp)
    ) {
        item {
            // Item Count and Remove All Section
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFF3E0)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = Color(0xFFDB3022),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${favorites.size} ${if (favorites.size == 1) "Item" else "Items"} Saved",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF222222)
                        )
                    }
                    
                    OutlinedButton(
                        onClick = { openAlertDialog.value = true },
                        colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFFDB3022)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.removeAll),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
        items(favorites.chunked(2)) { chunk ->
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut()
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                ) {
                    chunk.forEach { product ->
                        Box(modifier = Modifier.weight(1f)) {
                            OptimizedProductCard(
                                product = Product(
                                    id = product.id,
                                    title = product.title,
                                    price = product.price,
                                    description = "",
                                    category = product.category,
                                    image = product.image,
                                    rating = Rating(count = product.ratingCount, rate = product.ratingRate)
                                ),
                                isFavorite = isFavorite(product.id),
                                onFavoriteClick = { toggleFavorite(product) },
                                onClick = onClickHandler
                            )
                        }
                    }
                    // Add spacer for odd number of items
                    if (chunk.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyListView(goToHome: () -> Unit) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.empty))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Decorative Circle Background
        Box(
            modifier = Modifier
                .size(300.dp)
                .clip(CircleShape)
                .background(Color(0xFFFFF3E0).copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center
        ) {
            LottieAnimation(
                composition = composition,
                isPlaying = true,
                iterations = LottieConstants.IterateForever,
                modifier = Modifier.size(250.dp)
            )
        }
        
        Spacer(Modifier.height(32.dp))
        
        Icon(
            imageVector = Icons.Default.Favorite,
            contentDescription = null,
            tint = Color(0xFFDB3022).copy(alpha = 0.3f),
            modifier = Modifier.size(48.dp)
        )
        
        Spacer(Modifier.height(16.dp))
        
        Text(
            text = stringResource(R.string.favoriteListIsEmpty),
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = Color(0xFF222222),
            textAlign = TextAlign.Center
        )
        
        Spacer(Modifier.height(8.dp))
        
        Text(
            text = "Start adding items to your favorites\nto see them here",
            fontSize = 14.sp,
            color = Color(0xFF838383),
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )
        
        Spacer(Modifier.height(32.dp))
        
        ElevatedButton(
            onClick = goToHome,
            colors = androidx.compose.material3.ButtonDefaults.elevatedButtonColors(
                containerColor = Color(0xFFDB3022),
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 32.dp, vertical = 16.dp),
            elevation = androidx.compose.material3.ButtonDefaults.elevatedButtonElevation(
                defaultElevation = 4.dp,
                pressedElevation = 8.dp
            )
        ) {
            Text(
                text = stringResource(R.string.goToHome),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}