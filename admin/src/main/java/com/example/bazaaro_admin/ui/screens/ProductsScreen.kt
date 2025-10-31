package com.example.bazaaro_admin.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.bazaaro_admin.data.model.Product
import com.example.bazaaro_admin.data.model.Rating
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.platform.LocalContext
import android.net.Uri
import android.content.Intent
import android.provider.OpenableColumns
import java.io.BufferedReader
import java.io.InputStreamReader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductsScreen(viewModel: ProductsViewModel = hiltViewModel()) {
    val products by viewModel.filteredProducts.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val sortOption by viewModel.sortOption.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var categoryExpanded by remember { mutableStateOf(false) }
    val selectedIds by viewModel.selectedProductIds.collectAsState()
    val context = LocalContext.current
    var showBulkDialog by remember { mutableStateOf(false) }
    var bulkDelta by remember { mutableStateOf("0") }
    
    LaunchedEffect(Unit) {
        viewModel.loadProducts()
    }
    
    Scaffold(
        floatingActionButton = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FloatingActionButton(
                    onClick = {
                        selectedProduct = null
                        showAddDialog = true
                    }
                ) { Icon(Icons.Default.Add, contentDescription = "Add Product") }

                FloatingActionButton(
                    onClick = { showBulkDialog = true },
                    containerColor = MaterialTheme.colorScheme.secondary
                ) { Icon(Icons.Default.SelectAll, contentDescription = "Bulk Edit") }

                FloatingActionButton(
                    onClick = {
                        // Launch a file picker for CSV
                        try {
                            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                                type = "text/*"
                                addCategory(Intent.CATEGORY_OPENABLE)
                            }
                            context.startActivity(intent)
                        } catch (_: Exception) {}
                    },
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ) { Icon(Icons.Default.UploadFile, contentDescription = "Import CSV") }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "Products Management",
                style = MaterialTheme.typography.headlineMedium
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            // Filters Row
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    label = { Text("Search products") },
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Category dropdown
                    ExposedDropdownMenuBox(
                        expanded = categoryExpanded,
                        onExpandedChange = { categoryExpanded = !categoryExpanded },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = viewModel.selectedCategory.collectAsState().value,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = categoryExpanded,
                            onDismissRequest = { categoryExpanded = false }
                        ) {
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat) },
                                    onClick = {
                                        viewModel.selectCategory(cat)
                                        categoryExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Sort selector
                    var sortExpanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = sortExpanded,
                        onExpandedChange = { sortExpanded = !sortExpanded },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = when (sortOption) {
                                ProductSortOption.TITLE_AZ -> "Title (A-Z)"
                                ProductSortOption.PRICE_LOW_HIGH -> "Price (Low-High)"
                                ProductSortOption.PRICE_HIGH_LOW -> "Price (High-Low)"
                                ProductSortOption.RATING_HIGH_LOW -> "Rating (High-Low)"
                            },
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Sort by") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sortExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = sortExpanded,
                            onDismissRequest = { sortExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Title (A-Z)") },
                                onClick = { viewModel.selectSort(ProductSortOption.TITLE_AZ); sortExpanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Price (Low-High)") },
                                onClick = { viewModel.selectSort(ProductSortOption.PRICE_LOW_HIGH); sortExpanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Price (High-Low)") },
                                onClick = { viewModel.selectSort(ProductSortOption.PRICE_HIGH_LOW); sortExpanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Rating (High-Low)") },
                                onClick = { viewModel.selectSort(ProductSortOption.RATING_HIGH_LOW); sortExpanded = false }
                            )
                        }
                    }
                }
            }
            
            if (products.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "No products found",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Button(
                            onClick = { viewModel.loadSampleProducts() }
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Load Sample Products")
                        }
                    }
                }
            } else {
                LazyColumn {
                    items(products) { product ->
                        val isSelected = selectedIds.contains(product.id)
                        ProductItem(
                            product = product,
                            selected = isSelected,
                            onToggleSelect = { viewModel.toggleProductSelection(product.id) },
                            onEdit = {
                                selectedProduct = product
                                showAddDialog = true
                            },
                            onDelete = {
                                viewModel.deleteProduct(product.id)
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
    
    if (showAddDialog) {
        ProductDialog(
            product = selectedProduct,
            onDismiss = { showAddDialog = false },
            onConfirm = { product ->
                if (selectedProduct == null) {
                    viewModel.addProduct(product)
                } else {
                    viewModel.updateProduct(product)
                }
                showAddDialog = false
            }
        )
    }

    if (showBulkDialog) {
        AlertDialog(
            onDismissRequest = { showBulkDialog = false },
            title = { Text("Bulk Price Update") },
            text = {
                Column {
                    Text("Apply percentage change to selected products (e.g., 10 or -5)")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = bulkDelta,
                        onValueChange = { bulkDelta = it },
                        label = { Text("% change") }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val delta = bulkDelta.toDoubleOrNull() ?: 0.0
                    viewModel.bulkUpdatePrice(delta)
                    showBulkDialog = false
                }) { Text("Apply") }
            },
            dismissButton = { TextButton(onClick = { showBulkDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun ProductItem(
    product: Product,
    selected: Boolean,
    onToggleSelect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = selected, onValueChange = { onToggleSelect() })
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = selected, onCheckedChange = { onToggleSelect() })
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = product.category,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "₹${product.price}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            
            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDialog(
    product: Product?,
    onDismiss: () -> Unit,
    onConfirm: (Product) -> Unit
) {
    var title by remember { mutableStateOf(product?.title ?: "") }
    var category by remember { mutableStateOf(product?.category ?: "") }
    var description by remember { mutableStateOf(product?.description ?: "") }
    var price by remember { mutableStateOf(product?.price?.toString() ?: "") }
    var image by remember { mutableStateOf(product?.image ?: "") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (product == null) "Add Product" else "Edit Product")
        },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Price") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                OutlinedTextField(
                    value = image,
                    onValueChange = { image = it },
                    label = { Text("Image URL") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val newProduct = Product(
                        category = category,
                        description = description,
                        id = product?.id ?: (System.currentTimeMillis() % 100000).toInt(),
                        image = image,
                        price = price.toDoubleOrNull() ?: 0.0,
                        rating = product?.rating ?: Rating(0, 0.0),
                        title = title
                    )
                    onConfirm(newProduct)
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}