package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.CartItem
import com.example.data.Product

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingCartSheetContent(
    cartItems: List<CartItem>,
    allProducts: List<Product>,
    formatPrice: (Double) -> String,
    onUpdateQuantity: (String, Int) -> Unit,
    onRemoveItem: (String) -> Unit,
    onClearCart: () -> Unit,
    onProceedToCheckout: () -> Unit,
    onDismiss: () -> Unit
) {
    // Combine CartItems with actual Product details
    val cartProductPairs = remember(cartItems, allProducts) {
        cartItems.mapNotNull { item ->
            val product = allProducts.find { it.id == item.productId }
            if (product != null) product to item.quantity else null
        }
    }

    val totalOriginalMrp = remember(cartProductPairs) {
        cartProductPairs.sumOf { (product, qty) ->
            (if (product.originalPrice > 0) product.originalPrice else product.price) * qty
        }
    }

    val totalSellingPrice = remember(cartProductPairs) {
        cartProductPairs.sumOf { (product, qty) -> product.price * qty }
    }

    val totalDiscountSavings = remember(totalOriginalMrp, totalSellingPrice) {
        (totalOriginalMrp - totalSellingPrice).coerceAtLeast(0.0)
    }

    val estimatedDeliveryFee = remember(totalSellingPrice) {
        if (totalSellingPrice >= 500.0 || totalSellingPrice == 0.0) 0.0 else 40.0
    }

    val finalGrandTotal = totalSellingPrice + estimatedDeliveryFee

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // Sheet Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.ShoppingCart,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Persistent Cart (${cartItems.sumOf { it.quantity }} items)",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
            }

            if (cartProductPairs.isNotEmpty()) {
                TextButton(onClick = onClearCart) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFFDC2626))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Clear Cart", color = Color(0xFFDC2626), fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (cartProductPairs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.RemoveShoppingCart,
                        contentDescription = null,
                        tint = Color(0xFFCBD5E1),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Your shopping cart is empty", color = Color(0xFF64748B), fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text("Add items from the store catalog to continue", color = Color(0xFF94A3B8), fontSize = 12.sp)
                }
            }
        } else {
            // Cart Scrollable Items List
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                cartProductPairs.forEach { (product, quantity) ->
                    val lineTotal = product.price * quantity
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Product Image Thumbnail
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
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

                            Spacer(modifier = Modifier.width(10.dp))

                            // Details
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = product.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${product.brand} • ${product.category}",
                                    fontSize = 10.sp,
                                    color = Color(0xFF64748B)
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = formatPrice(product.price),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (product.originalPrice > product.price) {
                                        Text(
                                            text = formatPrice(product.originalPrice),
                                            fontSize = 10.sp,
                                            color = Color(0xFF94A3B8),
                                            style = androidx.compose.ui.text.TextStyle(textDecoration = TextDecoration.LineThrough)
                                        )
                                    }
                                }
                            }

                            // Quantity Selector + Remove
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = formatPrice(lineTotal),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 4.dp)
                                ) {
                                    IconButton(
                                        onClick = { onUpdateQuantity(product.id, quantity - 1) },
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(14.dp))
                                    }

                                    Text(
                                        text = "$quantity",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    )

                                    IconButton(
                                        onClick = { onUpdateQuantity(product.id, quantity + 1) },
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(14.dp))
                                    }

                                    IconButton(
                                        onClick = { onRemoveItem(product.id) },
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Color(0xFFDC2626), modifier = Modifier.size(14.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Pricing Breakdown Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Subtotal (M.R.P.):", fontSize = 12.sp, color = Color(0xFF64748B))
                        Text(formatPrice(totalOriginalMrp), fontSize = 12.sp, color = Color(0xFF64748B))
                    }

                    if (totalDiscountSavings > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Discount Savings:", fontSize = 12.sp, color = Color(0xFF166534), fontWeight = FontWeight.SemiBold)
                            Text("-${formatPrice(totalDiscountSavings)}", fontSize = 12.sp, color = Color(0xFF166534), fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Estimated Delivery:", fontSize = 12.sp, color = Color(0xFF64748B))
                        Text(if (estimatedDeliveryFee == 0.0) "FREE" else formatPrice(estimatedDeliveryFee), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (estimatedDeliveryFee == 0.0) Color(0xFF166534) else Color(0xFF0F172A))
                    }

                    Divider(color = Color(0xFFCBD5E1), modifier = Modifier.padding(vertical = 4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Grand Total Payable:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                            if (totalDiscountSavings > 0) {
                                Text("Total Saved: ${formatPrice(totalDiscountSavings)}", fontSize = 10.sp, color = Color(0xFF166534), fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(formatPrice(finalGrandTotal), fontSize = 18.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Proceed Button
            Button(
                onClick = onProceedToCheckout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Proceed to Checkout & WhatsApp Contact", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutSummaryDialog(
    cartItems: List<CartItem>,
    allProducts: List<Product>,
    formatPrice: (Double) -> String,
    onDismiss: () -> Unit,
    onOrderPlaced: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val shopWhatsAppPhone = "+91 98765 43210"

    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var fulfillmentType by remember { mutableStateOf("Home Delivery") } // "Home Delivery" or "Store Pickup"
    var deliveryAddress by remember { mutableStateOf("") }
    var paymentPreference by remember { mutableStateOf("Cash on Delivery") } // "Cash on Delivery", "UPI Payment", "Pay at Shop"
    var specialNotes by remember { mutableStateOf("") }

    var isPreviewingWhatsAppMessage by remember { mutableStateOf(false) }

    val cartProductPairs = remember(cartItems, allProducts) {
        cartItems.mapNotNull { item ->
            val product = allProducts.find { it.id == item.productId }
            if (product != null) product to item.quantity else null
        }
    }

    val subtotal = remember(cartProductPairs) {
        cartProductPairs.sumOf { (product, qty) -> product.price * qty }
    }

    val originalMrpSubtotal = remember(cartProductPairs) {
        cartProductPairs.sumOf { (product, qty) -> (if (product.originalPrice > 0) product.originalPrice else product.price) * qty }
    }

    val totalSavings = (originalMrpSubtotal - subtotal).coerceAtLeast(0.0)
    val deliveryFee = if (fulfillmentType == "Home Delivery" && subtotal < 500.0) 40.0 else 0.0
    val grandTotal = subtotal + deliveryFee

    // Construct WhatsApp formatted string summary
    val preparedWhatsAppMessage = remember(
        customerName, customerPhone, fulfillmentType, deliveryAddress,
        paymentPreference, specialNotes, cartProductPairs, subtotal, deliveryFee, grandTotal, totalSavings
    ) {
        buildString {
            append("🛒 *NEW ORDER - ALSHIFA MOBILE & ELECTRONICS* 🛒\n\n")
            append("👤 *Customer Details:*\n")
            append("• Name: ${customerName.ifBlank { "Not provided" }}\n")
            append("• Mobile: ${customerPhone.ifBlank { "Not provided" }}\n")
            append("• Fulfillment: $fulfillmentType\n")
            if (fulfillmentType == "Home Delivery" && deliveryAddress.isNotBlank()) {
                append("• Delivery Address: $deliveryAddress\n")
            }
            append("• Payment Preference: $paymentPreference\n\n")

            append("📦 *Ordered Items (${cartProductPairs.sumOf { it.second }} pcs):*\n")
            cartProductPairs.forEachIndexed { index, (product, qty) ->
                val lineTotal = product.price * qty
                append("${index + 1}. ${product.name} x $qty — ${formatPrice(lineTotal)}\n")
            }

            append("\n💵 *Billing Breakdown:*\n")
            append("• Subtotal: ${formatPrice(subtotal)}\n")
            if (totalSavings > 0) {
                append("• Total Savings: ${formatPrice(totalSavings)} OFF\n")
            }
            append("• Delivery Fee: ${if (deliveryFee == 0.0) "FREE" else formatPrice(deliveryFee)}\n")
            append("• *GRAND TOTAL: ${formatPrice(grandTotal)}*\n")

            if (specialNotes.isNotBlank()) {
                append("\n📝 *Special Instructions:* $specialNotes\n")
            }

            append("\nPlease confirm availability and dispatch timeframe. Thank you!")
        }
    }

    fun sendOrderViaWhatsApp() {
        if (customerName.isBlank() || customerPhone.isBlank()) {
            Toast.makeText(context, "Please enter your name and phone number", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val encodedMsg = Uri.encode(preparedWhatsAppMessage)
            val cleanPhone = shopWhatsAppPhone.replace(" ", "").replace("+", "")
            val whatsappUrl = "https://api.whatsapp.com/send?phone=$cleanPhone&text=$encodedMsg"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(whatsappUrl))
            context.startActivity(intent)
        } catch (e: Exception) {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, preparedWhatsAppMessage)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Order Summary"))
        }

        onOrderPlaced()
        Toast.makeText(context, "Order sent! Opening WhatsApp...", Toast.LENGTH_LONG).show()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Checkout & Order Summary", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                }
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
                // Customer Information Section
                Text("1. Customer & Delivery Contact", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                OutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it },
                    label = { Text("Full Name *") },
                    placeholder = { Text("e.g. Rahul Sharma") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = customerPhone,
                    onValueChange = { customerPhone = it },
                    label = { Text("WhatsApp / Mobile Number *") },
                    placeholder = { Text("e.g. 9876543210") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Fulfillment Option
                Text("Fulfillment Preference:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = fulfillmentType == "Home Delivery",
                        onClick = { fulfillmentType = "Home Delivery" },
                        label = { Text("Home Delivery") },
                        leadingIcon = { Icon(Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(14.dp)) },
                        modifier = Modifier.weight(1f)
                    )

                    FilterChip(
                        selected = fulfillmentType == "Store Pickup",
                        onClick = { fulfillmentType = "Store Pickup" },
                        label = { Text("Store Pickup") },
                        leadingIcon = { Icon(Icons.Default.Storefront, contentDescription = null, modifier = Modifier.size(14.dp)) },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (fulfillmentType == "Home Delivery") {
                    OutlinedTextField(
                        value = deliveryAddress,
                        onValueChange = { deliveryAddress = it },
                        label = { Text("Delivery Address / Landmark") },
                        placeholder = { Text("House/Shop No, Street, Landmark, City") },
                        minLines = 2,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Payment Preference
                Text("Payment Method Preference:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val payMethods = listOf("Cash on Delivery", "UPI / QR", "Pay at Shop")
                    payMethods.forEach { method ->
                        FilterChip(
                            selected = paymentPreference == method,
                            onClick = { paymentPreference = method },
                            label = { Text(method, fontSize = 10.sp) }
                        )
                    }
                }

                // Order Items Breakdown Card
                Text("2. Items in Order (${cartProductPairs.sumOf { it.second }} pcs)", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        cartProductPairs.forEach { (product, qty) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(product.name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${formatPrice(product.price)} x $qty", fontSize = 10.sp, color = Color(0xFF64748B))
                                }
                                Text(formatPrice(product.price * qty), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Divider(color = Color(0xFFF1F5F9))
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Subtotal", fontSize = 11.sp, color = Color(0xFF64748B))
                            Text(formatPrice(subtotal), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }

                        if (totalSavings > 0) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Savings Discount", fontSize = 11.sp, color = Color(0xFF166534))
                                Text("-${formatPrice(totalSavings)}", fontSize = 11.sp, color = Color(0xFF166534), fontWeight = FontWeight.Bold)
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Delivery Fee", fontSize = 11.sp, color = Color(0xFF64748B))
                            Text(if (deliveryFee == 0.0) "FREE" else formatPrice(deliveryFee), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (deliveryFee == 0.0) Color(0xFF166534) else Color(0xFF0F172A))
                        }

                        Divider(color = Color(0xFFCBD5E1))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("TOTAL AMOUNT DUE", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                            Text(formatPrice(grandTotal), fontSize = 16.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                // WhatsApp Preview Expandable Box
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0B141A)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Send, contentDescription = null, tint = Color(0xFF25D366), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("WhatsApp Summary Preview", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            TextButton(onClick = { isPreviewingWhatsAppMessage = !isPreviewingWhatsAppMessage }) {
                                Text(if (isPreviewingWhatsAppMessage) "Hide" else "View Text", color = Color(0xFF25D366), fontSize = 11.sp)
                            }
                        }

                        if (isPreviewingWhatsAppMessage) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                color = Color(0xFF005C4B),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = preparedWhatsAppMessage,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                // Main WhatsApp Button
                Button(
                    onClick = { sendOrderViaWhatsApp() },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Send Order via WhatsApp", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(preparedWhatsAppMessage))
                            Toast.makeText(context, "Order summary copied to clipboard!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Copy Text", fontSize = 11.sp)
                    }

                    OutlinedButton(
                        onClick = {
                            if (customerName.isBlank() || customerPhone.isBlank()) {
                                Toast.makeText(context, "Please enter customer name and phone", Toast.LENGTH_SHORT).show()
                            } else {
                                onOrderPlaced()
                                Toast.makeText(context, "Order confirmed & saved!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Save & Complete", fontSize = 11.sp)
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
