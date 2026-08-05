package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StoreLocatorCard(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val shopAddress = "Golden Height, Shop No. 11, Sector 20, Plot No. 1, Taloja Phase 2, Navi Mumbai – 410208"
    val mapQueryUrl = "https://www.google.com/maps/search/?api=1&query=Golden+Height+Shop+11+Sector+20+Taloja+Phase+2+Navi+Mumbai"
    val geoIntentUri = "geo:19.0682,73.1026?q=Alshifa+Mobile+Golden+Height+Taloja+Phase+2+Navi+Mumbai"

    fun openGoogleMapsDirections() {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(geoIntentUri)).apply {
                setPackage("com.google.android.apps.maps")
            }
            if (intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent)
            } else {
                val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(mapQueryUrl))
                context.startActivity(browserIntent)
            }
        } catch (e: Exception) {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(mapQueryUrl))
            context.startActivity(browserIntent)
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = Color(0xFF0284C7),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Place,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "STORE LOCATOR",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Find Alshifa Mobile & Electronics",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF0F172A)
                        )
                    }
                }

                Surface(
                    color = Color(0xFFDCFCE7),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(Color(0xFF166534), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "OPEN NOW",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF166534)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Map-Like Stylized Canvas Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFE2E8F0))
                    .clickable { openGoogleMapsDirections() }
            ) {
                // Map Background Graphic Canvas
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height

                    // Background map terrain fill
                    drawRect(color = Color(0xFFE2E8F0))

                    // Green park area
                    val parkPath = Path().apply {
                        moveTo(width * 0.6f, 0f)
                        lineTo(width, 0f)
                        lineTo(width, height * 0.45f)
                        lineTo(width * 0.75f, height * 0.35f)
                        close()
                    }
                    drawPath(parkPath, color = Color(0xFFDCFCE7))

                    // Water body stream
                    val waterPath = Path().apply {
                        moveTo(0f, height * 0.85f)
                        quadraticTo(width * 0.3f, height * 0.7f, width * 0.5f, height * 0.9f)
                        quadraticTo(width * 0.7f, height * 1.05f, width, height * 0.8f)
                        lineTo(width, height)
                        lineTo(0f, height)
                        close()
                    }
                    drawPath(waterPath, color = Color(0xFFBAE6FD))

                    // Road lines (Primary highways & avenues)
                    val mainRoad1 = Path().apply {
                        moveTo(0f, height * 0.45f)
                        lineTo(width, height * 0.45f)
                    }
                    drawPath(mainRoad1, color = Color.White, style = Stroke(width = 24.dp.toPx()))
                    drawPath(mainRoad1, color = Color(0xFFCBD5E1), style = Stroke(width = 2.dp.toPx()))

                    val mainRoad2 = Path().apply {
                        moveTo(width * 0.45f, 0f)
                        lineTo(width * 0.45f, height)
                    }
                    drawPath(mainRoad2, color = Color.White, style = Stroke(width = 20.dp.toPx()))
                    drawPath(mainRoad2, color = Color(0xFFCBD5E1), style = Stroke(width = 2.dp.toPx()))

                    // Secondary streets
                    val secRoad1 = Path().apply {
                        moveTo(width * 0.2f, 0f)
                        lineTo(width * 0.2f, height * 0.45f)
                    }
                    drawPath(secRoad1, color = Color.White, style = Stroke(width = 10.dp.toPx()))

                    val secRoad2 = Path().apply {
                        moveTo(width * 0.45f, height * 0.25f)
                        lineTo(width, height * 0.25f)
                    }
                    drawPath(secRoad2, color = Color.White, style = Stroke(width = 10.dp.toPx()))

                    // Taloja Metro line visual indicator
                    val metroLine = Path().apply {
                        moveTo(0f, height * 0.15f)
                        lineTo(width, height * 0.65f)
                    }
                    drawPath(metroLine, color = Color(0xFF0284C7).copy(alpha = 0.5f), style = Stroke(width = 4.dp.toPx()))
                }

                // Map Pin Ripple Target Overlay
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(bottom = 12.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            color = Color(0xFF0F172A),
                            shape = RoundedCornerShape(8.dp),
                            shadowElevation = 4.dp
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Storefront,
                                    contentDescription = null,
                                    tint = Color(0xFF38BDF8),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Alshifa Mobile Shop",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        // Red Pin Marker
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Map Pin",
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                // Map Overlay Banner: Click to Expand
                Surface(
                    color = Color.Black.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(topStart = 10.dp, bottomEnd = 14.dp),
                    modifier = Modifier.align(Alignment.BottomEnd)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Map,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Interactive Map View",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Address Details
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(20.dp)
                        .padding(top = 2.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Golden Height, Shop No.11, Sector 20, Plot No.1",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = "Taloja Phase 2, Navi Mumbai, Maharashtra – 410208",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "📍 Landmark: Near Sector 20 Metro Station, Opp. Gate No.1",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF0369A1)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons Row: Get Directions & Copy Address
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Main Get Directions Button
                Button(
                    onClick = { openGoogleMapsDirections() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(46.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Navigation,
                        contentDescription = "Get Directions",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Get Directions",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Copy Address Button
                OutlinedButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(shopAddress))
                        Toast.makeText(context, "Address copied to clipboard!", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Copy Address",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
