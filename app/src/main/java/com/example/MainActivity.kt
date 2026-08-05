package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.TopAnnouncementBar
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AlshifaViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: AlshifaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val primaryColorHex by viewModel.primaryBrandColorHex.collectAsStateWithLifecycle()
            val primaryColor = remember(primaryColorHex) {
                try {
                    Color(android.graphics.Color.parseColor(primaryColorHex))
                } catch (e: Exception) {
                    Color(0xFF0284C7)
                }
            }

            MyApplicationTheme(primaryColor = primaryColor) {
                AlshifaApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun AlshifaApp(viewModel: AlshifaViewModel) {
    val context = LocalContext.current
    var currentTab by remember { mutableIntStateOf(0) }
    var trackingSearchId by remember { mutableStateOf("") }

    val announcements by viewModel.announcementBanners.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()

    val navItems = listOf(
        Triple("Shop", Icons.Default.Storefront, 0),
        Triple("Sell Phone", Icons.Default.Autorenew, 1),
        Triple("Repair", Icons.Default.Build, 2),
        Triple("Track", Icons.Default.ManageSearch, 3),
        Triple(if (currentUser != null) "Profile" else "Account", Icons.Default.AccountCircle, 4),
        Triple("Contact", Icons.Default.LocationOn, 5),
        Triple("Admin", Icons.Default.AdminPanelSettings, 6)
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAnnouncementBar(announcements = announcements)
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp,
                modifier = Modifier.navigationBarsPadding()
            ) {
                navItems.forEach { (label, icon, index) ->
                    val isSelected = currentTab == index
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentTab = index },
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFF64748B)
                            )
                        },
                        label = {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFF64748B)
                            )
                        }
                    )
                }
            }
        },
        floatingActionButton = {
            // Floating WhatsApp Quick Support FAB
            FloatingActionButton(
                onClick = {
                    val msg = "Hello Alshifa Mobile & Electronics! I have a query regarding products or mobile repair."
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(viewModel.generateWhatsAppUrl("8652376782", msg)))
                    context.startActivity(intent)
                },
                containerColor = Color(0xFF22C55E),
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Phone,
                    contentDescription = "WhatsApp Chat",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                0 -> ShopScreen(
                    viewModel = viewModel,
                    onNavigateToRepairBooking = { currentTab = 2 },
                    onNavigateToSellPhone = { currentTab = 1 }
                )
                1 -> BuyOldPhoneScreen(
                    viewModel = viewModel,
                    onNavigateBack = { currentTab = 0 }
                )
                2 -> RepairBookingScreen(
                    viewModel = viewModel,
                    onNavigateToTracking = { id ->
                        trackingSearchId = id
                        currentTab = 3
                    }
                )
                3 -> RepairTrackingScreen(
                    viewModel = viewModel,
                    initialSearchId = trackingSearchId
                )
                4 -> CustomerAuthScreen(
                    viewModel = viewModel,
                    onNavigateToHome = { currentTab = 0 }
                )
                5 -> ShopContactScreen(
                    viewModel = viewModel
                )
                6 -> AdminDashboardScreen(
                    viewModel = viewModel
                )
            }
        }
    }
}
