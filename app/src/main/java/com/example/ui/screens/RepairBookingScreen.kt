package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.AlshifaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepairBookingScreen(
    viewModel: AlshifaViewModel,
    onNavigateToTracking: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var customerAddress by remember { mutableStateOf("") }
    var selectedBrand by remember { mutableStateOf("Samsung") }
    var deviceModel by remember { mutableStateOf("") }
    var selectedIssueType by remember { mutableStateOf("Screen Replacement") }
    var issueDescription by remember { mutableStateOf("") }
    var preferredVisitDate by remember { mutableStateOf("") }

    var createdBookingId by remember { mutableStateOf<String?>(null) }

    val brandsList = listOf("Samsung", "Apple", "OnePlus", "Xiaomi", "Vivo", "Oppo", "Realme", "Motorola", "Pixel", "Other")
    val commonIssues = listOf(
        "Screen Replacement",
        "Battery Replacement",
        "Charging Port Repair",
        "Water Damage Repair",
        "Camera Glass / Lens",
        "Speaker / Mic Repair",
        "Back Glass Replacement",
        "Software Flash / Unlock"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Success Dialog on Booking Created
        createdBookingId?.let { bookingId ->
            AlertDialog(
                onDismissRequest = { createdBookingId = null },
                icon = {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Success",
                        tint = Color(0xFF166534),
                        modifier = Modifier.size(48.dp)
                    )
                },
                title = { Text("Repair Booking Confirmed!", fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text("Your Booking ID: $bookingId", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("We have reserved your repair slot at Alshifa Mobile & Electronics. Our technician will contact you shortly at $customerPhone.", fontSize = 13.sp, color = Color(0xFF334155))
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val id = bookingId
                            createdBookingId = null
                            onNavigateToTracking(id)
                        }
                    ) {
                        Text("Track Repair Status")
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { createdBookingId = null }) {
                        Text("Done")
                    }
                }
            )
        }

        // Header Title Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Surface(
                    color = Color(0xFF0284C7),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = "EXPERT MOBILE & ELECTRONICS REPAIR",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Book a Device Repair",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Original parts, 180-day warranty, transparent price estimate",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Device Details Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("1. DEVICE DETAILS", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(10.dp))

                Text("Select Device Brand:", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(6.dp))

                // Brand Selector Chips
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        brandsList.take(5).forEach { brand ->
                            FilterChip(
                                selected = selectedBrand == brand,
                                onClick = { selectedBrand = brand },
                                label = { Text(brand, fontSize = 11.sp) }
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        brandsList.drop(5).forEach { brand ->
                            FilterChip(
                                selected = selectedBrand == brand,
                                onClick = { selectedBrand = brand },
                                label = { Text(brand, fontSize = 11.sp) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = deviceModel,
                    onValueChange = { deviceModel = it },
                    label = { Text("Exact Device Model (e.g., Galaxy S22, iPhone 13 Pro)") },
                    leadingIcon = { Icon(Icons.Default.Smartphone, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Issue Selection Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("2. REPAIR ISSUE TYPE", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(10.dp))

                commonIssues.chunked(2).forEach { rowIssues ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowIssues.forEach { issue ->
                            val isSelected = selectedIssueType == issue
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedIssueType = issue },
                                label = { Text(issue, fontSize = 11.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = issueDescription,
                    onValueChange = { issueDescription = it },
                    label = { Text("Problem Description (e.g., dropped in water, touch unresponsive)") },
                    leadingIcon = { Icon(Icons.Default.Build, contentDescription = null) },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Customer Details Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("3. YOUR CONTACT INFORMATION", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it },
                    label = { Text("Your Full Name *") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = customerPhone,
                    onValueChange = { customerPhone = it },
                    label = { Text("Mobile Phone Number (10 Digits) *") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = customerAddress,
                    onValueChange = { customerAddress = it },
                    label = { Text("Address / Landmark (Taloja / Kharghar / Navi Mumbai)") },
                    leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = preferredVisitDate,
                    onValueChange = { preferredVisitDate = it },
                    label = { Text("Preferred Store Visit Date (e.g. Today / 2026-07-29)") },
                    leadingIcon = { Icon(Icons.Default.Event, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Submit Booking Button
        Button(
            onClick = {
                if (customerName.isBlank() || customerPhone.isBlank() || deviceModel.isBlank()) {
                    Toast.makeText(context, "Please enter your name, phone, and device model", Toast.LENGTH_SHORT).show()
                } else {
                    val id = viewModel.submitRepairBooking(
                        customerName = customerName,
                        customerPhone = customerPhone,
                        customerAddress = customerAddress,
                        deviceBrand = selectedBrand,
                        deviceModel = deviceModel,
                        issueType = selectedIssueType,
                        issueDescription = issueDescription,
                        preferredVisitDate = preferredVisitDate
                    )
                    createdBookingId = id
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Icon(Icons.Default.Send, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Confirm Repair Booking", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}
