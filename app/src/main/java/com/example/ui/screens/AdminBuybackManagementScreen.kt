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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BuybackRequest
import com.example.viewmodel.AlshifaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminBuybackManagementScreen(
    viewModel: AlshifaViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val buybackRequests by viewModel.filteredBuybackRequests.collectAsState()
    val searchQuery by viewModel.buybackSearchQuery.collectAsState()
    val selectedStatusFilter by viewModel.buybackStatusFilter.collectAsState()

    var selectedRequestForDetail by remember { mutableStateOf<BuybackRequest?>(null) }

    val statusFilterList = listOf("All", "Submitted", "Under Review", "Offer Approved", "Completed", "Rejected")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Buyback Admin Panel", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Manage Used Phone Trade-in Requests", fontSize = 11.sp, color = Color(0xFF38BDF8))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0F172A))
            )
        },
        containerColor = Color(0xFF0F172A),
        modifier = modifier
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Search Bar & Filter Chips
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.buybackSearchQuery.value = it },
                placeholder = { Text("Search by ID, customer name, model, phone...", color = Color(0xFF64748B)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF38BDF8)) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.buybackSearchQuery.value = "" }) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = Color.White)
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF0284C7),
                    unfocusedBorderColor = Color(0xFF334155),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color(0xFF1E293B),
                    unfocusedContainerColor = Color(0xFF1E293B)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Status Filter Horizontal List
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(statusFilterList) { status ->
                    val isSelected = selectedStatusFilter == status
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.buybackStatusFilter.value = status },
                        label = { Text(status, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF0284C7),
                            selectedLabelColor = Color.White,
                            containerColor = Color(0xFF1E293B),
                            labelColor = Color(0xFF94A3B8)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Buyback Request List
            if (buybackRequests.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No buyback requests matching search criteria", color = Color(0xFF64748B))
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(buybackRequests, key = { it.id }) { req ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedRequestForDetail = req },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            color = Color(0xFF0284C7),
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(req.id, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(req.createdDate, fontSize = 10.sp, color = Color(0xFF94A3B8))
                                    }

                                    Surface(
                                        color = when (req.status) {
                                            "Offer Approved" -> Color(0xFF166534)
                                            "Completed" -> Color(0xFF0369A1)
                                            "Rejected" -> Color(0xFF991B1B)
                                            else -> Color(0xFF854D0E)
                                        },
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(req.status, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text("${req.brand} ${req.modelName}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)

                                Text("Customer: ${req.customerName} (${req.customerPhone})", fontSize = 11.sp, color = Color(0xFFCBD5E1))

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Offered Price", fontSize = 10.sp, color = Color(0xFF94A3B8))
                                        Text(viewModel.formatPrice(req.finalOfferedPrice), fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFF4ADE80))
                                    }

                                    Button(
                                        onClick = { selectedRequestForDetail = req },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text("Review Request", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Detailed Review Modal
        selectedRequestForDetail?.let { req ->
            AdminBuybackDetailModal(
                request = req,
                formatPrice = { viewModel.formatPrice(it) },
                onUpdateStatusAndOffer = { status, newPrice, notes ->
                    viewModel.updateBuybackStatusAndOffer(
                        request = req,
                        newStatus = status,
                        newOfferedPrice = newPrice,
                        adminNotes = notes
                    )
                    selectedRequestForDetail = null
                    Toast.makeText(context, "Buyback Request #${req.id} Updated!", Toast.LENGTH_SHORT).show()
                },
                onContactCustomerWhatsApp = {
                    val msg = "Hello ${req.customerName}! Regarding your Buyback Request #${req.id} for ${req.brand} ${req.modelName} at Alshifa Mobile: Offered Price is ${viewModel.formatPrice(req.finalOfferedPrice)}. Status: ${req.status}."
                    val url = viewModel.generateWhatsAppUrl(req.customerPhone, msg)
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    try {
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        Toast.makeText(context, "Opening WhatsApp...", Toast.LENGTH_SHORT).show()
                    }
                },
                onDeleteRequest = {
                    viewModel.deleteBuybackRequest(req.id)
                    selectedRequestForDetail = null
                    Toast.makeText(context, "Buyback Request #${req.id} deleted", Toast.LENGTH_SHORT).show()
                },
                onDismiss = { selectedRequestForDetail = null }
            )
        }
    }
}

@Composable
fun AdminBuybackDetailModal(
    request: BuybackRequest,
    formatPrice: (Double) -> String,
    onUpdateStatusAndOffer: (status: String, newPrice: Double, notes: String) -> Unit,
    onContactCustomerWhatsApp: () -> Unit,
    onDeleteRequest: () -> Unit,
    onDismiss: () -> Unit
) {
    var editableOfferedPrice by remember { mutableStateOf(request.finalOfferedPrice.toInt().toString()) }
    var editableStatus by remember { mutableStateOf(request.status) }
    var editableAdminNotes by remember { mutableStateOf(request.adminNotes) }

    val statusOptions = listOf("Submitted", "Under Review", "Offer Approved", "Completed", "Rejected")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Buyback Review #${request.id}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = null, tint = Color.White)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Device Summary
                Text("${request.brand} ${request.modelName}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF38BDF8))
                Text("Submitted: ${request.createdDate}", fontSize = 11.sp, color = Color(0xFF94A3B8))

                Spacer(modifier = Modifier.height(12.dp))

                // Condition Breakdown
                Surface(
                    color = Color(0xFF0F172A),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Questionnaire Inspection Report:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.height(6.dp))

                        DetailReportRow("Display Glass:", request.displayCondition)
                        DetailReportRow("Touch Working:", if (request.isTouchWorking) "Yes ✓" else "NO ❌")
                        DetailReportRow("Battery Health:", request.batteryHealth)
                        DetailReportRow("Camera System:", if (request.isCameraWorking) "Working ✓" else "Issue ❌")
                        DetailReportRow("Speaker & Mic:", if (request.isSpeakerMicWorking) "Working ✓" else "Issue ❌")
                        DetailReportRow("Charging Port:", if (request.isChargingPortWorking) "Working ✓" else "Issue ❌")
                        DetailReportRow("Face ID / Fingerprint:", if (request.isBiometricsWorking) "Working ✓" else "Issue ❌")
                        DetailReportRow("Water Damage:", if (request.isWaterDamaged) "YES ⚠️" else "None ✓")
                        DetailReportRow("Body Casing:", request.bodyCondition)
                        DetailReportRow("Repaired Before:", if (request.wasRepairedBefore) "Yes" else "No")
                        DetailReportRow("Original Fast Charger:", if (request.hasOriginalCharger) "Included (+₹800) ✓" else "No")
                        DetailReportRow("Original Box:", if (request.hasOriginalBox) "Included (+₹500) ✓" else "No")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Customer Info
                Surface(
                    color = Color(0xFF0F172A),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Customer & Fulfillment Details:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(modifier = Modifier.height(6.dp))
                        DetailReportRow("Name:", request.customerName)
                        DetailReportRow("Phone:", request.customerPhone)
                        DetailReportRow("Address:", request.customerAddress)
                        DetailReportRow("Fulfillment:", request.fulfillmentType)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Edit Offered Price & Status
                Text("Admin Valuation & Status Override", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF38BDF8))

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = editableOfferedPrice,
                    onValueChange = { editableOfferedPrice = it },
                    label = { Text("Final Cash Offer (₹)", color = Color(0xFF4ADE80)) },
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF4ADE80),
                        unfocusedBorderColor = Color(0xFF334155),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text("Update Request Status", fontSize = 11.sp, color = Color(0xFF94A3B8))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    items(statusOptions) { st ->
                        val isSelected = editableStatus == st
                        FilterChip(
                            selected = isSelected,
                            onClick = { editableStatus = st },
                            label = { Text(st, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF0284C7),
                                selectedLabelColor = Color.White,
                                containerColor = Color(0xFF0F172A),
                                labelColor = Color(0xFF94A3B8)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = editableAdminNotes,
                    onValueChange = { editableAdminNotes = it },
                    label = { Text("Admin Notes / Counter Offer Reasons", color = Color(0xFF38BDF8)) },
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF0284C7),
                        unfocusedBorderColor = Color(0xFF334155),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                // WhatsApp Contact Button
                Button(
                    onClick = onContactCustomerWhatsApp,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF166534)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Send Update to Customer on WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val priceVal = editableOfferedPrice.toDoubleOrNull() ?: request.finalOfferedPrice
                    onUpdateStatusAndOffer(editableStatus, priceVal, editableAdminNotes)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Save Changes", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDeleteRequest) {
                Text("Delete Request", color = Color(0xFFEF4444), fontSize = 12.sp)
            }
        },
        containerColor = Color(0xFF1E293B)
    )
}

@Composable
fun DetailReportRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 11.sp, color = Color(0xFF94A3B8))
        Text(value, fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
    }
}
