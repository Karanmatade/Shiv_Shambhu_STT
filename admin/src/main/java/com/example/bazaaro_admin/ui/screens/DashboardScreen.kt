package com.example.bazaaro_admin.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bazaaro_admin.R
import androidx.navigation.NavController
import com.example.bazaaro_admin.navigation.AdminDestinations
import com.example.bazaaro_admin.ui.theme.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(navController: NavController, viewModel: DashboardViewModel = hiltViewModel()) {
    val dashboardData by viewModel.dashboardData.collectAsState()
    val revenueSeries by viewModel.revenueSeries.collectAsState()
    var isVisible by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        viewModel.loadDashboardData()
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
                // Premium Header with Gradient
                AnimatedVisibility(
                    visible = isVisible,
                    enter = fadeIn() + slideInVertically()
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.title_dashboard),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 32.sp
                            ),
                            color = TextPrimary
                        )
                        Text(
                            text = "Real-time Business Insights",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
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
                        PremiumDashboardCard(
                            title = "Total Revenue",
                            value = "₹${String.format("%.2f", dashboardData.totalRevenue)}",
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
                        PremiumDashboardCard(
                            title = "Active Users",
                            value = "${dashboardData.activeUsers}",
                            icon = Icons.Default.People,
                            gradientColors = listOf(UsersStart, UsersEnd)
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
                        PremiumDashboardCard(
                            title = "Total Orders",
                            value = "${dashboardData.totalOrders}",
                            icon = Icons.Default.ShoppingCart,
                            gradientColors = listOf(OrdersStart, OrdersEnd)
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    AnimatedVisibility(
                        visible = isVisible,
                        modifier = Modifier.weight(1f),
                        enter = fadeIn(animationSpec = tween(600, delayMillis = 400)) + 
                                scaleIn(animationSpec = tween(600, delayMillis = 400))
                    ) {
                        PremiumDashboardCard(
                            title = "Products",
                            value = "${dashboardData.totalProducts}",
                            icon = Icons.Default.Inventory,
                            gradientColors = listOf(ProductsStart, ProductsEnd)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))

                // Quick actions
                Text(
                    text = "Quick Actions",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        title = "Add Product",
                        subtitle = "Create a new item",
                        icon = Icons.Default.Add,
                        gradientColors = listOf(ProductsStart, ProductsEnd),
                        modifier = Modifier.width(180.dp),
                        onClick = { navController.navigate(AdminDestinations.PRODUCTS.route) }
                    )
                    QuickActionCard(
                        title = "Export Orders",
                        subtitle = "Share CSV export",
                        icon = Icons.Default.IosShare,
                        gradientColors = listOf(InfoBlue, UsersEnd),
                        modifier = Modifier.width(180.dp),
                        onClick = { navController.navigate(AdminDestinations.ORDERS.route) }
                    )
                    QuickActionCard(
                        title = "Manage Users",
                        subtitle = "View and manage",
                        icon = Icons.Default.People,
                        gradientColors = listOf(UsersStart, UsersEnd),
                        modifier = Modifier.width(180.dp),
                        onClick = { navController.navigate(AdminDestinations.USERS.route) }
                    )
                    QuickActionCard(
                        title = "View Analytics",
                        subtitle = "Trends & KPIs",
                        icon = Icons.Default.QueryStats,
                        gradientColors = listOf(RevenueStart, RevenueEnd),
                        modifier = Modifier.width(180.dp),
                        onClick = { navController.navigate(AdminDestinations.ANALYTICS.route) }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Revenue line chart (simple sparkline)
                Text(
                    text = "Revenue (last 7 days)",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                RevenueSparkline(points = revenueSeries.map { it.revenue })
                
                // Recent orders header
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
                                text = "Recent Orders",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = TextPrimary
                            )
                            Text(
                                text = "Latest transactions",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = SuccessGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            items(dashboardData.recentOrders.size) { index ->
                AnimatedVisibility(
                    visible = isVisible,
                    enter = fadeIn(animationSpec = tween(400, delayMillis = 600 + (index * 100))) + 
                            slideInHorizontally(animationSpec = tween(400, delayMillis = 600 + (index * 100)))
                ) {
                    val order = dashboardData.recentOrders[index]
                    PremiumRecentOrderItem(
                        orderId = order.orderId,
                        customer = order.customer,
                        amount = order.amount,
                        status = order.status
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun PremiumDashboardCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    gradientColors: List<Color>
) {
    var scale by remember { mutableStateOf(1f) }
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
fun RevenueSparkline(points: List<Double>) {
    val max = (points.maxOrNull() ?: 0.0).coerceAtLeast(1.0)
    val min = points.minOrNull() ?: 0.0
    val range = (max - min).coerceAtLeast(1.0)
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        tonalElevation = 1.dp,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
    ) {
        Canvas(modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)) {
            if (points.isEmpty()) return@Canvas
            val path = Path()
            val widthStep = if (points.size > 1) size.width / (points.size - 1) else size.width
            points.forEachIndexed { i, v ->
                val x = i * widthStep
                val normalized = (v - min) / range
                val y = size.height - (normalized * size.height)
                if (i == 0) path.moveTo(x, y.toFloat()) else path.lineTo(x, y.toFloat())
            }
            drawPath(path = path, color = SuccessGreen, style = Stroke(width = 6f, cap = StrokeCap.Round))
        }
    }
}

@Composable
fun PremiumRecentOrderItem(
    orderId: String,
    customer: String,
    amount: Double,
    status: String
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
                // Status indicator circle
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            when (status) {
                                "Delivered" -> SuccessGreen.copy(alpha = 0.2f)
                                "Shipped" -> InfoBlue.copy(alpha = 0.2f)
                                "Placed" -> WarningOrange.copy(alpha = 0.2f)
                                else -> Color.Gray.copy(alpha = 0.2f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (status) {
                            "Delivered" -> Icons.Default.CheckCircle
                            "Shipped" -> Icons.Default.LocalShipping
                            "Placed" -> Icons.Default.Schedule
                            else -> Icons.Default.ShoppingBag
                        },
                        contentDescription = null,
                        tint = when (status) {
                            "Delivered" -> SuccessGreen
                            "Shipped" -> InfoBlue
                            "Placed" -> WarningOrange
                            else -> Color.Gray
                        },
                        modifier = Modifier.size(24.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(16.dp))
                
                Column {
                    Text(
                        text = "Order #$orderId",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = customer,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
            
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "₹${String.format("%.2f", amount)}",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = when (status) {
                        "Delivered" -> SuccessGreen.copy(alpha = 0.15f)
                        "Shipped" -> InfoBlue.copy(alpha = 0.15f)
                        "Placed" -> WarningOrange.copy(alpha = 0.15f)
                        else -> Color.Gray.copy(alpha = 0.15f)
                    }
                ) {
                    Text(
                        text = status,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = when (status) {
                            "Delivered" -> SuccessGreen
                            "Shipped" -> InfoBlue
                            "Placed" -> WarningOrange
                            else -> Color.Gray
                        },
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    gradientColors: List<Color>,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(90.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush = Brush.linearGradient(gradientColors), shape = RoundedCornerShape(16.dp))
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    Text(subtitle, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall, maxLines = 1)
                }
            }
        }
    }
}