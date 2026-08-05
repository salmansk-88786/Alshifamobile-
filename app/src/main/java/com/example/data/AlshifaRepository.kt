package com.example.data

import com.example.data.local.AppDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AlshifaRepository(private val dao: AppDao) {

    val allProducts: Flow<List<Product>> = dao.getAllProducts()
    val cartItems: Flow<List<CartItem>> = dao.getCartItems()
    val wishlistItems: Flow<List<WishlistItem>> = dao.getWishlistItems()
    val allRepairBookings: Flow<List<RepairBooking>> = dao.getAllRepairBookings()
    val allRepairJobCards: Flow<List<RepairJobCard>> = dao.getAllRepairJobCards()
    val allRepairPayments: Flow<List<RepairPayment>> = dao.getAllRepairPayments()
    val allNotifications: Flow<List<CustomerNotification>> = dao.getAllNotifications()
    val allAnnouncements: Flow<List<AnnouncementBanner>> = dao.getAllAnnouncements()
    val allReviews: Flow<List<ProductReview>> = dao.getAllReviews()
    val allBuybackRequests: Flow<List<BuybackRequest>> = dao.getAllBuybackRequests()
    val allCustomerUsers: Flow<List<CustomerUser>> = dao.getAllCustomerUsers()

    init {
        CoroutineScope(Dispatchers.IO).launch {
            checkAndSeedDatabase()
        }
    }

    private suspend fun checkAndSeedDatabase() {
        val currentProducts = dao.getAllProducts().first()
        if (currentProducts.isEmpty()) {
            dao.insertProducts(SeedData.initialProducts)
        }

        val currentJobCards = dao.getAllRepairJobCards().first()
        if (currentJobCards.isEmpty()) {
            dao.insertRepairJobCards(SeedData.initialJobCards)
        }

        val currentBookings = dao.getAllRepairBookings().first()
        if (currentBookings.isEmpty()) {
            dao.insertRepairBookings(SeedData.initialBookings)
        }

        val currentPayments = dao.getAllRepairPayments().first()
        if (currentPayments.isEmpty()) {
            dao.insertRepairPayments(SeedData.initialPayments)
        }

        val currentNotifs = dao.getAllNotifications().first()
        if (currentNotifs.isEmpty()) {
            dao.insertNotifications(SeedData.initialNotifications)
        }

        val currentAnnouncements = dao.getAllAnnouncements().first()
        if (currentAnnouncements.isEmpty()) {
            dao.insertAnnouncements(SeedData.initialAnnouncements)
        }

        val currentReviews = dao.getAllReviews().first()
        if (currentReviews.isEmpty()) {
            dao.insertReviews(SeedData.initialReviews)
        }

        val currentBuyback = dao.getAllBuybackRequests().first()
        if (currentBuyback.isEmpty()) {
            dao.insertBuybackRequests(SeedData.initialBuybackRequests)
        }
    }

    // --- Buyback Request Operations ---
    suspend fun addBuybackRequest(request: BuybackRequest) = dao.insertBuybackRequest(request)
    suspend fun updateBuybackRequest(request: BuybackRequest) = dao.insertBuybackRequest(request)
    suspend fun deleteBuybackRequest(id: String) = dao.deleteBuybackRequest(id)

    // --- Product Review Operations ---
    fun getReviewsForProduct(productId: String): Flow<List<ProductReview>> = dao.getReviewsForProduct(productId)
    suspend fun addProductReview(review: ProductReview) = dao.insertReview(review)
    suspend fun deleteProductReview(id: String) = dao.deleteReview(id)


    // --- Product Operations ---
    suspend fun addProduct(product: Product) = dao.insertProduct(product)
    suspend fun updateProduct(product: Product) = dao.insertProduct(product)
    suspend fun deleteProduct(id: String) = dao.deleteProductById(id)

    // --- Cart Operations ---
    suspend fun addToCart(productId: String) {
        val existing = cartItems.first().find { it.productId == productId }
        if (existing != null) {
            dao.insertCartItem(CartItem(productId, existing.quantity + 1))
        } else {
            dao.insertCartItem(CartItem(productId, 1))
        }
    }

    suspend fun updateCartQuantity(productId: String, quantity: Int) {
        if (quantity <= 0) {
            dao.deleteCartItem(productId)
        } else {
            dao.insertCartItem(CartItem(productId, quantity))
        }
    }

    suspend fun removeFromCart(productId: String) = dao.deleteCartItem(productId)
    suspend fun clearCart() = dao.clearCart()

    // --- Wishlist Operations ---
    suspend fun toggleWishlist(productId: String) {
        val existing = wishlistItems.first().find { it.productId == productId }
        if (existing != null) {
            dao.deleteWishlistItem(productId)
        } else {
            dao.insertWishlist(WishlistItem(productId))
        }
    }

    // --- Repair Bookings ---
    suspend fun addRepairBooking(booking: RepairBooking) = dao.insertRepairBooking(booking)
    suspend fun updateRepairBooking(booking: RepairBooking) = dao.insertRepairBooking(booking)
    suspend fun deleteRepairBooking(id: String) = dao.deleteRepairBooking(id)

    // --- Repair Job Cards ---
    suspend fun addRepairJobCard(jobCard: RepairJobCard) = dao.insertRepairJobCard(jobCard)
    suspend fun updateRepairJobCard(jobCard: RepairJobCard) = dao.insertRepairJobCard(jobCard)
    suspend fun deleteRepairJobCard(id: String) = dao.deleteRepairJobCard(id)

    // --- Repair Payments ---
    suspend fun addRepairPayment(payment: RepairPayment) {
        dao.insertRepairPayment(payment)
        recalculateJobCardBalance(payment.jobCardId)
    }

    suspend fun updateRepairPayment(payment: RepairPayment) {
        dao.insertRepairPayment(payment)
        recalculateJobCardBalance(payment.jobCardId)
    }

    suspend fun deleteRepairPayment(id: String, jobCardId: String) {
        dao.deleteRepairPayment(id)
        recalculateJobCardBalance(jobCardId)
    }

    private suspend fun recalculateJobCardBalance(jobCardId: String) {
        val allJobCards = dao.getAllRepairJobCards().first()
        val jobCard = allJobCards.find { it.id == jobCardId } ?: return

        val payments = dao.getAllRepairPayments().first().filter { it.jobCardId == jobCardId }

        var totalAdvance = 0.0
        var totalPaymentsAndTokens = 0.0
        var totalRefunds = 0.0

        for (pay in payments) {
            if (pay.paymentType == "Refund") {
                totalRefunds += pay.amount
            } else {
                if (pay.paymentType == "Advance Token") {
                    totalAdvance += pay.amount
                }
                totalPaymentsAndTokens += pay.amount
            }
        }

        val netPayments = totalPaymentsAndTokens - totalRefunds
        val totalDue = jobCard.finalPrice + jobCard.additionalCharges - jobCard.discountAmount
        val remaining = (totalDue - netPayments).coerceAtLeast(0.0)

        val paymentStatus = when {
            totalRefunds > 0 && netPayments <= 0 -> "Refunded"
            remaining <= 0.0 && totalDue > 0 -> "Paid"
            netPayments > 0.0 -> "Partially Paid"
            else -> "Unpaid"
        }

        val updatedJobCard = jobCard.copy(
            advancePayment = totalAdvance,
            remainingBalance = remaining,
            paymentStatus = paymentStatus
        )
        dao.insertRepairJobCard(updatedJobCard)
    }

    // --- Notifications ---
    suspend fun addNotification(notification: CustomerNotification) = dao.insertNotification(notification)
    suspend fun updateNotification(notification: CustomerNotification) = dao.insertNotification(notification)
    suspend fun deleteNotification(id: String) = dao.deleteNotification(id)

    // --- Announcements ---
    suspend fun addAnnouncement(banner: AnnouncementBanner) = dao.insertAnnouncement(banner)
    suspend fun updateAnnouncement(banner: AnnouncementBanner) = dao.insertAnnouncement(banner)
    suspend fun deleteAnnouncement(id: String) = dao.deleteAnnouncement(id)

    // --- Customer Accounts ---
    suspend fun insertCustomerUser(user: CustomerUser) = dao.insertCustomerUser(user)
    suspend fun getCustomerUserById(id: String): CustomerUser? = dao.getCustomerUserById(id)
    suspend fun getCustomerByPhoneOrEmail(phone: String, email: String): CustomerUser? = dao.getCustomerByPhoneOrEmail(phone, email)
    suspend fun updateCustomerStatus(id: String, isActive: Boolean) = dao.updateCustomerStatus(id, isActive)
    suspend fun deleteCustomerUser(id: String) = dao.deleteCustomerUser(id)
}
