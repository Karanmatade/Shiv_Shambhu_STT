package com.example.shivshambhu.presentation.order

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.shivshambhu.R
import com.example.shivshambhu.data.model.Order
import com.example.shivshambhu.utils.ImageUtils
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.example.shivshambhu.data.model.OrderItem
import com.example.shivshambhu.data.LocalProductsData
import com.example.shivshambhu.utils.enrichFromCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.os.Environment
import androidx.core.content.FileProvider
import android.content.Intent
import android.net.Uri
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnhancedOrderScreen(
    navController: NavController,
    orderViewModel: OrderViewModel = hiltViewModel()
) {
    val orders by orderViewModel.orders.collectAsStateWithLifecycle(initialValue = emptyList())
    var isLoading by remember { mutableStateOf(true) }
    
    // Stop loading after a short delay
    LaunchedEffect(orders) {
        kotlinx.coroutines.delay(1000)
        isLoading = false
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Order History") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFDB3022),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFFDB3022))
                }
            }
            orders.isEmpty() -> {
                EmptyOrdersView()
            }
            else -> {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(Color(0xFFF5F5F5)),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(orders) { order ->
                    OrderCard(order = order, navController = navController, onDeleteOrder = { 
                        orderViewModel.deleteOrder(order)
                    })
                }
            }
            }
        }
    }
}

@Composable
fun EmptyOrdersView() {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.ic_cart))
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        LottieAnimation(
            composition = composition,
            iterations = LottieConstants.IterateForever,
            modifier = Modifier.size(200.dp)
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "No Orders Yet",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF222222)
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Start shopping to see your orders here",
            fontSize = 14.sp,
            color = Color.Gray
        )
    }
}

@Composable
fun OrderCard(order: Order, navController: NavController, onDeleteOrder: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    var showTrackingDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Order Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Order #${order.orderId}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF222222)
                    )
                    Text(
                        text = formatDate(order.orderDate),
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }
                
                OrderStatusChip(status = order.orderStatus)
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(12.dp))
            
            // Order Summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Total Amount",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "₹${"%.2f".format(order.totalAmount)}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFDB3022)
                    )
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Payment",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = order.paymentMethod,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF222222)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Delivery Info
            Row(
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = Color(0xFFDB3022),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Delivery Address",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = order.deliveryAddress,
                        fontSize = 14.sp,
                        color = Color(0xFF222222)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { expanded = !expanded },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFDB3022)
                    )
                ) {
                    Text(if (expanded) "Hide Details" else "View Details")
                }
                
                Button(
                    onClick = { showTrackingDialog = true },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDB3022)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalShipping,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Track")
                }
            }
            
            // Delete Button
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { showDeleteDialog = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFB00020),
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Delete Order")
            }
            
            // Expanded Details
            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = "Order Items",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF222222)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                val items: List<OrderItem> = remember(order.items) {
                    try {
                        val type = object : TypeToken<List<OrderItem>>() {}.type
                        val parsed: List<OrderItem>? = Gson().fromJson(order.items, type)
                        if (parsed != null && parsed.isNotEmpty()) parsed.map { it.enrichFromCatalog() } else emptyList()
                    } catch (e: Exception) {
                        // Fallback: parse legacy text format "Product 1 x2, Product 2 x1"
                        order.items.split(", ").mapNotNull { raw ->
                            val parts = raw.split(" x")
                            if (parts.size == 2) OrderItem(
                                productId = 0,
                                title = parts[0].trim(),
                                image = LocalProductsData.getAllProducts().find { it.title.equals(parts[0].trim(), ignoreCase = true) }?.image ?: "",
                                price = LocalProductsData.getAllProducts().find { it.title.equals(parts[0].trim(), ignoreCase = true) }?.price ?: 0.0,
                                quantity = parts[1].trim().toIntOrNull() ?: 1
                            ) else null
                        }
                    }
                }

                if (items.isEmpty()) {
                    Text("No item details available", fontSize = 13.sp, color = Color.Gray)
                } else {
                    items.forEach { it ->
                        OrderItemRow(it)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            scope.launch(Dispatchers.IO) {
                                val filePath = com.example.shivshambhu.utils.PdfGenerator.generateInvoicePdf(
                                    context = context,
                                    orderId = order.orderId,
                                    orderDate = formatDate(order.orderDate),
                                    orderItems = items,
                                    subtotal = items.sumOf { it.price * it.quantity },
                                    discount = 0.0,
                                    deliveryCharges = 0.0,
                                    total = order.totalAmount,
                                    paymentMethod = order.paymentMethod
                                )
                                withContext(Dispatchers.Main) {
                                    if (filePath != null) {
                                        try {
                                            val file = java.io.File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "ShivShambhu Invoices/Invoice_${order.orderId}.pdf")
                                            val uri: Uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
                                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                                setDataAndType(uri, "application/pdf")
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            context.startActivity(Intent.createChooser(intent, "Open Invoice"))
                                        } catch (_: Exception) {}
                                    }
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDB3022))
                    ) {
                        Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("View Invoice")
                    }
                    Button(
                        onClick = {
                            scope.launch(Dispatchers.IO) {
                                val filePath = com.example.shivshambhu.utils.PdfGenerator.generateInvoicePdf(
                                    context = context,
                                    orderId = order.orderId,
                                    orderDate = formatDate(order.orderDate),
                                    orderItems = items,
                                    subtotal = items.sumOf { it.price * it.quantity },
                                    discount = 0.0,
                                    deliveryCharges = 0.0,
                                    total = order.totalAmount,
                                    paymentMethod = order.paymentMethod
                                )
                                withContext(Dispatchers.Main) {
                                    if (filePath != null) {
                                        try {
                                            val file = java.io.File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "ShivShambhu Invoices/Invoice_${order.orderId}.pdf")
                                            val uri: Uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "application/pdf"
                                                putExtra(Intent.EXTRA_STREAM, uri)
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            context.startActivity(Intent.createChooser(intent, "Share Invoice"))
                                        } catch (_: Exception) {}
                                    }
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDB3022))
                    ) {
                        Icon(Icons.Default.IosShare, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Share PDF")
                    }
                }
            }
        }
    }
    
    // Tracking Dialog
    if (showTrackingDialog) {
        AlertDialog(
            onDismissRequest = { showTrackingDialog = false },
            title = {
                Text(
                    text = "Order Tracking",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text("Order #${order.orderId}")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Status: ${order.orderStatus}", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Estimated Delivery: ${order.estimatedDelivery}")
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Simple tracking steps
                    TrackingStepSimple("Order Placed", true)
                    TrackingStepSimple("Order Confirmed", order.orderStatus != "Placed")
                    TrackingStepSimple("Shipped", order.orderStatus == "Shipped" || order.orderStatus == "Delivered")
                    TrackingStepSimple("Delivered", order.orderStatus == "Delivered")
                }
            },
            confirmButton = {
                TextButton(onClick = { showTrackingDialog = false }) {
                    Text("Close", color = Color(0xFFDB3022))
                }
            }
        )
    }
    
    // Delete Confirmation Dialog
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = {
                Text(
                    text = "Delete Order",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("Are you sure you want to delete this order? This action cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteOrder()
                        showDeleteDialog = false
                    }
                ) {
                    Text("Delete", color = Color(0xFFB00020))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun TrackingStepSimple(title: String, isCompleted: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Icon(
            imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (isCompleted) Color(0xFF4CAF50) else Color.Gray,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            fontSize = 14.sp,
            color = if (isCompleted) Color(0xFF222222) else Color.Gray
        )
    }
}

@Composable
fun OrderStatusChip(status: String) {
    val (backgroundColor, textColor) = when (status) {
        "Placed" -> Color(0xFFE3F2FD) to Color(0xFF1976D2)
        "Shipped" -> Color(0xFFFFF3E0) to Color(0xFFF57C00)
        "Delivered" -> Color(0xFFE8F5E9) to Color(0xFF388E3C)
        "Cancelled" -> Color(0xFFFFEBEE) to Color(0xFFD32F2F)
        else -> Color(0xFFF5F5F5) to Color(0xFF666666)
    }
    
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = status,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

@Composable
fun OrderItemRow(item: OrderItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = item.image,
            contentDescription = item.title,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(8.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(item.title, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text("Qty: ${item.quantity}", fontSize = 12.sp, color = Color.Gray)
        }
        Text("₹${"%.2f".format(item.price * item.quantity)}", fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}