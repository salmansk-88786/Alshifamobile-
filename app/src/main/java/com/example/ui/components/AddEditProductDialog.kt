package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.Product
import com.example.data.ProductCategories

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditProductDialog(
    productToEdit: Product?,
    onDismiss: () -> Unit,
    onSave: (Product) -> Unit
) {
    val context = LocalContext.current

    // Generated unique ID or existing ID
    val id = remember { productToEdit?.id ?: "PROD-${System.currentTimeMillis().toString().takeLast(6)}" }

    var name by remember { mutableStateOf(productToEdit?.name ?: "") }
    var brand by remember { mutableStateOf(productToEdit?.brand ?: "") }
    var category by remember { mutableStateOf(productToEdit?.category ?: ProductCategories.MOBILE_ACCESSORIES) }

    var originalPriceText by remember { mutableStateOf(productToEdit?.originalPrice?.let { if (it > 0) it.toInt().toString() else "" } ?: "") }
    var priceText by remember { mutableStateOf(productToEdit?.price?.let { if (it > 0) it.toInt().toString() else "" } ?: "") }
    var discountPercentText by remember { mutableStateOf(productToEdit?.discountPercent?.toString() ?: "0") }

    var stockCountText by remember { mutableStateOf(productToEdit?.stockCount?.toString() ?: "10") }
    var inStock by remember { mutableStateOf(productToEdit?.inStock ?: true) }

    var description by remember { mutableStateOf(productToEdit?.description ?: "") }
    var imageUrl by remember { mutableStateOf(productToEdit?.imageUrl ?: "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=500") }
    var isFeatured by remember { mutableStateOf(productToEdit?.isFeatured ?: false) }

    var categoryDropdownExpanded by remember { mutableStateOf(false) }

    // Sample Image Presets for convenience
    val imagePresets = listOf(
        "Smartphone" to "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=500",
        "Charger / Cable" to "https://images.unsplash.com/photo-1583863788434-e58a36330cf0?w=500",
        "Earphones" to "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=500",
        "Smartwatch" to "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=500",
        "Back Cover" to "https://images.unsplash.com/photo-1601784551446-20c9e07cdbdb?w=500",
        "Speaker" to "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=500"
    )

    // Recalculate discount when original price or selling price changes manually
    fun recalculateDiscount() {
        val orig = originalPriceText.toDoubleOrNull() ?: 0.0
        val selling = priceText.toDoubleOrNull() ?: 0.0
        if (orig > 0 && selling > 0 && orig >= selling) {
            val disc = (((orig - selling) / orig) * 100).toInt().coerceAtLeast(0)
            discountPercentText = disc.toString()
        } else if (orig > 0 && selling > orig) {
            discountPercentText = "0"
        }
    }

    // Recalculate selling price when discount % is typed
    fun recalculatePriceFromDiscount() {
        val orig = originalPriceText.toDoubleOrNull() ?: 0.0
        val disc = discountPercentText.toIntOrNull() ?: 0
        if (orig > 0) {
            val calculatedPrice = (orig * (1.0 - (disc.coerceIn(0, 100) / 100.0))).toInt()
            priceText = calculatedPrice.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (productToEdit == null) "Add Product Listing" else "Edit Product Listing",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Product ID Badge
                Surface(
                    color = Color(0xFFF1F5F9),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Product ID", fontSize = 11.sp, color = Color(0xFF64748B))
                        Text(id, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }

                // Name
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Product Name *") },
                    placeholder = { Text("e.g. Samsung 25W Fast Charger Type-C") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Brand & Category Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = brand,
                        onValueChange = { brand = it },
                        label = { Text("Brand *") },
                        placeholder = { Text("e.g. Samsung") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    // Category Dropdown
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = category,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category *") },
                            trailingIcon = {
                                Icon(
                                    Icons.Default.ArrowDropDown,
                                    contentDescription = "Dropdown",
                                    modifier = Modifier.clickable { categoryDropdownExpanded = true }
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { categoryDropdownExpanded = true }
                        )

                        DropdownMenu(
                            expanded = categoryDropdownExpanded,
                            onDismissRequest = { categoryDropdownExpanded = false }
                        ) {
                            ProductCategories.list.filter { it != ProductCategories.ALL }.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat) },
                                    onClick = {
                                        category = cat
                                        categoryDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Pricing & Discount Section Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Sell, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pricing & Discount Settings", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Original MRP
                            OutlinedTextField(
                                value = originalPriceText,
                                onValueChange = {
                                    originalPriceText = it
                                    recalculateDiscount()
                                },
                                label = { Text("M.R.P. (₹)") },
                                placeholder = { Text("e.g. 1999") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )

                            // Selling Price
                            OutlinedTextField(
                                value = priceText,
                                onValueChange = {
                                    priceText = it
                                    recalculateDiscount()
                                },
                                label = { Text("Selling Price (₹) *") },
                                placeholder = { Text("e.g. 1299") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )

                            // Discount %
                            OutlinedTextField(
                                value = discountPercentText,
                                onValueChange = {
                                    discountPercentText = it
                                    recalculatePriceFromDiscount()
                                },
                                label = { Text("Discount %") },
                                trailingIcon = { Icon(Icons.Default.Percent, contentDescription = null, modifier = Modifier.size(14.dp)) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(0.9f)
                            )
                        }

                        val origVal = originalPriceText.toDoubleOrNull() ?: 0.0
                        val sellVal = priceText.toDoubleOrNull() ?: 0.0
                        val discVal = discountPercentText.toIntOrNull() ?: 0

                        if (origVal > 0 && sellVal > 0) {
                            Text(
                                text = "Savings: ₹${(origVal - sellVal).coerceAtLeast(0.0).toInt()} ($discVal% OFF for customer)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF166534)
                            )
                        }
                    }
                }

                // Stock Management Section
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Stock & Availability", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E293B))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = stockCountText,
                                onValueChange = {
                                    stockCountText = it
                                    val count = it.toIntOrNull() ?: 0
                                    inStock = count > 0
                                },
                                label = { Text("Stock Quantity (pcs)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("In Stock Status", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    Text(if (inStock) "Available" else "Out of Stock", fontSize = 10.sp, color = if (inStock) Color(0xFF166534) else Color(0xFFDC2626))
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Switch(
                                    checked = inStock,
                                    onCheckedChange = { inStock = it }
                                )
                            }
                        }
                    }
                }

                // Description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Product Description") },
                    placeholder = { Text("Key features, compatibility, warranty details...") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                // Image URL & Presets
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = imageUrl,
                        onValueChange = { imageUrl = it },
                        label = { Text("Image URL") },
                        leadingIcon = { Icon(Icons.Default.Image, contentDescription = null, tint = Color(0xFF64748B)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Quick Image Presets:", fontSize = 11.sp, color = Color(0xFF64748B))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(imagePresets) { (label, url) ->
                            FilterChip(
                                selected = imageUrl == url,
                                onClick = { imageUrl = url },
                                label = { Text(label, fontSize = 10.sp) },
                                leadingIcon = if (imageUrl == url) {
                                    { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(12.dp)) }
                                } else null
                            )
                        }
                    }

                    // Image Preview
                    if (imageUrl.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFF1F5F9)),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = imageUrl,
                                contentDescription = "Preview",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit
                            )
                        }
                    }
                }

                // Featured Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFEF3C7))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Featured Product Showcase", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF92400E))
                        Text("Show in 'Featured Products' on shop home", fontSize = 10.sp, color = Color(0xFFB45309))
                    }
                    Switch(
                        checked = isFeatured,
                        onCheckedChange = { isFeatured = it }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank()) {
                        Toast.makeText(context, "Please enter a product name", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    val sellingPrice = priceText.toDoubleOrNull() ?: 0.0
                    if (sellingPrice <= 0) {
                        Toast.makeText(context, "Please enter a valid selling price", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    val originalPrice = originalPriceText.toDoubleOrNull() ?: sellingPrice
                    val discPercent = discountPercentText.toIntOrNull() ?: 0
                    val stockCount = stockCountText.toIntOrNull() ?: 0

                    val updatedProduct = Product(
                        id = id,
                        name = name.trim(),
                        brand = brand.trim().ifBlank { "Generic" },
                        category = category,
                        price = sellingPrice,
                        originalPrice = if (originalPrice >= sellingPrice) originalPrice else sellingPrice,
                        discountPercent = discPercent.coerceIn(0, 100),
                        inStock = inStock && stockCount > 0,
                        stockCount = stockCount,
                        description = description.trim().ifBlank { "High quality original product from Alshifa Mobile & Electronics." },
                        imageUrl = imageUrl.trim().ifBlank { "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=500" },
                        rating = productToEdit?.rating ?: 4.5f,
                        isFeatured = isFeatured
                    )

                    onSave(updatedProduct)
                    Toast.makeText(context, if (productToEdit == null) "Product added to inventory!" else "Product updated successfully!", Toast.LENGTH_SHORT).show()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(if (productToEdit == null) "Add Product" else "Save Changes")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Cancel")
            }
        }
    )
}
