package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.*
import com.example.ui.components.AddEditProductDialog
import com.example.ui.components.HighlightText
import com.example.ui.components.PrintableRepairInvoiceModal
import com.example.ui.components.WhatsAppPreviewModal
import com.example.viewmodel.AlshifaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: AlshifaViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isAuthenticated by viewModel.isAdminAuthenticated.collectAsStateWithLifecycle()

    if (!isAuthenticated) {
        AdminLoginScreen(viewModel = viewModel, modifier = modifier)
        return
    }

    var selectedAdminTab by remember { mutableStateOf(0) }

    val adminTabs = listOf(
        "Inventory",
        "Job Cards",
        "Payments & Invoices",
        "Used Phone Buyback",
        "Customers",
        "Notifications",
        "Announcements",
        "Theme Customizer"
    )

    // Inventory Manager Filters & State
    var inventorySearchQuery by remember { mutableStateOf("") }
    var inventorySelectedCategory by remember { mutableStateOf(ProductCategories.ALL) }
    var inventoryStockFilter by remember { mutableStateOf("All") }
    var productToEdit by remember { mutableStateOf<Product?>(null) }
    var showAddEditProductDialog by remember { mutableStateOf(false) }
    var productToDelete by remember { mutableStateOf<Product?>(null) }

    val jobCardSearchQuery by viewModel.jobCardSearchQuery.collectAsStateWithLifecycle()
    val invoiceSearchQuery by viewModel.invoiceSearchQuery.collectAsStateWithLifecycle()
    val invoiceStatusFilter by viewModel.invoiceStatusFilter.collectAsStateWithLifecycle()

    val filteredJobCards by viewModel.filteredJobCards.collectAsStateWithLifecycle()
    val filteredInvoices by viewModel.filteredInvoices.collectAsStateWithLifecycle()
    val allProducts by viewModel.allProducts.collectAsStateWithLifecycle()
    val allPayments by viewModel.repairPayments.collectAsStateWithLifecycle()
    val allNotifications by viewModel.customerNotifications.collectAsStateWithLifecycle()
    val allAnnouncements by viewModel.announcementBanners.collectAsStateWithLifecycle()

    val selectedInvoiceForPrint by viewModel.selectedInvoiceForPrint.collectAsStateWithLifecycle()
    val previewNotification by viewModel.previewNotification.collectAsStateWithLifecycle()

    // Modals
    var showAddJobCardDialog by remember { mutableStateOf(false) }
    var showRecordPaymentDialog by remember { mutableStateOf<RepairJobCard?>(null) }
    var showAddAnnouncementDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF1F5F9))
    ) {
        // Top Admin Header
        Surface(
            color = Color(0xFF0F172A),
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ALSHIFA ADMIN PANEL",
                            color = Color(0xFF38BDF8),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Store & Repair Management",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = Color(0xFF1E293B),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(Color(0xFF22C55E), CircleShape)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Database Sync", color = Color.White, fontSize = 10.sp)
                            }
                        }

                        IconButton(
                            onClick = {
                                viewModel.logoutAdmin()
                                Toast.makeText(context, "Admin Session Locked", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Lock Panel",
                                tint = Color(0xFFF87171),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Admin Section Tab Bar
                ScrollableTabRow(
                    selectedTabIndex = selectedAdminTab,
                    containerColor = Color.Transparent,
                    contentColor = Color.White,
                    edgePadding = 0.dp,
                    divider = {}
                ) {
                    adminTabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedAdminTab == index,
                            onClick = { selectedAdminTab = index },
                            text = {
                                Text(
                                    text = title,
                                    fontSize = 12.sp,
                                    fontWeight = if (selectedAdminTab == index) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        )
                    }
                }
            }
        }

        // --- TAB 0: INVENTORY MANAGEMENT ---
        if (selectedAdminTab == 0) {
            val filteredInventoryProducts = remember(allProducts, inventorySearchQuery, inventorySelectedCategory, inventoryStockFilter) {
                allProducts.filter { product ->
                    val matchesQuery = inventorySearchQuery.isBlank() ||
                            product.name.contains(inventorySearchQuery, ignoreCase = true) ||
                            product.brand.contains(inventorySearchQuery, ignoreCase = true) ||
                            product.category.contains(inventorySearchQuery, ignoreCase = true) ||
                            product.id.contains(inventorySearchQuery, ignoreCase = true)

                    val matchesCategory = inventorySelectedCategory == ProductCategories.ALL ||
                            product.category == inventorySelectedCategory

                    val matchesStock = when (inventoryStockFilter) {
                        "In Stock" -> product.inStock && product.stockCount > 0
                        "Low Stock" -> product.inStock && product.stockCount in 1..5
                        "Out of Stock" -> !product.inStock || product.stockCount == 0
                        else -> true
                    }

                    matchesQuery && matchesCategory && matchesStock
                }
            }

            val totalInventoryValuation = remember(allProducts) {
                allProducts.sumOf { it.price * it.stockCount }
            }
            val totalItemsInStock = remember(allProducts) {
                allProducts.sumOf { it.stockCount }
            }
            val lowOrOutStockCount = remember(allProducts) {
                allProducts.count { !it.inStock || it.stockCount <= 5 }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header Title & Add Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Inventory Manager", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        Text("${allProducts.size} product listings in database", fontSize = 11.sp, color = Color(0xFF64748B))
                    }
                    Button(
                        onClick = {
                            productToEdit = null
                            showAddEditProductDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Product", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Stats Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Total Listed", fontSize = 10.sp, color = Color(0xFF64748B))
                            Text("${allProducts.size} Items", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                            Text("Stock: $totalItemsInStock pcs", fontSize = 10.sp, color = Color(0xFF166534))
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Stock Valuation", fontSize = 10.sp, color = Color(0xFF64748B))
                            Text(viewModel.formatPrice(totalInventoryValuation), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("Total retail value", fontSize = 10.sp, color = Color(0xFF64748B))
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = if (lowOrOutStockCount > 0) Color(0xFFFEF2F2) else Color.White)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Stock Alerts", fontSize = 10.sp, color = Color(0xFF991B1B))
                            Text("$lowOrOutStockCount Items", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                            Text("Low or Out of stock", fontSize = 10.sp, color = Color(0xFF991B1B))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search Bar
                OutlinedTextField(
                    value = inventorySearchQuery,
                    onValueChange = { inventorySearchQuery = it },
                    placeholder = { Text("Search by name, brand, category, ID...", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color(0xFF64748B)) },
                    trailingIcon = {
                        if (inventorySearchQuery.isNotEmpty()) {
                            IconButton(onClick = { inventorySearchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Category Filter Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(ProductCategories.list) { cat ->
                        FilterChip(
                            selected = inventorySelectedCategory == cat,
                            onClick = { inventorySelectedCategory = cat },
                            label = { Text(cat, fontSize = 11.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Stock Level Filter Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val stockFilters = listOf("All", "In Stock", "Low Stock", "Out of Stock")
                    items(stockFilters) { filter ->
                        FilterChip(
                            selected = inventoryStockFilter == filter,
                            onClick = { inventoryStockFilter = filter },
                            label = { Text(filter, fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = when (filter) {
                                    "Low Stock" -> Color(0xFFF59E0B)
                                    "Out of Stock" -> Color(0xFFEF4444)
                                    "In Stock" -> Color(0xFF10B981)
                                    else -> MaterialTheme.colorScheme.primary
                                },
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Products List
                if (filteredInventoryProducts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Inventory, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color(0xFF94A3B8))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No products found matching filters", fontSize = 14.sp, color = Color(0xFF64748B))
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(filteredInventoryProducts, key = { it.id }) { product ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(2.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Product Image Thumbnail
                                        Box(
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(0xFFF1F5F9)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            AsyncImage(
                                                model = product.imageUrl,
                                                contentDescription = product.name,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Fit
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        // Product Details
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = product.name,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                if (product.isFeatured) {
                                                    Surface(
                                                        color = Color(0xFFFEF3C7),
                                                        shape = RoundedCornerShape(4.dp)
                                                    ) {
                                                        Text("Featured", color = Color(0xFFB45309), fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                                    }
                                                }
                                            }

                                            Text(
                                                text = "${product.brand} • ${product.category} (ID: ${product.id})",
                                                fontSize = 11.sp,
                                                color = Color(0xFF64748B)
                                            )

                                            Spacer(modifier = Modifier.height(4.dp))

                                            // Price & Discount Row
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = viewModel.formatPrice(product.price),
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )

                                                if (product.originalPrice > product.price) {
                                                    Text(
                                                        text = viewModel.formatPrice(product.originalPrice),
                                                        fontSize = 11.sp,
                                                        color = Color(0xFF94A3B8),
                                                        style = androidx.compose.ui.text.TextStyle(textDecoration = TextDecoration.LineThrough)
                                                    )
                                                }

                                                if (product.discountPercent > 0) {
                                                    Surface(
                                                        color = Color(0xFFDCFCE7),
                                                        shape = RoundedCornerShape(4.dp)
                                                    ) {
                                                        Text(
                                                            text = "-${product.discountPercent}% OFF",
                                                            color = Color(0xFF15803D),
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Divider(color = Color(0xFFF1F5F9))
                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Stock Level & Action Controls Row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Stock status badge
                                        val stockBadgeColor = when {
                                            !product.inStock || product.stockCount == 0 -> Color(0xFFFEE2E2) to Color(0xFF991B1B)
                                            product.stockCount <= 5 -> Color(0xFFFEF3C7) to Color(0xFF92400E)
                                            else -> Color(0xFFDCFCE7) to Color(0xFF166534)
                                        }

                                        val stockText = when {
                                            !product.inStock || product.stockCount == 0 -> "OUT OF STOCK"
                                            product.stockCount <= 5 -> "LOW STOCK (${product.stockCount} left)"
                                            else -> "IN STOCK (${product.stockCount} pcs)"
                                        }

                                        Surface(
                                            color = stockBadgeColor.first,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = stockText,
                                                color = stockBadgeColor.second,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }

                                        // Actions Row: Switch, Edit, Delete
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text("In Stock", fontSize = 11.sp, color = Color(0xFF64748B))
                                            Switch(
                                                checked = product.inStock,
                                                onCheckedChange = { viewModel.toggleProductStock(product) },
                                                modifier = Modifier.scale(0.8f)
                                            )

                                            // Edit Button
                                            IconButton(
                                                onClick = {
                                                    productToEdit = product
                                                    showAddEditProductDialog = true
                                                },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.Edit,
                                                    contentDescription = "Edit Product",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }

                                            // Delete Button
                                            IconButton(
                                                onClick = { productToDelete = product },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.Delete,
                                                    contentDescription = "Delete Product",
                                                    tint = Color(0xFFDC2626),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- TAB 1: REPAIR JOB CARDS & SEARCH WITH HIGHLIGHTING ---
        if (selectedAdminTab == 1) {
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
                    Text("Repair Job Cards (${filteredJobCards.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Button(
                        onClick = { showAddJobCardDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "New Card", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New Job Card", fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Search Box with Highlighting Support
                OutlinedTextField(
                    value = jobCardSearchQuery,
                    onValueChange = { viewModel.jobCardSearchQuery.value = it },
                    placeholder = { Text("Search Job Card ID, customer, phone, device...", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color(0xFF64748B)) },
                    trailingIcon = {
                        if (jobCardSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.jobCardSearchQuery.value = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredJobCards, key = { it.id }) { card ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Highlighted Job Card ID
                                    HighlightText(
                                        text = card.id,
                                        query = jobCardSearchQuery,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )

                                    Surface(
                                        color = Color(0xFF0F172A),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = card.status,
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                // Highlighted Customer Name & Phone
                                Row {
                                    Text("Customer: ", fontSize = 12.sp, color = Color(0xFF64748B))
                                    HighlightText(
                                        text = card.customerName,
                                        query = jobCardSearchQuery,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    HighlightText(
                                        text = "(${card.customerPhone})",
                                        query = jobCardSearchQuery,
                                        fontSize = 11.sp,
                                        color = Color(0xFF166534)
                                    )
                                }

                                // Highlighted Device & Issue
                                Row {
                                    Text("Device: ", fontSize = 12.sp, color = Color(0xFF64748B))
                                    HighlightText(
                                        text = "${card.deviceBrand} ${card.deviceModel}",
                                        query = jobCardSearchQuery,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                HighlightText(
                                    text = "Issue: ${card.reportedIssue}",
                                    query = jobCardSearchQuery,
                                    fontSize = 11.sp,
                                    color = Color(0xFF334155)
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                // Price & Payment Summary
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Total: ${viewModel.formatPrice(card.finalPrice)} | Due: ${viewModel.formatPrice(card.remainingBalance)}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F172A)
                                    )

                                    Row {
                                        // Record Payment Button
                                        OutlinedButton(
                                            onClick = { showRecordPaymentDialog = card },
                                            shape = RoundedCornerShape(6.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text("Payment", fontSize = 10.sp)
                                        }

                                        Spacer(modifier = Modifier.width(6.dp))

                                        // Printable Invoice Button
                                        Button(
                                            onClick = { viewModel.openPrintInvoiceModal(card) },
                                            shape = RoundedCornerShape(6.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Icon(Icons.Default.Receipt, contentDescription = null, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Invoice", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- TAB 2: REPAIR PAYMENTS & INVOICES SYSTEM ---
        if (selectedAdminTab == 2) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Text("Repair Payments & Invoices Overview", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))

                // Calculated Financial Metrics Cards
                val totalCollectionToday = remember(allPayments) {
                    allPayments.filter { it.paymentType != "Refund" }.sumOf { it.amount }
                }
                val totalOutstanding = remember(filteredInvoices) {
                    filteredInvoices.sumOf { it.remainingBalance }
                }
                val paidCount = remember(filteredInvoices) { filteredInvoices.count { it.paymentStatus == "Paid" } }
                val partPaidCount = remember(filteredInvoices) { filteredInvoices.count { it.paymentStatus == "Partially Paid" } }
                val unpaidCount = remember(filteredInvoices) { filteredInvoices.count { it.paymentStatus == "Unpaid" } }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF065F46))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Today's Collection", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp)
                            Text(viewModel.formatPrice(totalCollectionToday), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF991B1B))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Outstanding Balance", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp)
                            Text(viewModel.formatPrice(totalOutstanding), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Paid", fontSize = 10.sp, color = Color(0xFF64748B))
                            Text("$paidCount", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF166534))
                        }
                    }
                    Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Partially Paid", fontSize = 10.sp, color = Color(0xFF64748B))
                            Text("$partPaidCount", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD97706))
                        }
                    }
                    Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Unpaid", fontSize = 10.sp, color = Color(0xFF64748B))
                            Text("$unpaidCount", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text("Repair Invoices Ledger", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                filteredInvoices.forEach { card ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("INV-2026-${card.id.replace("JC-2026-", "")} (${card.id})", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("${card.customerName} - ${card.deviceBrand} ${card.deviceModel}", fontSize = 11.sp, color = Color(0xFF475569))
                                Text("Total: ${viewModel.formatPrice(card.finalPrice)} | Balance: ${viewModel.formatPrice(card.remainingBalance)}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                            }

                            Button(
                                onClick = { viewModel.openPrintInvoiceModal(card) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Invoice", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        // --- TAB 3: USED PHONE BUYBACK MANAGEMENT ---
        if (selectedAdminTab == 3) {
            AdminBuybackManagementScreen(
                viewModel = viewModel,
                onNavigateBack = { selectedAdminTab = 0 }
            )
        }

        // --- TAB 4: CUSTOMER ACCOUNTS MANAGEMENT ---
        if (selectedAdminTab == 4) {
            AdminCustomerManagementScreen(
                viewModel = viewModel
            )
        }

        // --- TAB 5: CUSTOMER REPAIR NOTIFICATIONS ---
        if (selectedAdminTab == 5) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Text("Customer Repair Notifications", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(allNotifications, key = { it.id }) { notif ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${notif.customerName} (${notif.jobCardOrBookingId})", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Surface(
                                        color = if (notif.deliveryResult == "Sent via WhatsApp") Color(0xFF166534) else Color(0xFF854D0E),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(notif.deliveryResult, color = Color.White, fontSize = 9.sp, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text(notif.messageText, fontSize = 11.sp, color = Color(0xFF475569), maxLines = 2, overflow = TextOverflow.Ellipsis)

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    OutlinedButton(
                                        onClick = { viewModel.openNotificationPreview(notif) },
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text("Preview", fontSize = 10.sp)
                                    }

                                    Spacer(modifier = Modifier.width(6.dp))

                                    Button(
                                        onClick = {
                                            val url = viewModel.generateWhatsAppUrl(notif.customerPhone, notif.messageText)
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                            context.startActivity(intent)
                                            viewModel.updateNotificationStatus(notif, "Sent via WhatsApp")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Send WhatsApp", fontSize = 10.sp, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- TAB 6: TOP ANNOUNCEMENT BANNERS ---
        if (selectedAdminTab == 6) {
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
                    Text("Top Announcement Banners", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Button(
                        onClick = { showAddAnnouncementDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Banner")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(allAnnouncements, key = { it.id }) { banner ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(banner.text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("Status: ${if (banner.isActive) "ACTIVE" else "DISABLED"}", fontSize = 10.sp, color = if (banner.isActive) Color(0xFF166534) else Color(0xFF991B1B))
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Switch(
                                        checked = banner.isActive,
                                        onCheckedChange = { viewModel.toggleAnnouncementActive(banner) }
                                    )
                                    IconButton(onClick = { viewModel.deleteAnnouncement(banner.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFDC2626))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- TAB 7: THEME CUSTOMIZER ---
        if (selectedAdminTab == 7) {
            AdminThemeCustomizerScreen(viewModel = viewModel)
        }
    }

    // --- Add / Edit Product Dialog ---
    if (showAddEditProductDialog) {
        AddEditProductDialog(
            productToEdit = productToEdit,
            onDismiss = {
                showAddEditProductDialog = false
                productToEdit = null
            },
            onSave = { updatedProduct ->
                viewModel.saveProduct(updatedProduct)
                showAddEditProductDialog = false
                productToEdit = null
            }
        )
    }

    // --- Delete Product Confirmation Dialog ---
    productToDelete?.let { product ->
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            title = { Text("Delete Product Listing", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete '${product.name}'? This action will remove it from the store catalog.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteProduct(product.id)
                        Toast.makeText(context, "'${product.name}' deleted from inventory", Toast.LENGTH_SHORT).show()
                        productToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { productToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // --- Record Payment Modal ---
    showRecordPaymentDialog?.let { jobCard ->
        var payAmountText by remember { mutableStateOf("${jobCard.remainingBalance}") }
        var payType by remember { mutableStateOf("Part Payment") }
        var payMethod by remember { mutableStateOf("UPI / GPay / PhonePe") }
        var payNotes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showRecordPaymentDialog = null },
            title = { Text("Record Payment for #${jobCard.id}", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text("Customer: ${jobCard.customerName}", fontSize = 12.sp)
                    Text("Remaining Balance: ${viewModel.formatPrice(jobCard.remainingBalance)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = payAmountText,
                        onValueChange = { payAmountText = it },
                        label = { Text("Amount (₹)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Payment Type:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    listOf("Advance Token", "Part Payment", "Final Settlement", "Refund").forEach { type ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { payType = type }
                        ) {
                            RadioButton(selected = payType == type, onClick = { payType = type })
                            Text(type, fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Payment Method:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    listOf("UPI / GPay / PhonePe", "Cash Counter", "Credit/Debit Card", "Bank Transfer").forEach { method ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { payMethod = method }
                        ) {
                            RadioButton(selected = payMethod == method, onClick = { payMethod = method })
                            Text(method, fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amount = payAmountText.toDoubleOrNull() ?: 0.0
                        if (amount > 0) {
                            viewModel.recordPayment(jobCard.id, amount, payType, payMethod, payNotes)
                            showRecordPaymentDialog = null
                            Toast.makeText(context, "Payment recorded successfully!", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Save Payment")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showRecordPaymentDialog = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // --- Printable Invoice Modal Display ---
    selectedInvoiceForPrint?.let { jobCard ->
        PrintableRepairInvoiceModal(
            jobCard = jobCard,
            onDismiss = { viewModel.closePrintInvoiceModal() }
        )
    }

    // --- WhatsApp Preview Modal Display ---
    previewNotification?.let { notif ->
        WhatsAppPreviewModal(
            notification = notif,
            onDismiss = { viewModel.closeNotificationPreview() },
            onSendWhatsApp = {
                val url = viewModel.generateWhatsAppUrl(notif.customerPhone, notif.messageText)
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                context.startActivity(intent)
                viewModel.updateNotificationStatus(notif, "Sent via WhatsApp")
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminThemeCustomizerScreen(
    viewModel: AlshifaViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentHex by viewModel.primaryBrandColorHex.collectAsStateWithLifecycle()
    var customHexInput by remember(currentHex) { mutableStateOf(currentHex) }

    val presetColors = listOf(
        Pair("Sky Blue (Default)", "#0284C7"),
        Pair("Professional Ocean", "#3B82F6"),
        Pair("Emerald Green", "#10B981"),
        Pair("Royal Purple", "#8B5CF6"),
        Pair("Crimson Red", "#EF4444"),
        Pair("Amber Gold", "#F59E0B"),
        Pair("Teal Cyan", "#0F766E"),
        Pair("Midnight Slate", "#334155")
    )

    val currentParsedColor = remember(currentHex) {
        try {
            Color(android.graphics.Color.parseColor(currentHex))
        } catch (e: Exception) {
            Color(0xFF0284C7)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(currentParsedColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = "Theme Customizer",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Global Theme & Brand Color",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = "Dynamically customize the primary brand color across all screens, buttons, and badges in real-time.",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                }
            }
        }

        // Color Presets Palette Grid
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Preset Brand Palette",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = "Click a color chip to apply instantly",
                    fontSize = 11.sp,
                    color = Color(0xFF64748B)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    presetColors.chunked(2).forEach { rowPresets ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowPresets.forEach { (label, hex) ->
                                val isSelected = currentHex.equals(hex, ignoreCase = true)
                                val presetColor = remember(hex) {
                                    try {
                                        Color(android.graphics.Color.parseColor(hex))
                                    } catch (e: Exception) {
                                        Color(0xFF0284C7)
                                    }
                                }

                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            viewModel.updatePrimaryBrandColor(hex)
                                            Toast.makeText(context, "Brand color updated to $label", Toast.LENGTH_SHORT).show()
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) presetColor.copy(alpha = 0.12f) else Color(0xFFF8FAFC)
                                    ),
                                    border = androidx.compose.foundation.BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) presetColor else Color(0xFFE2E8F0)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(presetColor),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Selected",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(8.dp))

                                        Column {
                                            Text(
                                                text = label,
                                                fontSize = 12.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = Color(0xFF0F172A)
                                            )
                                            Text(
                                                text = hex,
                                                fontSize = 10.sp,
                                                color = Color(0xFF64748B)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Custom Hex Color Input Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Custom Hex Color Code",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = customHexInput,
                        onValueChange = { customHexInput = it },
                        label = { Text("Hex Code (e.g. #0284C7)") },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(
                                        try {
                                            Color(android.graphics.Color.parseColor(if (customHexInput.startsWith("#")) customHexInput else "#$customHexInput"))
                                        } catch (e: Exception) {
                                            Color.Gray
                                        }
                                    )
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            try {
                                android.graphics.Color.parseColor(if (customHexInput.startsWith("#")) customHexInput else "#$customHexInput")
                                viewModel.updatePrimaryBrandColor(customHexInput)
                                Toast.makeText(context, "Custom brand color applied!", Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                Toast.makeText(context, "Invalid hex color code. E.g. #0284C7", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = currentParsedColor),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Apply", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = {
                        viewModel.updatePrimaryBrandColor("#0284C7")
                        customHexInput = "#0284C7"
                        Toast.makeText(context, "Reset to Alshifa Default Sky Blue", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset to Default Brand Color (#0284C7)", fontSize = 12.sp)
                }
            }
        }

        // Live App UI Preview Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Live Theme Component Preview",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Surface(
                        color = currentParsedColor.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = currentHex,
                            color = currentParsedColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Component showcase box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF8FAFC))
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Sample Shop Buttons & Badges",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF475569)
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = {},
                                colors = ButtonDefaults.buttonColors(containerColor = currentParsedColor),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Primary Action", color = Color.White, fontSize = 12.sp)
                            }

                            OutlinedButton(
                                onClick = {},
                                border = androidx.compose.foundation.BorderStroke(1.dp, currentParsedColor),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Secondary", color = currentParsedColor, fontSize = 12.sp)
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = true,
                                onClick = {},
                                label = { Text("Selected Filter", fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = currentParsedColor,
                                    selectedLabelColor = Color.White
                                )
                            )

                            Badge(containerColor = currentParsedColor) {
                                Text("HOT DEAL", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 4.dp))
                            }
                        }
                    }
                }
            }
        }

        // Admin PIN Security Settings Card
        var newPinInput by remember { mutableStateOf("") }
        val currentPin by viewModel.adminPin.collectAsStateWithLifecycle()

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0F172A)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Admin PIN",
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Admin Security PIN",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = "Current Active PIN: $currentPin",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newPinInput,
                        onValueChange = { if (it.length <= 6 && it.all { char -> char.isDigit() }) newPinInput = it },
                        label = { Text("New Admin PIN (Min 4 Digits)") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF64748B)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            if (viewModel.changeAdminPin(newPinInput)) {
                                Toast.makeText(context, "Admin PIN successfully updated to $newPinInput", Toast.LENGTH_SHORT).show()
                                newPinInput = ""
                            } else {
                                Toast.makeText(context, "PIN must be at least 4 digits", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Update PIN", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminLoginScreen(
    viewModel: AlshifaViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var pinInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    val primaryHex by viewModel.primaryBrandColorHex.collectAsStateWithLifecycle()
    val primaryColor = remember(primaryHex) {
        try {
            Color(android.graphics.Color.parseColor(primaryHex))
        } catch (e: Exception) {
            Color(0xFF0284C7)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Shield Icon Header
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(primaryColor.copy(alpha = 0.2f))
                    .border(2.dp, primaryColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AdminPanelSettings,
                    contentDescription = "Admin Security",
                    tint = primaryColor,
                    modifier = Modifier.size(38.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "ALSHIFA ADMIN ACCESS",
                color = Color(0xFF38BDF8),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Restricted Admin Panel",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = "Enter 4-digit PIN to access financial records & job cards",
                color = Color(0xFF94A3B8),
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )

            // PIN Dots Indicator
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 0 until 4) {
                    val isFilled = i < pinInput.length
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(
                                if (isFilled) primaryColor else Color(0xFF1E293B)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isFilled) primaryColor else Color(0xFF475569),
                                shape = CircleShape
                            )
                    )
                }
            }

            if (errorMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = errorMessage,
                    color = Color(0xFFF87171),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Numeric Keypad
            val keys = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("C", "0", "✓")
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                keys.forEach { rowKeys ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        rowKeys.forEach { key ->
                            Surface(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        when (key) {
                                            "C" -> {
                                                if (pinInput.isNotEmpty()) {
                                                    pinInput = pinInput.dropLast(1)
                                                    errorMessage = ""
                                                }
                                            }
                                            "✓" -> {
                                                if (viewModel.authenticateAdmin(pinInput)) {
                                                    Toast.makeText(context, "Welcome Admin!", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    errorMessage = "Incorrect PIN. Try default: 1432"
                                                    pinInput = ""
                                                }
                                            }
                                            else -> {
                                                if (pinInput.length < 4) {
                                                    pinInput += key
                                                    errorMessage = ""
                                                    if (pinInput.length == 4) {
                                                        if (viewModel.authenticateAdmin(pinInput)) {
                                                            Toast.makeText(context, "Welcome Admin!", Toast.LENGTH_SHORT).show()
                                                        } else {
                                                            errorMessage = "Incorrect PIN. Try default: 1432"
                                                            pinInput = ""
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    },
                                color = if (key == "✓") primaryColor else Color(0xFF1E293B),
                                shape = CircleShape,
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = key,
                                        color = Color.White,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Quick Default PIN Fill Badge
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable {
                        pinInput = "1432"
                        if (viewModel.authenticateAdmin("1432")) {
                            Toast.makeText(context, "Logged in with Default Admin PIN", Toast.LENGTH_SHORT).show()
                        }
                    },
                color = Color(0xFF1E293B),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Key,
                        contentDescription = null,
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Default Admin PIN: 1432 (Tap to Access)",
                        color = Color(0xFFCBD5E1),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
