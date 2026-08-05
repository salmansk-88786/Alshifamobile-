package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// --- Category Enum / Constants ---
object ProductCategories {
    val ALL = "All Categories"
    val MOBILE_PHONES = "Mobile Phones"
    val MOBILE_ACCESSORIES = "Mobile Accessories"
    val CHARGERS = "Chargers"
    val EARPHONES = "Earphones"
    val BLUETOOTH_SPEAKERS = "Bluetooth Speakers"
    val SMART_WATCHES = "Smart Watches"
    val TEMPERED_GLASS = "Tempered Glass"
    val MOBILE_COVERS = "Mobile Covers"

    val list = listOf(
        ALL,
        MOBILE_PHONES,
        MOBILE_ACCESSORIES,
        CHARGERS,
        EARPHONES,
        BLUETOOTH_SPEAKERS,
        SMART_WATCHES,
        TEMPERED_GLASS,
        MOBILE_COVERS
    )
}

// --- Product Entity ---
@Entity(tableName = "products")
data class Product(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val brand: String,
    val price: Double,
    val originalPrice: Double,
    val discountPercent: Int,
    val inStock: Boolean,
    val stockCount: Int,
    val description: String,
    val imageUrl: String,
    val rating: Float = 4.5f,
    val isFeatured: Boolean = false
)

// --- Cart Item Entity ---
@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey val productId: String,
    val quantity: Int = 1
)

// --- Wishlist Item Entity ---
@Entity(tableName = "wishlist_items")
data class WishlistItem(
    @PrimaryKey val productId: String
)

// --- Repair Booking Entity ---
@Entity(tableName = "repair_bookings")
data class RepairBooking(
    @PrimaryKey val id: String, // e.g., REP-849201
    val customerName: String,
    val customerPhone: String,
    val customerAddress: String,
    val deviceBrand: String,
    val deviceModel: String,
    val issueType: String,
    val issueDescription: String,
    val bookingDate: String,
    val preferredVisitDate: String,
    val status: String, // Booking Confirmed, Device Received, Diagnosing, In Repair, Ready for Pickup, Delivered, Cancelled
    val linkedJobCardId: String? = null
)

// --- Repair Job Card Entity ---
@Entity(tableName = "repair_job_cards")
data class RepairJobCard(
    @PrimaryKey val id: String, // e.g., JC-2026-101
    val bookingId: String? = null,
    val customerName: String,
    val customerPhone: String,
    val customerAddress: String,
    val deviceBrand: String,
    val deviceModel: String,
    val imeiSerial: String = "",
    val reportedIssue: String,
    val diagnosis: String = "",
    val technicianName: String = "Alshifa Master Tech",
    val status: String, // Booking Confirmed, Device Received, Diagnosing, Waiting for Customer Approval, Waiting for Parts, In Repair, Quality Check, Ready for Pickup, Delivered, Cancelled
    val estimatedPrice: Double = 0.0,
    val finalPrice: Double = 0.0,
    val discountAmount: Double = 0.0,
    val advancePayment: Double = 0.0,
    val additionalCharges: Double = 0.0,
    val remainingBalance: Double = 0.0,
    val paymentStatus: String = "Unpaid", // Unpaid, Partially Paid, Paid, Refunded
    val paymentMethod: String = "Cash", // Cash, UPI, Card, Bank Transfer, Other
    val warrantyPeriod: String = "30 Days Shop Warranty",
    val partsUsedJson: String = "[]", // e.g. [{"name":"Original OLED Display","qty":1,"price":3200}]
    val laborCharges: Double = 0.0,
    val createdDate: String,
    val updatedDate: String
)

// --- Part Item Model for JSON Parsing ---
data class PartItem(
    val name: String,
    val qty: Int,
    val price: Double
)

// --- Repair Payment Ledger Entity ---
@Entity(tableName = "repair_payments")
data class RepairPayment(
    @PrimaryKey val id: String, // e.g. PAY-2026-001
    val jobCardId: String,
    val amount: Double,
    val paymentType: String, // Advance Token, Part Payment, Final Settlement, Additional Charge, Refund
    val paymentMethod: String, // UPI / GPay / PhonePe, Cash Counter, Credit/Debit Card, Bank Transfer, Other
    val paymentDate: String,
    val transactionRef: String = "",
    val technicianOrCashier: String = "Alshifa Counter",
    val notes: String = ""
)

// --- Customer Repair Notification Entity ---
@Entity(tableName = "customer_notifications")
data class CustomerNotification(
    @PrimaryKey val id: String, // NOTIF-2026-001
    val jobCardOrBookingId: String,
    val customerName: String,
    val customerPhone: String,
    val deviceModel: String,
    val status: String,
    val messageText: String,
    val createdTimestamp: String,
    val deliveryResult: String = "Pending WhatsApp Send", // Pending WhatsApp Send, Sent via WhatsApp
    val autoEnabled: Boolean = true
)

// --- Announcement Banner Entity ---
@Entity(tableName = "announcement_banners")
data class AnnouncementBanner(
    @PrimaryKey val id: String,
    val text: String,
    val backgroundColorHex: String = "#1E293B",
    val textColorHex: String = "#38BDF8",
    val isActive: Boolean = true
)

// --- Notification Templates Settings ---
data class NotificationTemplate(
    val statusEvent: String,
    val templateText: String
)

// --- Product Review Entity ---
@Entity(tableName = "product_reviews")
data class ProductReview(
    @PrimaryKey val id: String, // e.g. REV-1001
    val productId: String,
    val userName: String,
    val rating: Float, // 1.0 to 5.0
    val reviewText: String,
    val reviewDate: String, // e.g. "28 Jul 2026"
    val isVerifiedPurchase: Boolean = true,
    val helpfulCount: Int = 0
)

// --- Device Buyback / Sell Old Phone Request Entity ---
@Entity(tableName = "buyback_requests")
data class BuybackRequest(
    @PrimaryKey val id: String, // e.g. BUY-839210
    val brand: String,
    val modelName: String,
    val estimatedPrice: Double,
    val finalOfferedPrice: Double,
    val displayCondition: String, // Flawless, Minor Scratches, Cracked, Display Lines
    val isTouchWorking: Boolean = true,
    val batteryHealth: String = "Good", // Good, Low, Bad
    val isCameraWorking: Boolean = true,
    val isSpeakerMicWorking: Boolean = true,
    val isChargingPortWorking: Boolean = true,
    val isBiometricsWorking: Boolean = true, // Face ID / Fingerprint
    val isWaterDamaged: Boolean = false,
    val bodyCondition: String = "Flawless", // Flawless, Minor Scratches, Major Dents
    val wasRepairedBefore: Boolean = false,
    val hasOriginalCharger: Boolean = true,
    val hasOriginalBox: Boolean = true,
    val frontPhotoUrl: String = "",
    val backPhotoUrl: String = "",
    val screenOnPhotoUrl: String = "",
    val imeiPhotoUrl: String = "",
    val customerName: String,
    val customerPhone: String,
    val customerAddress: String,
    val fulfillmentType: String = "Visit Shop (Taloja Phase 2)", // Visit Shop or Doorstep Pickup
    val status: String = "Submitted", // Submitted, Under Review, Offer Approved, Completed, Rejected
    val createdDate: String,
    val updatedDate: String,
    val adminNotes: String = ""
)

// --- Buyback Catalog Data Classes ---
data class BuybackBrand(
    val brandName: String,
    val logoSymbol: String, // emoji or icon reference
    val popularModels: List<BuybackModel>
)

data class BuybackModel(
    val modelName: String,
    val baseMarketValue: Double,
    val imageUrl: String
)

// --- Customer Account / User Profile Entity ---
@Entity(tableName = "customer_users")
data class CustomerUser(
    @PrimaryKey val id: String, // e.g. CUST-982143
    val fullName: String,
    val phone: String,
    val email: String = "",
    val profilePhotoUrl: String = "",
    val authMethod: String = "Phone OTP", // "Phone OTP" or "Email OTP"
    val registeredDate: String = "",
    val lastLoginDate: String = "",
    val isActive: Boolean = true
)


