package com.example.shivshambhu.presentation.filter

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shivshambhu.data.model.ProductFilter
import com.example.shivshambhu.data.model.PriceRange
import com.example.shivshambhu.data.model.SortOption

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedFilterSheet(
    currentFilter: ProductFilter,
    onFilterChange: (ProductFilter) -> Unit,
    onDismiss: () -> Unit,
    onApply: () -> Unit,
    onSaveFilter: (String) -> Unit
) {
    var filter by remember { mutableStateOf(currentFilter) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) }
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color(0xFFF8F9FA)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
        ) {
            // Header with gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFFDB3022),
                                Color(0xFFFF6B6B)
                            )
                        )
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Advanced Filters",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Save Filter Button
                            Surface(
                                onClick = { showSaveDialog = true },
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.2f)
                            ) {
                                Icon(
                                    Icons.Default.BookmarkAdd,
                                    contentDescription = "Save Filter",
                                    tint = Color.White,
                                    modifier = Modifier.padding(10.dp).size(20.dp)
                                )
                            }
                            
                            // Close Button
                            Surface(
                                onClick = onDismiss,
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.2f)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = Color.White,
                                    modifier = Modifier.padding(10.dp).size(20.dp)
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Active Filters Count
                    val activeFiltersCount = calculateActiveFilters(filter)
                    if (activeFiltersCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White.copy(alpha = 0.2f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Default.FilterAlt,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "$activeFiltersCount filters active",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
            
            // Filter Tabs
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = Color(0xFFDB3022),
                edgePadding = 16.dp
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Sort", fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal) },
                    icon = { Icon(Icons.Default.Sort, contentDescription = null, modifier = Modifier.size(20.dp)) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Price", fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal) },
                    icon = { Icon(Icons.Default.AttachMoney, contentDescription = null, modifier = Modifier.size(20.dp)) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Category", fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal) },
                    icon = { Icon(Icons.Default.Category, contentDescription = null, modifier = Modifier.size(20.dp)) }
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    text = { Text("Rating", fontWeight = if (selectedTab == 3) FontWeight.Bold else FontWeight.Normal) },
                    icon = { Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(20.dp)) }
                )
                Tab(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    text = { Text("More", fontWeight = if (selectedTab == 4) FontWeight.Bold else FontWeight.Normal) },
                    icon = { Icon(Icons.Default.MoreHoriz, contentDescription = null, modifier = Modifier.size(20.dp)) }
                )
            }
            
            // Filter Content
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    when (selectedTab) {
                        0 -> SortSection(filter.sortBy) { filter = filter.copy(sortBy = it) }
                        1 -> PriceRangeSection(filter.priceRange) { filter = filter.copy(priceRange = it) }
                        2 -> CategorySection(filter.categories) { filter = filter.copy(categories = it) }
                        3 -> RatingSection(filter.ratings) { filter = filter.copy(ratings = it) }
                        4 -> MoreFiltersSection(filter) { filter = it }
                    }
                }
            }
            
            // Bottom Action Buttons
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 8.dp,
                color = Color.White
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Clear All Button
                    OutlinedButton(
                        onClick = {
                            filter = ProductFilter()
                            onFilterChange(filter)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFFDB3022)
                        )
                    ) {
                        Icon(Icons.Default.ClearAll, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Clear All", fontWeight = FontWeight.Bold)
                    }
                    
                    // Apply Button
                    Button(
                        onClick = {
                            onFilterChange(filter)
                            onApply()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFDB3022)
                        )
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Apply Filters", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
    
    // Save Filter Dialog
    if (showSaveDialog) {
        SaveFilterDialog(
            onDismiss = { showSaveDialog = false },
            onSave = { name ->
                onSaveFilter(name)
                showSaveDialog = false
            }
        )
    }
}

@Composable
fun SortSection(currentSort: SortOption, onSortChange: (SortOption) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Sort By",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF222222)
        )
        
        SortOption.values().forEach { option ->
            SortOptionCard(
                option = option,
                isSelected = currentSort == option,
                onClick = { onSortChange(option) }
            )
        }
    }
}

@Composable
fun SortOptionCard(
    option: SortOption,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) Color(0xFFFFEBEE) else Color.White,
        border = if (isSelected) BorderStroke(2.dp, Color(0xFFDB3022)) else null,
        shadowElevation = if (isSelected) 4.dp else 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = when (option) {
                        SortOption.PRICE_LOW_TO_HIGH, SortOption.PRICE_HIGH_TO_LOW -> Icons.Default.AttachMoney
                        SortOption.RATING -> Icons.Default.Star
                        SortOption.POPULARITY -> Icons.Default.TrendingUp
                        SortOption.NEWEST -> Icons.Default.NewReleases
                        SortOption.DISCOUNT -> Icons.Default.LocalOffer
                        else -> Icons.Default.Sort
                    },
                    contentDescription = null,
                    tint = if (isSelected) Color(0xFFDB3022) else Color(0xFF666666),
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = option.displayName,
                    fontSize = 15.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) Color(0xFFDB3022) else Color(0xFF222222)
                )
            }
            
            if (isSelected) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = "Selected",
                    tint = Color(0xFFDB3022),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriceRangeSection(priceRange: PriceRange, onPriceRangeChange: (PriceRange) -> Unit) {
    var minPrice by remember { mutableFloatStateOf(priceRange.min) }
    var maxPrice by remember { mutableFloatStateOf(priceRange.max) }
    
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = "Price Range",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF222222)
        )
        
        // Price Display
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            PriceCard("₹${minPrice.toInt()}", "Min Price")
            PriceCard("₹${maxPrice.toInt()}", "Max Price")
        }
        
        // Range Slider
        RangeSlider(
            value = minPrice..maxPrice,
            onValueChange = { range ->
                minPrice = range.start
                maxPrice = range.endInclusive
                onPriceRangeChange(PriceRange(minPrice, maxPrice))
            },
            valueRange = 0f..10000f,
            steps = 99,
            colors = SliderDefaults.colors(
                thumbColor = Color(0xFFDB3022),
                activeTrackColor = Color(0xFFDB3022),
                inactiveTrackColor = Color(0xFFE0E0E0)
            )
        )
        
        // Quick Price Filters
        Text(
            text = "Quick Select",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF666666)
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(listOf(
                "Under ₹500" to (0f to 500f),
                "₹500-₹1000" to (500f to 1000f),
                "₹1000-₹2000" to (1000f to 2000f),
                "₹2000-₹5000" to (2000f to 5000f),
                "Above ₹5000" to (5000f to 10000f)
            )) { (label, range) ->
                FilterChip(
                    selected = minPrice == range.first && maxPrice == range.second,
                    onClick = {
                        minPrice = range.first
                        maxPrice = range.second
                        onPriceRangeChange(PriceRange(minPrice, maxPrice))
                    },
                    label = { Text(label, fontSize = 13.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFFDB3022),
                        selectedLabelColor = Color.White
                    )
                )
            }
        }
    }
}

@Composable
fun PriceCard(price: String, label: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF5F5F5)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = price,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFDB3022)
            )
            Text(
                text = label,
                fontSize = 12.sp,
                color = Color(0xFF666666)
            )
        }
    }
}

@Composable
fun CategorySection(selectedCategories: List<String>, onCategoriesChange: (List<String>) -> Unit) {
    val categories = listOf("Jerseys", "Polo Shirts", "Caps", "Phone Cases", "Batches", "Accessories")
    
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Categories",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF222222)
        )
        
        Text(
            text = "Select multiple categories",
            fontSize = 13.sp,
            color = Color(0xFF666666)
        )
        
        categories.forEach { category ->
            CategoryCheckbox(
                category = category,
                isSelected = selectedCategories.contains(category),
                onToggle = {
                    val updated = if (selectedCategories.contains(category)) {
                        selectedCategories - category
                    } else {
                        selectedCategories + category
                    }
                    onCategoriesChange(updated)
                }
            )
        }
    }
}

@Composable
fun CategoryCheckbox(category: String, isSelected: Boolean, onToggle: () -> Unit) {
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) Color(0xFFFFEBEE) else Color.White,
        border = if (isSelected) BorderStroke(2.dp, Color(0xFFDB3022)) else BorderStroke(1.dp, Color(0xFFE0E0E0))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = category,
                fontSize = 15.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) Color(0xFFDB3022) else Color(0xFF222222)
            )
            
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = Color(0xFFDB3022)
                )
            )
        }
    }
}

@Composable
fun RatingSection(selectedRatings: List<Int>, onRatingsChange: (List<Int>) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Customer Rating",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF222222)
        )
        
        (5 downTo 1).forEach { rating ->
            RatingOption(
                rating = rating,
                isSelected = selectedRatings.contains(rating),
                onToggle = {
                    val updated = if (selectedRatings.contains(rating)) {
                        selectedRatings - rating
                    } else {
                        selectedRatings + rating
                    }
                    onRatingsChange(updated)
                }
            )
        }
    }
}

@Composable
fun RatingOption(rating: Int, isSelected: Boolean, onToggle: () -> Unit) {
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) Color(0xFFFFF8E1) else Color.White,
        border = if (isSelected) BorderStroke(2.dp, Color(0xFFFFC107)) else BorderStroke(1.dp, Color(0xFFE0E0E0))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(rating) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFC107),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = "& Up",
                    fontSize = 14.sp,
                    color = Color(0xFF666666)
                )
            }
            
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = Color(0xFFFFC107)
                )
            )
        }
    }
}

@Composable
fun MoreFiltersSection(filter: ProductFilter, onFilterChange: (ProductFilter) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = "Additional Filters",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF222222)
        )
        
        // Discount Filter
        DiscountFilter(
            selectedDiscount = filter.discountPercentage,
            onDiscountChange = { onFilterChange(filter.copy(discountPercentage = it)) }
        )
        
        // In Stock Toggle
        SwitchOption(
            title = "In Stock Only",
            subtitle = "Show only available products",
            checked = filter.inStock,
            onCheckedChange = { onFilterChange(filter.copy(inStock = it)) }
        )
    }
}

@Composable
fun DiscountFilter(selectedDiscount: Int?, onDiscountChange: (Int?) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Minimum Discount",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF222222)
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(listOf(10, 20, 30, 40, 50)) { discount ->
                FilterChip(
                    selected = selectedDiscount == discount,
                    onClick = {
                        onDiscountChange(if (selectedDiscount == discount) null else discount)
                    },
                    label = { Text("$discount% OFF", fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(
                            Icons.Default.LocalOffer,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF4CAF50),
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White
                    )
                )
            }
        }
    }
}

@Composable
fun SwitchOption(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE0E0E0))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF222222)
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = Color(0xFF666666)
                )
            }
            
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(0xFFDB3022)
                )
            )
        }
    }
}

@Composable
fun SaveFilterDialog(
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var filterName by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Save Filter", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Give your filter a name to save it for later use")
                OutlinedTextField(
                    value = filterName,
                    onValueChange = { filterName = it },
                    label = { Text("Filter Name") },
                    placeholder = { Text("e.g., Budget Jerseys") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (filterName.isNotBlank()) onSave(filterName) },
                enabled = filterName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFDB3022)
                )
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

private fun calculateActiveFilters(filter: ProductFilter): Int {
    var count = 0
    if (filter.categories.isNotEmpty()) count++
    if (filter.priceRange.min > 0f || filter.priceRange.max < 10000f) count++
    if (filter.ratings.isNotEmpty()) count++
    if (filter.discountPercentage != null) count++
    if (!filter.inStock) count++
    if (filter.sortBy != SortOption.RELEVANCE) count++
    return count
}
