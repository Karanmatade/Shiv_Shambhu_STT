package com.example.shivshambhu.presentation.category

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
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
import com.example.shivshambhu.R
import com.example.shivshambhu.app.DETAIL_SCREEN_ROUTE
import com.example.shivshambhu.app.ui.components.ErrorView
import com.example.shivshambhu.app.ui.components.LoadingView
import com.example.shivshambhu.app.ui.components.ProductCard
import com.example.shivshambhu.app.ui.components.OptimizedProductCard

@Composable
fun CategoryScreen(
    categoryViewModel: CategoryViewModel = hiltViewModel(), 
    navController: NavHostController,
    initialCategory: String? = null
) {
    val categoriesState = categoryViewModel.categoriesState.collectAsStateWithLifecycle()
    val selectedCategory = categoryViewModel.selectedCategory.collectAsStateWithLifecycle().value
    var searchQuery by remember { mutableStateOf("") }
    
    // Set initial category when provided
    LaunchedEffect(initialCategory, categoriesState.value) {
        if (initialCategory != null && categoriesState.value is CategoryState.Success) {
            categoryViewModel.changeSelectedCategory(initialCategory)
        }
    }

    when (val state = categoriesState.value) {
        is CategoryState.Error -> ErrorView(errorMessage = state.errorMessage, onClick = {
            categoryViewModel.getAllCategories()
        })

        CategoryState.Loading -> LoadingView()
        is CategoryState.Success -> {
            if (state.categoryList.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF8F9FA))
                ) {
                    // Modern Header with Gradient
                    ModernCategoryHeader(
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        onSearchClick = { /* TODO: Implement search */ }
                    )
                    // Hero banner for category page
                    CategoryHeroBanner()
                    
                    // Categories Horizontal Scroll
                    EnhancedCategoriesView(
                        categoryList = state.categoryList,
                        selectedCategory = selectedCategory
                    ) {
                        categoryViewModel.changeSelectedCategory(newCategory = it)
                    }

                    // Featured carousel for the selected category
                    FeaturedInCategorySection(viewModel = categoryViewModel) {
                        navController.navigate("$DETAIL_SCREEN_ROUTE/$it")
                    }

                    // Products Grid
                    EnhancedProductsSection(
                        viewModel = categoryViewModel,
                        searchQuery = searchQuery
                    ) {
                        navController.navigate("$DETAIL_SCREEN_ROUTE/$it")
                    }
                }
            } else {
                EmptyView()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModernCategoryHeader(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSearchClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFDB3022),
                        Color(0xFFFF6B6B)
                    )
                )
            )
    ) {
        // Decorative circles
        Box(
            modifier = Modifier
                .size(120.dp)
                .offset(x = (-20).dp, y = (-20).dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.1f))
        )
        
        Box(
            modifier = Modifier
                .size(80.dp)
                .offset(x = 280.dp, y = 60.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.1f))
        )
        
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            // Title Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Shop by Category",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Discover amazing products",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Modern Search Bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                color = Color.White
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        modifier = Modifier
                            .padding(start = 16.dp)
                            .size(24.dp),
                        tint = Color(0xFF666666)
                    )
                    
                    TextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier.weight(1f),
                        placeholder = {
                            Text(
                                "Search products, brands...",
                                color = Color(0xFF999999),
                                fontSize = 15.sp
                            )
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent,
                        ),
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontSize = 15.sp,
                            color = Color(0xFF222222),
                            fontWeight = FontWeight.Medium
                        )
                    )
                    
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchQueryChange("") }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = Color(0xFF666666),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    
                    Surface(
                        onClick = onSearchClick,
                        modifier = Modifier.padding(4.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFDB3022)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Search",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryHeroBanner() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .height(160.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF00C6FF),
                            Color(0xFF0072FF)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Browse Top Picks",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.95f)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Handpicked collections for you",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun FeaturedInCategorySection(
    viewModel: CategoryViewModel,
    onClickHandler: (Int) -> Unit
) {
    val productsState = viewModel.productsState.collectAsStateWithLifecycle()
    if (productsState.value is ProductState.Success) {
        val products = (productsState.value as ProductState.Success).products
        val featured = products
            .sortedByDescending { it.rating.rate }
            .take(8)
        if (featured.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Featured",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF222222)
                        )
                        Text(
                            text = "Top rated in this category",
                            fontSize = 13.sp,
                            color = Color(0xFF666666)
                        )
                    }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(featured) { product ->
                        val isFavorite by viewModel.isFavorite(product.id)
                            .collectAsStateWithLifecycle(false)
                        OptimizedProductCard(
                            product = product,
                            isFavorite = isFavorite,
                            onFavoriteClick = { viewModel.toggleFavorite(it) },
                            onClick = onClickHandler,
                        )
                    }
                }
            }
        }
    }
}
@Composable
fun EnhancedCategoriesView(
    categoryList: List<String>,
    selectedCategory: String,
    changeSelectedCategory: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(vertical = 12.dp)) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                items(categoryList) { category ->
                    val isActive = category == selectedCategory
                    EnhancedCategoryChip(
                        title = category,
                        isActive = isActive,
                        icon = getCategoryIcon(category)
                    ) {
                        changeSelectedCategory(category)
                    }
                }
            }
        }
    }
}


@Composable
fun EnhancedCategoryChip(
    title: String,
    isActive: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClickHandler: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
    val pressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "scale"
    )

    val elevation by animateDpAsState(
        targetValue = if (isActive) 8.dp else 2.dp,
        animationSpec = tween(300),
        label = "elevation"
    )

    Surface(
        onClick = onClickHandler,
        modifier = Modifier
            .scale(scale)
            .shadow(
                elevation = elevation,
                shape = RoundedCornerShape(20.dp),
                spotColor = if (isActive) MaterialTheme.colorScheme.primary else Color.Gray
            ),
        shape = RoundedCornerShape(20.dp),
        color = if (isActive) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        border = if (isActive) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else null,
        interactionSource = interactionSource
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = if (isActive) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            Text(
                text = title.capitalize(),
                fontSize = 15.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                color = if (isActive) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            
            if (isActive) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }

    LaunchedEffect(pressed) {
        if (pressed) haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
    }
}

// Helper function to get category-specific icons
@Composable
fun getCategoryIcon(category: String): androidx.compose.ui.graphics.vector.ImageVector {
    return when (category.lowercase()) {
        "all" -> Icons.Default.Apps
        "electronics" -> Icons.Default.Laptop
        "jewelery", "jewelry" -> Icons.Default.Diamond
        "men's clothing", "mens clothing" -> Icons.Default.Person
        "women's clothing", "womens clothing" -> Icons.Default.Woman
        else -> Icons.Default.Category
    }
}

fun String.capitalize(): String {
    return this.split(" ").joinToString(" ") { word ->
        word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EnhancedProductsSection(
    viewModel: CategoryViewModel,
    searchQuery: String,
    onClickHandler: (Int) -> Unit
) {
    val productsState = viewModel.productsState.collectAsStateWithLifecycle()
    val selectedCategory = viewModel.selectedCategory.collectAsStateWithLifecycle().value

    when (val state = productsState.value) {
        is ProductState.Error -> ErrorView(errorMessage = state.errorMessage) {
            viewModel.getProductsByCategory()
        }

        ProductState.Loading -> LoadingView()
        is ProductState.Success -> {
            // Filter products based on search query
            val filteredProducts = if (searchQuery.isBlank()) {
                state.products
            } else {
                state.products.filter { product ->
                    product.title.contains(searchQuery, ignoreCase = true) ||
                    product.category.contains(searchQuery, ignoreCase = true)
                }
            }
            
            Column(modifier = Modifier.fillMaxSize()) {
                // Products Count Header with modern design
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White,
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (searchQuery.isBlank()) selectedCategory.capitalize() else "Search Results",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF222222)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF4CAF50))
                                )
                                Text(
                                    text = "${filteredProducts.size} products available",
                                    fontSize = 13.sp,
                                    color = Color(0xFF666666),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        
                        // Filter button with badge
                        Surface(
                            onClick = { /* TODO: Add filter */ },
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF5F5F5)
                        ) {
                            Box(
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Icon(
                                    Icons.Default.FilterList,
                                    contentDescription = "Filter",
                                    tint = Color(0xFFDB3022),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                // Products Grid with Pull to Refresh
                if (filteredProducts.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.SearchOff,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = Color(0xFFCCCCCC)
                            )
                            Text(
                                text = "No products found",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF666666)
                            )
                            Text(
                                text = "Try adjusting your search",
                                fontSize = 14.sp,
                                color = Color(0xFF999999)
                            )
                        }
                    }
                } else {
                    PullToRefreshBox(
                        isRefreshing = false,
                        onRefresh = { viewModel.getProductsByCategory() }
                    ) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(filteredProducts) { product ->
                                val isFavorite by viewModel.isFavorite(product.id)
                                    .collectAsStateWithLifecycle(false)

                                OptimizedProductCard(
                                    product = product,
                                    isFavorite = isFavorite,
                                    onFavoriteClick = { viewModel.toggleFavorite(it) },
                                    onClick = onClickHandler
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun EmptyView() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Category,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
            Text(
                text = "No Categories Available",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Check back later for new products",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

