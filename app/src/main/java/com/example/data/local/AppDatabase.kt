package com.example.data.local

import android.content.Context
import androidx.room.*
import com.example.data.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // --- Products ---
    @Query("SELECT * FROM products ORDER BY isFeatured DESC, name ASC")
    fun getAllProducts(): Flow<List<Product>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<Product>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product)

    @Delete
    suspend fun deleteProduct(product: Product)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProductById(id: String)

    // --- Cart ---
    @Query("SELECT * FROM cart_items")
    fun getCartItems(): Flow<List<CartItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCartItem(cartItem: CartItem)

    @Query("DELETE FROM cart_items WHERE productId = :productId")
    suspend fun deleteCartItem(productId: String)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()

    // --- Wishlist ---
    @Query("SELECT * FROM wishlist_items")
    fun getWishlistItems(): Flow<List<WishlistItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWishlist(item: WishlistItem)

    @Query("DELETE FROM wishlist_items WHERE productId = :productId")
    suspend fun deleteWishlistItem(productId: String)

    // --- Repair Bookings ---
    @Query("SELECT * FROM repair_bookings ORDER BY bookingDate DESC")
    fun getAllRepairBookings(): Flow<List<RepairBooking>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRepairBooking(booking: RepairBooking)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRepairBookings(bookings: List<RepairBooking>)

    @Query("DELETE FROM repair_bookings WHERE id = :id")
    suspend fun deleteRepairBooking(id: String)

    // --- Repair Job Cards ---
    @Query("SELECT * FROM repair_job_cards ORDER BY updatedDate DESC")
    fun getAllRepairJobCards(): Flow<List<RepairJobCard>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRepairJobCard(jobCard: RepairJobCard)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRepairJobCards(jobCards: List<RepairJobCard>)

    @Query("DELETE FROM repair_job_cards WHERE id = :id")
    suspend fun deleteRepairJobCard(id: String)

    // --- Repair Payments ---
    @Query("SELECT * FROM repair_payments ORDER BY paymentDate DESC")
    fun getAllRepairPayments(): Flow<List<RepairPayment>>

    @Query("SELECT * FROM repair_payments WHERE jobCardId = :jobCardId ORDER BY paymentDate DESC")
    fun getPaymentsForJobCard(jobCardId: String): Flow<List<RepairPayment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRepairPayment(payment: RepairPayment)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRepairPayments(payments: List<RepairPayment>)

    @Query("DELETE FROM repair_payments WHERE id = :id")
    suspend fun deleteRepairPayment(id: String)

    // --- Customer Notifications ---
    @Query("SELECT * FROM customer_notifications ORDER BY createdTimestamp DESC")
    fun getAllNotifications(): Flow<List<CustomerNotification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: CustomerNotification)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<CustomerNotification>)

    @Query("DELETE FROM customer_notifications WHERE id = :id")
    suspend fun deleteNotification(id: String)

    // --- Announcement Banners ---
    @Query("SELECT * FROM announcement_banners")
    fun getAllAnnouncements(): Flow<List<AnnouncementBanner>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncement(banner: AnnouncementBanner)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncements(banners: List<AnnouncementBanner>)

    @Query("DELETE FROM announcement_banners WHERE id = :id")
    suspend fun deleteAnnouncement(id: String)

    // --- Product Reviews ---
    @Query("SELECT * FROM product_reviews ORDER BY reviewDate DESC")
    fun getAllReviews(): Flow<List<ProductReview>>

    @Query("SELECT * FROM product_reviews WHERE productId = :productId ORDER BY reviewDate DESC")
    fun getReviewsForProduct(productId: String): Flow<List<ProductReview>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: ProductReview)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviews(reviews: List<ProductReview>)

    @Query("DELETE FROM product_reviews WHERE id = :id")
    suspend fun deleteReview(id: String)

    // --- Device Buyback Requests ---
    @Query("SELECT * FROM buyback_requests ORDER BY createdDate DESC")
    fun getAllBuybackRequests(): Flow<List<BuybackRequest>>

    @Query("SELECT * FROM buyback_requests WHERE id = :id LIMIT 1")
    suspend fun getBuybackRequestById(id: String): BuybackRequest?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBuybackRequest(request: BuybackRequest)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBuybackRequests(requests: List<BuybackRequest>)

    @Query("DELETE FROM buyback_requests WHERE id = :id")
    suspend fun deleteBuybackRequest(id: String)

    // --- Customer Accounts ---
    @Query("SELECT * FROM customer_users ORDER BY registeredDate DESC")
    fun getAllCustomerUsers(): Flow<List<CustomerUser>>

    @Query("SELECT * FROM customer_users WHERE id = :id LIMIT 1")
    suspend fun getCustomerUserById(id: String): CustomerUser?

    @Query("SELECT * FROM customer_users WHERE phone = :phone OR email = :email LIMIT 1")
    suspend fun getCustomerByPhoneOrEmail(phone: String, email: String): CustomerUser?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomerUser(user: CustomerUser)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomerUsers(users: List<CustomerUser>)

    @Query("UPDATE customer_users SET isActive = :isActive WHERE id = :id")
    suspend fun updateCustomerStatus(id: String, isActive: Boolean)

    @Query("DELETE FROM customer_users WHERE id = :id")
    suspend fun deleteCustomerUser(id: String)
}

@Database(
    entities = [
        Product::class,
        CartItem::class,
        WishlistItem::class,
        RepairBooking::class,
        RepairJobCard::class,
        RepairPayment::class,
        CustomerNotification::class,
        AnnouncementBanner::class,
        ProductReview::class,
        BuybackRequest::class,
        CustomerUser::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "alshifa_mobile_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
