package com.example.shivshambhu.presentation.checkout

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.content.FileProvider
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.shivshambhu.R
import com.example.shivshambhu.data.model.OrderItem
import com.example.shivshambhu.presentation.order.OrderViewModel
import com.example.shivshambhu.utils.PdfGenerator
import com.example.shivshambhu.data.LocalProductsData
import com.example.shivshambhu.utils.enrichFromCatalog
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderSuccessScreen(
    navController: NavController,
    orderViewModel: OrderViewModel = hiltViewModel()
) {
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.ic_cart))
    var showInvoice by remember { mutableStateOf(false) }
    
    // Get last placed order data from ViewModel
    val lastPlacedOrderData by orderViewModel.lastPlacedOrder.collectAsStateWithLifecycle()
    val savedStateHandle = navController.previousBackStackEntry?.savedStateHandle
    // Pull from SavedState if available (source of truth immediately after checkout)
    val navOrderId: String? = savedStateHandle?.get<String>("success_order_id")
    val navItemsJson: String? = savedStateHandle?.get<String>("success_items_json")
    val navPayment: String? = savedStateHandle?.get<String>("success_payment")
    val navOrderDate: Long? = savedStateHandle?.get<Long>("success_order_date")
    
    // Extract order details
    val order = lastPlacedOrderData?.order
    val orderItems = lastPlacedOrderData?.orderItems ?: emptyList()
    val subtotal = lastPlacedOrderData?.subtotal ?: 0.0
    val discount = lastPlacedOrderData?.discount ?: 0.0
    val deliveryCharges = lastPlacedOrderData?.deliveryCharges ?: 0.0
    val total = order?.totalAmount ?: 0.0
    
    var headerOrderId by remember { mutableStateOf(navOrderId ?: (order?.orderId ?: "")) }
    var headerOrderDate by remember {
        mutableStateOf(
            if (navOrderDate != null)
                SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(navOrderDate))
            else if (order != null)
                SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(order.orderDate))
            else
                SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
        )
    }
    var headerPaymentMethod by remember { mutableStateOf(navPayment ?: (order?.paymentMethod ?: "COD")) }
    // Also observe live orders as a robust fallback
    val allOrders by orderViewModel.orders.collectAsStateWithLifecycle(initialValue = emptyList())


    // Fallback: if orderItems is empty, parse items from the order JSON string
    val itemsForInvoice: List<OrderItem> = try {
        // 1) Prefer parsing items from the saved order JSON
        if (!navItemsJson.isNullOrBlank()) {
            val type = object : com.google.gson.reflect.TypeToken<List<OrderItem>>() {}.type
            val parsed: List<OrderItem>? = Gson().fromJson(navItemsJson, type)
            if (!parsed.isNullOrEmpty()) parsed.map { it.enrichFromCatalog() } else emptyList()
        } else if (!order?.items.isNullOrBlank()) {
            val type = object : com.google.gson.reflect.TypeToken<List<OrderItem>>() {}.type
            val parsed: List<OrderItem>? = Gson().fromJson(order?.items, type)
            if (!parsed.isNullOrEmpty()) parsed.map { it.enrichFromCatalog() } else emptyList()
        } else if (orderItems.isNotEmpty()) {
            // 2) Fallback to in-memory items from ViewModel
            orderItems.map { it.enrichFromCatalog() }
        } else emptyList()
    } catch (_: Exception) {
        // Legacy text format fallback: "Product 1 x2, Product 2 x1"
        (order?.items ?: "").split(", ").mapNotNull { raw ->
            val parts = raw.split(" x")
            if (parts.size == 2) {
                val match = LocalProductsData.getAllProducts().find { it.title.equals(parts[0].trim(), ignoreCase = true) }
                OrderItem(
                    productId = match?.id ?: 0,
                    title = parts[0].trim(),
                    image = match?.image ?: "",
                    price = match?.price ?: 0.0,
                    quantity = parts[1].trim().toIntOrNull() ?: 1
                )
            } else null
        }
    }

    // If still empty (e.g., navigating back to success screen later), fetch order by id as final fallback
    val finalItemsForInvoice = remember(itemsForInvoice) { mutableStateOf(itemsForInvoice) }
    LaunchedEffect(itemsForInvoice, headerOrderId) {
        if (finalItemsForInvoice.value.isEmpty()) {
            // Try specific order
            val fetched = if (headerOrderId.isNotBlank()) {
                orderViewModel.fetchOrderById(headerOrderId)
            } else {
                orderViewModel.fetchLatestOrder()
            }
            if (fetched != null && fetched.items.isNotBlank()) {
                try {
                    val type = object : com.google.gson.reflect.TypeToken<List<OrderItem>>() {}.type
                    val parsed: List<OrderItem>? = Gson().fromJson(fetched.items, type)
                    finalItemsForInvoice.value = parsed?.map { it.enrichFromCatalog() } ?: emptyList()
                    headerOrderId = fetched.orderId
                    headerOrderDate = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(fetched.orderDate))
                    headerPaymentMethod = fetched.paymentMethod
                } catch (_: Exception) {}
            }
        }
    }

    // Fallback 2: If still empty, take the top order from the live orders flow
    LaunchedEffect(allOrders) {
        if (finalItemsForInvoice.value.isEmpty() && allOrders.isNotEmpty()) {
            val latest = allOrders.first()
            try {
                val type = object : com.google.gson.reflect.TypeToken<List<OrderItem>>() {}.type
                val parsed: List<OrderItem>? = Gson().fromJson(latest.items, type)
                finalItemsForInvoice.value = parsed?.map { it.enrichFromCatalog() } ?: emptyList()
                headerOrderId = latest.orderId
                headerOrderDate = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(latest.orderDate))
                headerPaymentMethod = latest.paymentMethod
            } catch (_: Exception) {}
        }
    }

    // Compute monetary fallbacks if missing from view model
    val computedSubtotal = if (subtotal > 0.0) subtotal else itemsForInvoice.sumOf { it.price * it.quantity }
    val computedTotal = if (total > 0.0) total else (computedSubtotal + deliveryCharges - discount)
    
    // Clear order data when leaving the screen
    DisposableEffect(Unit) {
        onDispose {
            orderViewModel.clearLastPlacedOrder()
        }
    }
    
    Scaffold(
        topBar = {
            if (showInvoice) {
                TopAppBar(
                    title = { Text("Order Invoice") },
                    navigationIcon = {
                        IconButton(onClick = { showInvoice = false }) {
                            Icon(Icons.Default.ArrowBack, "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFFDB3022),
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White
                    )
                )
            }
        }
    ) { paddingValues ->
        if (!showInvoice) {
            // Success Screen
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                LottieAnimation(
                    composition = composition,
                    iterations = 1,
                    modifier = Modifier.size(200.dp)
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Text(
                    text = "Order Placed Successfully!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4CAF50),
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = "Thank you for your order",
                    fontSize = 16.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Order ID: #${if (headerOrderId.isNotBlank()) headerOrderId else (order?.orderId ?: "")}",
                    fontSize = 14.sp,
                    color = Color(0xFF666666),
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(48.dp))
                
                // View Invoice Button
                Button(
                    onClick = { showInvoice = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF673AB7)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Receipt, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "View Invoice",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Button(
                    onClick = {
                        navController.navigate("order") {
                            popUpTo("home") { inclusive = false }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDB3022)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.LocalShipping, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Track Order",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                OutlinedButton(
                    onClick = {
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = true }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFDB3022)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.ShoppingBag, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Continue Shopping",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            // Invoice Screen
            InvoiceScreen(
                orderId = if (headerOrderId.isNotBlank()) headerOrderId else (order?.orderId ?: ""),
                orderDate = headerOrderDate,
                orderItems = finalItemsForInvoice.value,
                subtotal = if (finalItemsForInvoice.value.isNotEmpty()) finalItemsForInvoice.value.sumOf { it.price * it.quantity } else computedSubtotal,
                discount = discount,
                deliveryCharges = deliveryCharges,
                total = if (finalItemsForInvoice.value.isNotEmpty()) finalItemsForInvoice.value.sumOf { it.price * it.quantity } + deliveryCharges - discount else computedTotal,
                paymentMethod = headerPaymentMethod,
                rawItemsJson = order?.items ?: "",
                orderViewModel = orderViewModel
            )
        }
    }
}

@Composable
fun InvoiceScreen(
    orderId: String,
    orderDate: String,
    orderItems: List<OrderItem>,
    subtotal: Double,
    discount: Double,
    deliveryCharges: Double,
    total: Double,
    paymentMethod: String,
    rawItemsJson: String = "",
    orderViewModel: OrderViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isDownloading by remember { mutableStateOf(false) }

    // Build a reliable items list for UI and PDF: prefer provided list, otherwise parse raw JSON
    val parsedFromJson: List<OrderItem> = remember(rawItemsJson) {
        if (rawItemsJson.isBlank()) emptyList() else try {
            val type = object : com.google.gson.reflect.TypeToken<List<OrderItem>>() {}.type
            (Gson().fromJson<List<OrderItem>>(rawItemsJson, type) ?: emptyList()).map { it.enrichFromCatalog() }
        } catch (_: Exception) { emptyList() }
    }
    val itemsToShow = if (orderItems.isNotEmpty()) orderItems else parsedFromJson
    val uiSubtotal = (if (itemsToShow.isNotEmpty()) itemsToShow.sumOf { it.price * it.quantity } else subtotal)
    val uiTotal = uiSubtotal + deliveryCharges - discount
    // Debug: if parsed items are empty but raw JSON exists, show a hint block
    val showDebug = orderItems.isEmpty() && rawItemsJson.isNotBlank()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5)),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Invoice Header
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "INVOICE",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFDB3022)
                            )
                            Text(
                                text = "ShivShambhu",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF666666)
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.Receipt,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = Color(0xFFDB3022).copy(alpha = 0.2f)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    InvoiceRow("Order ID:", "#$orderId")
                    Spacer(modifier = Modifier.height(8.dp))
                    InvoiceRow("Order Date:", orderDate)
                    Spacer(modifier = Modifier.height(8.dp))
                    InvoiceRow("Payment Method:", paymentMethod)
                }
            }
        }
        
        // Order Items
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "ITEMS PURCHASED",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF666666)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    if (itemsToShow.isEmpty() && showDebug) {
                        Text(
                            text = "No line items available for this order.",
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
        
        items(itemsToShow) { item ->
            InvoiceItemCard(item)
        }
        
        // Price Summary
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "PRICE SUMMARY",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF666666)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    InvoiceRow("Subtotal", "₹${String.format("%.2f", uiSubtotal)}")
                    Spacer(modifier = Modifier.height(8.dp))
                    if (discount > 0) {
                        InvoiceRow(
                            "Discount", 
                            "-₹${String.format("%.2f", discount)}",
                            valueColor = Color(0xFF4CAF50)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    InvoiceRow(
                        "Delivery Charges", 
                        if (deliveryCharges == 0.0) "FREE" else "₹${String.format("%.2f", deliveryCharges)}",
                        valueColor = if (deliveryCharges == 0.0) Color(0xFF4CAF50) else Color(0xFF222222)
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Total Amount",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF222222)
                        )
                        Text(
                            text = "₹${String.format("%.2f", uiTotal)}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFDB3022)
                        )
                    }
                }
            }
        }
        
        // Download/Print Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        scope.launch(Dispatchers.IO) {
                            isDownloading = true
                            // If items are still empty, attempt an auto-repair by writing enriched items back to Firestore
                            if (itemsToShow.isEmpty() && rawItemsJson.isNotBlank()) {
                                try {
                                    val type = object : com.google.gson.reflect.TypeToken<List<OrderItem>>() {}.type
                                    val parsed = Gson().fromJson<List<OrderItem>>(rawItemsJson, type) ?: emptyList()
                                    val enriched = parsed.map { it.enrichFromCatalog() }
                                    if (enriched.isNotEmpty()) {
                                        // Best-effort repair (does not block UI)
                                        orderViewModel.repairOrderItems(orderId, enriched)
                                    }
                                } catch (_: Exception) {}
                            }

                            val filePath = PdfGenerator.generateInvoicePdf(
                                context = context,
                                orderId = orderId,
                                orderDate = orderDate,
                                orderItems = itemsToShow,
                                subtotal = uiSubtotal,
                                discount = discount,
                                deliveryCharges = deliveryCharges,
                                total = uiTotal,
                                paymentMethod = paymentMethod
                            )
                            withContext(Dispatchers.Main) {
                                isDownloading = false
                                if (filePath != null) {
                                    Toast.makeText(context, "Invoice saved to $filePath", Toast.LENGTH_LONG).show()
                                    try {
                                        val file = java.io.File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "ShivShambhu Invoices/Invoice_${orderId}.pdf")
                                        val uri: Uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
                                        val intent = Intent(Intent.ACTION_VIEW).apply {
                                            setDataAndType(uri, "application/pdf")
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Open Invoice"))
                                    } catch (_: Exception) {}
                                } else {
                                    Toast.makeText(context, "Failed to save invoice", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFDB3022)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isDownloading
                ) {
                    if (isDownloading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFFDB3022)
                        )
                    } else {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isDownloading) "Saving..." else "Download", fontWeight = FontWeight.SemiBold)
                }
                
                Button(
                    onClick = {
                        scope.launch(Dispatchers.IO) {
                            isDownloading = true
                            if (itemsToShow.isEmpty() && rawItemsJson.isNotBlank()) {
                                try {
                                    val type = object : com.google.gson.reflect.TypeToken<List<OrderItem>>() {}.type
                                    val parsed = Gson().fromJson<List<OrderItem>>(rawItemsJson, type) ?: emptyList()
                                    val enriched = parsed.map { it.enrichFromCatalog() }
                                    if (enriched.isNotEmpty()) {
                                        orderViewModel.repairOrderItems(orderId, enriched)
                                    }
                                } catch (_: Exception) {}
                            }

                            val filePath = PdfGenerator.generateInvoicePdf(
                                context = context,
                                orderId = orderId,
                                orderDate = orderDate,
                                orderItems = itemsToShow,
                                subtotal = uiSubtotal,
                                discount = discount,
                                deliveryCharges = deliveryCharges,
                                total = uiTotal,
                                paymentMethod = paymentMethod
                            )
                            withContext(Dispatchers.Main) {
                                isDownloading = false
                                if (filePath != null) {
                                    try {
                                        val file = java.io.File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), "ShivShambhu Invoices/Invoice_${orderId}.pdf")
                                        val uri: Uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "application/pdf"
                                            putExtra(Intent.EXTRA_STREAM, uri)
                                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Print/Share Invoice"))
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Invoice PDF saved! You can print it from your file manager.", Toast.LENGTH_LONG).show()
                                    }
                                } else {
                                    Toast.makeText(context, "Failed to generate PDF", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDB3022)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isDownloading
                ) {
                    if (isDownloading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                    } else {
                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isDownloading) "Saving..." else "Print", fontWeight = FontWeight.SemiBold)
                }
            }
        }
        
        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun InvoiceItemCard(item: OrderItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Item Image
            AsyncImage(
                model = item.image,
                contentDescription = item.title,
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFF5F5F5))
                    .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF222222)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Qty: ${item.quantity}",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }
            
            Text(
                text = "₹${String.format("%.2f", item.price * item.quantity)}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF222222)
            )
        }
    }
}

@Composable
fun InvoiceRow(
    label: String, 
    value: String,
    valueColor: Color = Color(0xFF222222)
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = Color(0xFF666666)
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = valueColor
        )
    }
}

suspend fun captureAndSaveInvoice(
    context: Context,
    orderId: String,
    orderDate: String,
    orderItems: List<OrderItem>,
    subtotal: Double,
    discount: Double,
    deliveryCharges: Double,
    total: Double,
    paymentMethod: String
) {
    withContext(Dispatchers.Main) {
        try {
            // Create a ComposeView to render the invoice
            val composeView = ComposeView(context).apply {
                setContent {
                    MaterialTheme {
                        Box(
                            modifier = Modifier
                                .width(800.dp)
                                .background(Color.White)
                                .padding(24.dp)
                        ) {
                            InvoiceContent(
                                orderId = orderId,
                                orderDate = orderDate,
                                orderItems = orderItems,
                                subtotal = subtotal,
                                discount = discount,
                                deliveryCharges = deliveryCharges,
                                total = total,
                                paymentMethod = paymentMethod
                            )
                        }
                    }
                }
            }

            // Measure and layout the view
            val widthSpec = android.view.View.MeasureSpec.makeMeasureSpec(
                (800 * context.resources.displayMetrics.density).toInt(),
                android.view.View.MeasureSpec.EXACTLY
            )
            val heightSpec = android.view.View.MeasureSpec.makeMeasureSpec(0, android.view.View.MeasureSpec.UNSPECIFIED)
            composeView.measure(widthSpec, heightSpec)
            composeView.layout(0, 0, composeView.measuredWidth, composeView.measuredHeight)

            // Create bitmap
            val bitmap = Bitmap.createBitmap(
                composeView.measuredWidth,
                composeView.measuredHeight,
                Bitmap.Config.ARGB_8888
            )
            val canvas = Canvas(bitmap)
            composeView.draw(canvas)

            // Save to gallery
            withContext(Dispatchers.IO) {
                saveBitmapToGallery(context, bitmap, orderId)
            }

            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Invoice saved to Gallery!", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Failed to save invoice: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}

fun saveBitmapToGallery(context: Context, bitmap: Bitmap, orderId: String) {
    val filename = "Invoice_$orderId.jpg"
    val fos: OutputStream?

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/ShivShambhu Invoices")
        }
        val imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
        fos = imageUri?.let { resolver.openOutputStream(it) }
    } else {
        val imagesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
        val appDir = File(imagesDir, "ShivShambhu Invoices")
        if (!appDir.exists()) {
            appDir.mkdirs()
        }
        val image = File(appDir, filename)
        fos = FileOutputStream(image)
    }

    fos?.use {
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, it)
    }
}

@Composable
fun InvoiceContent(
    orderId: String,
    orderDate: String,
    orderItems: List<OrderItem>,
    subtotal: Double,
    discount: Double,
    deliveryCharges: Double,
    total: Double,
    paymentMethod: String
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "INVOICE",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFDB3022)
                )
                Text(
                    text = "ShivShambhu",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF666666)
                )
            }
        }
        
        HorizontalDivider(thickness = 2.dp, color = Color(0xFFDB3022))
        
        // Order Details
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            InvoiceRow("Order ID:", "#$orderId")
            InvoiceRow("Order Date:", orderDate)
            InvoiceRow("Payment Method:", paymentMethod)
        }
        
        HorizontalDivider()
        
        // Items
        Text(
            text = "ITEMS PURCHASED",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF666666)
        )
        
        orderItems.forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Qty: ${item.quantity} × ₹${String.format("%.2f", item.price)}",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                }
                Text(
                    text = "₹${String.format("%.2f", item.price * item.quantity)}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            HorizontalDivider()
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Price Summary
        Text(
            text = "PRICE SUMMARY",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF666666)
        )
        
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            InvoiceRow("Subtotal", "₹${String.format("%.2f", subtotal)}")
            if (discount > 0) {
                InvoiceRow(
                    "Discount",
                    "-₹${String.format("%.2f", discount)}",
                    valueColor = Color(0xFF4CAF50)
                )
            }
            InvoiceRow(
                "Delivery Charges",
                if (deliveryCharges == 0.0) "FREE" else "₹${String.format("%.2f", deliveryCharges)}",
                valueColor = if (deliveryCharges == 0.0) Color(0xFF4CAF50) else Color(0xFF222222)
            )
        }
        
        HorizontalDivider(thickness = 2.dp)
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Total Amount",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "₹${String.format("%.2f", total)}",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFDB3022)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Thank you for shopping with ShivShambhu!",
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}
