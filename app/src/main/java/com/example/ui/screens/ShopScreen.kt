package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CartItem
import com.example.data.Product
import com.example.data.ProductCategories
import com.example.ui.components.CheckoutSummaryDialog
import com.example.ui.components.FeaturedProductsSection
import com.example.ui.components.HeroSection
import com.example.ui.components.ProductCard
import com.example.ui.components.ProductDetailWithReviewsDialog
import com.example.ui.components.ShoppingCartSheetContent
import com.example.ui.components.StoreLocatorCard
import com.example.viewmodel.AlshifaViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopScreen(
    viewModel: AlshifaViewModel,
    onNavigateToRepairBooking: () -> Unit,
    onNavigateToSellPhone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val products by viewModel.filteredProducts.collectAsStateWithLifecycle()
    val allProductsList by viewModel.allProducts.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val onlyInStock by viewModel.onlyInStock.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val wishlistItems by viewModel.wishlistItems.collectAsStateWithLifecycle()
    val allReviews by viewModel.allReviews.collectAsStateWithLifecycle()

    var showCartSheet by remember { mutableStateOf(false) }
    var showWishlistSheet by remember { mutableStateOf(false) }
    var showCheckoutDialog by remember { mutableStateOf(false) }
    var selectedProductForDetail by remember { mutableStateOf<Product?>(null) }

    val totalCartCount = remember(cartItems) { cartItems.sumOf { it.quantity } }
    val wishlistSet = remember(wishlistItems) { wishlistItems.map { it.productId }.toSet() }
    val featuredProductsList = remember(allProductsList) {
        allProductsList.filter { it.isFeatured || it.rating >= 4.5f }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header Search & Actions Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Search Bar
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.searchQuery.value = it },
                            placeholder = { Text("Search mobiles, accessories, chargers...", fontSize = 12.sp) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Color(0xFF64748B)) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color(0xFF64748B))
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = Color(0xFFE2E8F0)
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        // Wishlist Icon Badge
                        BadgedBox(
                            badge = {
                                if (wishlistItems.isNotEmpty()) {
                                    Badge(containerColor = Color(0xFFDC2626)) {
                                        Text("${wishlistItems.size}")
                                    }
                                }
                            }
                        ) {
                            IconButton(
                                onClick = { showWishlistSheet = true },
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(Color(0xFFF1F5F9), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = "Wishlist",
                                    tint = Color(0xFFDC2626)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Shopping Cart Icon Badge
                        BadgedBox(
                            badge = {
                                if (totalCartCount > 0) {
                                    Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                        Text("$totalCartCount")
                                    }
                                }
                            }
                        ) {
                            IconButton(
                                onClick = { showCartSheet = true },
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ShoppingCart,
                                    contentDescription = "Cart",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Category Chips Slider
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(ProductCategories.list) { category ->
                            val isSelected = selectedCategory == category
                            val categoryIcon = when (category) {
                                ProductCategories.ALL -> Icons.Default.Category
                                ProductCategories.MOBILE_PHONES -> Icons.Default.Smartphone
                                ProductCategories.CHARGERS -> Icons.Default.Bolt
                                ProductCategories.EARPHONES -> Icons.Default.Headphones
                                ProductCategories.BLUETOOTH_SPEAKERS -> Icons.Default.VolumeUp
                                ProductCategories.SMART_WATCHES -> Icons.Default.Watch
                                ProductCategories.TEMPERED_GLASS -> Icons.Default.Shield
                                ProductCategories.MOBILE_COVERS -> Icons.Default.Phonelink
                                else -> Icons.Default.Devices
                            }

                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.selectedCategory.value = category },
                                label = { Text(category, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (isSelected) Icons.Default.Check else categoryIcon,
                                        contentDescription = category,
                                        modifier = Modifier.size(14.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            // Main Product Grid & Hero Banner
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Alshifa Hero Section Banner (Full Width)
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                    HeroSection(
                        onNavigateToRepairBooking = onNavigateToRepairBooking,
                        onExploreDeals = {
                            viewModel.selectedCategory.value = ProductCategories.ALL
                            viewModel.searchQuery.value = ""
                        },
                        onRequestQuote = onNavigateToSellPhone,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                // Dedicated Prominent "Sell Old Phone" Callout Banner
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToSellPhone() },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF38BDF8))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF0284C7)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Autorenew, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Surface(
                                        color = Color(0xFF166534),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "INSTANT CASH BUYBACK",
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(2.dp))

                                    Text(
                                        text = "Sell Your Old Phone",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )

                                    Text(
                                        text = "Get instant price valuation in 60 seconds",
                                        fontSize = 11.sp,
                                        color = Color(0xFFCBD5E1)
                                    )
                                }
                            }

                            Button(
                                onClick = onNavigateToSellPhone,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8)),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("Sell Now", color = Color(0xFF0F172A), fontSize = 12.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }

                // Featured & Trending Products Horizontal Scroll
                if (featuredProductsList.isNotEmpty()) {
                    item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                        FeaturedProductsSection(
                            featuredProducts = featuredProductsList,
                            wishlistIds = wishlistSet,
                            onProductClick = { selectedProductForDetail = it },
                            onAddToCart = { product ->
                                viewModel.addToCart(product)
                                Toast.makeText(context, "${product.name} added to cart!", Toast.LENGTH_SHORT).show()
                            },
                            onToggleWishlist = { viewModel.toggleWishlist(it) },
                            formatPrice = { viewModel.formatPrice(it) }
                        )
                    }
                }

                // In Stock Toggle Filter Row
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Showing ${products.size} Products",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF475569)
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("In-Stock Only", fontSize = 11.sp, color = Color(0xFF64748B))
                            Spacer(modifier = Modifier.width(6.dp))
                            Switch(
                                checked = onlyInStock,
                                onCheckedChange = { viewModel.onlyInStock.value = it },
                                modifier = Modifier.scale(0.8f)
                            )
                        }
                    }
                }

                // Products Items
                items(products, key = { it.id }) { product ->
                    ProductCard(
                        product = product,
                        isWishlisted = wishlistSet.contains(product.id),
                        onProductClick = { selectedProductForDetail = product },
                        onAddToCart = {
                            viewModel.addToCart(product)
                            Toast.makeText(context, "${product.name} added to cart!", Toast.LENGTH_SHORT).show()
                        },
                        onToggleWishlist = { viewModel.toggleWishlist(product) }
                    )
                }

                // Store Locator Map Section at Bottom
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                    StoreLocatorCard(
                        modifier = Modifier.padding(top = 12.dp, bottom = 16.dp)
                    )
                }
            }
        }

        // --- Product Detail Modal with Customer Reviews ---
        selectedProductForDetail?.let { product ->
            val productReviews = remember(allReviews, product.id) {
                allReviews.filter { it.productId == product.id }
            }

            ProductDetailWithReviewsDialog(
                product = product,
                reviews = productReviews,
                formatPrice = { viewModel.formatPrice(it) },
                onAddToCart = { prod ->
                    viewModel.addToCart(prod)
                    Toast.makeText(context, "${prod.name} added to cart!", Toast.LENGTH_SHORT).show()
                },
                onSubmitReview = { name, rating, feedback ->
                    viewModel.addProductReview(
                        productId = product.id,
                        userName = name,
                        rating = rating,
                        reviewText = feedback
                    )
                },
                onDismiss = { selectedProductForDetail = null }
            )
        }


        // --- Shopping Cart Sheet ---
        if (showCartSheet) {
            ModalBottomSheet(
                onDismissRequest = { showCartSheet = false }
            ) {
                ShoppingCartSheetContent(
                    cartItems = cartItems,
                    allProducts = allProductsList,
                    formatPrice = { viewModel.formatPrice(it) },
                    onUpdateQuantity = { id, qty -> viewModel.updateCartQuantity(id, qty) },
                    onRemoveItem = { id -> viewModel.removeFromCart(id) },
                    onClearCart = { viewModel.clearCart() },
                    onProceedToCheckout = {
                        showCartSheet = false
                        showCheckoutDialog = true
                    },
                    onDismiss = { showCartSheet = false }
                )
            }
        }

        // --- Wishlist Sheet ---
        if (showWishlistSheet) {
            ModalBottomSheet(onDismissRequest = { showWishlistSheet = false }) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("Saved Wishlist (${wishlistItems.size} Items)", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))

                    if (wishlistItems.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth().height(140.dp), contentAlignment = Alignment.Center) {
                            Text("No items saved in wishlist yet", color = Color(0xFF64748B))
                        }
                    } else {
                        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                            wishlistItems.forEach { item ->
                                val product = allProductsList.find { it.id == item.productId }
                                if (product != null) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(product.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                            Text(viewModel.formatPrice(product.price), fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                        }
                                        Button(
                                            onClick = {
                                                viewModel.addToCart(product)
                                                Toast.makeText(context, "${product.name} moved to cart", Toast.LENGTH_SHORT).show()
                                            }
                                        ) {
                                            Text("Add to Cart", fontSize = 11.sp)
                                        }
                                    }
                                    HorizontalDivider()
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Checkout Summary Modal with WhatsApp Contact ---
        if (showCheckoutDialog) {
            CheckoutSummaryDialog(
                cartItems = cartItems,
                allProducts = allProductsList,
                formatPrice = { viewModel.formatPrice(it) },
                onDismiss = { showCheckoutDialog = false },
                onOrderPlaced = {
                    viewModel.clearCart()
                    showCheckoutDialog = false
                }
            )
        }
    }
}
