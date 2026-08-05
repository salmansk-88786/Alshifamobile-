package com.example.data

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Firebase Firestore Data Repository Helper.
 * Supports cloud sync and persistence for Repair Bookings, Job Cards,
 * Payments, Customer Notifications, Buyback Requests, and Inventory Products.
 */
class FirebaseRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    companion object {
        private const val TAG = "FirebaseRepository"
        
        // Firestore Collection Names
        const val COLLECTION_REPAIR_BOOKINGS = "repair_bookings"
        const val COLLECTION_JOB_CARDS = "repair_job_cards"
        const val COLLECTION_PAYMENTS = "repair_payments"
        const val COLLECTION_NOTIFICATIONS = "customer_notifications"
        const val COLLECTION_BUYBACK_REQUESTS = "buyback_requests"
        const val COLLECTION_PRODUCTS = "products"
        const val COLLECTION_CUSTOMERS = "customers"
    }

    // --- 1. REPAIR BOOKINGS ---

    fun getRepairBookingsFlow(): Flow<List<RepairBooking>> = callbackFlow {
        val listener = firestore.collection(COLLECTION_REPAIR_BOOKINGS)
            .orderBy("bookingDate", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error fetching repair bookings from Firestore", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        RepairBooking(
                            id = doc.getString("id") ?: doc.id,
                            customerName = doc.getString("customerName") ?: "",
                            customerPhone = doc.getString("customerPhone") ?: "",
                            customerAddress = doc.getString("customerAddress") ?: "",
                            deviceBrand = doc.getString("deviceBrand") ?: "",
                            deviceModel = doc.getString("deviceModel") ?: "",
                            issueType = doc.getString("issueType") ?: "",
                            issueDescription = doc.getString("issueDescription") ?: "",
                            bookingDate = doc.getString("bookingDate") ?: "",
                            preferredVisitDate = doc.getString("preferredVisitDate") ?: "",
                            status = doc.getString("status") ?: "Booking Confirmed",
                            linkedJobCardId = doc.getString("linkedJobCardId")
                        )
                    } catch (e: Exception) {
                        Log.e(TAG, "Error mapping RepairBooking doc ${doc.id}", e)
                        null
                    }
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveRepairBooking(booking: RepairBooking): Boolean = suspendCancellableCoroutine { continuation ->
        val data = hashMapOf(
            "id" to booking.id,
            "customerName" to booking.customerName,
            "customerPhone" to booking.customerPhone,
            "customerAddress" to booking.customerAddress,
            "deviceBrand" to booking.deviceBrand,
            "deviceModel" to booking.deviceModel,
            "issueType" to booking.issueType,
            "issueDescription" to booking.issueDescription,
            "bookingDate" to booking.bookingDate,
            "preferredVisitDate" to booking.preferredVisitDate,
            "status" to booking.status,
            "linkedJobCardId" to (booking.linkedJobCardId ?: "")
        )

        firestore.collection(COLLECTION_REPAIR_BOOKINGS)
            .document(booking.id)
            .set(data)
            .addOnSuccessListener {
                if (continuation.isActive) continuation.resume(true)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to save RepairBooking ${booking.id}", e)
                if (continuation.isActive) continuation.resume(false)
            }
    }

    suspend fun deleteRepairBooking(id: String): Boolean = suspendCancellableCoroutine { continuation ->
        firestore.collection(COLLECTION_REPAIR_BOOKINGS)
            .document(id)
            .delete()
            .addOnSuccessListener {
                if (continuation.isActive) continuation.resume(true)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to delete RepairBooking $id", e)
                if (continuation.isActive) continuation.resume(false)
            }
    }

    // --- 2. REPAIR JOB CARDS ---

    fun getJobCardsFlow(): Flow<List<RepairJobCard>> = callbackFlow {
        val listener = firestore.collection(COLLECTION_JOB_CARDS)
            .orderBy("createdDate", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error fetching job cards from Firestore", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        RepairJobCard(
                            id = doc.getString("id") ?: doc.id,
                            bookingId = doc.getString("bookingId"),
                            customerName = doc.getString("customerName") ?: "",
                            customerPhone = doc.getString("customerPhone") ?: "",
                            customerAddress = doc.getString("customerAddress") ?: "",
                            deviceBrand = doc.getString("deviceBrand") ?: "",
                            deviceModel = doc.getString("deviceModel") ?: "",
                            imeiSerial = doc.getString("imeiSerial") ?: "",
                            reportedIssue = doc.getString("reportedIssue") ?: "",
                            diagnosis = doc.getString("diagnosis") ?: "",
                            technicianName = doc.getString("technicianName") ?: "Alshifa Master Tech",
                            status = doc.getString("status") ?: "Booking Confirmed",
                            estimatedPrice = doc.getDouble("estimatedPrice") ?: 0.0,
                            finalPrice = doc.getDouble("finalPrice") ?: 0.0,
                            discountAmount = doc.getDouble("discountAmount") ?: 0.0,
                            advancePayment = doc.getDouble("advancePayment") ?: 0.0,
                            additionalCharges = doc.getDouble("additionalCharges") ?: 0.0,
                            remainingBalance = doc.getDouble("remainingBalance") ?: 0.0,
                            paymentStatus = doc.getString("paymentStatus") ?: "Unpaid",
                            paymentMethod = doc.getString("paymentMethod") ?: "Cash",
                            warrantyPeriod = doc.getString("warrantyPeriod") ?: "30 Days Shop Warranty",
                            partsUsedJson = doc.getString("partsUsedJson") ?: "[]",
                            laborCharges = doc.getDouble("laborCharges") ?: 0.0,
                            createdDate = doc.getString("createdDate") ?: "",
                            updatedDate = doc.getString("updatedDate") ?: ""
                        )
                    } catch (e: Exception) {
                        Log.e(TAG, "Error mapping RepairJobCard doc ${doc.id}", e)
                        null
                    }
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveJobCard(jobCard: RepairJobCard): Boolean = suspendCancellableCoroutine { continuation ->
        val data = hashMapOf(
            "id" to jobCard.id,
            "bookingId" to (jobCard.bookingId ?: ""),
            "customerName" to jobCard.customerName,
            "customerPhone" to jobCard.customerPhone,
            "customerAddress" to jobCard.customerAddress,
            "deviceBrand" to jobCard.deviceBrand,
            "deviceModel" to jobCard.deviceModel,
            "imeiSerial" to jobCard.imeiSerial,
            "reportedIssue" to jobCard.reportedIssue,
            "diagnosis" to jobCard.diagnosis,
            "technicianName" to jobCard.technicianName,
            "status" to jobCard.status,
            "estimatedPrice" to jobCard.estimatedPrice,
            "finalPrice" to jobCard.finalPrice,
            "discountAmount" to jobCard.discountAmount,
            "advancePayment" to jobCard.advancePayment,
            "additionalCharges" to jobCard.additionalCharges,
            "remainingBalance" to jobCard.remainingBalance,
            "paymentStatus" to jobCard.paymentStatus,
            "paymentMethod" to jobCard.paymentMethod,
            "warrantyPeriod" to jobCard.warrantyPeriod,
            "partsUsedJson" to jobCard.partsUsedJson,
            "laborCharges" to jobCard.laborCharges,
            "createdDate" to jobCard.createdDate,
            "updatedDate" to jobCard.updatedDate
        )

        firestore.collection(COLLECTION_JOB_CARDS)
            .document(jobCard.id)
            .set(data)
            .addOnSuccessListener {
                if (continuation.isActive) continuation.resume(true)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to save JobCard ${jobCard.id}", e)
                if (continuation.isActive) continuation.resume(false)
            }
    }

    suspend fun deleteJobCard(id: String): Boolean = suspendCancellableCoroutine { continuation ->
        firestore.collection(COLLECTION_JOB_CARDS)
            .document(id)
            .delete()
            .addOnSuccessListener {
                if (continuation.isActive) continuation.resume(true)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to delete JobCard $id", e)
                if (continuation.isActive) continuation.resume(false)
            }
    }

    // --- 3. REPAIR PAYMENTS ---

    fun getPaymentsFlow(): Flow<List<RepairPayment>> = callbackFlow {
        val listener = firestore.collection(COLLECTION_PAYMENTS)
            .orderBy("paymentDate", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error fetching payments from Firestore", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        RepairPayment(
                            id = doc.getString("id") ?: doc.id,
                            jobCardId = doc.getString("jobCardId") ?: "",
                            amount = doc.getDouble("amount") ?: 0.0,
                            paymentType = doc.getString("paymentType") ?: "Part Payment",
                            paymentMethod = doc.getString("paymentMethod") ?: "Cash Counter",
                            paymentDate = doc.getString("paymentDate") ?: "",
                            transactionRef = doc.getString("transactionRef") ?: "",
                            technicianOrCashier = doc.getString("technicianOrCashier") ?: "Alshifa Counter",
                            notes = doc.getString("notes") ?: ""
                        )
                    } catch (e: Exception) {
                        Log.e(TAG, "Error mapping RepairPayment doc ${doc.id}", e)
                        null
                    }
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun savePayment(payment: RepairPayment): Boolean = suspendCancellableCoroutine { continuation ->
        val data = hashMapOf(
            "id" to payment.id,
            "jobCardId" to payment.jobCardId,
            "amount" to payment.amount,
            "paymentType" to payment.paymentType,
            "paymentMethod" to payment.paymentMethod,
            "paymentDate" to payment.paymentDate,
            "transactionRef" to payment.transactionRef,
            "technicianOrCashier" to payment.technicianOrCashier,
            "notes" to payment.notes
        )

        firestore.collection(COLLECTION_PAYMENTS)
            .document(payment.id)
            .set(data)
            .addOnSuccessListener {
                if (continuation.isActive) continuation.resume(true)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to save RepairPayment ${payment.id}", e)
                if (continuation.isActive) continuation.resume(false)
            }
    }

    suspend fun deletePayment(id: String): Boolean = suspendCancellableCoroutine { continuation ->
        firestore.collection(COLLECTION_PAYMENTS)
            .document(id)
            .delete()
            .addOnSuccessListener {
                if (continuation.isActive) continuation.resume(true)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to delete RepairPayment $id", e)
                if (continuation.isActive) continuation.resume(false)
            }
    }

    // --- 4. BUYBACK REQUESTS ---

    fun getBuybackRequestsFlow(): Flow<List<BuybackRequest>> = callbackFlow {
        val listener = firestore.collection(COLLECTION_BUYBACK_REQUESTS)
            .orderBy("createdDate", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error fetching buyback requests from Firestore", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        BuybackRequest(
                            id = doc.getString("id") ?: doc.id,
                            brand = doc.getString("brand") ?: "",
                            modelName = doc.getString("modelName") ?: "",
                            estimatedPrice = doc.getDouble("estimatedPrice") ?: 0.0,
                            finalOfferedPrice = doc.getDouble("finalOfferedPrice") ?: 0.0,
                            displayCondition = doc.getString("displayCondition") ?: "Flawless",
                            isTouchWorking = doc.getBoolean("isTouchWorking") ?: true,
                            batteryHealth = doc.getString("batteryHealth") ?: "Good",
                            isCameraWorking = doc.getBoolean("isCameraWorking") ?: true,
                            isSpeakerMicWorking = doc.getBoolean("isSpeakerMicWorking") ?: true,
                            isChargingPortWorking = doc.getBoolean("isChargingPortWorking") ?: true,
                            isBiometricsWorking = doc.getBoolean("isBiometricsWorking") ?: true,
                            isWaterDamaged = doc.getBoolean("isWaterDamaged") ?: false,
                            bodyCondition = doc.getString("bodyCondition") ?: "Flawless",
                            wasRepairedBefore = doc.getBoolean("wasRepairedBefore") ?: false,
                            hasOriginalCharger = doc.getBoolean("hasOriginalCharger") ?: true,
                            hasOriginalBox = doc.getBoolean("hasOriginalBox") ?: true,
                            frontPhotoUrl = doc.getString("frontPhotoUrl") ?: "",
                            backPhotoUrl = doc.getString("backPhotoUrl") ?: "",
                            screenOnPhotoUrl = doc.getString("screenOnPhotoUrl") ?: "",
                            imeiPhotoUrl = doc.getString("imeiPhotoUrl") ?: "",
                            customerName = doc.getString("customerName") ?: "",
                            customerPhone = doc.getString("customerPhone") ?: "",
                            customerAddress = doc.getString("customerAddress") ?: "",
                            fulfillmentType = doc.getString("fulfillmentType") ?: "Visit Shop (Taloja Phase 2)",
                            status = doc.getString("status") ?: "Submitted",
                            createdDate = doc.getString("createdDate") ?: "",
                            updatedDate = doc.getString("updatedDate") ?: "",
                            adminNotes = doc.getString("adminNotes") ?: ""
                        )
                    } catch (e: Exception) {
                        Log.e(TAG, "Error mapping BuybackRequest doc ${doc.id}", e)
                        null
                    }
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveBuybackRequest(request: BuybackRequest): Boolean = suspendCancellableCoroutine { continuation ->
        val data = hashMapOf(
            "id" to request.id,
            "brand" to request.brand,
            "modelName" to request.modelName,
            "estimatedPrice" to request.estimatedPrice,
            "finalOfferedPrice" to request.finalOfferedPrice,
            "displayCondition" to request.displayCondition,
            "isTouchWorking" to request.isTouchWorking,
            "batteryHealth" to request.batteryHealth,
            "isCameraWorking" to request.isCameraWorking,
            "isSpeakerMicWorking" to request.isSpeakerMicWorking,
            "isChargingPortWorking" to request.isChargingPortWorking,
            "isBiometricsWorking" to request.isBiometricsWorking,
            "isWaterDamaged" to request.isWaterDamaged,
            "bodyCondition" to request.bodyCondition,
            "wasRepairedBefore" to request.wasRepairedBefore,
            "hasOriginalCharger" to request.hasOriginalCharger,
            "hasOriginalBox" to request.hasOriginalBox,
            "frontPhotoUrl" to request.frontPhotoUrl,
            "backPhotoUrl" to request.backPhotoUrl,
            "screenOnPhotoUrl" to request.screenOnPhotoUrl,
            "imeiPhotoUrl" to request.imeiPhotoUrl,
            "customerName" to request.customerName,
            "customerPhone" to request.customerPhone,
            "customerAddress" to request.customerAddress,
            "fulfillmentType" to request.fulfillmentType,
            "status" to request.status,
            "createdDate" to request.createdDate,
            "updatedDate" to request.updatedDate,
            "adminNotes" to request.adminNotes
        )

        firestore.collection(COLLECTION_BUYBACK_REQUESTS)
            .document(request.id)
            .set(data)
            .addOnSuccessListener {
                if (continuation.isActive) continuation.resume(true)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to save BuybackRequest ${request.id}", e)
                if (continuation.isActive) continuation.resume(false)
            }
    }

    suspend fun deleteBuybackRequest(id: String): Boolean = suspendCancellableCoroutine { continuation ->
        firestore.collection(COLLECTION_BUYBACK_REQUESTS)
            .document(id)
            .delete()
            .addOnSuccessListener {
                if (continuation.isActive) continuation.resume(true)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to delete BuybackRequest $id", e)
                if (continuation.isActive) continuation.resume(false)
            }
    }

    // --- 5. CUSTOMER NOTIFICATIONS ---

    suspend fun saveCustomerNotification(notification: CustomerNotification): Boolean = suspendCancellableCoroutine { continuation ->
        val data = hashMapOf(
            "id" to notification.id,
            "jobCardOrBookingId" to notification.jobCardOrBookingId,
            "customerName" to notification.customerName,
            "customerPhone" to notification.customerPhone,
            "deviceModel" to notification.deviceModel,
            "status" to notification.status,
            "messageText" to notification.messageText,
            "createdTimestamp" to notification.createdTimestamp,
            "deliveryResult" to notification.deliveryResult,
            "autoEnabled" to notification.autoEnabled
        )

        firestore.collection(COLLECTION_NOTIFICATIONS)
            .document(notification.id)
            .set(data)
            .addOnSuccessListener {
                if (continuation.isActive) continuation.resume(true)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to save CustomerNotification ${notification.id}", e)
                if (continuation.isActive) continuation.resume(false)
            }
    }

    // --- 6. CUSTOMER USERS / PROFILES ---

    fun getCustomerUsersFlow(): Flow<List<CustomerUser>> = callbackFlow {
        val listener = firestore.collection(COLLECTION_CUSTOMERS)
            .orderBy("registeredDate", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error fetching customers from Firestore", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        CustomerUser(
                            id = doc.getString("id") ?: doc.id,
                            fullName = doc.getString("fullName") ?: "",
                            phone = doc.getString("phone") ?: "",
                            email = doc.getString("email") ?: "",
                            profilePhotoUrl = doc.getString("profilePhotoUrl") ?: "",
                            authMethod = doc.getString("authMethod") ?: "Phone OTP",
                            registeredDate = doc.getString("registeredDate") ?: "",
                            lastLoginDate = doc.getString("lastLoginDate") ?: "",
                            isActive = doc.getBoolean("isActive") ?: true
                        )
                    } catch (e: Exception) {
                        Log.e(TAG, "Error mapping CustomerUser doc ${doc.id}", e)
                        null
                    }
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveCustomerUser(user: CustomerUser): Boolean = suspendCancellableCoroutine { continuation ->
        val data = hashMapOf(
            "id" to user.id,
            "fullName" to user.fullName,
            "phone" to user.phone,
            "email" to user.email,
            "profilePhotoUrl" to user.profilePhotoUrl,
            "authMethod" to user.authMethod,
            "registeredDate" to user.registeredDate,
            "lastLoginDate" to user.lastLoginDate,
            "isActive" to user.isActive
        )

        firestore.collection(COLLECTION_CUSTOMERS)
            .document(user.id)
            .set(data)
            .addOnSuccessListener {
                if (continuation.isActive) continuation.resume(true)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to save CustomerUser ${user.id}", e)
                if (continuation.isActive) continuation.resume(false)
            }
    }

    suspend fun updateCustomerStatusInFirestore(userId: String, isActive: Boolean): Boolean = suspendCancellableCoroutine { continuation ->
        firestore.collection(COLLECTION_CUSTOMERS)
            .document(userId)
            .update("isActive", isActive)
            .addOnSuccessListener {
                if (continuation.isActive) continuation.resume(true)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to update status for CustomerUser $userId", e)
                if (continuation.isActive) continuation.resume(false)
            }
    }
}
