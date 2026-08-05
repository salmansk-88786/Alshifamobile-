package com.example.data

object SeedData {
    val initialProducts = listOf(
        Product(
            id = "PROD-001",
            name = "Samsung Galaxy S24 Ultra 5G (256GB)",
            category = ProductCategories.MOBILE_PHONES,
            brand = "Samsung",
            price = 129999.0,
            originalPrice = 139999.0,
            discountPercent = 7,
            inStock = true,
            stockCount = 5,
            description = "Titanium Gray, 12GB RAM, 200MP Quad Camera, Snapdragon 8 Gen 3 for Galaxy, S-Pen included.",
            imageUrl = "https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?w=500&auto=format&fit=crop",
            rating = 4.9f,
            isFeatured = true
        ),
        Product(
            id = "PROD-002",
            name = "Apple iPhone 15 Pro Max (256GB)",
            category = ProductCategories.MOBILE_PHONES,
            brand = "Apple",
            price = 148900.0,
            originalPrice = 159900.0,
            discountPercent = 7,
            inStock = true,
            stockCount = 8,
            description = "Natural Titanium, A17 Pro Chip, 5x Telephoto Camera, USB-C Port, Super Retina XDR display.",
            imageUrl = "https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=500&auto=format&fit=crop",
            rating = 4.9f,
            isFeatured = true
        ),
        Product(
            id = "PROD-003",
            name = "OnePlus 12 5G (16GB RAM, 512GB)",
            category = ProductCategories.MOBILE_PHONES,
            brand = "OnePlus",
            price = 64999.0,
            originalPrice = 69999.0,
            discountPercent = 7,
            inStock = true,
            stockCount = 10,
            description = "Silky Black, 4th Gen Hasselblad Camera for Mobile, Snapdragon 8 Gen 3, 100W SUPERVOOC charging.",
            imageUrl = "https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=500&auto=format&fit=crop",
            rating = 4.7f,
            isFeatured = true
        ),
        Product(
            id = "PROD-004",
            name = "Redmi Note 13 Pro+ 5G",
            category = ProductCategories.MOBILE_PHONES,
            brand = "Xiaomi",
            price = 29999.0,
            originalPrice = 33999.0,
            discountPercent = 12,
            inStock = true,
            stockCount = 12,
            description = "Fusion Purple, 200MP OIS Camera, 120W HyperCharge, IP68 Water & Dust resistance.",
            imageUrl = "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=500&auto=format&fit=crop",
            rating = 4.5f,
            isFeatured = false
        ),
        Product(
            id = "PROD-005",
            name = "65W GaN Fast Charger Dual Port",
            category = ProductCategories.CHARGERS,
            brand = "Alshifa Power",
            price = 1299.0,
            originalPrice = 1999.0,
            discountPercent = 35,
            inStock = true,
            stockCount = 25,
            description = "Universal GaN III Fast Charger with Power Delivery (PD 3.0) & Quick Charge 4+. Dual USB-C & USB-A ports.",
            imageUrl = "https://images.unsplash.com/photo-1583863788434-e58a36330cf0?w=500&auto=format&fit=crop",
            rating = 4.8f,
            isFeatured = true
        ),
        Product(
            id = "PROD-006",
            name = "Anker 20W Fast Type-C Adapter",
            category = ProductCategories.CHARGERS,
            brand = "Anker",
            price = 899.0,
            originalPrice = 1299.0,
            discountPercent = 30,
            inStock = true,
            stockCount = 30,
            description = "Compact 20W USB-C wall charger ideal for iPhone 15/14/13 and Samsung S series phones.",
            imageUrl = "https://images.unsplash.com/photo-1622445268141-84e1b3142265?w=500&auto=format&fit=crop",
            rating = 4.6f,
            isFeatured = false
        ),
        Product(
            id = "PROD-007",
            name = "Sony WF-1000XM5 Wireless Noise Canceling Earbuds",
            category = ProductCategories.EARPHONES,
            brand = "Sony",
            price = 19990.0,
            originalPrice = 24990.0,
            discountPercent = 20,
            inStock = true,
            stockCount = 6,
            description = "Industry leading noise canceling earbuds with LDAC audio, dual processors, crystal clear hands-free call quality.",
            imageUrl = "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?w=500&auto=format&fit=crop",
            rating = 4.9f,
            isFeatured = true
        ),
        Product(
            id = "PROD-008",
            name = "Realme Buds T300 TWS Earphones",
            category = ProductCategories.EARPHONES,
            brand = "Realme",
            price = 2199.0,
            originalPrice = 3999.0,
            discountPercent = 45,
            inStock = true,
            stockCount = 20,
            description = "30dB Active Noise Cancellation, 360 Dynamic Bass Boost, up to 40 hours total playback time.",
            imageUrl = "https://images.unsplash.com/photo-1606220588913-b3aacb4d2f46?w=500&auto=format&fit=crop",
            rating = 4.4f,
            isFeatured = false
        ),
        Product(
            id = "PROD-009",
            name = "JBL Flip 6 Portable Bluetooth Speaker",
            category = ProductCategories.BLUETOOTH_SPEAKERS,
            brand = "JBL",
            price = 9999.0,
            originalPrice = 13999.0,
            discountPercent = 28,
            inStock = true,
            stockCount = 8,
            description = "IP67 Waterproof & Dustproof, 2-way speaker system with punchy bass, 12 hours playtime.",
            imageUrl = "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=500&auto=format&fit=crop",
            rating = 4.8f,
            isFeatured = true
        ),
        Product(
            id = "PROD-010",
            name = "Boat Stone 352 Bluetooth Speaker 10W",
            category = ProductCategories.BLUETOOTH_SPEAKERS,
            brand = "Boat",
            price = 1499.0,
            originalPrice = 3490.0,
            discountPercent = 57,
            inStock = true,
            stockCount = 15,
            description = "10W RMS stereo sound, IPX7 splash resistance, RGB dynamic lights, up to 12 hours battery life.",
            imageUrl = "https://images.unsplash.com/photo-1545454675-3531b543be5d?w=500&auto=format&fit=crop",
            rating = 4.3f,
            isFeatured = false
        ),
        Product(
            id = "PROD-011",
            name = "Samsung Galaxy Watch 6 Classic (47mm LTE)",
            category = ProductCategories.SMART_WATCHES,
            brand = "Samsung",
            price = 36999.0,
            originalPrice = 43999.0,
            discountPercent = 15,
            inStock = true,
            stockCount = 4,
            description = "Rotating Bezel, Sapphire Crystal Glass, Advanced Sleep Tracking, ECG & Blood Pressure Monitoring.",
            imageUrl = "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=500&auto=format&fit=crop",
            rating = 4.7f,
            isFeatured = true
        ),
        Product(
            id = "PROD-012",
            name = "Noise ColorFit Pulse 2 Max Smartwatch",
            category = ProductCategories.SMART_WATCHES,
            brand = "Noise",
            price = 1799.0,
            originalPrice = 5999.0,
            discountPercent = 70,
            inStock = true,
            stockCount = 18,
            description = "1.85'' HD Display, Bluetooth Calling, 100+ Sports Modes, Smart Health Suite with SpO2 and Heart Rate Monitor.",
            imageUrl = "https://images.unsplash.com/photo-1508685096489-7aacd43bd3b1?w=500&auto=format&fit=crop",
            rating = 4.2f,
            isFeatured = false
        ),
        Product(
            id = "PROD-013",
            name = "9D Curved Edge Gorilla Tempered Glass",
            category = ProductCategories.TEMPERED_GLASS,
            brand = "Alshifa Armour",
            price = 299.0,
            originalPrice = 599.0,
            discountPercent = 50,
            inStock = true,
            stockCount = 100,
            description = "Anti-scratch 9H hardness tempered glass with oleophobic anti-fingerprint coating and edge-to-edge full screen protection.",
            imageUrl = "https://images.unsplash.com/photo-1584438784894-089d6a62b8fa?w=500&auto=format&fit=crop",
            rating = 4.9f,
            isFeatured = false
        ),
        Product(
            id = "PROD-014",
            name = "Matte Shockproof Bumper Back Cover",
            category = ProductCategories.MOBILE_COVERS,
            brand = "Alshifa Shields",
            price = 399.0,
            originalPrice = 799.0,
            discountPercent = 50,
            inStock = true,
            stockCount = 80,
            description = "Air-cushion corner drop protection, tactile metal buttons, raised camera lens lip, translucent frosted back.",
            imageUrl = "https://images.unsplash.com/photo-1601784551446-20c9e07cdbdb?w=500&auto=format&fit=crop",
            rating = 4.7f,
            isFeatured = false
        )
    )

    val initialJobCards = listOf(
        RepairJobCard(
            id = "JC-2026-101",
            bookingId = "REP-849201",
            customerName = "Mohammed Imran Sheikh",
            customerPhone = "9820123456",
            customerAddress = "Sector 20, Taloja Phase 2, Navi Mumbai",
            deviceBrand = "Samsung",
            deviceModel = "Galaxy S22 Ultra",
            imeiSerial = "358920104928102",
            reportedIssue = "Display Cracked & Touch Not Working After Drop",
            diagnosis = "OLED Panel damaged. Requires Original Dynamic AMOLED Screen Assembly Replacement.",
            technicianName = "Sameer Khan",
            status = "Ready for Pickup",
            estimatedPrice = 14500.0,
            finalPrice = 14000.0,
            discountAmount = 500.0,
            advancePayment = 4000.0,
            additionalCharges = 0.0,
            remainingBalance = 10000.0,
            paymentStatus = "Partially Paid",
            paymentMethod = "UPI",
            warrantyPeriod = "90 Days Screen Replacement Warranty",
            partsUsedJson = """[{"name":"Original Samsung S22 Ultra OLED Screen","qty":1,"price":12500},{"name":"Waterproof Frame Seal","qty":1,"price":300}]""",
            laborCharges = 1200.0,
            createdDate = "2026-07-25 10:30 AM",
            updatedDate = "2026-07-28 11:15 AM"
        ),
        RepairJobCard(
            id = "JC-2026-102",
            bookingId = "REP-849202",
            customerName = "Ayesha Siddiqui",
            customerPhone = "9819876543",
            customerAddress = "Plot 14, Sector 21, Kharghar, Navi Mumbai",
            deviceBrand = "Apple",
            deviceModel = "iPhone 13",
            imeiSerial = "351092837482910",
            reportedIssue = "Battery Draining Fast & Back Glass Cracked",
            diagnosis = "Battery Health at 74%. Needs Battery Replacement and Laser Back Glass Replacement.",
            technicianName = "Alshifa Lead Tech",
            status = "In Repair",
            estimatedPrice = 6500.0,
            finalPrice = 6200.0,
            discountAmount = 300.0,
            advancePayment = 2000.0,
            additionalCharges = 0.0,
            remainingBalance = 4200.0,
            paymentStatus = "Partially Paid",
            paymentMethod = "Cash",
            warrantyPeriod = "180 Days Battery Warranty",
            partsUsedJson = """[{"name":"High Capacity iPhone 13 Battery (3227mAh)","qty":1,"price":3200},{"name":"Original Rear Back Glass","qty":1,"price":2200}]""",
            laborCharges = 800.0,
            createdDate = "2026-07-26 02:45 PM",
            updatedDate = "2026-07-28 09:30 AM"
        ),
        RepairJobCard(
            id = "JC-2026-103",
            bookingId = "REP-849203",
            customerName = "Rahul Sharma",
            customerPhone = "9769112233",
            customerAddress = "Sector 12, Kamothe, Navi Mumbai",
            deviceBrand = "OnePlus",
            deviceModel = "OnePlus 9 Pro",
            imeiSerial = "869201948271049",
            reportedIssue = "Charging Port Loose & Mic Voice Crackling",
            diagnosis = "Charging CC Board damaged due to liquid residue. Replaced original Sub-Board & Mic IC.",
            technicianName = "Sameer Khan",
            status = "Delivered",
            estimatedPrice = 2800.0,
            finalPrice = 2600.0,
            discountAmount = 200.0,
            advancePayment = 2600.0,
            additionalCharges = 0.0,
            remainingBalance = 0.0,
            paymentStatus = "Paid",
            paymentMethod = "UPI",
            warrantyPeriod = "30 Days Part Warranty",
            partsUsedJson = """[{"name":"OnePlus 9 Pro Original CC Board Assembly","qty":1,"price":2100}]""",
            laborCharges = 500.0,
            createdDate = "2026-07-24 11:00 AM",
            updatedDate = "2026-07-27 05:20 PM"
        )
    )

    val initialPayments = listOf(
        RepairPayment(
            id = "PAY-2026-001",
            jobCardId = "JC-2026-101",
            amount = 4000.0,
            paymentType = "Advance Token",
            paymentMethod = "UPI / GPay / PhonePe",
            paymentDate = "2026-07-25 10:35 AM",
            transactionRef = "UPI/GPay/3291049281",
            technicianOrCashier = "Alshifa Counter",
            notes = "Advance token received upon device submission"
        ),
        RepairPayment(
            id = "PAY-2026-002",
            jobCardId = "JC-2026-102",
            amount = 2000.0,
            paymentType = "Advance Token",
            paymentMethod = "Cash Counter",
            paymentDate = "2026-07-26 02:50 PM",
            transactionRef = "CASH-CNTR-092",
            technicianOrCashier = "Alshifa Counter",
            notes = "Cash advance for battery order"
        ),
        RepairPayment(
            id = "PAY-2026-003",
            jobCardId = "JC-2026-103",
            amount = 1000.0,
            paymentType = "Advance Token",
            paymentMethod = "UPI / GPay / PhonePe",
            paymentDate = "2026-07-24 11:05 AM",
            transactionRef = "UPI/PhonePe/94029102",
            technicianOrCashier = "Sameer Khan",
            notes = "Token payment"
        ),
        RepairPayment(
            id = "PAY-2026-004",
            jobCardId = "JC-2026-103",
            amount = 1600.0,
            paymentType = "Final Settlement",
            paymentMethod = "UPI / GPay / PhonePe",
            paymentDate = "2026-07-27 05:15 PM",
            transactionRef = "UPI/Paytm/859201948",
            technicianOrCashier = "Alshifa Counter",
            notes = "Full balance cleared on delivery"
        )
    )

    val initialBookings = listOf(
        RepairBooking(
            id = "REP-849201",
            customerName = "Mohammed Imran Sheikh",
            customerPhone = "9820123456",
            customerAddress = "Sector 20, Taloja Phase 2, Navi Mumbai",
            deviceBrand = "Samsung",
            deviceModel = "Galaxy S22 Ultra",
            issueType = "Screen Replacement",
            issueDescription = "Display Cracked & Touch Not Working After Drop",
            bookingDate = "2026-07-25",
            preferredVisitDate = "2026-07-25",
            status = "Ready for Pickup",
            linkedJobCardId = "JC-2026-101"
        ),
        RepairBooking(
            id = "REP-849202",
            customerName = "Ayesha Siddiqui",
            customerPhone = "9819876543",
            customerAddress = "Plot 14, Sector 21, Kharghar, Navi Mumbai",
            deviceBrand = "Apple",
            deviceModel = "iPhone 13",
            issueType = "Battery Replacement",
            issueDescription = "Battery Draining Fast & Back Glass Cracked",
            bookingDate = "2026-07-26",
            preferredVisitDate = "2026-07-26",
            status = "In Repair",
            linkedJobCardId = "JC-2026-102"
        ),
        RepairBooking(
            id = "REP-849203",
            customerName = "Rahul Sharma",
            customerPhone = "9769112233",
            customerAddress = "Sector 12, Kamothe, Navi Mumbai",
            deviceBrand = "OnePlus",
            deviceModel = "OnePlus 9 Pro",
            issueType = "Charging Port Repair",
            issueDescription = "Charging Port Loose & Mic Voice Crackling",
            bookingDate = "2026-07-24",
            preferredVisitDate = "2026-07-24",
            status = "Delivered",
            linkedJobCardId = "JC-2026-103"
        )
    )

    val initialNotifications = listOf(
        CustomerNotification(
            id = "NOTIF-2026-001",
            jobCardOrBookingId = "JC-2026-101",
            customerName = "Mohammed Imran Sheikh",
            customerPhone = "9820123456",
            deviceModel = "Samsung Galaxy S22 Ultra",
            status = "Ready for Pickup",
            messageText = "Hello Mohammed Imran Sheikh, your Samsung Galaxy S22 Ultra repair (#JC-2026-101) at Alshifa Mobile & Electronics is READY FOR PICKUP! Final Total: ₹14,000 | Remaining Balance: ₹10,000. Warranty: 90 Days Screen Replacement Warranty. Visit us at Golden Height, Shop No.11, Sector 20, Taloja Phase 2, Navi Mumbai.",
            createdTimestamp = "2026-07-28 11:15 AM",
            deliveryResult = "Pending WhatsApp Send",
            autoEnabled = true
        )
    )

    val initialAnnouncements = listOf(
        AnnouncementBanner(
            id = "ANN-001",
            text = "🔥 Special Offer: 10% OFF on All Smartphone Screen Replacements & Battery Service! Visit Alshifa Mobile & Electronics today.",
            backgroundColorHex = "#1E293B",
            textColorHex = "#38BDF8",
            isActive = true
        )
    )

    val initialReviews = listOf(
        ProductReview(
            id = "REV-101",
            productId = "PROD-001",
            userName = "Imran Khan",
            rating = 5.0f,
            reviewText = "Original Indian unit with bill! Super fast delivery in Taloja Phase 2. Camera quality and S-Pen performance are top notch.",
            reviewDate = "25 Jul 2026",
            isVerifiedPurchase = true,
            helpfulCount = 14
        ),
        ProductReview(
            id = "REV-102",
            productId = "PROD-001",
            userName = "Aakash Verma",
            rating = 5.0f,
            reviewText = "Best experience buying from Alshifa Mobile. Staff applied free screen protector and transferred my old data cleanly.",
            reviewDate = "22 Jul 2026",
            isVerifiedPurchase = true,
            helpfulCount = 8
        ),
        ProductReview(
            id = "REV-103",
            productId = "PROD-002",
            userName = "Priya Sharma",
            rating = 5.0f,
            reviewText = "Natural Titanium finish looks gorgeous! Genuine Apple product with warranty. Highly recommend Alshifa shop.",
            reviewDate = "24 Jul 2026",
            isVerifiedPurchase = true,
            helpfulCount = 19
        ),
        ProductReview(
            id = "REV-104",
            productId = "PROD-005",
            userName = "Zaid Sheikh",
            rating = 5.0f,
            reviewText = "Very impressive 65W GaN charger. Charges my laptop and phone simultaneously without heating up.",
            reviewDate = "27 Jul 2026",
            isVerifiedPurchase = true,
            helpfulCount = 6
        ),
        ProductReview(
            id = "REV-105",
            productId = "PROD-003",
            userName = "Rohan Mehta",
            rating = 4.0f,
            reviewText = "100W SuperVOOC charger in the box charges from 0 to 100% in under 26 mins! Great deal at Alshifa store.",
            reviewDate = "20 Jul 2026",
            isVerifiedPurchase = true,
            helpfulCount = 5
        )
    )

    // --- Device Buyback Brands & Popular Models ---
    val buybackBrands = listOf(
        BuybackBrand(
            brandName = "Apple",
            logoSymbol = "🍎",
            popularModels = listOf(
                BuybackModel("iPhone 15 Pro Max", 88000.0, "https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=500&auto=format&fit=crop"),
                BuybackModel("iPhone 15 Pro", 76000.0, "https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=500&auto=format&fit=crop"),
                BuybackModel("iPhone 15", 52000.0, "https://images.unsplash.com/photo-1510557880182-3d4d3cba35a5?w=500&auto=format&fit=crop"),
                BuybackModel("iPhone 14 Pro Max", 68000.0, "https://images.unsplash.com/photo-1663499482523-1c0c1bae4ce1?w=500&auto=format&fit=crop"),
                BuybackModel("iPhone 14", 42000.0, "https://images.unsplash.com/photo-1510557880182-3d4d3cba35a5?w=500&auto=format&fit=crop"),
                BuybackModel("iPhone 13", 35000.0, "https://images.unsplash.com/photo-1510557880182-3d4d3cba35a5?w=500&auto=format&fit=crop"),
                BuybackModel("iPhone 12", 25000.0, "https://images.unsplash.com/photo-1510557880182-3d4d3cba35a5?w=500&auto=format&fit=crop"),
                BuybackModel("iPhone 11", 17000.0, "https://images.unsplash.com/photo-1510557880182-3d4d3cba35a5?w=500&auto=format&fit=crop")
            )
        ),
        BuybackBrand(
            brandName = "Samsung",
            logoSymbol = "📱",
            popularModels = listOf(
                BuybackModel("Galaxy S24 Ultra", 82000.0, "https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?w=500&auto=format&fit=crop"),
                BuybackModel("Galaxy S23 Ultra", 58000.0, "https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?w=500&auto=format&fit=crop"),
                BuybackModel("Galaxy S22 Ultra", 38000.0, "https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?w=500&auto=format&fit=crop"),
                BuybackModel("Galaxy Z Fold 5", 72000.0, "https://images.unsplash.com/photo-1580910051074-3eb694886505?w=500&auto=format&fit=crop"),
                BuybackModel("Galaxy S21 FE 5G", 18000.0, "https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?w=500&auto=format&fit=crop"),
                BuybackModel("Galaxy A54 5G", 16000.0, "https://images.unsplash.com/photo-1580910051074-3eb694886505?w=500&auto=format&fit=crop")
            )
        ),
        BuybackBrand(
            brandName = "OnePlus",
            logoSymbol = "🔴",
            popularModels = listOf(
                BuybackModel("OnePlus 12 5G", 44000.0, "https://images.unsplash.com/photo-1565849904461-04a58ad377e0?w=500&auto=format&fit=crop"),
                BuybackModel("OnePlus 11 5G", 32000.0, "https://images.unsplash.com/photo-1565849904461-04a58ad377e0?w=500&auto=format&fit=crop"),
                BuybackModel("OnePlus 10 Pro", 24000.0, "https://images.unsplash.com/photo-1565849904461-04a58ad377e0?w=500&auto=format&fit=crop"),
                BuybackModel("OnePlus Nord 3 5G", 17000.0, "https://images.unsplash.com/photo-1565849904461-04a58ad377e0?w=500&auto=format&fit=crop"),
                BuybackModel("OnePlus 9 Pro", 18000.0, "https://images.unsplash.com/photo-1565849904461-04a58ad377e0?w=500&auto=format&fit=crop")
            )
        ),
        BuybackBrand(
            brandName = "Vivo",
            logoSymbol = "🔷",
            popularModels = listOf(
                BuybackModel("Vivo X100 Pro", 54000.0, "https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=500&auto=format&fit=crop"),
                BuybackModel("Vivo V30 Pro", 28000.0, "https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=500&auto=format&fit=crop"),
                BuybackModel("Vivo V29 5G", 21000.0, "https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=500&auto=format&fit=crop"),
                BuybackModel("Vivo T2 Pro 5G", 14000.0, "https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=500&auto=format&fit=crop")
            )
        ),
        BuybackBrand(
            brandName = "Oppo",
            logoSymbol = "🟢",
            popularModels = listOf(
                BuybackModel("Oppo Find N3 Flip", 48000.0, "https://images.unsplash.com/photo-1580910051074-3eb694886505?w=500&auto=format&fit=crop"),
                BuybackModel("Oppo Reno 11 Pro", 25000.0, "https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=500&auto=format&fit=crop"),
                BuybackModel("Oppo F25 Pro 5G", 16000.0, "https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=500&auto=format&fit=crop")
            )
        ),
        BuybackBrand(
            brandName = "Xiaomi / Redmi",
            logoSymbol = "🟠",
            popularModels = listOf(
                BuybackModel("Xiaomi 14 Ultra", 62000.0, "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=500&auto=format&fit=crop"),
                BuybackModel("Xiaomi 13 Pro", 36000.0, "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=500&auto=format&fit=crop"),
                BuybackModel("Redmi Note 13 Pro+ 5G", 19000.0, "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=500&auto=format&fit=crop"),
                BuybackModel("Redmi Note 12 Pro 5G", 13000.0, "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=500&auto=format&fit=crop")
            )
        ),
        BuybackBrand(
            brandName = "Realme",
            logoSymbol = "🟡",
            popularModels = listOf(
                BuybackModel("Realme GT 5 Pro", 32000.0, "https://images.unsplash.com/photo-1565849904461-04a58ad377e0?w=500&auto=format&fit=crop"),
                BuybackModel("Realme 12 Pro+ 5G", 18000.0, "https://images.unsplash.com/photo-1565849904461-04a58ad377e0?w=500&auto=format&fit=crop"),
                BuybackModel("Realme 11 Pro 5G", 12000.0, "https://images.unsplash.com/photo-1565849904461-04a58ad377e0?w=500&auto=format&fit=crop")
            )
        ),
        BuybackBrand(
            brandName = "Motorola",
            logoSymbol = "Ⓜ️",
            popularModels = listOf(
                BuybackModel("Moto Edge 50 Ultra", 42000.0, "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=500&auto=format&fit=crop"),
                BuybackModel("Moto Edge 40 Neo", 14000.0, "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=500&auto=format&fit=crop"),
                BuybackModel("Moto Razr 40 Ultra", 38000.0, "https://images.unsplash.com/photo-1580910051074-3eb694886505?w=500&auto=format&fit=crop")
            )
        ),
        BuybackBrand(
            brandName = "Nothing",
            logoSymbol = "⚙️",
            popularModels = listOf(
                BuybackModel("Nothing Phone (2)", 26000.0, "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=500&auto=format&fit=crop"),
                BuybackModel("Nothing Phone (2a)", 16000.0, "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=500&auto=format&fit=crop")
            )
        ),
        BuybackBrand(
            brandName = "Google",
            logoSymbol = "🌐",
            popularModels = listOf(
                BuybackModel("Pixel 8 Pro", 52000.0, "https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=500&auto=format&fit=crop"),
                BuybackModel("Pixel 8", 38000.0, "https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=500&auto=format&fit=crop"),
                BuybackModel("Pixel 7a", 22000.0, "https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=500&auto=format&fit=crop")
            )
        )
    )

    // Valuation calculation function
    fun calculateBuybackValuation(
        baseValue: Double,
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
        hasOriginalBox: Boolean
    ): Double {
        var current = baseValue

        // Display multiplier
        when (displayCondition) {
            "Flawless" -> current *= 1.00
            "Minor Scratches" -> current *= 0.88
            "Cracked Screen" -> current *= 0.55
            "Display Lines / Discoloration" -> current *= 0.42
            else -> current *= 0.80
        }

        // Functional checks
        if (!isTouchWorking) current *= 0.78
        if (!isCameraWorking) current *= 0.85
        if (!isSpeakerMicWorking) current *= 0.90
        if (!isChargingPortWorking) current *= 0.90
        if (!isBiometricsWorking) current *= 0.88
        if (isWaterDamaged) current *= 0.65
        if (wasRepairedBefore) current *= 0.90

        // Battery condition
        when (batteryHealth) {
            "Good (Above 85%)" -> current *= 1.00
            "Low (70% - 84%)" -> current *= 0.92
            "Bad (Below 70% / Draining Fast)" -> current *= 0.82
        }

        // Body scratches
        when (bodyCondition) {
            "Flawless" -> current *= 1.00
            "Minor Scratches" -> current *= 0.95
            "Major Scratches / Dents" -> current *= 0.82
        }

        // Accessories additions
        if (hasOriginalCharger) current += 800.0
        if (hasOriginalBox) current += 500.0

        return Math.max(1000.0, Math.round(current / 100.0) * 100.0)
    }

    // Initial Seeded Buyback Requests for Testing / Admin Preview
    val initialBuybackRequests = listOf(
        BuybackRequest(
            id = "BUY-84012",
            brand = "Apple",
            modelName = "iPhone 13",
            estimatedPrice = 28500.0,
            finalOfferedPrice = 29000.0,
            displayCondition = "Flawless",
            isTouchWorking = true,
            batteryHealth = "Good (Above 85%)",
            isCameraWorking = true,
            isSpeakerMicWorking = true,
            isChargingPortWorking = true,
            isBiometricsWorking = true,
            isWaterDamaged = false,
            bodyCondition = "Minor Scratches",
            wasRepairedBefore = false,
            hasOriginalCharger = true,
            hasOriginalBox = true,
            frontPhotoUrl = "https://images.unsplash.com/photo-1510557880182-3d4d3cba35a5?w=500&auto=format&fit=crop",
            backPhotoUrl = "https://images.unsplash.com/photo-1510557880182-3d4d3cba35a5?w=500&auto=format&fit=crop",
            screenOnPhotoUrl = "https://images.unsplash.com/photo-1510557880182-3d4d3cba35a5?w=500&auto=format&fit=crop",
            imeiPhotoUrl = "https://images.unsplash.com/photo-1510557880182-3d4d3cba35a5?w=500&auto=format&fit=crop",
            customerName = "Aamir Patel",
            customerPhone = "9820987654",
            customerAddress = "Sector 21, Building 4, Flat 302, Taloja Phase 2",
            fulfillmentType = "Doorstep Pickup Service",
            status = "Offer Approved",
            createdDate = "28 Jul 2026, 11:30 AM",
            updatedDate = "28 Jul 2026, 01:15 PM",
            adminNotes = "Device inspected at counter. Battery health 89%. Valuation approved for Rs. 29,000 cash."
        ),
        BuybackRequest(
            id = "BUY-84013",
            brand = "Samsung",
            modelName = "Galaxy S22 Ultra",
            estimatedPrice = 24000.0,
            finalOfferedPrice = 24000.0,
            displayCondition = "Minor Scratches",
            isTouchWorking = true,
            batteryHealth = "Low (70% - 84%)",
            isCameraWorking = true,
            isSpeakerMicWorking = true,
            isChargingPortWorking = true,
            isBiometricsWorking = true,
            isWaterDamaged = false,
            bodyCondition = "Minor Scratches",
            wasRepairedBefore = false,
            hasOriginalCharger = true,
            hasOriginalBox = false,
            frontPhotoUrl = "https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?w=500&auto=format&fit=crop",
            backPhotoUrl = "https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?w=500&auto=format&fit=crop",
            screenOnPhotoUrl = "https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?w=500&auto=format&fit=crop",
            imeiPhotoUrl = "https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?w=500&auto=format&fit=crop",
            customerName = "Sneha Kulkarni",
            customerPhone = "9876543210",
            customerAddress = "Shop Visit - Taloja Phase 2 Counter",
            fulfillmentType = "Visit Shop (Taloja Phase 2)",
            status = "Under Review",
            createdDate = "28 Jul 2026, 02:10 PM",
            updatedDate = "28 Jul 2026, 02:10 PM",
            adminNotes = "Customer visiting shop around 5 PM."
        )
    )
}


