package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BuybackBrand
import com.example.data.BuybackModel
import com.example.data.BuybackRequest
import com.example.data.SeedData
import com.example.viewmodel.AlshifaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuyOldPhoneScreen(
    viewModel: AlshifaViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val buybackRequests by viewModel.allBuybackRequests.collectAsState()

    // Wizard Step state: 0 = Brand, 1 = Model, 2 = Questionnaire, 3 = Photos, 4 = Details & OTP, 5 = Status Tracking
    var currentStep by remember { mutableIntStateOf(0) }

    // Form inputs
    var selectedBrand by remember { mutableStateOf<BuybackBrand?>(null) }
    var selectedModel by remember { mutableStateOf<BuybackModel?>(null) }
    var customModelName by remember { mutableStateOf("") }
    var brandSearchQuery by remember { mutableStateOf("") }
    var modelSearchQuery by remember { mutableStateOf("") }

    // Device Condition Questionnaire
    var displayCondition by remember { mutableStateOf("Flawless") }
    var isTouchWorking by remember { mutableStateOf(true) }
    var batteryHealth by remember { mutableStateOf("Good (Above 85%)") }
    var isCameraWorking by remember { mutableStateOf(true) }
    var isSpeakerMicWorking by remember { mutableStateOf(true) }
    var isChargingPortWorking by remember { mutableStateOf(true) }
    var isBiometricsWorking by remember { mutableStateOf(true) }
    var isWaterDamaged by remember { mutableStateOf(false) }
    var bodyCondition by remember { mutableStateOf("Flawless") }
    var wasRepairedBefore by remember { mutableStateOf(false) }
    var hasOriginalCharger by remember { mutableStateOf(true) }
    var hasOriginalBox by remember { mutableStateOf(true) }

    // Uploaded Photo URLs / Simulated Placeholders
    var frontPhotoUrl by remember { mutableStateOf("") }
    var backPhotoUrl by remember { mutableStateOf("") }
    var screenOnPhotoUrl by remember { mutableStateOf("") }
    var imeiPhotoUrl by remember { mutableStateOf("") }

    // Customer Info & OTP
    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var customerAddress by remember { mutableStateOf("") }
    var fulfillmentType by remember { mutableStateOf("Visit Shop (Taloja Phase 2)") }

    // OTP Verification state
    var otpCodeInput by remember { mutableStateOf("") }
    var generatedOtp by remember { mutableStateOf("") }
    var isOtpSent by remember { mutableStateOf(false) }
    var isOtpVerified by remember { mutableStateOf(false) }

    // Tracking Request ID after submission
    var submittedRequestId by remember { mutableStateOf<String?>(null) }

    // Calculate real-time estimated buyback valuation
    val baseValue = selectedModel?.baseMarketValue ?: 20000.0
    val calculatedEstimate = remember(
        baseValue, displayCondition, isTouchWorking, batteryHealth, isCameraWorking,
        isSpeakerMicWorking, isChargingPortWorking, isBiometricsWorking, isWaterDamaged,
        bodyCondition, wasRepairedBefore, hasOriginalCharger, hasOriginalBox
    ) {
        SeedData.calculateBuybackValuation(
            baseValue = baseValue,
            displayCondition = displayCondition,
            isTouchWorking = isTouchWorking,
            batteryHealth = batteryHealth,
            isCameraWorking = isCameraWorking,
            isSpeakerMicWorking = isSpeakerMicWorking,
            isChargingPortWorking = isChargingPortWorking,
            isBiometricsWorking = isBiometricsWorking,
            isWaterDamaged = isWaterDamaged,
            bodyCondition = bodyCondition,
            wasRepairedBefore = wasRepairedBefore,
            hasOriginalCharger = hasOriginalCharger,
            hasOriginalBox = hasOriginalBox
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Sell Your Old Phone",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Instant Buyback Valuation • Alshifa Taloja",
                            fontSize = 11.sp,
                            color = Color(0xFF38BDF8)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (currentStep > 0 && currentStep < 5) {
                            currentStep -= 1
                        } else {
                            onNavigateBack()
                        }
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { currentStep = 5 }) {
                        BadgedBox(
                            badge = {
                                if (buybackRequests.isNotEmpty()) {
                                    Badge(containerColor = Color(0xFF38BDF8)) {
                                        Text(buybackRequests.size.toString(), color = Color(0xFF0F172A))
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.History, contentDescription = "My Buyback Requests", tint = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0F172A))
            )
        },
        bottomBar = {
            if (currentStep in 1..4) {
                Surface(
                    color = Color(0xFF0F172A),
                    tonalElevation = 8.dp,
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Estimated Price", fontSize = 11.sp, color = Color(0xFF94A3B8))
                            Text(
                                text = viewModel.formatPrice(calculatedEstimate),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF4ADE80)
                            )
                        }

                        Button(
                            onClick = {
                                when (currentStep) {
                                    1 -> {
                                        if (selectedModel != null || customModelName.isNotBlank()) {
                                            currentStep = 2
                                        } else {
                                            Toast.makeText(context, "Please select or enter a phone model", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                    2 -> currentStep = 3
                                    3 -> currentStep = 4
                                    4 -> {
                                        if (customerName.isBlank() || customerPhone.length < 10) {
                                            Toast.makeText(context, "Please enter your valid name and 10-digit phone number", Toast.LENGTH_SHORT).show()
                                        } else if (!isOtpVerified) {
                                            Toast.makeText(context, "Please complete OTP verification", Toast.LENGTH_SHORT).show()
                                        } else {
                                            // Submit Buyback Request
                                            val finalModel = selectedModel?.modelName ?: customModelName
                                            val reqId = viewModel.submitBuybackRequest(
                                                brand = selectedBrand?.brandName ?: "Other",
                                                modelName = finalModel,
                                                estimatedPrice = calculatedEstimate,
                                                displayCondition = displayCondition,
                                                isTouchWorking = isTouchWorking,
                                                batteryHealth = batteryHealth,
                                                isCameraWorking = isCameraWorking,
                                                isSpeakerMicWorking = isSpeakerMicWorking,
                                                isChargingPortWorking = isChargingPortWorking,
                                                isBiometricsWorking = isBiometricsWorking,
                                                isWaterDamaged = isWaterDamaged,
                                                bodyCondition = bodyCondition,
                                                wasRepairedBefore = wasRepairedBefore,
                                                hasOriginalCharger = hasOriginalCharger,
                                                hasOriginalBox = hasOriginalBox,
                                                frontPhotoUrl = frontPhotoUrl.ifBlank { selectedModel?.imageUrl ?: "" },
                                                backPhotoUrl = backPhotoUrl.ifBlank { selectedModel?.imageUrl ?: "" },
                                                screenOnPhotoUrl = screenOnPhotoUrl.ifBlank { selectedModel?.imageUrl ?: "" },
                                                imeiPhotoUrl = imeiPhotoUrl.ifBlank { selectedModel?.imageUrl ?: "" },
                                                customerName = customerName,
                                                customerPhone = customerPhone,
                                                customerAddress = customerAddress,
                                                fulfillmentType = fulfillmentType
                                            )
                                            submittedRequestId = reqId
                                            currentStep = 5
                                            Toast.makeText(context, "Buyback Request #$reqId Submitted Successfully!", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(46.dp)
                        ) {
                            Text(
                                text = when (currentStep) {
                                    1 -> "Next: Device Condition"
                                    2 -> "Next: Upload Photos"
                                    3 -> "Next: Customer Details"
                                    4 -> "Submit Request"
                                    else -> "Continue"
                                },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        },
        containerColor = Color(0xFF0F172A),
        modifier = modifier
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Stepper Indicator Row
            if (currentStep in 0..4) {
                WizardStepperRow(currentStep = currentStep)
            }

            AnimatedContent(
                targetState = currentStep,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "WizardStepTransition"
            ) { step ->
                when (step) {
                    0 -> StepSelectBrand(
                        brands = SeedData.buybackBrands,
                        searchQuery = brandSearchQuery,
                        onSearchChange = { brandSearchQuery = it },
                        onSelectBrand = { brand ->
                            selectedBrand = brand
                            currentStep = 1
                        }
                    )
                    1 -> StepSelectModel(
                        brand = selectedBrand ?: SeedData.buybackBrands[0],
                        selectedModel = selectedModel,
                        customModelName = customModelName,
                        searchQuery = modelSearchQuery,
                        onSearchChange = { modelSearchQuery = it },
                        onCustomModelChange = { customModelName = it },
                        onSelectModel = { model ->
                            selectedModel = model
                            customModelName = model.modelName
                        },
                        formatPrice = { viewModel.formatPrice(it) }
                    )
                    2 -> StepDeviceQuestionnaire(
                        displayCondition = displayCondition,
                        onDisplayConditionChange = { displayCondition = it },
                        isTouchWorking = isTouchWorking,
                        onTouchWorkingChange = { isTouchWorking = it },
                        batteryHealth = batteryHealth,
                        onBatteryHealthChange = { batteryHealth = it },
                        isCameraWorking = isCameraWorking,
                        onCameraWorkingChange = { isCameraWorking = it },
                        isSpeakerMicWorking = isSpeakerMicWorking,
                        onSpeakerMicWorkingChange = { isSpeakerMicWorking = it },
                        isChargingPortWorking = isChargingPortWorking,
                        onChargingPortWorkingChange = { isChargingPortWorking = it },
                        isBiometricsWorking = isBiometricsWorking,
                        onBiometricsWorkingChange = { isBiometricsWorking = it },
                        isWaterDamaged = isWaterDamaged,
                        onWaterDamagedChange = { isWaterDamaged = it },
                        bodyCondition = bodyCondition,
                        onBodyConditionChange = { bodyCondition = it },
                        wasRepairedBefore = wasRepairedBefore,
                        onRepairedBeforeChange = { wasRepairedBefore = it },
                        hasOriginalCharger = hasOriginalCharger,
                        onOriginalChargerChange = { hasOriginalCharger = it },
                        hasOriginalBox = hasOriginalBox,
                        onOriginalBoxChange = { hasOriginalBox = it }
                    )
                    3 -> StepPhotoUpload(
                        frontPhotoUrl = frontPhotoUrl,
                        backPhotoUrl = backPhotoUrl,
                        screenOnPhotoUrl = screenOnPhotoUrl,
                        imeiPhotoUrl = imeiPhotoUrl,
                        onFrontPhotoChange = { frontPhotoUrl = it },
                        onBackPhotoChange = { backPhotoUrl = it },
                        onScreenOnPhotoChange = { screenOnPhotoUrl = it },
                        onImeiPhotoChange = { imeiPhotoUrl = it }
                    )
                    4 -> StepCustomerDetailsAndOtp(
                        customerName = customerName,
                        onNameChange = { customerName = it },
                        customerPhone = customerPhone,
                        onPhoneChange = { customerPhone = it },
                        customerAddress = customerAddress,
                        onAddressChange = { customerAddress = it },
                        fulfillmentType = fulfillmentType,
                        onFulfillmentChange = { fulfillmentType = it },
                        otpCodeInput = otpCodeInput,
                        onOtpInputChange = { otpCodeInput = it },
                        generatedOtp = generatedOtp,
                        isOtpSent = isOtpSent,
                        isOtpVerified = isOtpVerified,
                        onSendOtp = {
                            if (customerPhone.length >= 10) {
                                val randomOtp = (1000..9999).random().toString()
                                generatedOtp = randomOtp
                                isOtpSent = true
                                Toast.makeText(context, "Verification OTP sent to $customerPhone: $randomOtp", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(context, "Enter a valid 10-digit mobile number", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onVerifyOtp = {
                            if (otpCodeInput == generatedOtp) {
                                isOtpVerified = true
                                Toast.makeText(context, "Mobile Number Verified!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Invalid OTP code. Please try again.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                    5 -> BuybackRequestsTracker(
                        requests = buybackRequests,
                        formatPrice = { viewModel.formatPrice(it) },
                        onContactWhatsApp = { req ->
                            val msg = "Hello Alshifa Mobile! I am inquiring about my Buyback Request #${req.id} for ${req.brand} ${req.modelName} (Status: ${req.status}, Value: ${viewModel.formatPrice(req.finalOfferedPrice)})."
                            val url = viewModel.generateWhatsAppUrl(req.customerPhone, msg)
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            try {
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "Opening WhatsApp...", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onNewRequestClick = {
                            currentStep = 0
                            selectedBrand = null
                            selectedModel = null
                            isOtpVerified = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun WizardStepperRow(currentStep: Int) {
    val stepTitles = listOf("Brand", "Model", "Condition", "Photos", "Details")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1E293B))
            .padding(vertical = 12.dp, horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        stepTitles.forEachIndexed { index, title ->
            val isActive = index == currentStep
            val isCompleted = index < currentStep

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isCompleted -> Color(0xFF4ADE80)
                                isActive -> Color(0xFF38BDF8)
                                else -> Color(0xFF334155)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF0F172A), modifier = Modifier.size(14.dp))
                    } else {
                        Text(
                            text = (index + 1).toString(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isActive) Color(0xFF0F172A) else Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                    color = if (isActive || isCompleted) Color.White else Color(0xFF94A3B8)
                )

                if (index < stepTitles.size - 1) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .width(12.dp)
                            .height(2.dp)
                            .background(if (isCompleted) Color(0xFF4ADE80) else Color(0xFF334155))
                    )
                }
            }
        }
    }
}

// --- Step 1: Select Brand ---
@Composable
fun StepSelectBrand(
    brands: List<BuybackBrand>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onSelectBrand: (BuybackBrand) -> Unit
) {
    val filteredBrands = remember(brands, searchQuery) {
        if (searchQuery.isBlank()) brands
        else brands.filter { it.brandName.contains(searchQuery, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Select Smartphone Brand", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text("Get instant valuation for top mobile brands in India", fontSize = 12.sp, color = Color(0xFF94A3B8))

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search brand (e.g. Apple, Samsung, Vivo)", color = Color(0xFF64748B)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF38BDF8)) },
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

        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filteredBrands) { brand ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectBrand(brand) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(brand.logoSymbol, fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(brand.brandName, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text("${brand.popularModels.size}+ Models", fontSize = 10.sp, color = Color(0xFF38BDF8))
                            }
                        }

                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color(0xFF64748B))
                    }
                }
            }
        }
    }
}

// --- Step 2: Select Model ---
@Composable
fun StepSelectModel(
    brand: BuybackBrand,
    selectedModel: BuybackModel?,
    customModelName: String,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onCustomModelChange: (String) -> Unit,
    onSelectModel: (BuybackModel) -> Unit,
    formatPrice: (Double) -> String
) {
    val filteredModels = remember(brand, searchQuery) {
        if (searchQuery.isBlank()) brand.popularModels
        else brand.popularModels.filter { it.modelName.contains(searchQuery, ignoreCase = true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(brand.logoSymbol, fontSize = 24.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Select ${brand.brandName} Phone Model", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Text("Choose from popular models or type custom model name", fontSize = 12.sp, color = Color(0xFF94A3B8))

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search model (e.g. iPhone 13, S23 Ultra)...", color = Color(0xFF64748B)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF38BDF8)) },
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

        // Custom Model Entry TextField if not in list
        OutlinedTextField(
            value = customModelName,
            onValueChange = onCustomModelChange,
            label = { Text("Selected / Custom Model Name", color = Color(0xFF38BDF8)) },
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

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filteredModels) { model ->
                val isSelected = selectedModel?.modelName == model.modelName
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectModel(model) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color(0xFF0284C7).copy(alpha = 0.25f) else Color(0xFF1E293B)
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isSelected) Color(0xFF38BDF8) else Color(0xFF334155)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF334155)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Smartphone, contentDescription = null, tint = Color(0xFF38BDF8))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(model.modelName, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text("Up to ${formatPrice(model.baseMarketValue)} buyback", fontSize = 11.sp, color = Color(0xFF4ADE80))
                            }
                        }

                        RadioButton(
                            selected = isSelected,
                            onClick = { onSelectModel(model) },
                            colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF38BDF8))
                        )
                    }
                }
            }
        }
    }
}

// --- Step 3: Device Condition Questionnaire ---
@Composable
fun StepDeviceQuestionnaire(
    displayCondition: String,
    onDisplayConditionChange: (String) -> Unit,
    isTouchWorking: Boolean,
    onTouchWorkingChange: (Boolean) -> Unit,
    batteryHealth: String,
    onBatteryHealthChange: (String) -> Unit,
    isCameraWorking: Boolean,
    onCameraWorkingChange: (Boolean) -> Unit,
    isSpeakerMicWorking: Boolean,
    onSpeakerMicWorkingChange: (Boolean) -> Unit,
    isChargingPortWorking: Boolean,
    onChargingPortWorkingChange: (Boolean) -> Unit,
    isBiometricsWorking: Boolean,
    onBiometricsWorkingChange: (Boolean) -> Unit,
    isWaterDamaged: Boolean,
    onWaterDamagedChange: (Boolean) -> Unit,
    bodyCondition: String,
    onBodyConditionChange: (String) -> Unit,
    wasRepairedBefore: Boolean,
    onRepairedBeforeChange: (Boolean) -> Unit,
    hasOriginalCharger: Boolean,
    onOriginalChargerChange: (Boolean) -> Unit,
    hasOriginalBox: Boolean,
    onOriginalBoxChange: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Device Condition & Diagnostics", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text("Answer honestly for accurate instant price calculation", fontSize = 12.sp, color = Color(0xFF94A3B8))

        Spacer(modifier = Modifier.height(16.dp))

        // 1. Display Condition
        QuestionnaireSectionHeader("1. Display & Screen State")
        val displayOptions = listOf("Flawless", "Minor Scratches", "Cracked Screen", "Display Lines / Discoloration")
        displayOptions.forEach { option ->
            QuestionChipChoice(
                label = option,
                isSelected = displayCondition == option,
                onSelect = { onDisplayConditionChange(option) }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2. Touch Screen Working
        QuestionnaireSectionHeader("2. Touch Screen Working?")
        YesNoToggleRow(
            isYes = isTouchWorking,
            onToggle = onTouchWorkingChange
        )

        Spacer(modifier = Modifier.height(14.dp))

        // 3. Battery Health
        QuestionnaireSectionHeader("3. Battery Health / Draining Status")
        val batteryOptions = listOf("Good (Above 85%)", "Low (70% - 84%)", "Bad (Below 70% / Draining Fast)")
        batteryOptions.forEach { option ->
            QuestionChipChoice(
                label = option,
                isSelected = batteryHealth == option,
                onSelect = { onBatteryHealthChange(option) }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 4. Hardware Functional Checks
        QuestionnaireSectionHeader("4. Hardware Functionalities")
        ToggleQuestionItem("Front & Rear Camera Working?", isCameraWorking, onCameraWorkingChange)
        ToggleQuestionItem("Speaker & Microphone Working?", isSpeakerMicWorking, onSpeakerMicWorkingChange)
        ToggleQuestionItem("Charging Port Working Properly?", isChargingPortWorking, onChargingPortWorkingChange)
        ToggleQuestionItem("Face ID / Fingerprint Working?", isBiometricsWorking, onBiometricsWorkingChange)
        ToggleQuestionItem("Ever Suffered Water / Liquid Damage?", isWaterDamaged, onWaterDamagedChange, isNegativeAlert = true)

        Spacer(modifier = Modifier.height(14.dp))

        // 5. Body & Casing Condition
        QuestionnaireSectionHeader("5. Body Casing & Back Panel")
        val bodyOptions = listOf("Flawless", "Minor Scratches", "Major Scratches / Dents")
        bodyOptions.forEach { option ->
            QuestionChipChoice(
                label = option,
                isSelected = bodyCondition == option,
                onSelect = { onBodyConditionChange(option) }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 6. Repair History
        QuestionnaireSectionHeader("6. Repair History")
        ToggleQuestionItem("Device Repaired Before?", wasRepairedBefore, onRepairedBeforeChange)

        Spacer(modifier = Modifier.height(14.dp))

        // 7. Original Accessories Available
        QuestionnaireSectionHeader("7. Original Accessories (+ Bonus Valuation)")
        ToggleQuestionItem("Original Fast Charger Included? (+₹800)", hasOriginalCharger, onOriginalChargerChange)
        ToggleQuestionItem("Original Brand Box Included? (+₹500)", hasOriginalBox, onOriginalBoxChange)

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun QuestionnaireSectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF38BDF8),
        modifier = Modifier.padding(vertical = 4.dp)
    )
}

@Composable
fun QuestionChipChoice(
    label: String,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Surface(
        onClick = onSelect,
        color = if (isSelected) Color(0xFF0284C7) else Color(0xFF1E293B),
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) Color(0xFF38BDF8) else Color(0xFF334155)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, fontSize = 13.sp, color = Color.White, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)
            if (isSelected) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun YesNoToggleRow(
    isYes: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Button(
            onClick = { onToggle(true) },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isYes) Color(0xFF0284C7) else Color(0xFF1E293B)
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text("Yes (Working)", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        Button(
            onClick = { onToggle(false) },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (!isYes) Color(0xFFEF4444) else Color(0xFF1E293B)
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text("No (Issue / Defect)", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ToggleQuestionItem(
    title: String,
    value: Boolean,
    onValueChange: (Boolean) -> Unit,
    isNegativeAlert: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 12.sp, color = Color.White, modifier = Modifier.weight(1f))
        Switch(
            checked = value,
            onCheckedChange = onValueChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = if (isNegativeAlert) Color(0xFFEF4444) else Color(0xFF0284C7)
            )
        )
    }
}

// --- Step 4: Photo Upload ---
@Composable
fun StepPhotoUpload(
    frontPhotoUrl: String,
    backPhotoUrl: String,
    screenOnPhotoUrl: String,
    imeiPhotoUrl: String,
    onFrontPhotoChange: (String) -> Unit,
    onBackPhotoChange: (String) -> Unit,
    onScreenOnPhotoChange: (String) -> Unit,
    onImeiPhotoChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Upload Device Photos", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text("Upload clear photos of your phone from 4 angles for fast offer approval", fontSize = 12.sp, color = Color(0xFF94A3B8))

        Spacer(modifier = Modifier.height(16.dp))

        PhotoUploadTile(
            title = "1. Front Side Photo",
            subtext = "Clean front display glass photo",
            photoUrl = frontPhotoUrl,
            onSimulateCapture = { onFrontPhotoChange("https://images.unsplash.com/photo-1510557880182-3d4d3cba35a5?w=500&auto=format&fit=crop") }
        )

        PhotoUploadTile(
            title = "2. Back Cover & Camera Lens",
            subtext = "Back panel and camera module view",
            photoUrl = backPhotoUrl,
            onSimulateCapture = { onBackPhotoChange("https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=500&auto=format&fit=crop") }
        )

        PhotoUploadTile(
            title = "3. Screen ON Display Photo",
            subtext = "Phone powered ON showing home wallpaper",
            photoUrl = screenOnPhotoUrl,
            onSimulateCapture = { onScreenOnPhotoChange("https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=500&auto=format&fit=crop") }
        )

        PhotoUploadTile(
            title = "4. IMEI / About Phone Screen",
            subtext = "Dial *#06# or open Settings -> About Phone",
            photoUrl = imeiPhotoUrl,
            onSimulateCapture = { onImeiPhotoChange("https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?w=500&auto=format&fit=crop") }
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun PhotoUploadTile(
    title: String,
    subtext: String,
    photoUrl: String,
    onSimulateCapture: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onSimulateCapture() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (photoUrl.isNotBlank()) Color(0xFF0284C7) else Color(0xFF334155)),
                    contentAlignment = Alignment.Center
                ) {
                    if (photoUrl.isNotBlank()) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                    } else {
                        Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = Color(0xFF38BDF8))
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(subtext, fontSize = 11.sp, color = Color(0xFF94A3B8))
                    if (photoUrl.isNotBlank()) {
                        Text("Photo Attached ✓", fontSize = 10.sp, color = Color(0xFF4ADE80), fontWeight = FontWeight.Bold)
                    }
                }
            }

            OutlinedButton(
                onClick = onSimulateCapture,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF38BDF8))
            ) {
                Text(if (photoUrl.isNotBlank()) "Retake" else "Upload", fontSize = 11.sp)
            }
        }
    }
}

// --- Step 5: Customer Details & OTP ---
@Composable
fun StepCustomerDetailsAndOtp(
    customerName: String,
    onNameChange: (String) -> Unit,
    customerPhone: String,
    onPhoneChange: (String) -> Unit,
    customerAddress: String,
    onAddressChange: (String) -> Unit,
    fulfillmentType: String,
    onFulfillmentChange: (String) -> Unit,
    otpCodeInput: String,
    onOtpInputChange: (String) -> Unit,
    generatedOtp: String,
    isOtpSent: Boolean,
    isOtpVerified: Boolean,
    onSendOtp: () -> Unit,
    onVerifyOtp: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Customer Information", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text("Enter contact info for doorstep pickup or store appointment", fontSize = 12.sp, color = Color(0xFF94A3B8))

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = customerName,
            onValueChange = onNameChange,
            label = { Text("Full Name", color = Color(0xFF38BDF8)) },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF38BDF8)) },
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

        // Phone Number & OTP Verification Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = customerPhone,
                onValueChange = onPhoneChange,
                label = { Text("10-Digit Mobile No.", color = Color(0xFF38BDF8)) },
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = Color(0xFF38BDF8)) },
                shape = RoundedCornerShape(12.dp),
                enabled = !isOtpVerified,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF0284C7),
                    unfocusedBorderColor = Color(0xFF334155),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color(0xFF1E293B),
                    unfocusedContainerColor = Color(0xFF1E293B)
                ),
                modifier = Modifier.weight(1f)
            )

            if (!isOtpVerified) {
                Button(
                    onClick = onSendOtp,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                    modifier = Modifier.height(56.dp)
                ) {
                    Text(if (isOtpSent) "Resend" else "Get OTP", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Surface(
                    color = Color(0xFF166534),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Verified", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (isOtpSent && !isOtpVerified) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = otpCodeInput,
                    onValueChange = onOtpInputChange,
                    label = { Text("Enter 4-Digit OTP Code", color = Color(0xFF4ADE80)) },
                    placeholder = { Text("e.g. $generatedOtp", color = Color(0xFF64748B)) },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF4ADE80),
                        unfocusedBorderColor = Color(0xFF334155),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color(0xFF1E293B),
                        unfocusedContainerColor = Color(0xFF1E293B)
                    ),
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = onVerifyOtp,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                    modifier = Modifier.height(56.dp)
                ) {
                    Text("Verify OTP", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = customerAddress,
            onValueChange = onAddressChange,
            label = { Text("Pickup Address / Landmark in Taloja / Navi Mumbai", color = Color(0xFF38BDF8)) },
            leadingIcon = { Icon(Icons.Default.Home, contentDescription = null, tint = Color(0xFF38BDF8)) },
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

        Spacer(modifier = Modifier.height(16.dp))

        QuestionnaireSectionHeader("Fulfillment Preference")

        val options = listOf("Visit Shop (Taloja Phase 2)", "Doorstep Pickup Service")
        options.forEach { opt ->
            QuestionChipChoice(
                label = opt,
                isSelected = fulfillmentType == opt,
                onSelect = { onFulfillmentChange(opt) }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// --- Step 6: Buyback Request Tracking ---
@Composable
fun BuybackRequestsTracker(
    requests: List<BuybackRequest>,
    formatPrice: (Double) -> String,
    onContactWhatsApp: (BuybackRequest) -> Unit,
    onNewRequestClick: () -> Unit
) {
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
            Column {
                Text("My Buyback Requests", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("${requests.size} Requests Submitted", fontSize = 12.sp, color = Color(0xFF94A3B8))
            }

            Button(
                onClick = onNewRequestClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Sell Another Phone", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (requests.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("No buyback requests submitted yet", color = Color(0xFF64748B))
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(requests, key = { it.id }) { req ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        color = Color(0xFF0284C7),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = req.id,
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(req.createdDate, fontSize = 11.sp, color = Color(0xFF94A3B8))
                                }

                                Surface(
                                    color = when (req.status) {
                                        "Offer Approved" -> Color(0xFF166534)
                                        "Completed" -> Color(0xFF0369A1)
                                        "Rejected" -> Color(0xFF991B1B)
                                        else -> Color(0xFF854D0E)
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = req.status.uppercase(),
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "${req.brand} ${req.modelName}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )

                            Text(
                                text = "Display: ${req.displayCondition} • Body: ${req.bodyCondition}",
                                fontSize = 11.sp,
                                color = Color(0xFFCBD5E1)
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Estimated Offer", fontSize = 10.sp, color = Color(0xFF94A3B8))
                                    Text(
                                        text = formatPrice(req.finalOfferedPrice),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF4ADE80)
                                    )
                                }

                                OutlinedButton(
                                    onClick = { onContactWhatsApp(req) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF22C55E))
                                ) {
                                    Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("WhatsApp Shop", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
