package com.example.bazaaro_admin.ui.screens

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bazaaro_admin.data.repository.AdminUser
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.example.bazaaro_admin.data.model.OrderItem
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun UsersScreen(viewModel: UsersViewModel = hiltViewModel()) {
    val activeUsers by viewModel.activeUsersCount.collectAsState()
    val users by viewModel.users.collectAsState()
    
    LaunchedEffect(Unit) {
        Log.d("UsersScreen", "Loading users")
        viewModel.loadUsers()
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Users",
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold)
            )
            
            // Test button
            IconButton(onClick = { 
                Log.d("UsersScreen", "Test fetch button clicked")
                viewModel.testFetchUsers() 
            }) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = "Refresh users"
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // KPI banner
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
            tonalElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.People,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Registered Users", style = MaterialTheme.typography.titleMedium)
                }
                Text("$activeUsers", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold))
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // User list header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Registered Users",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "${users.size} users",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Log.d("UsersScreen", "Rendering users list with ${users.size} users")
        
        if (users.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No users found")
            }
        } else {
            LazyColumn {
                items(users) { user ->
                    Log.d("UsersScreen", "Displaying user: ${user.name} (${user.email})")
                    UserItem(
                        user = user,
                        onExpand = { expanded ->
                            if (expanded) {
                                viewModel.loadOrdersForUser(user.userId)
                            }
                        },
                        orders = if (viewModel.expandedUserId.collectAsState().value == user.userId) viewModel.selectedUserOrders.collectAsState().value else emptyList(),
                        onDelete = { viewModel.deleteUser(user.userId) },
                        expanded = viewModel.expandedUserId.collectAsState().value == user.userId,
                        setExpanded = { isExp -> viewModel.expandedUserId.value = if (isExp) user.userId else null }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
fun UserItem(
    user: AdminUser,
    onExpand: (Boolean) -> Unit,
    orders: List<com.example.bazaaro_admin.data.repository.AdminOrder>,
    onDelete: () -> Unit,
    expanded: Boolean,
    setExpanded: (Boolean) -> Unit
) {
    Log.d("UsersScreen", "Creating UserItem for: ${user.name}")
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = user.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = user.email,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                // Actions
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = user.userId.take(6) + "...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(onClick = {
                        val willExpand = !expanded
                        setExpanded(willExpand)
                        onExpand(willExpand)
                    }) {
                        Text(if (expanded) "Hide" else "View Orders")
                    }
                    var showDelete by remember { mutableStateOf(false) }
                    if (showDelete) {
                        AlertDialog(
                            onDismissRequest = { showDelete = false },
                            title = { Text("Delete User") },
                            text = { Text("Are you sure you want to delete this user? This removes their record from Firestore.") },
                            confirmButton = {
                                TextButton(onClick = { showDelete = false; onDelete() }) { Text("Delete") }
                            },
                            dismissButton = {
                                TextButton(onClick = { showDelete = false }) { Text("Cancel") }
                            }
                        )
                    }
                    IconButton(onClick = { showDelete = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete user")
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Registration and last login info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Registered:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatTimestamp(user.registrationDate),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "Last Login:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = formatTimestamp(user.lastLogin),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // User ID (full)
            Text(
                text = "User ID: ${user.userId}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Purchases",
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (orders.isEmpty()) {
                    Text("No orders found for this user", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    orders.forEach { order ->
                        var expandedOrder by remember(order.orderId) { mutableStateOf(false) }
                        val items: List<OrderItem> = remember(order.items) {
                            try {
                                val type = object : TypeToken<List<OrderItem>>() {}.type
                                Gson().fromJson<List<OrderItem>>(order.items, type) ?: emptyList()
                            } catch (e: Exception) {
                                // Fallback: older text format "Product 1 x2, Product 2 x1"
                                order.items.split(",", limit = 50).mapNotNull { item ->
                                    val parts = item.split(" x")
                                    if (parts.size == 2) OrderItem(
                                        productId = 0,
                                        title = parts[0].trim(),
                                        image = "",
                                        price = 0.0,
                                        quantity = parts[1].trim().toIntOrNull() ?: 1
                                    ) else null
                                }
                            }
                        }

                        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.ShoppingCart, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("#${order.orderId.takeLast(8)} - ${order.orderStatus}")
                                    }
                                    TextButton(onClick = { expandedOrder = !expandedOrder }) {
                                        Text(if (expandedOrder) "Hide items" else "View items")
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("₹${String.format("%.2f", order.totalAmount)}", style = MaterialTheme.typography.bodyMedium)

                                if (expandedOrder) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    items.forEach { it ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(it.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("x${it.quantity}")
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }
    }
}

fun formatTimestamp(timestamp: Long): String {
    return try {
        val date = Date(timestamp)
        SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(date)
    } catch (e: Exception) {
        "Unknown date"
    }
}