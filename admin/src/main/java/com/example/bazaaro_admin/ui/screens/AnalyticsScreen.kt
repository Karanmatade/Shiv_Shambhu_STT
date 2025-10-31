package com.example.bazaaro_admin.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bazaaro_admin.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun AnalyticsScreen(viewModel: AnalyticsViewModel = hiltViewModel()) {
    val analyticsData by viewModel.analyticsData.collectAsState()
    val range by viewModel.dateRange.collectAsState()
    var isVisible by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        viewModel.loadAnalytics()
        delay(100)
        isVisible = true
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            item {
                // Premium Header
                AnimatedVisibility(
                    visible = isVisible,
                    enter = fadeIn() + slideInVertically()
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.TrendingUp,
                                contentDescription = null,
                                tint = SuccessGreen,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Analytics Dashboard",
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 32.sp
                                    ),
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Performance Metrics & Insights",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))

                // Date range chips
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = range == AnalyticsRange.LAST_7_DAYS,
                        onClick = { viewModel.dateRange.value = AnalyticsRange.LAST_7_DAYS },
                        label = { Text("Last 7 days") },
                        leadingIcon = if (range == AnalyticsRange.LAST_7_DAYS) {
                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null
                    )
                    FilterChip(
                        selected = range == AnalyticsRange.LAST_30_DAYS,
                        onClick = { viewModel.dateRange.value = AnalyticsRange.LAST_30_DAYS },
                        label = { Text("Last 30 days") },
                        leadingIcon = if (range == AnalyticsRange.LAST_30_DAYS) {
                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null
                    )
                    FilterChip(
                        selected = range == AnalyticsRange.ALL_TIME,
                        onClick = { viewModel.dateRange.value = AnalyticsRange.ALL_TIME },
                        label = { Text("All time") },
                        leadingIcon = if (range == AnalyticsRange.ALL_TIME) {
                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null
                    )
                }
                
                // Summary cards with staggered animation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AnimatedVisibility(
                        visible = isVisible,
                        modifier = Modifier.weight(1f),
                        enter = fadeIn(animationSpec = tween(600, delayMillis = 100)) + 
                                scaleIn(animationSpec = tween(600, delayMillis = 100))
                    ) {
                        PremiumAnalyticsCard(
                            title = "Total Revenue",
                            value = "₹${String.format("%.2f", analyticsData.totalRevenue)}",
                            icon = Icons.Default.AttachMoney,
                            gradientColors = listOf(RevenueStart, RevenueEnd)
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    AnimatedVisibility(
                        visible = isVisible,
                        modifier = Modifier.weight(1f),
                        enter = fadeIn(animationSpec = tween(600, delayMillis = 200)) + 
                                scaleIn(animationSpec = tween(600, delayMillis = 200))
                    ) {
                        PremiumAnalyticsCard(
                            title = "Total Orders",
                            value = "${analyticsData.totalOrders}",
                            icon = Icons.Default.ShoppingCart,
                            gradientColors = listOf(OrdersStart, OrdersEnd)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    AnimatedVisibility(
                        visible = isVisible,
                        modifier = Modifier.weight(1f),
                        enter = fadeIn(animationSpec = tween(600, delayMillis = 300)) + 
                                scaleIn(animationSpec = tween(600, delayMillis = 300))
                    ) {
                        PremiumAnalyticsCard(
                            title = "Products Sold",
                            value = "${analyticsData.productsSold}",
                            icon = Icons.Default.Inventory,
                            gradientColors = listOf(ProductsStart, ProductsEnd)
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    AnimatedVisibility(
                        visible = isVisible,
                        modifier = Modifier.weight(1f),
                        enter = fadeIn(animationSpec = tween(600, delayMillis = 400)) + 
                                scaleIn(animationSpec = tween(600, delayMillis = 400))
                    ) {
                        PremiumAnalyticsCard(
                            title = "Active Users",
                            value = "${analyticsData.activeUsers}",
                            icon = Icons.Default.People,
                            gradientColors = listOf(UsersStart, UsersEnd)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Top selling products header
                AnimatedVisibility(
                    visible = isVisible,
                    enter = fadeIn(animationSpec = tween(600, delayMillis = 500))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Top Selling Products",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = TextPrimary
                            )
                            Text(
                                text = "Best performers",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = ProductsStart,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            items(analyticsData.topSellingProducts.size) { index ->
                AnimatedVisibility(
                    visible = isVisible,
                    enter = fadeIn(animationSpec = tween(400, delayMillis = 600 + (index * 100))) + 
                            slideInHorizontally(animationSpec = tween(400, delayMillis = 600 + (index * 100)))
                ) {
                    val product = analyticsData.topSellingProducts[index]
                    PremiumProductAnalyticsItem(
                        name = product.name,
                        sales = product.sales,
                        rank = index + 1
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun PremiumAnalyticsCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    gradientColors: List<Color>
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(pulseScale)
            .shadow(8.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(gradientColors),
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                // Icon with circular background
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = Color.White
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Value
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp
                    ),
                    color = Color.White
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // Title
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium
                    ),
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
fun PremiumProductAnalyticsItem(
    name: String,
    sales: Int,
    rank: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Rank badge
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.linearGradient(
                                when (rank) {
                                    1 -> listOf(Color(0xFFFFD700), Color(0xFFFFA500))
                                    2 -> listOf(Color(0xFFC0C0C0), Color(0xFF808080))
                                    3 -> listOf(Color(0xFFCD7F32), Color(0xFF8B4513))
                                    else -> listOf(InfoBlue.copy(alpha = 0.3f), InfoBlue.copy(alpha = 0.2f))
                                }
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (rank <= 3) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text(
                            text = "$rank",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = InfoBlue
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = TextPrimary,
                        maxLines = 2
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = SuccessGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Best seller",
                            style = MaterialTheme.typography.bodySmall,
                            color = SuccessGreen
                        )
                    }
                }
            }
            
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "$sales",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SuccessGreen.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "units sold",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = SuccessGreen,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}