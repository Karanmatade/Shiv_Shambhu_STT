package com.example.shivshambhu.presentation.checkout

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.shivshambhu.data.model.Order
import com.example.shivshambhu.data.model.OrderItem
import com.example.shivshambhu.presentation.auth.AuthViewModel
import com.example.shivshambhu.presentation.order.OrderViewModel
import com.google.gson.Gson

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    navController: NavController,
    authViewModel: AuthViewModel = hiltViewModel(),
    orderViewModel: OrderViewModel = hiltViewModel(),
    cartViewModel: com.example.shivshambhu.presentation.cart.CartViewModel = hiltViewModel(),
    addressViewModel: com.example.shivshambhu.presentation.address.AddressViewModel = hiltViewModel()
) {
    var selectedPaymentMethod by remember { mutableStateOf("COD") }
    
    val userName = authViewModel.getUserDisplayName()
    val userEmail = authViewModel.getUserEmail()
    val userId = authViewModel.getUserId()
    
    // Get cart state
    val cartState by cartViewModel.cartState.collectAsStateWithLifecycle()
    
    // Extract cart items from state
    val cartItems = when (cartState) {
        is com.example.shivshambhu.presentation.cart.CartState.Success -> 
            (cartState as com.example.shivshambhu.presentation.cart.CartState.Success).products
        else -> emptyList()
    }
    
    // Calculate pricing
    val originalTotal = cartItems.sumOf { it.originalPrice * it.quantity }
    val subtotal = cartItems.sumOf { it.price * it.quantity } // Discounted price
    val itemCount = cartItems.sumOf { it.quantity }
    val deliveryCharges = if (itemCount >= 2) 0.0 else 50.0
    val discount = originalTotal - subtotal // Total discount from offers
    val totalAmount = subtotal + deliveryCharges
    
    // Get addresses from database
    val addresses by addressViewModel.addresses.collectAsStateWithLifecycle(initialValue = emptyList())
    val defaultAddress by addressViewModel.defaultAddress.collectAsStateWithLifecycle(initialValue = null)
    
    // Selected address from navigation or default
    var selectedAddress by remember { mutableStateOf<com.example.shivshambhu.data.model.SavedAddress?>(null) }
    
    // Get selected address from navigation back stack
    val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle
    LaunchedEffect(savedStateHandle) {
        savedStateHandle?.getStateFlow<com.example.shivshambhu.data.model.SavedAddress?>("selected_address", null)
            ?.collect { address ->
                if (address != null) {
                    selectedAddress = address
                    savedStateHandle.remove<com.example.shivshambhu.data.model.SavedAddress>("selected_address")
                }
            }
    }
    
    // Set default address if no address is selected
    LaunchedEffect(defaultAddress) {
        if (selectedAddress == null && defaultAddress != null) {
            selectedAddress = defaultAddress
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Checkout") },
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Step 1: Delivery Address
            item {
                SectionHeader(
                    stepNumber = "1",
                    title = "Delivery Address",
                    isCompleted = selectedAddress != null
                )
            }
            
            item {
                if (selectedAddress != null) {
                    CheckoutAddressCard(
                        address = selectedAddress!!,
                        onChangeAddress = { navController.navigate("address-selection") }
                    )
                } else if (addresses.isEmpty()) {
                    NoAddressCard(
                        onAddAddress = { navController.navigate("address-form") }
                    )
                } else {
                    SelectAddressCard(
                        onSelectAddress = { navController.navigate("address-selection") }
                    )
                }
            }
            
            // Step 2: Payment Method
            item {
                Spacer(modifier = Modifier.height(8.dp))
                SectionHeader(
                    stepNumber = "2",
                    title = "Payment Method",
                    isCompleted = selectedPaymentMethod.isNotEmpty()
                )
            }
            
            item {
                PaymentMethodSection(
                    selectedMethod = selectedPaymentMethod,
                    onMethodSelected = { selectedPaymentMethod = it }
                )
            }
            
            // Step 3: Order Summary
            item {
                Spacer(modifier = Modifier.height(8.dp))
                SectionHeader(
                    stepNumber = "3",
                    title = "Order Summary",
                    isCompleted = true
                )
            }
            
            item {
                OrderSummaryCard(
                    itemCount = itemCount,
                    originalTotal = originalTotal,
                    subtotal = subtotal,
                    discount = discount,
                    deliveryCharges = deliveryCharges,
                    totalAmount = totalAmount
                )
            }
            
            // Place Order Button
            item {
                Button(
                    onClick = {
                        if (selectedAddress != null) {
                            // Save order to database
                            val orderId = "ORD${System.currentTimeMillis().toString().takeLast(8)}"
                            
                            // Convert cart items to OrderItem format and serialize to JSON
                            val orderItems = cartItems.map { cartItem ->
                                OrderItem(
                                    productId = cartItem.id,
                                    title = cartItem.title,
                                    image = cartItem.image,
                                    price = cartItem.price,
                                    quantity = cartItem.quantity
                                )
                            }
                            val itemsJson = Gson().toJson(orderItems)
                            
                            val order = Order(
                                orderId = orderId,
                                userId = userId,
                                items = itemsJson,
                                totalAmount = totalAmount,
                                orderDate = System.currentTimeMillis(),
                                deliveryAddress = "${selectedAddress!!.addressLine}, ${selectedAddress!!.city}, ${selectedAddress!!.state} - ${selectedAddress!!.pincode}",
                                paymentMethod = selectedPaymentMethod,
                                orderStatus = "Placed",
                                estimatedDelivery = "3-5 business days"
                            )
                            orderViewModel.saveOrder(order)
                            
                            // Store order data for success screen (in VM)
                            orderViewModel.setLastPlacedOrder(
                                order = order,
                                orderItems = orderItems,
                                subtotal = subtotal,
                                discount = discount,
                                deliveryCharges = deliveryCharges
                            )
                            
                            // Clear cart after placing order
                            cartViewModel.removeAllFromCart()
                            
                            // Also pass data via SavedStateHandle so the success screen can read reliably
                            navController.currentBackStackEntry?.savedStateHandle?.set("success_order_id", orderId)
                            navController.currentBackStackEntry?.savedStateHandle?.set("success_items_json", itemsJson)
                            navController.currentBackStackEntry?.savedStateHandle?.set("success_payment", selectedPaymentMethod)
                            navController.currentBackStackEntry?.savedStateHandle?.set("success_order_date", order.orderDate)

                            navController.navigate("order-success")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDB3022)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    enabled = selectedAddress != null
                ) {
                    Text(
                        text = "PLACE ORDER",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun SectionHeader(stepNumber: String, title: String, isCompleted: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(
                    if (isCompleted) Color(0xFF4CAF50) else Color(0xFFDB3022),
                    RoundedCornerShape(16.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stepNumber,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF222222)
        )
    }
}

@Composable
fun CheckoutAddressCard(address: com.example.shivshambhu.data.model.SavedAddress, onChangeAddress: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Delivering to",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }
                TextButton(onClick = onChangeAddress) {
                    Text(
                        text = "CHANGE",
                        color = Color(0xFFDB3022),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = address.name,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "+91 ${address.phone}",
                fontSize = 14.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${address.addressLine}, ${address.city}, ${address.state} - ${address.pincode}",
                fontSize = 14.sp,
                color = Color(0xFF666666),
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
fun SelectAddressCard(onSelectAddress: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelectAddress() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = Color(0xFFDB3022),
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Select Delivery Address",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF222222)
                )
                Text(
                    text = "Choose from saved addresses",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color(0xFFDB3022)
            )
        }
    }
}

@Composable
fun NoAddressCard(onAddAddress: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = Color(0xFFD32F2F),
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "No Delivery Address",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color(0xFF222222)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Please add a delivery address to continue",
                fontSize = 13.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onAddAddress,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFDB3022)
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Address")
            }
        }
    }
}

@Composable
fun PaymentMethodSection(selectedMethod: String, onMethodSelected: (String) -> Unit) {
    var upiId by remember { mutableStateOf("") }
    var upiError by remember { mutableStateOf<String?>(null) }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            // UPI Payment Method
            PaymentMethodItem(
                icon = Icons.Default.QrCode,
                title = "UPI",
                subtitle = "Google Pay, PhonePe, Paytm & more",
                isSelected = selectedMethod == "UPI",
                onClick = { onMethodSelected("UPI") },
                iconTint = Color(0xFF673AB7),
                isExpandable = true
            )
            
            // UPI Input Field (shown when UPI is selected)
            androidx.compose.animation.AnimatedVisibility(
                visible = selectedMethod == "UPI",
                enter = androidx.compose.animation.expandVertically() + androidx.compose.animation.fadeIn(),
                exit = androidx.compose.animation.shrinkVertically() + androidx.compose.animation.fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 52.dp, top = 8.dp, end = 8.dp, bottom = 8.dp)
                ) {
                    OutlinedTextField(
                        value = upiId,
                        onValueChange = { 
                            upiId = it
                            upiError = null
                        },
                        label = { Text("Enter UPI ID") },
                        placeholder = { Text("example@paytm") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.AlternateEmail,
                                contentDescription = null,
                                tint = Color(0xFF673AB7)
                            )
                        },
                        isError = upiError != null,
                        supportingText = {
                            if (upiError != null) {
                                Text(
                                    text = upiError ?: "",
                                    color = Color(0xFFD32F2F)
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF673AB7),
                            focusedLabelColor = Color(0xFF673AB7),
                            cursorColor = Color(0xFF673AB7)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Verify Button
                    Button(
                        onClick = {
                            if (upiId.isEmpty()) {
                                upiError = "Please enter UPI ID"
                            } else if (!upiId.contains("@")) {
                                upiError = "Invalid UPI ID format"
                            } else {
                                upiError = null
                                // TODO: Verify UPI ID
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF673AB7)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Verify UPI ID")
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Popular UPI Apps
                    Text(
                        text = "Or pay using UPI apps",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        UpiAppButton(
                            name = "GPay",
                            icon = Icons.Default.Payment,
                            onClick = { /* TODO: Launch GPay */ }
                        )
                        UpiAppButton(
                            name = "PhonePe",
                            icon = Icons.Default.Phone,
                            onClick = { /* TODO: Launch PhonePe */ }
                        )
                        UpiAppButton(
                            name = "Paytm",
                            icon = Icons.Default.Wallet,
                            onClick = { /* TODO: Launch Paytm */ }
                        )
                    }
                }
            }
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
            
            // Cash on Delivery
            PaymentMethodItem(
                icon = Icons.Default.Money,
                title = "Cash on Delivery (COD)",
                subtitle = "Pay when you receive",
                isSelected = selectedMethod == "COD",
                onClick = { onMethodSelected("COD") },
                showRecommended = true,
                iconTint = Color(0xFF4CAF50)
            )
        }
    }
}

@Composable
fun PaymentMethodItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    showRecommended: Boolean = false,
    iconTint: Color = Color(0xFFDB3022),
    isExpandable: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .background(
                if (isSelected) Color(0xFFFFF3E0) else Color.Transparent,
                RoundedCornerShape(8.dp)
            )
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Radio Button
        Icon(
            imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (isSelected) Color(0xFFDB3022) else Color.Gray,
            modifier = Modifier.size(24.dp)
        )
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // Payment Method Icon
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(iconTint.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // Text Content
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = Color(0xFF222222)
                )
                if (showRecommended) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF4CAF50), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "RECOMMENDED",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
        
        // Chevron for expandable/selected item
        if (isExpandable || isSelected) {
            Icon(
                imageVector = if (isExpandable && isSelected) Icons.Default.ExpandMore else Icons.Default.ChevronRight,
                contentDescription = null,
                tint = if (isSelected) Color(0xFFDB3022) else Color.Gray,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun RowScope.UpiAppButton(
    name: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .weight(1f)
            .height(56.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = Color(0xFF673AB7)
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF673AB7).copy(alpha = 0.3f))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = Color(0xFF673AB7)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = name,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun OrderSummaryCard(
    itemCount: Int,
    originalTotal: Double,
    subtotal: Double,
    discount: Double,
    deliveryCharges: Double,
    totalAmount: Double
) {
    val savings = discount + (if (deliveryCharges == 0.0) 50.0 else 0.0)
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Price Details Header
            Text(
                text = "PRICE DETAILS",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color(0xFF666666)
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            PriceRow(
                "Price ($itemCount ${if (itemCount == 1) "item" else "items"})", 
                "₹${String.format("%.0f", originalTotal)}"
            )
            
            if (discount > 0) {
                PriceRow(
                    "Discount", 
                    "-₹${String.format("%.0f", discount)}", 
                    isDiscount = true
                )
            }
            
            PriceRow(
                "Delivery Charges", 
                if (deliveryCharges == 0.0) "FREE" else "₹${String.format("%.0f", deliveryCharges)}", 
                isFree = deliveryCharges == 0.0,
                strikethrough = if (deliveryCharges == 0.0) "₹50" else null
            )
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            
            // Total Amount
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total Amount",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF222222)
                )
                Text(
                    text = "₹${String.format("%.0f", totalAmount)}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color(0xFF222222)
                )
            }
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            
            // Savings Badge (only show if there are savings)
            if (savings > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFE8F5E9), RoundedCornerShape(6.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "You will save ₹${String.format("%.0f", savings)} on this order",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF2E7D32)
                    )
                }
            }
            
            // Delivery Info Badge
            if (itemCount < 2) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFF3E0), RoundedCornerShape(6.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = Color(0xFFFF9800),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Add ${2 - itemCount} more ${if (2 - itemCount == 1) "item" else "items"} for FREE delivery",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFE65100)
                    )
                }
            }
            
            // Safe and Secure Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Safe and Secure Payments",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun PriceRow(
    label: String, 
    value: String, 
    isDiscount: Boolean = false, 
    isFree: Boolean = false,
    strikethrough: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = Color(0xFF666666)
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (strikethrough != null) {
                Text(
                    text = strikethrough,
                    fontSize = 13.sp,
                    color = Color.Gray,
                    style = androidx.compose.ui.text.TextStyle(
                        textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                    )
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = value,
                fontSize = 14.sp,
                color = when {
                    isDiscount -> Color(0xFF4CAF50)
                    isFree -> Color(0xFF4CAF50)
                    else -> Color(0xFF222222)
                },
                fontWeight = if (isFree || isDiscount) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}

