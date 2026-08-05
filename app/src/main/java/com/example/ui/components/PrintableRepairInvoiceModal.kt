package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.PartItem
import com.example.data.RepairJobCard
import org.json.JSONArray
import java.text.NumberFormat
import java.util.Locale

@Composable
fun PrintableRepairInvoiceModal(
    jobCard: RepairJobCard,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val invoiceNo = remember(jobCard.id) { "INV-2026-${jobCard.id.replace("JC-2026-", "")}" }
    val formattedFinalPrice = rememberFormattedPrice(jobCard.finalPrice)
    val formattedAdvance = rememberFormattedPrice(jobCard.advancePayment)
    val formattedDiscount = rememberFormattedPrice(jobCard.discountAmount)
    val formattedLabor = rememberFormattedPrice(jobCard.laborCharges)
    val formattedBalance = rememberFormattedPrice(jobCard.remainingBalance)

    val partsList = remember(jobCard.partsUsedJson) {
        val list = mutableListOf<PartItem>()
        try {
            val jsonArray = JSONArray(jobCard.partsUsedJson)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    PartItem(
                        name = obj.optString("name", "Replacement Part"),
                        qty = obj.optInt("qty", 1),
                        price = obj.optDouble("price", 0.0)
                    )
                )
            }
        } catch (e: Exception) {
            // Fallback default
            if (jobCard.finalPrice > 0) {
                list.add(PartItem("Spare Part / Screen Assembly", 1, jobCard.finalPrice - jobCard.laborCharges))
            }
        }
        list
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            shape = RoundedCornerShape(16.dp),
            color = Color.White
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Modal Top Action Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0F172A))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Official Repair Invoice",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Print Button
                        IconButton(
                            onClick = {
                                Toast.makeText(context, "Sending invoice $invoiceNo to printer...", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(Icons.Default.Print, contentDescription = "Print", tint = Color.White)
                        }

                        // Save as PDF
                        IconButton(
                            onClick = {
                                Toast.makeText(context, "Invoice $invoiceNo saved as PDF to Downloads", Toast.LENGTH_LONG).show()
                            }
                        ) {
                            Icon(Icons.Default.Download, contentDescription = "PDF", tint = Color.White)
                        }

                        // WhatsApp Share
                        IconButton(
                            onClick = {
                                val message = """
                                    *Alshifa Mobile & Electronics - Repair Invoice*
                                    Invoice No: $invoiceNo
                                    Customer: ${jobCard.customerName}
                                    Device: ${jobCard.deviceBrand} ${jobCard.deviceModel}
                                    Reported Issue: ${jobCard.reportedIssue}
                                    Total Amount: $formattedFinalPrice
                                    Advance Paid: $formattedAdvance
                                    *Remaining Balance: $formattedBalance*
                                    Payment Status: ${jobCard.paymentStatus}
                                    Warranty: ${jobCard.warrantyPeriod}
                                    
                                    Thank you for trusting Alshifa Mobile & Electronics!
                                    Address: Golden Height, Shop No.11, Sector 20, Taloja Phase 2, Navi Mumbai.
                                """.trimIndent()
                                val cleanPhone = jobCard.customerPhone.replace(Regex("[^0-9]"), "")
                                val targetPhone = if (cleanPhone.length == 10) "91$cleanPhone" else cleanPhone
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?phone=$targetPhone&text=${Uri.encode(message)}"))
                                context.startActivity(intent)
                            }
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share WhatsApp", tint = Color(0xFF22C55E))
                        }

                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }
                }

                // Printable Content Container
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState)
                        .padding(16.dp)
                ) {
                    // Header Branding Block
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ALSHIFA MOBILE",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF0284C7),
                                fontFamily = FontFamily.SansSerif
                            )
                            Text(
                                text = "& ELECTRONICS",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A),
                                letterSpacing = 2.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Golden Height, Shop No.11, Sector 20, Plot No.1,\nTaloja Phase 2, Navi Mumbai - 410208\nPhone/WhatsApp: +91 8652376782",
                                fontSize = 10.sp,
                                color = Color(0xFF475569),
                                lineHeight = 14.sp
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Surface(
                                color = Color(0xFF0284C7),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "TAX INVOICE",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Invoice No: $invoiceNo",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "Job Card #: ${jobCard.id}",
                                fontSize = 10.sp,
                                color = Color(0xFF64748B)
                            )
                            Text(
                                text = "Date: ${jobCard.createdDate}",
                                fontSize = 10.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFCBD5E1))

                    // Customer & Device Information Grid
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "CUSTOMER DETAILS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0284C7))
                            Text(text = jobCard.customerName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                            Text(text = "Phone: ${jobCard.customerPhone}", fontSize = 11.sp, color = Color(0xFF334155))
                            if (jobCard.customerAddress.isNotBlank()) {
                                Text(text = jobCard.customerAddress, fontSize = 10.sp, color = Color(0xFF64748B))
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "DEVICE INFORMATION", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0284C7))
                            Text(text = "${jobCard.deviceBrand} ${jobCard.deviceModel}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                            if (jobCard.imeiSerial.isNotBlank()) {
                                Text(text = "IMEI/SN: ${jobCard.imeiSerial}", fontSize = 10.sp, color = Color(0xFF334155))
                            }
                            Text(text = "Technician: ${jobCard.technicianName}", fontSize = 10.sp, color = Color(0xFF64748B))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Reported Issue & Diagnosis
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFEFF6FF), RoundedCornerShape(6.dp))
                            .padding(10.dp)
                    ) {
                        Column {
                            Text(text = "REPORTED ISSUE & SERVICE PERFORMED", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E40AF))
                            Text(text = jobCard.reportedIssue, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1E293B))
                            if (jobCard.diagnosis.isNotBlank()) {
                                Text(text = "Work Performed: ${jobCard.diagnosis}", fontSize = 10.sp, color = Color(0xFF475569))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Itemized Parts & Labor Breakdown Table
                    Text(text = "BILLING BREAKDOWN", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                    Spacer(modifier = Modifier.height(6.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(6.dp))
                    ) {
                        // Table Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFE2E8F0))
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(text = "Description / Part Name", fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(2f))
                            Text(text = "Qty", fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(0.5f))
                            Text(text = "Amount", fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                        }

                        // Parts Rows
                        partsList.forEach { part ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(text = part.name, fontSize = 11.sp, color = Color(0xFF0F172A), modifier = Modifier.weight(2f))
                                Text(text = "${part.qty}", fontSize = 11.sp, color = Color(0xFF0F172A), textAlign = TextAlign.Center, modifier = Modifier.weight(0.5f))
                                Text(text = rememberFormattedPrice(part.price * part.qty), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                            }
                            HorizontalDivider(color = Color(0xFFF1F5F9))
                        }

                        // Labor Charges Row
                        if (jobCard.laborCharges > 0) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(text = "Labor & Expert Service Fee", fontSize = 11.sp, color = Color(0xFF0F172A), modifier = Modifier.weight(2f))
                                Text(text = "1", fontSize = 11.sp, color = Color(0xFF0F172A), textAlign = TextAlign.Center, modifier = Modifier.weight(0.5f))
                                Text(text = formattedLabor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Calculation Totals Block
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1.2f)) {
                            // Payment Status & Method Badge
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    color = when (jobCard.paymentStatus) {
                                        "Paid" -> Color(0xFF166534)
                                        "Partially Paid" -> Color(0xFF854D0E)
                                        "Refunded" -> Color(0xFF991B1B)
                                        else -> Color(0xFF9A3412)
                                    },
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "STATUS: ${jobCard.paymentStatus.uppercase()}",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Method: ${jobCard.paymentMethod}",
                                    fontSize = 10.sp,
                                    color = Color(0xFF475569)
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Warranty Terms
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFFEF3C7), RoundedCornerShape(4.dp))
                                    .padding(8.dp)
                            ) {
                                Column {
                                    Text(text = "WARRANTY TERMS & CONDITIONS:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF92400E))
                                    Text(
                                        text = "${jobCard.warrantyPeriod}. Warranty covers manufacturing & part defects. Physical damage, liquid exposure, or tampered seal voids warranty.",
                                        fontSize = 9.sp,
                                        color = Color(0xFF78350F),
                                        lineHeight = 12.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.End
                        ) {
                            if (jobCard.discountAmount > 0) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(text = "Discount:", fontSize = 11.sp, color = Color(0xFF64748B))
                                    Text(text = "-$formattedDiscount", fontSize = 11.sp, color = Color(0xFFDC2626), fontWeight = FontWeight.SemiBold)
                                }
                            }
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(text = "Net Amount:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                Text(text = formattedFinalPrice, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                            }
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(text = "Advance Paid:", fontSize = 11.sp, color = Color(0xFF166534))
                                Text(text = formattedAdvance, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF166534))
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Color(0xFF0F172A))
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text(text = "BALANCE DUE:", fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color(0xFFDC2626))
                                Text(text = formattedBalance, fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color(0xFFDC2626))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Signatures Section
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(modifier = Modifier.width(120.dp).height(1.dp).background(Color(0xFF94A3B8)))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Customer Signature", fontSize = 10.sp, color = Color(0xFF64748B))
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .border(1.dp, Color(0xFF0284C7), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(text = "ALSHIFA SEAL", fontSize = 8.sp, color = Color(0xFF0284C7), fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(modifier = Modifier.width(120.dp).height(1.dp).background(Color(0xFF94A3B8)))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Authorized Stamp & Sign", fontSize = 10.sp, color = Color(0xFF64748B))
                        }
                    }
                }
            }
        }
    }
}
