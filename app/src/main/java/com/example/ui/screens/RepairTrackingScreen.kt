package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viewmodel.AlshifaViewModel

@Composable
fun RepairTrackingScreen(
    viewModel: AlshifaViewModel,
    initialSearchId: String = "",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchInput by remember { mutableStateOf(initialSearchId) }
    var activeSearchQuery by remember { mutableStateOf(initialSearchId) }

    val allJobCards by viewModel.repairJobCards.collectAsStateWithLifecycle()
    val allBookings by viewModel.repairBookings.collectAsStateWithLifecycle()

    val matchedJobCard = remember(allJobCards, activeSearchQuery) {
        if (activeSearchQuery.isBlank()) null
        else allJobCards.find { card ->
            card.id.contains(activeSearchQuery, ignoreCase = true) ||
                    card.bookingId?.contains(activeSearchQuery, ignoreCase = true) == true ||
                    card.customerPhone.contains(activeSearchQuery, ignoreCase = true)
        }
    }

    val matchedBooking = remember(allBookings, activeSearchQuery) {
        if (activeSearchQuery.isBlank()) null
        else allBookings.find { booking ->
            booking.id.contains(activeSearchQuery, ignoreCase = true) ||
                    booking.customerPhone.contains(activeSearchQuery, ignoreCase = true)
        }
    }

    val scrollState = rememberScrollState()

    val stepsList = listOf(
        "Booking Confirmed",
        "Device Received",
        "Diagnosing",
        "In Repair",
        "Ready for Pickup",
        "Delivered"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Search Header
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Track Repair Status",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Enter your Job Card ID (#JC-xxxx), Booking ID (#REP-xxxx), or Phone Number",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchInput,
                        onValueChange = { searchInput = it },
                        placeholder = { Text("e.g. JC-2026-101 or 9820123456", fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.White) },
                        trailingIcon = {
                            if (searchInput.isNotEmpty()) {
                                IconButton(onClick = {
                                    searchInput = ""
                                    activeSearchQuery = ""
                                }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear", tint = Color.White)
                                }
                            }
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF0284C7),
                            unfocusedBorderColor = Color(0xFF334155),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = { activeSearchQuery = searchInput.trim() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(54.dp)
                    ) {
                        Text("Track", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Display Search Result
        if (matchedJobCard != null) {
            val currentStatus = matchedJobCard.status
            val currentStepIndex = remember(currentStatus) {
                when (currentStatus) {
                    "Booking Confirmed" -> 0
                    "Device Received" -> 1
                    "Diagnosing" -> 2
                    "In Repair", "Waiting for Customer Approval", "Waiting for Parts" -> 3
                    "Quality Check", "Ready for Pickup" -> 4
                    "Delivered" -> 5
                    else -> 0
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Top Info Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Job Card: ${matchedJobCard.id}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Customer: ${matchedJobCard.customerName}",
                                fontSize = 12.sp,
                                color = Color(0xFF475569)
                            )
                        }

                        Surface(
                            color = when (matchedJobCard.status) {
                                "Ready for Pickup" -> Color(0xFF166534)
                                "Delivered" -> Color(0xFF0284C7)
                                else -> Color(0xFF854D0E)
                            },
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = matchedJobCard.status.uppercase(),
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                    // Device & Reported Issue
                    Text(text = "DEVICE: ${matchedJobCard.deviceBrand} ${matchedJobCard.deviceModel}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Issue: ${matchedJobCard.reportedIssue}", fontSize = 12.sp, color = Color(0xFF334155))
                    if (matchedJobCard.diagnosis.isNotBlank()) {
                        Text(text = "Diagnosis: ${matchedJobCard.diagnosis}", fontSize = 11.sp, color = Color(0xFF64748B))
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Stepper Progress Timeline
                    Text(text = "REPAIR PROGRESS TIMELINE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0284C7))
                    Spacer(modifier = Modifier.height(12.dp))

                    stepsList.forEachIndexed { index, step ->
                        val isCompleted = index <= currentStepIndex
                        val isCurrent = index == currentStepIndex

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(
                                        if (isCompleted) Color(0xFF166534) else Color(0xFFE2E8F0),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isCompleted) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                } else {
                                    Text("${index + 1}", fontSize = 10.sp, color = Color(0xFF64748B))
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Text(
                                text = step,
                                fontSize = 13.sp,
                                fontWeight = if (isCurrent) FontWeight.Bold else if (isCompleted) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isCurrent) Color(0xFF0F172A) else if (isCompleted) Color(0xFF334155) else Color(0xFF94A3B8)
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                    // Financial Breakdown Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Estimated Total:", fontSize = 12.sp, color = Color(0xFF475569))
                                Text(viewModel.formatPrice(matchedJobCard.finalPrice), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Advance Paid:", fontSize = 12.sp, color = Color(0xFF166534))
                                Text(viewModel.formatPrice(matchedJobCard.advancePayment), fontSize = 12.sp, color = Color(0xFF166534), fontWeight = FontWeight.Bold)
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Remaining Balance:", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFDC2626))
                                Text(viewModel.formatPrice(matchedJobCard.remainingBalance), fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color(0xFFDC2626))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // WhatsApp Query Button
                    Button(
                        onClick = {
                            val msg = "Hello Alshifa Mobile, I am inquiring about my repair Job Card #${matchedJobCard.id} (${matchedJobCard.deviceBrand} ${matchedJobCard.deviceModel})."
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(viewModel.generateWhatsAppUrl("8652376782", msg)))
                            context.startActivity(intent)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Phone, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Contact Technician on WhatsApp", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else if (activeSearchQuery.isNotBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.SearchOff, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No repair record found matching '$activeSearchQuery'", color = Color(0xFF64748B), fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Please check the Job Card ID or Phone Number and try again.", color = Color(0xFF94A3B8), fontSize = 12.sp, textAlign = TextAlign.Center)
                }
            }
        } else {
            // Default Welcome Banner for Tracking
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.BuildCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(56.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Live Repair Tracking System", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Check diagnosis results, repair stage, estimated completion time, and payment balances in real time.", fontSize = 12.sp, color = Color(0xFF64748B), textAlign = TextAlign.Center)
                }
            }
        }
    }
}
