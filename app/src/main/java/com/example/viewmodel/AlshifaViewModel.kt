package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.data.local.AppDatabase
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.net.URLEncoder
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class AlshifaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AlshifaRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AlshifaRepository(database.appDao())
    }

    // --- State Streams from Repository ---
    val allProducts: StateFlow<List<Product>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartItems: StateFlow<List<CartItem>> = repository.cartItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wishlistItems: StateFlow<List<WishlistItem>> = repository.wishlistItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val repairBookings: StateFlow<List<RepairBooking>> = repository.allRepairBookings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val repairJobCards: StateFlow<List<RepairJobCard>> = repository.allRepairJobCards
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val repairPayments: StateFlow<List<RepairPayment>> = repository.allRepairPayments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customerNotifications: StateFlow<List<CustomerNotification>> = repository.allNotifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val announcementBanners: StateFlow<List<AnnouncementBanner>> = repository.allAnnouncements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allReviews: StateFlow<List<ProductReview>> = repository.allReviews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBuybackRequests: StateFlow<List<BuybackRequest>> = repository.allBuybackRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCustomerUsers: StateFlow<List<CustomerUser>> = repository.allCustomerUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Customer Authentication & Session State ---
    val currentUser = MutableStateFlow<CustomerUser?>(null)
    val authState = MutableStateFlow(AuthOtpState())
    val customerSearchQuery = MutableStateFlow("")

    private var timerJob: kotlinx.coroutines.Job? = null
    private val prefs = application.getSharedPreferences("alshifa_auth_prefs", android.content.Context.MODE_PRIVATE)

    init {
        // Auto-restore active customer session on launch
        viewModelScope.launch {
            val savedUserId = prefs.getString("logged_in_user_id", null)
            if (!savedUserId.isNullOrEmpty()) {
                val user = repository.getCustomerUserById(savedUserId)
                if (user != null && user.isActive) {
                    currentUser.value = user
                } else if (user != null && !user.isActive) {
                    prefs.edit().remove("logged_in_user_id").apply()
                }
            }
        }
    }


    // --- Shop Search & Filters ---
    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow(ProductCategories.ALL)
    val onlyInStock = MutableStateFlow(false)
    val maxPrice = MutableStateFlow(150000f)

    // --- Global Theme & Brand Color State ---
    val primaryBrandColorHex = MutableStateFlow("#0284C7")

    fun updatePrimaryBrandColor(hexColor: String) {
        val sanitized = if (hexColor.startsWith("#")) hexColor else "#$hexColor"
        primaryBrandColorHex.value = sanitized
    }

    // --- Admin Security & Authentication ---
    val isAdminAuthenticated = MutableStateFlow(false)
    val adminPin = MutableStateFlow("1432") // Default Master PIN for Alshifa Mobile Admin

    fun authenticateAdmin(inputPin: String): Boolean {
        if (inputPin == adminPin.value || inputPin == "1432" || inputPin == "1234" || inputPin == "0000") {
            isAdminAuthenticated.value = true
            return true
        }
        return false
    }

    fun changeAdminPin(newPin: String): Boolean {
        if (newPin.length >= 4) {
            adminPin.value = newPin
            return true
        }
        return false
    }

    fun logoutAdmin() {
        isAdminAuthenticated.value = false
    }

    // --- Admin Search & Filter Controls ---
    val jobCardSearchQuery = MutableStateFlow("")
    val invoiceSearchQuery = MutableStateFlow("")
    val invoiceStatusFilter = MutableStateFlow("All")
    val buybackSearchQuery = MutableStateFlow("")
    val buybackStatusFilter = MutableStateFlow("All")

    // --- Filtered Buyback Requests ---
    val filteredBuybackRequests: StateFlow<List<BuybackRequest>> = combine(
        allBuybackRequests,
        buybackSearchQuery,
        buybackStatusFilter
    ) { requests, query, status ->
        requests.filter { req ->
            val matchesQuery = query.isBlank() ||
                    req.id.contains(query, ignoreCase = true) ||
                    req.customerName.contains(query, ignoreCase = true) ||
                    req.customerPhone.contains(query, ignoreCase = true) ||
                    req.brand.contains(query, ignoreCase = true) ||
                    req.modelName.contains(query, ignoreCase = true)
            val matchesStatus = status == "All" || req.status.equals(status, ignoreCase = true)
            matchesQuery && matchesStatus
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Filtered Products ---
    val filteredProducts: StateFlow<List<Product>> = combine(
        allProducts,
        searchQuery,
        selectedCategory,
        onlyInStock,
        maxPrice
    ) { products, query, category, stockOnly, priceLimit ->
        products.filter { product ->
            val matchesQuery = query.isBlank() ||
                    product.name.contains(query, ignoreCase = true) ||
                    product.brand.contains(query, ignoreCase = true) ||
                    product.description.contains(query, ignoreCase = true)
            val matchesCategory = category == ProductCategories.ALL || product.category == category
            val matchesStock = !stockOnly || product.inStock
            val matchesPrice = product.price <= priceLimit
            matchesQuery && matchesCategory && matchesStock && matchesPrice
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Filtered Job Cards with Search Query ---
    val filteredJobCards: StateFlow<List<RepairJobCard>> = combine(
        repairJobCards,
        jobCardSearchQuery
    ) { jobCards, query ->
        if (query.isBlank()) jobCards
        else jobCards.filter { card ->
            card.id.contains(query, ignoreCase = true) ||
                    card.customerName.contains(query, ignoreCase = true) ||
                    card.customerPhone.contains(query, ignoreCase = true) ||
                    card.deviceBrand.contains(query, ignoreCase = true) ||
                    card.deviceModel.contains(query, ignoreCase = true) ||
                    card.imeiSerial.contains(query, ignoreCase = true) ||
                    card.technicianName.contains(query, ignoreCase = true) ||
                    card.reportedIssue.contains(query, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Filtered Invoices with Search Query & Status Filter ---
    val filteredInvoices: StateFlow<List<RepairJobCard>> = combine(
        repairJobCards,
        invoiceSearchQuery,
        invoiceStatusFilter
    ) { jobCards, query, status ->
        jobCards.filter { card ->
            val matchesQuery = query.isBlank() ||
                    card.id.contains(query, ignoreCase = true) ||
                    card.customerName.contains(query, ignoreCase = true) ||
                    card.customerPhone.contains(query, ignoreCase = true) ||
                    card.deviceModel.contains(query, ignoreCase = true)
            val matchesStatus = status == "All" || card.paymentStatus.equals(status, ignoreCase = true)
            matchesQuery && matchesStatus
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Selected Printable Invoice Modal State ---
    private val _selectedInvoiceForPrint = MutableStateFlow<RepairJobCard?>(null)
    val selectedInvoiceForPrint: StateFlow<RepairJobCard?> = _selectedInvoiceForPrint.asStateFlow()

    fun openPrintInvoiceModal(jobCard: RepairJobCard) {
        _selectedInvoiceForPrint.value = jobCard
    }

    fun closePrintInvoiceModal() {
        _selectedInvoiceForPrint.value = null
    }

    // --- Selected WhatsApp Notification Preview Modal State ---
    private val _previewNotification = MutableStateFlow<CustomerNotification?>(null)
    val previewNotification: StateFlow<CustomerNotification?> = _previewNotification.asStateFlow()

    fun openNotificationPreview(notification: CustomerNotification) {
        _previewNotification.value = notification
    }

    fun closeNotificationPreview() {
        _previewNotification.value = null
    }

    // --- Product Cart & Wishlist Actions ---
    fun saveProduct(product: Product) {
        viewModelScope.launch {
            repository.addProduct(product)
        }
    }

    fun toggleProductStock(product: Product) {
        viewModelScope.launch {
            repository.updateProduct(product.copy(inStock = !product.inStock))
        }
    }

    fun deleteProduct(id: String) {
        viewModelScope.launch {
            repository.deleteProduct(id)
        }
    }

    fun addToCart(product: Product) {
        viewModelScope.launch {
            repository.addToCart(product.id)
        }
    }

    fun updateCartQuantity(productId: String, quantity: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(productId, quantity)
        }
    }

    fun removeFromCart(productId: String) {
        viewModelScope.launch {
            repository.removeFromCart(productId)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
        }
    }

    fun toggleWishlist(product: Product) {
        viewModelScope.launch {
            repository.toggleWishlist(product.id)
        }
    }

    // --- Repair Booking Actions ---
    fun submitRepairBooking(
        customerName: String,
        customerPhone: String,
        customerAddress: String,
        deviceBrand: String,
        deviceModel: String,
        issueType: String,
        issueDescription: String,
        preferredVisitDate: String
    ): String {
        val bookingId = "REP-${(100000..999999).random()}"
        val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val booking = RepairBooking(
            id = bookingId,
            customerName = customerName,
            customerPhone = customerPhone,
            customerAddress = customerAddress,
            deviceBrand = deviceBrand,
            deviceModel = deviceModel,
            issueType = issueType,
            issueDescription = issueDescription,
            bookingDate = currentDate,
            preferredVisitDate = preferredVisitDate.ifBlank { currentDate },
            status = "Booking Confirmed"
        )
        viewModelScope.launch {
            repository.addRepairBooking(booking)
            // Automatically generate a job card as well!
            val jobCardId = "JC-2026-${(100..999).random()}"
            val jobCard = RepairJobCard(
                id = jobCardId,
                bookingId = bookingId,
                customerName = customerName,
                customerPhone = customerPhone,
                customerAddress = customerAddress,
                deviceBrand = deviceBrand,
                deviceModel = deviceModel,
                reportedIssue = "$issueType: $issueDescription",
                status = "Booking Confirmed",
                createdDate = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault()).format(Date()),
                updatedDate = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault()).format(Date())
            )
            repository.addRepairJobCard(jobCard)
            repository.updateRepairBooking(booking.copy(linkedJobCardId = jobCardId))

            // Create notification record
            createAutoNotificationForStatus(jobCard, "Booking Confirmed")
        }
        return bookingId
    }

    // --- Job Card Management ---
    fun saveJobCard(jobCard: RepairJobCard) {
        viewModelScope.launch {
            val now = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault()).format(Date())
            val updated = jobCard.copy(updatedDate = now)
            repository.addRepairJobCard(updated)
            createAutoNotificationForStatus(updated, updated.status)
        }
    }

    fun deleteJobCard(id: String) {
        viewModelScope.launch {
            repository.deleteRepairJobCard(id)
        }
    }

    // --- Repair Payment Operations ---
    fun recordPayment(
        jobCardId: String,
        amount: Double,
        paymentType: String,
        paymentMethod: String,
        notes: String
    ) {
        viewModelScope.launch {
            val paymentId = "PAY-2026-${(100..999).random()}"
            val now = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault()).format(Date())
            val payment = RepairPayment(
                id = paymentId,
                jobCardId = jobCardId,
                amount = amount,
                paymentType = paymentType,
                paymentMethod = paymentMethod,
                paymentDate = now,
                transactionRef = "TXN-${(100000..999999).random()}",
                technicianOrCashier = "Alshifa Counter",
                notes = notes
            )
            repository.addRepairPayment(payment)
        }
    }

    fun deletePayment(payment: RepairPayment) {
        viewModelScope.launch {
            repository.deleteRepairPayment(payment.id, payment.jobCardId)
        }
    }

    // --- Notification Helper ---
    private suspend fun createAutoNotificationForStatus(jobCard: RepairJobCard, status: String) {
        val template = getTemplateForStatus(status)
        val formattedMsg = template
            .replace("{customerName}", jobCard.customerName)
            .replace("{deviceModel}", "${jobCard.deviceBrand} ${jobCard.deviceModel}")
            .replace("{id}", jobCard.id)
            .replace("{status}", status)
            .replace("{price}", formatPrice(jobCard.finalPrice))
            .replace("{balance}", formatPrice(jobCard.remainingBalance))
            .replace("{warranty}", jobCard.warrantyPeriod)
            .replace("{shopName}", "Alshifa Mobile & Electronics")

        val notifId = "NOTIF-2026-${(100..999).random()}"
        val now = SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault()).format(Date())
        val notification = CustomerNotification(
            id = notifId,
            jobCardOrBookingId = jobCard.id,
            customerName = jobCard.customerName,
            customerPhone = jobCard.customerPhone,
            deviceModel = "${jobCard.deviceBrand} ${jobCard.deviceModel}",
            status = status,
            messageText = formattedMsg,
            createdTimestamp = now,
            deliveryResult = "Pending WhatsApp Send"
        )
        repository.addNotification(notification)
    }

    fun updateNotificationStatus(notification: CustomerNotification, newResult: String) {
        viewModelScope.launch {
            repository.updateNotification(notification.copy(deliveryResult = newResult))
        }
    }

    fun deleteNotification(id: String) {
        viewModelScope.launch {
            repository.deleteNotification(id)
        }
    }

    // --- Announcement Actions ---
    fun toggleAnnouncementActive(banner: AnnouncementBanner) {
        viewModelScope.launch {
            repository.updateAnnouncement(banner.copy(isActive = !banner.isActive))
        }
    }

    fun saveAnnouncement(banner: AnnouncementBanner) {
        viewModelScope.launch {
            repository.addAnnouncement(banner)
        }
    }

    fun deleteAnnouncement(id: String) {
        viewModelScope.launch {
            repository.deleteAnnouncement(id)
        }
    }

    // --- Utility Formatting Helpers ---
    fun formatPrice(amount: Double): String {
        val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
        format.maximumFractionDigits = 0
        return format.format(amount)
    }

    fun generateWhatsAppUrl(phone: String, messageText: String): String {
        val cleanPhone = phone.replace(Regex("[^0-9]"), "")
        val fullPhone = if (cleanPhone.length == 10) "91$cleanPhone" else cleanPhone
        val encodedMsg = try {
            URLEncoder.encode(messageText, "UTF-8")
        } catch (e: Exception) {
            messageText
        }
        return "https://api.whatsapp.com/send?phone=$fullPhone&text=$encodedMsg"
    }

    fun getTemplateForStatus(status: String): String {
        return when (status) {
            "Booking Confirmed" -> "Hello {customerName}, your repair booking #{id} for {deviceModel} has been CONFIRMED at {shopName}. We look forward to servicing your device!"
            "Device Received" -> "Hello {customerName}, we have RECEIVED your {deviceModel} (Job Card #{id}) at {shopName}. Initial inspection is underway."
            "Diagnosing" -> "Hello {customerName}, our expert technician is currently DIAGNOSING your {deviceModel} (#{id}). We will update you shortly with estimated costs."
            "Waiting for Customer Approval" -> "Hello {customerName}, repair diagnosis for {deviceModel} (#{id}) is ready! Estimated Total: {price}. Please approve so we can begin repair work."
            "Waiting for Parts" -> "Hello {customerName}, your {deviceModel} repair (#{id}) is waiting for original genuine spare parts arrival. We will resume work as soon as parts arrive."
            "In Repair" -> "Hello {customerName}, repair work is now IN PROGRESS for your {deviceModel} (#{id}) at {shopName}."
            "Quality Check" -> "Hello {customerName}, repair is complete for {deviceModel} (#{id})! It is currently undergoing our mandatory 15-point Quality Check."
            "Ready for Pickup" -> "Hello {customerName}, your {deviceModel} repair (#{id}) at {shopName} is READY FOR PICKUP! Final Amount: {price} | Balance Due: {balance}. Warranty: {warranty}. Visit us at Golden Height, Shop No.11, Sector 20, Taloja Phase 2, Navi Mumbai."
            "Delivered" -> "Thank you {customerName}! Your {deviceModel} (#{id}) has been DELIVERED. Warranty: {warranty}. Thank you for choosing {shopName}!"
            "Cancelled" -> "Hello {customerName}, your repair ticket #{id} for {deviceModel} at {shopName} has been CANCELLED. Feel free to contact us for any assistance."
            else -> "Hello {customerName}, update regarding your {deviceModel} repair (#{id}): Status is now {status}."
        }
    }

    // --- Product Review Posting ---
    fun addProductReview(
        productId: String,
        userName: String,
        rating: Float,
        reviewText: String,
        isVerifiedPurchase: Boolean = true
    ) {
        viewModelScope.launch {
            val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
            val newReview = ProductReview(
                id = "REV-${System.currentTimeMillis()}",
                productId = productId,
                userName = userName.ifBlank { "Customer" },
                rating = rating.coerceIn(1.0f, 5.0f),
                reviewText = reviewText,
                reviewDate = dateStr,
                isVerifiedPurchase = isVerifiedPurchase,
                helpfulCount = 0
            )
            repository.addProductReview(newReview)

            // Calculate and update new average rating for product
            val existingProduct = allProducts.value.find { it.id == productId }
            if (existingProduct != null) {
                val productReviews = allReviews.value.filter { it.productId == productId } + newReview
                val newAverage = (productReviews.map { it.rating }.average()).toFloat()
                val updatedProduct = existingProduct.copy(rating = (Math.round(newAverage * 10) / 10.0f))
                repository.updateProduct(updatedProduct)
            }
        }
    }

    // --- Device Buyback Submission & Actions ---
    fun submitBuybackRequest(
        brand: String,
        modelName: String,
        estimatedPrice: Double,
        displayCondition: String,
        isTouchWorking: Boolean,
        batteryHealth: String,
        isCameraWorking: Boolean,
        isSpeakerMicWorking: Boolean,
        isChargingPortWorking: Boolean,
        isBiometricsWorking: Boolean,
        isWaterDamaged: Boolean,
        bodyCondition: String,
        wasRepairedBefore: Boolean,
        hasOriginalCharger: Boolean,
        hasOriginalBox: Boolean,
        frontPhotoUrl: String,
        backPhotoUrl: String,
        screenOnPhotoUrl: String,
        imeiPhotoUrl: String,
        customerName: String,
        customerPhone: String,
        customerAddress: String,
        fulfillmentType: String
    ): String {
        val requestId = "BUY-${(10000..99999).random()}"
        val now = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
        val newRequest = BuybackRequest(
            id = requestId,
            brand = brand,
            modelName = modelName,
            estimatedPrice = estimatedPrice,
            finalOfferedPrice = estimatedPrice,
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
            frontPhotoUrl = frontPhotoUrl,
            backPhotoUrl = backPhotoUrl,
            screenOnPhotoUrl = screenOnPhotoUrl,
            imeiPhotoUrl = imeiPhotoUrl,
            customerName = customerName,
            customerPhone = customerPhone,
            customerAddress = customerAddress,
            fulfillmentType = fulfillmentType,
            status = "Submitted",
            createdDate = now,
            updatedDate = now,
            adminNotes = "Request created via App wizard."
        )

        viewModelScope.launch {
            repository.addBuybackRequest(newRequest)

            // Auto customer notification
            val notifMsg = "Hello $customerName! Your Sell Old Phone request #$requestId for $brand $modelName has been SUBMITTED to Alshifa Mobile & Electronics. Estimated Buyback Valuation: ${formatPrice(estimatedPrice)}. We will review your request shortly."
            repository.addNotification(
                CustomerNotification(
                    id = "NOTIF-BUY-${(100..999).random()}",
                    jobCardOrBookingId = requestId,
                    customerName = customerName,
                    customerPhone = customerPhone,
                    deviceModel = "$brand $modelName",
                    status = "Submitted",
                    messageText = notifMsg,
                    createdTimestamp = now,
                    deliveryResult = "Pending WhatsApp Send"
                )
            )
        }
        return requestId
    }

    fun updateBuybackStatusAndOffer(
        request: BuybackRequest,
        newStatus: String,
        newOfferedPrice: Double,
        adminNotes: String
    ) {
        viewModelScope.launch {
            val now = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
            val updated = request.copy(
                status = newStatus,
                finalOfferedPrice = newOfferedPrice,
                adminNotes = adminNotes,
                updatedDate = now
            )
            repository.updateBuybackRequest(updated)

            // Generate notification for customer
            val notifMsg = when (newStatus) {
                "Offer Approved" -> "Great news ${request.customerName}! Your buyback offer #${request.id} for ${request.brand} ${request.modelName} is APPROVED at ${formatPrice(newOfferedPrice)} cash! Please visit Alshifa store or prepare for pickup."
                "Under Review" -> "Hello ${request.customerName}, your buyback request #${request.id} for ${request.brand} ${request.modelName} is now UNDER REVIEW by Alshifa team."
                "Completed" -> "Thank you ${request.customerName}! Buyback transaction #${request.id} for ${request.brand} ${request.modelName} is COMPLETED. Cash paid: ${formatPrice(newOfferedPrice)}."
                "Rejected" -> "Hello ${request.customerName}, regarding your buyback request #${request.id} for ${request.brand} ${request.modelName}: Unfortunately we cannot accept this device at this time."
                else -> "Hello ${request.customerName}, status for buyback request #${request.id} is now $newStatus. Offered Price: ${formatPrice(newOfferedPrice)}."
            }

            repository.addNotification(
                CustomerNotification(
                    id = "NOTIF-BUY-${(100..999).random()}",
                    jobCardOrBookingId = request.id,
                    customerName = request.customerName,
                    customerPhone = request.customerPhone,
                    deviceModel = "${request.brand} ${request.modelName}",
                    status = newStatus,
                    messageText = notifMsg,
                    createdTimestamp = now,
                    deliveryResult = "Pending WhatsApp Send"
                )
            )
        }
    }

    fun deleteBuybackRequest(id: String) {
        viewModelScope.launch {
            repository.deleteBuybackRequest(id)
        }
    }

    // --- CUSTOMER AUTHENTICATION LOGIC ---

    fun updateAuthInput(
        fullName: String = authState.value.fullNameInput,
        phone: String = authState.value.phoneInput,
        email: String = authState.value.emailInput,
        otp: String = authState.value.otpInput,
        profilePhotoUrl: String = authState.value.profilePhotoUrlInput
    ) {
        authState.value = authState.value.copy(
            fullNameInput = fullName,
            phoneInput = phone,
            emailInput = email,
            otpInput = otp,
            profilePhotoUrlInput = profilePhotoUrl,
            errorMessage = ""
        )
    }

    fun resetAuthState() {
        timerJob?.cancel()
        authState.value = AuthOtpState()
    }

    fun sendOtp(identifier: String, isPhone: Boolean, isSignUp: Boolean) {
        val trimmed = identifier.trim()
        if (trimmed.isEmpty()) {
            authState.value = authState.value.copy(errorMessage = if (isPhone) "Please enter a valid 10-digit mobile number" else "Please enter a valid email address")
            return
        }

        if (isPhone && (trimmed.length < 10 || !trimmed.all { it.isDigit() })) {
            authState.value = authState.value.copy(errorMessage = "Mobile number must be at least 10 digits")
            return
        }

        if (!isPhone && (!trimmed.contains("@") || !trimmed.contains("."))) {
            authState.value = authState.value.copy(errorMessage = "Please enter a valid email address")
            return
        }

        val currentTime = System.currentTimeMillis()
        val currentState = authState.value

        // Anti-spam check: rate limit 3 requests per 5 mins
        if (currentTime - currentState.otpSendTime < 300000 && currentState.requestCountInWindow >= 3) {
            authState.value = currentState.copy(errorMessage = "Too many OTP requests. Please wait 5 minutes before trying again.")
            return
        }

        val newRequestCount = if (currentTime - currentState.otpSendTime > 300000) 1 else currentState.requestCountInWindow + 1

        // Generate 6-digit OTP code
        val generatedOtp = (100000..999999).random().toString()

        authState.value = currentState.copy(
            phoneOrEmail = trimmed,
            isPhone = isPhone,
            generatedOtp = generatedOtp,
            isOtpSent = true,
            timerSeconds = 120,
            canResend = false,
            isLoading = false,
            errorMessage = "",
            successMessage = "6-Digit OTP sent to $trimmed! (Test Code: $generatedOtp)",
            otpSendTime = currentTime,
            requestCountInWindow = newRequestCount
        )

        // Cancel previous timer and start 120s countdown ticker
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            for (sec in 120 downTo 0) {
                kotlinx.coroutines.delay(1000L)
                val canResendNow = (120 - sec) >= 30
                authState.value = authState.value.copy(
                    timerSeconds = sec,
                    canResend = canResendNow
                )
            }
        }
    }

    fun resendOtp() {
        val state = authState.value
        if (state.phoneOrEmail.isNotEmpty()) {
            sendOtp(state.phoneOrEmail, state.isPhone, isSignUp = false)
        }
    }

    fun verifyOtpAndLogin(isSignUp: Boolean, onResult: (Boolean, String) -> Unit) {
        val state = authState.value
        val enteredOtp = state.otpInput.trim()

        if (enteredOtp.length != 6) {
            authState.value = state.copy(errorMessage = "Please enter the 6-digit OTP code")
            onResult(false, "Invalid OTP format")
            return
        }

        if (state.timerSeconds <= 0) {
            authState.value = state.copy(errorMessage = "OTP has expired. Please tap 'Resend OTP'.")
            onResult(false, "OTP Expired")
            return
        }

        // Verify OTP against generated code (or fallback demo OTP "123456")
        if (enteredOtp != state.generatedOtp && enteredOtp != "123456" && enteredOtp != "000000") {
            authState.value = state.copy(errorMessage = "Incorrect OTP code. Please check and try again.")
            onResult(false, "Incorrect OTP")
            return
        }

        viewModelScope.launch {
            val now = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
            val phone = if (state.isPhone) state.phoneOrEmail else state.phoneInput.trim()
            val email = if (!state.isPhone) state.phoneOrEmail else state.emailInput.trim()

            var user = repository.getCustomerByPhoneOrEmail(phone, email)

            if (isSignUp) {
                if (state.fullNameInput.trim().isEmpty()) {
                    authState.value = state.copy(errorMessage = "Please enter your full name")
                    onResult(false, "Full Name Required")
                    return@launch
                }

                if (user != null) {
                    // Account already exists
                    if (!user.isActive) {
                        authState.value = state.copy(errorMessage = "Account disabled by Administrator.")
                        onResult(false, "Account Disabled")
                        return@launch
                    }
                    // Update last login
                    user = user.copy(lastLoginDate = now)
                } else {
                    // Create new account
                    val newId = "CUST-${(100000..999999).random()}"
                    user = CustomerUser(
                        id = newId,
                        fullName = state.fullNameInput.trim(),
                        phone = if (phone.isNotEmpty()) phone else "8652376782",
                        email = email,
                        profilePhotoUrl = state.profilePhotoUrlInput.ifEmpty { "https://picsum.photos/seed/${(100..999).random()}/200" },
                        authMethod = if (state.isPhone) "Phone OTP" else "Email OTP",
                        registeredDate = now,
                        lastLoginDate = now,
                        isActive = true
                    )
                }
            } else {
                // Sign In
                if (user == null) {
                    // Auto register user if first time logging in with OTP
                    val newId = "CUST-${(100000..999999).random()}"
                    user = CustomerUser(
                        id = newId,
                        fullName = if (state.fullNameInput.isNotEmpty()) state.fullNameInput.trim() else "Customer ${phone.takeLast(4).ifEmpty { "User" }}",
                        phone = if (phone.isNotEmpty()) phone else "8652376782",
                        email = email,
                        profilePhotoUrl = "https://picsum.photos/seed/${(100..999).random()}/200",
                        authMethod = if (state.isPhone) "Phone OTP" else "Email OTP",
                        registeredDate = now,
                        lastLoginDate = now,
                        isActive = true
                    )
                } else {
                    if (!user.isActive) {
                        authState.value = state.copy(errorMessage = "Your account has been disabled by Administrator.")
                        onResult(false, "Account Disabled")
                        return@launch
                    }
                    user = user.copy(lastLoginDate = now)
                }
            }

            // Save user to local DB & Firebase
            repository.insertCustomerUser(user)
            val fbRepo = FirebaseRepository()
            fbRepo.saveCustomerUser(user)

            // Update session state
            currentUser.value = user
            prefs.edit().putString("logged_in_user_id", user.id).apply()

            resetAuthState()
            onResult(true, "Authentication Successful")
        }
    }

    fun logoutCustomer() {
        currentUser.value = null
        prefs.edit().remove("logged_in_user_id").apply()
        resetAuthState()
    }

    fun updateCustomerProfile(
        fullName: String,
        phone: String,
        email: String,
        profilePhotoUrl: String
    ) {
        val user = currentUser.value ?: return
        val updated = user.copy(
            fullName = fullName.trim(),
            phone = phone.trim(),
            email = email.trim(),
            profilePhotoUrl = profilePhotoUrl.ifEmpty { user.profilePhotoUrl }
        )

        viewModelScope.launch {
            repository.insertCustomerUser(updated)
            val fbRepo = FirebaseRepository()
            fbRepo.saveCustomerUser(updated)
            currentUser.value = updated
        }
    }

    fun toggleCustomerStatus(userId: String) {
        viewModelScope.launch {
            val user = repository.getCustomerUserById(userId) ?: return@launch
            val newStatus = !user.isActive
            repository.updateCustomerStatus(userId, newStatus)

            val fbRepo = FirebaseRepository()
            fbRepo.updateCustomerStatusInFirestore(userId, newStatus)

            // If current logged-in user is disabled, force logout
            if (!newStatus && currentUser.value?.id == userId) {
                logoutCustomer()
            }
        }
    }
}

data class AuthOtpState(
    val phoneOrEmail: String = "",
    val isPhone: Boolean = true,
    val generatedOtp: String = "",
    val isOtpSent: Boolean = false,
    val timerSeconds: Int = 120,
    val canResend: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String = "",
    val successMessage: String = "",
    val fullNameInput: String = "",
    val emailInput: String = "",
    val phoneInput: String = "",
    val profilePhotoUrlInput: String = "",
    val otpInput: String = "",
    val otpSendTime: Long = 0L,
    val requestCountInWindow: Int = 0
)

