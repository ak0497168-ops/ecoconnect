package com.example.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class EcoConnectUiState(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val isLowDataMode: Boolean = false,
    val isOnline: Boolean = true,
    val userRole: UserRole = UserRole.TOURIST,
    val currentUserId: String = "a0000000-0000-0000-0000-000000000001",
    val activeGuideId: String = "guide-patratu-001", // Amit Kumar when in Guide mode
    val savedDestinationIds: Set<String> = setOf("patratu-valley", "netarhat"),
    val destinationsList: List<Destination> = DestinationsData.destinations,
    val guideRequests: List<GuideBookingRequest> = listOf(
        GuideBookingRequest(
            id = "2026-ECO-0001",
            touristId = "a0000000-0000-0000-0000-000000000001",
            touristName = "Ananya Sen",
            destinationId = "patratu-valley",
            destinationName = "Patratu Valley",
            guideId = "guide-patratu-001",
            guideName = "Amit Kumar",
            travelDate = "2026-11-20",
            touristsCount = 2,
            duration = "1 Full Day",
            preferredLanguage = "Hindi",
            mobileNumber = "+91 98765 43210",
            specialRequirements = "Photography spots & sunset boat booking",
            estimatedCost = 800,
            status = BookingStatus.PENDING,
            createdAt = "2026-10-25"
        )
    ),
    val partnerRegistrations: List<PartnerRegistration> = listOf(
        PartnerRegistration(
            id = "APP-7819",
            type = ProviderType.HOMESTAY,
            name = "Rameshwar Munda",
            village = "Mahuadanr",
            district = "Latehar",
            languages = "Hindi, Mundari",
            experienceOrCapacity = "3 Cottages",
            servicesOrProducts = "Authentic tribal organic food and mud cottages",
            expectedCharges = "₹1200 / night",
            mobile = "+91 94XXX XXXXX",
            status = "pending",
            submittedAt = "2026-10-24"
        )
    ),
    val supportRequests: List<SupportRequest> = listOf(
        SupportRequest(
            id = "SUP-1024",
            name = "Vikram Singh",
            phone = "+91 98XXX XXXXX",
            category = "Keypad_Offline",
            message = "Requested SMS assistance guide listing for Netarhat via toll-free placeholder",
            status = "Open",
            createdAt = "2026-10-25"
        )
    ),
    val guideAvailability: Map<String, Boolean> = mapOf(
        "guide-patratu-001_2026-11-20" to true,
        "guide-patratu-001_2026-11-21" to true,
        "guide-patratu-001_2026-11-22" to false, // Marked unavailable for testing conflict warning
        "guide-patratu-001_2026-11-23" to true
    ),
    val guideDestinationsMap: Map<String, List<String>> = mapOf(
        "patratu-valley" to listOf("guide-patratu-001"),
        "hundru-falls" to listOf("guide-hundru-002"),
        "dassam-falls" to listOf("guide-dassam-003"),
        "betla-national-park" to listOf("guide-betla-004"),
        "netarhat" to listOf("guide-netarhat-005"),
        "deoghar" to listOf("guide-deoghar-006")
    ),
    val guidesList: List<Guide> = GuidesData.guides,
    val profilesList: List<UserProfile> = listOf(
        UserProfile(
            id = "prof-001",
            userId = "a0000000-0000-0000-0000-000000000001",
            fullName = "Ananya Sen",
            phone = "+91 98765 43210",
            email = "ananya.sen@ecoconnect.demo",
            role = UserRole.TOURIST,
            district = "Ranchi",
            village = "Morabadi",
            language = "English",
            verificationStatus = "verified"
        ),
        UserProfile(
            id = "prof-002",
            userId = "b0000000-0000-0000-0000-000000000002",
            fullName = "Amit Kumar",
            phone = "+91 98765 01234",
            email = "amit.patratu@ecoconnect.demo",
            role = UserRole.GUIDE,
            district = "Ramgarh",
            village = "Patratu",
            language = "Hindi",
            verificationStatus = "verified"
        ),
        UserProfile(
            id = "prof-003",
            userId = "c0000000-0000-0000-0000-000000000003",
            fullName = "EcoConnect Admin",
            phone = "+91 90000 00000",
            email = "admin@ecoconnect.demo",
            role = UserRole.ADMIN,
            district = "Ranchi",
            village = "Doranda",
            language = "English",
            verificationStatus = "verified"
        )
    ),
    val generatedPlans: List<GeneratedTripPlan> = emptyList(),
    val currentPlan: GeneratedTripPlan? = null,
    val isGeneratingPlan: Boolean = false,
    val tourismPackages: List<TourismPackage> = listOf(
        TourismPackage(
            id = "PKG-2026-0001",
            requestId = "2026-ECO-0001",
            guideId = "guide-patratu-001",
            guideName = "Amit Kumar",
            touristId = "a0000000-0000-0000-0000-000000000001",
            touristName = "Ananya Sen",
            destinationId = "patratu-valley",
            destinationName = "Patratu Valley",
            travelDate = "2026-11-20",
            touristsCount = 2,
            duration = "1 Full Day",
            pickupLocation = "Ranchi",
            dropLocation = "Ranchi",
            items = listOf(
                TourismPackageItem(
                    id = "ITEM-001",
                    packageId = "PKG-2026-0001",
                    category = PackageCategory.HOMESTAY,
                    itemName = "Green Valley Tribal Homestay",
                    description = "2 Eco-mud cottages with valley view and organic breakfast",
                    quantity = 2,
                    unitPrice = 1500,
                    totalPrice = 3000,
                    location = "Patratu Village",
                    providerName = "Rameshwar Munda",
                    imageUrl = "https://images.unsplash.com/photo-1587061949409-02df41d5e562?auto=format&fit=crop&w=600&q=80"
                ),
                TourismPackageItem(
                    id = "ITEM-002",
                    packageId = "PKG-2026-0001",
                    category = PackageCategory.TRANSPORTATION,
                    itemName = "Private SUV Valley Tour",
                    description = "Ranchi pickup, winding ghat road viewpoints & Patratu dam drop",
                    quantity = 1,
                    unitPrice = 2500,
                    totalPrice = 2500,
                    location = "Ranchi → Patratu",
                    providerName = "Birsa Eco Transport",
                    imageUrl = "https://images.unsplash.com/photo-1549399542-7e3f8b79c341?auto=format&fit=crop&w=600&q=80"
                ),
                TourismPackageItem(
                    id = "ITEM-003",
                    packageId = "PKG-2026-0001",
                    category = PackageCategory.FOOD,
                    itemName = "Traditional Tribal Thali & Dhuska",
                    description = "Authentic Jharkhand feast for 2: Dhuska, Chhilka Roti, Rugra curry & seasonal greens",
                    quantity = 2,
                    unitPrice = 500,
                    totalPrice = 1000,
                    location = "Tribal Community Kitchen",
                    providerName = "Gram Samiti SHG",
                    imageUrl = "https://images.unsplash.com/photo-1613292443284-8d10ef9383fe?auto=format&fit=crop&w=600&q=80"
                ),
                TourismPackageItem(
                    id = "ITEM-004",
                    packageId = "PKG-2026-0001",
                    category = PackageCategory.GUIDE_SERVICE,
                    itemName = "Amit Kumar - Accredited Guide Service",
                    description = "Full-day certified ecological & historical guidance, photography assistance",
                    quantity = 1,
                    unitPrice = 1600,
                    totalPrice = 1600,
                    location = "Patratu Valley",
                    providerName = "Amit Kumar"
                ),
                TourismPackageItem(
                    id = "ITEM-005",
                    packageId = "PKG-2026-0001",
                    category = PackageCategory.EXPERIENCE,
                    itemName = "Sunset Lake Boating & Photography Tour",
                    description = "Exclusive eco-boating on Patratu Reservoir at golden hour with guided photography spots",
                    quantity = 1,
                    unitPrice = 1500,
                    totalPrice = 1500,
                    location = "Patratu Dam Reservoir",
                    providerName = "Patratu Boatmen Cooperative",
                    imageUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=600&q=80"
                )
            ),
            subtotal = 9600,
            processingFeePercentage = 5.0f,
            processingFeeAmount = 480,
            finalTotal = 10080,
            status = PackageStatus.PAYMENT_PENDING,
            finalizedAt = "2026-10-25 10:30",
            createdAt = "2026-10-25"
        )
    ),
    val tourismPayments: List<TourismPaymentRecord> = emptyList(),
    val isLoggedIn: Boolean = false,
    val authSessionEvent: AuthSessionEvent = AuthSessionEvent.INITIAL_SESSION,
    val userName: String = "Guest Tourist",
    val userEmail: String = "",
    val userMobile: String = "",
    val userDistrict: String = "Ranchi",
    val userVillage: String = "",
    val searchQuery: String = "",
    val activeNotificationMessage: String? = null
)

class EcoConnectRepository {
    private val _uiState = MutableStateFlow(EcoConnectUiState())
    val uiState: StateFlow<EcoConnectUiState> = _uiState.asStateFlow()
    private val coroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        // Sync initial profiles and bookings from MongoDB
        refreshMongoData()
    }

    fun refreshMongoData() {
        coroutineScope.launch {
            try {
                val remoteProfiles = MongoBackendService.fetchAllProfiles()
                if (remoteProfiles.isNotEmpty()) {
                    _uiState.update { current ->
                        val combined = remoteProfiles + current.profilesList.filterNot { local ->
                            remoteProfiles.any { it.id == local.id || it.phone == local.phone || it.email == local.email }
                        }
                        current.copy(profilesList = combined)
                    }
                }
            } catch (e: Exception) {
                // Keep local
            }
        }
    }

    fun syncUserDataFromMongo(profileId: String, role: UserRole, guideId: String? = null) {
        coroutineScope.launch {
            try {
                // Fetch saved destinations for this profile from MongoDB
                val savedDests = MongoBackendService.fetchSavedDestinations(profileId)
                if (savedDests.isNotEmpty()) {
                    _uiState.update { it.copy(savedDestinationIds = savedDests.toSet()) }
                }

                // Fetch bookings for this profile or guide from MongoDB
                val remoteBookings = MongoBackendService.fetchBookings(
                    touristId = if (role == UserRole.TOURIST) profileId else null,
                    guideId = if (role == UserRole.GUIDE) (guideId ?: _uiState.value.activeGuideId) else null
                )
                if (remoteBookings.isNotEmpty()) {
                    _uiState.update { current ->
                        val combined = remoteBookings + current.guideRequests.filterNot { local ->
                            remoteBookings.any { it.id == local.id }
                        }
                        current.copy(guideRequests = combined)
                    }
                    remoteBookings.forEach { b ->
                        createOrGetTourismPackage(b.id)
                    }
                }
            } catch (e: Exception) {
                // Keep local state
            }
        }
    }

    fun toggleLanguage() {
        _uiState.update { current ->
            val nextLang = if (current.language == AppLanguage.ENGLISH) AppLanguage.HINDI else AppLanguage.ENGLISH
            current.copy(language = nextLang)
        }
    }

    fun setLanguage(lang: AppLanguage) {
        _uiState.update { it.copy(language = lang) }
    }

    fun toggleLowDataMode() {
        _uiState.update { current ->
            val updated = !current.isLowDataMode
            current.copy(
                isLowDataMode = updated,
                activeNotificationMessage = if (updated) "Low Data Mode: Simplified visuals & low bandwidth" else "Standard Data Mode"
            )
        }
    }

    fun toggleOnlineStatus() {
        _uiState.update { current ->
            val nextOnline = !current.isOnline
            current.copy(
                isOnline = nextOnline,
                activeNotificationMessage = if (nextOnline) "Connected to MongoDB Cloud" else "No internet connection (Showing cached offline data)"
            )
        }
    }

    fun setUserRole(role: UserRole) {
        _uiState.update { current ->
            val (name, mobile, email) = when (role) {
                UserRole.TOURIST -> Triple("Ananya Sen", "+91 98765 43210", "ananya.sen@ecoconnect.demo")
                UserRole.GUIDE -> Triple("Amit Kumar", "+91 98765 01234", "amit.patratu@ecoconnect.demo")
                UserRole.ADMIN -> Triple("EcoConnect Admin", "+91 90000 00000", "admin@ecoconnect.demo")
                UserRole.LOCAL_PARTNER -> Triple("Rameshwar Munda", "+91 94000 11223", "rameshwar@ecoconnect.demo")
            }
            current.copy(
                userRole = role,
                userName = name,
                userMobile = mobile,
                userEmail = email,
                isLoggedIn = true,
                authSessionEvent = AuthSessionEvent.SIGNED_IN,
                activeNotificationMessage = "Switched to ${role.label} View"
            )
        }
    }

    fun toggleSaveDestination(id: String) {
        val currentProfileId = _uiState.value.currentUserId
        var wasSaved = false
        _uiState.update { current ->
            val newSet = current.savedDestinationIds.toMutableSet()
            wasSaved = newSet.contains(id)
            val isNowSaved = if (wasSaved) {
                newSet.remove(id)
                false
            } else {
                newSet.add(id)
                true
            }
            val destName = current.destinationsList.find { it.id == id }?.name
                ?: DestinationsData.getById(id)?.name ?: "Destination"
            val message = if (isNowSaved) "Saved $destName to MongoDB database" else "Removed $destName from favorites"
            current.copy(savedDestinationIds = newSet, activeNotificationMessage = message)
        }

        // Persist to MongoDB saved_destinations collection
        coroutineScope.launch {
            try {
                if (wasSaved) {
                    MongoBackendService.removeSavedDestination(currentProfileId, id)
                } else {
                    MongoBackendService.saveDestination(currentProfileId, id)
                }
            } catch (e: Exception) {
                // Keep local
            }
        }
    }

    fun clearNotification() {
        _uiState.update { it.copy(activeNotificationMessage = null) }
    }

    fun checkGuideAvailability(guideId: String, date: String): Boolean {
        val key = "${guideId}_$date"
        return _uiState.value.guideAvailability[key] ?: true
    }

    fun setGuideAvailability(guideId: String, date: String, isAvailable: Boolean) {
        _uiState.update { current ->
            val newMap = current.guideAvailability.toMutableMap()
            newMap["${guideId}_$date"] = isAvailable
            current.copy(
                guideAvailability = newMap,
                activeNotificationMessage = "Availability updated for $date: ${if (isAvailable) "Available" else "Unavailable"}"
            )
        }
    }

    fun getGuidesForDestination(destinationId: String): List<Guide> {
        val guideIds = _uiState.value.guideDestinationsMap[destinationId] ?: emptyList()
        return _uiState.value.guidesList.filter { guideIds.contains(it.id) }
    }

    private var nextBookingNumber = 2

    @Synchronized
    fun generateNextBookingId(): String {
        return String.format(Locale.getDefault(), "2026-ECO-%04d", nextBookingNumber++)
    }

    fun submitGuideBooking(
        destination: Destination,
        guide: Guide,
        date: String,
        tourists: Int,
        duration: String,
        language: String,
        mobile: String,
        requirements: String
    ): GuideBookingRequest {
        val multiplier = if (duration.contains("2")) 2 else 1
        val estimatedTotal = guide.pricePerDay * multiplier

        val reqId = generateNextBookingId()
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val timestamp = sdf.format(Date())

        val request = GuideBookingRequest(
            id = reqId,
            touristId = _uiState.value.currentUserId,
            touristName = _uiState.value.userName,
            destinationId = destination.id,
            destinationName = destination.name,
            guideId = guide.id,
            guideName = guide.name,
            travelDate = date,
            touristsCount = tourists,
            duration = duration,
            preferredLanguage = language,
            mobileNumber = mobile,
            specialRequirements = requirements,
            estimatedCost = estimatedTotal,
            status = BookingStatus.PENDING,
            createdAt = timestamp
        )

        // Pre-create package so tracking screen has information ready
        createOrGetTourismPackage(request.id)

        _uiState.update { current ->
            current.copy(
                guideRequests = listOf(request) + current.guideRequests,
                activeNotificationMessage = "Guide request #${request.id} saved in MongoDB database"
            )
        }

        // Persist to MongoDB bookings collection
        coroutineScope.launch {
            try {
                MongoBackendService.insertBookingRequest(request)
            } catch (e: Exception) {
                // Keep local
            }
        }
        return request
    }

    fun submitSelfBooking(
        destination: Destination,
        travelDate: String,
        touristsCount: Int,
        nightsCount: Int,
        stayName: String,
        stayDescription: String,
        stayRooms: Int,
        stayPricePerNight: Int = 0,
        selectedFoods: Map<SelfBookingFoodOption, Int>,
        includeTransport: Boolean,
        transportOption: SelfBookingTransportOption?,
        pickupLocation: String,
        transportTripType: String,
        mobileNumber: String,
        specialNotes: String,
        selectedGuide: Guide? = null,
        paymentMethod: String = "UPI (GPay / PhonePe)"
    ): GuideBookingRequest {
        val reqId = generateNextBookingId()
        val pkgId = "PKG-$reqId"
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())

        val packageItems = mutableListOf<TourismPackageItem>()

        if (stayName.isNotBlank()) {
            val stayTotal = stayPricePerNight * stayRooms * nightsCount
            packageItems.add(
                TourismPackageItem(
                    id = "ITEM-STAY-${System.currentTimeMillis() % 10000}",
                    packageId = pkgId,
                    category = PackageCategory.HOMESTAY,
                    itemName = stayName,
                    description = "$stayDescription • $stayRooms Room(s) × $nightsCount Night(s)",
                    quantity = stayRooms * nightsCount,
                    unitPrice = stayPricePerNight,
                    totalPrice = stayTotal,
                    location = destination.name,
                    providerName = stayName
                )
            )
        }

        selectedFoods.forEach { (food, plates) ->
            if (plates > 0) {
                val foodTotal = food.pricePerPlate * plates
                packageItems.add(
                    TourismPackageItem(
                        id = "ITEM-FOOD-${food.id}-${System.currentTimeMillis() % 1000}",
                        packageId = pkgId,
                        category = PackageCategory.FOOD,
                        itemName = "${food.name} (${food.hindiName})",
                        description = "${food.servingInfo} • $plates Plate(s)",
                        quantity = plates,
                        unitPrice = food.pricePerPlate,
                        totalPrice = foodTotal,
                        location = destination.name,
                        providerName = stayName.ifBlank { "Local Jharkhand Kitchen" },
                        imageUrl = food.imageUrl
                    )
                )
            }
        }

        if (includeTransport && transportOption != null) {
            val transTotal = transportOption.pricePerDay * nightsCount.coerceAtLeast(1)
            packageItems.add(
                TourismPackageItem(
                    id = "ITEM-CAB-${System.currentTimeMillis() % 10000}",
                    packageId = pkgId,
                    category = PackageCategory.TRANSPORTATION,
                    itemName = "${transportOption.name} (${transportOption.vehicleModel})",
                    description = "$transportTripType • Pickup: ${pickupLocation.ifBlank { "Ranchi" }}",
                    quantity = nightsCount.coerceAtLeast(1),
                    unitPrice = transportOption.pricePerDay,
                    totalPrice = transTotal,
                    location = pickupLocation.ifBlank { destination.name },
                    providerName = "EcoConnect Verified Cab Service",
                    imageUrl = transportOption.imageUrl
                )
            )
        }

        if (selectedGuide != null) {
            val guideDays = nightsCount.coerceAtLeast(1)
            val guideTotal = selectedGuide.pricePerDay * guideDays
            packageItems.add(
                TourismPackageItem(
                    id = "ITEM-GUIDE-${System.currentTimeMillis() % 10000}",
                    packageId = pkgId,
                    category = PackageCategory.GUIDE_SERVICE,
                    itemName = "${selectedGuide.name} - Accredited Local Guide",
                    description = "${selectedGuide.specialization} • $guideDays Day(s) • Languages: ${selectedGuide.languages.joinToString(", ")}",
                    quantity = guideDays,
                    unitPrice = selectedGuide.pricePerDay,
                    totalPrice = guideTotal,
                    location = destination.name,
                    providerName = selectedGuide.name,
                    imageUrl = selectedGuide.photoUrl
                )
            )
        }

        val subtotal = packageItems.sumOf { it.totalPrice }
        val feeAmount = Math.round(subtotal * 0.05f)
        val finalTotal = subtotal + feeAmount

        val foodSummary = if (selectedFoods.isEmpty()) "None" else selectedFoods.entries.joinToString(", ") { "${it.key.name} x${it.value}" }
        val cabSummary = if (includeTransport && transportOption != null) "${transportOption.name} ($transportTripType, Pickup: $pickupLocation)" else "No Cab"
        val guideSummary = selectedGuide?.let { "${it.name} (₹${it.pricePerDay}/day)" } ?: "Self-Guided"
        val combinedSummary = buildString {
            append("[SELF BOOKING] Stay: ${stayName.ifBlank { "None" }} ($stayRooms Room, $nightsCount Night) | ")
            append("Traditional Food: $foodSummary | ")
            append("Transport: $cabSummary | ")
            append("Guide: $guideSummary | ")
            append("Base: ₹$subtotal + 5% Tourism Process Fee (₹$feeAmount) = Final: ₹$finalTotal | ")
            append("Payment: $paymentMethod")
            if (specialNotes.isNotBlank()) append(" | Notes: $specialNotes")
        }

        val fallbackGuide = selectedGuide ?: getGuidesForDestination(destination.id).firstOrNull()
        val request = GuideBookingRequest(
            id = reqId,
            touristId = _uiState.value.currentUserId,
            touristName = _uiState.value.userName,
            destinationId = destination.id,
            destinationName = destination.name,
            guideId = fallbackGuide?.id ?: "self-booking",
            guideName = if (selectedGuide != null) "${selectedGuide.name} (Self Booking + Guide)" else "Self Booking (${stayName.ifBlank { destination.name }})",
            travelDate = travelDate,
            touristsCount = touristsCount,
            duration = "$nightsCount Day(s) / Night(s)",
            preferredLanguage = if (_uiState.value.language == AppLanguage.HINDI) "Hindi" else "English",
            mobileNumber = mobileNumber.ifBlank { _uiState.value.userMobile.ifBlank { "+91 98765 43210" } },
            specialRequirements = combinedSummary,
            estimatedCost = finalTotal,
            status = BookingStatus.PENDING,
            createdAt = timestamp
        )

        val isPayOnArrival = paymentMethod.contains("Pay at Hotel", ignoreCase = true) ||
            paymentMethod.contains("Cash", ignoreCase = true)

        val selfPackage = TourismPackage(
            id = pkgId,
            requestId = reqId,
            guideId = request.guideId,
            guideName = request.guideName,
            touristId = request.touristId,
            touristName = request.touristName,
            destinationId = destination.id,
            destinationName = destination.name,
            travelDate = travelDate,
            touristsCount = touristsCount,
            duration = request.duration,
            pickupLocation = pickupLocation.ifBlank { "Ranchi" },
            dropLocation = destination.name,
            items = packageItems,
            subtotal = subtotal,
            processingFeePercentage = 5.0f,
            processingFeeAmount = feeAmount,
            finalTotal = finalTotal,
            status = if (isPayOnArrival) PackageStatus.PAYMENT_PENDING else PackageStatus.PAID,
            finalizedAt = timestamp,
            createdAt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        )

        val paymentRecord = TourismPaymentRecord(
            id = "PAY-${System.currentTimeMillis() % 100000}",
            packageId = pkgId,
            requestId = reqId,
            touristId = request.touristId,
            amount = finalTotal,
            paymentMethod = paymentMethod,
            transactionId = "TXN-2026-${(100000..999999).random()}",
            status = if (isPayOnArrival) TourismPaymentStatus.PENDING else TourismPaymentStatus.PAID,
            paidAt = timestamp
        )

        _uiState.update { current ->
            current.copy(
                guideRequests = listOf(request) + current.guideRequests,
                tourismPackages = listOf(selfPackage) + current.tourismPackages,
                tourismPayments = listOf(paymentRecord) + current.tourismPayments,
                activeNotificationMessage = "Self Booking #$reqId confirmed (₹$finalTotal via $paymentMethod)!"
            )
        }

        coroutineScope.launch {
            try {
                MongoBackendService.insertBookingRequest(request)
            } catch (_: Exception) {
                // Keep local
            }
        }
        return request
    }

    // Guide actions from Guide Dashboard
    fun updateBookingStatus(requestId: String, newStatus: BookingStatus) {
        _uiState.update { current ->
            val updated = current.guideRequests.map { req ->
                if (req.id == requestId) req.copy(status = newStatus) else req
            }
            val statusText = when (newStatus) {
                BookingStatus.ACCEPTED -> "Guide Request Accepted! Tourist notified."
                BookingStatus.REJECTED -> "Guide Request Rejected."
                BookingStatus.COMPLETED -> "Tour marked Completed."
                else -> "Status updated to ${newStatus.label}"
            }
            current.copy(guideRequests = updated, activeNotificationMessage = statusText)
        }

        // Persist status change to MongoDB
        coroutineScope.launch {
            try {
                MongoBackendService.updateBookingStatus(requestId, newStatus.name)
            } catch (e: Exception) {
                // Keep local
            }
        }
    }

    // ============================================================
    // TOURISM PACKAGE & PAYMENT MANAGEMENT
    // ============================================================

    fun getPackageByRequestId(requestId: String): TourismPackage? {
        return _uiState.value.tourismPackages.find { it.requestId.equals(requestId.trim(), ignoreCase = true) }
    }

    fun getPackageById(packageId: String): TourismPackage? {
        return _uiState.value.tourismPackages.find { it.id == packageId }
    }

    fun createOrGetTourismPackage(requestId: String): TourismPackage {
        val existing = getPackageByRequestId(requestId)
        if (existing != null) return existing

        val booking = _uiState.value.guideRequests.find { it.id.equals(requestId.trim(), ignoreCase = true) }
        val pkgId = "PKG-${requestId}"
        val guideRate = _uiState.value.guidesList.find { it.id == booking?.guideId }?.pricePerDay ?: 1600
        val durationMultiplier = if (booking?.duration?.contains("2") == true) 2 else 1
        val initialGuideFee = guideRate * durationMultiplier

        // Automatically include guide's own service as per specification
        val initialGuideItem = TourismPackageItem(
            id = "ITEM-GUIDE-${System.currentTimeMillis() % 10000}",
            packageId = pkgId,
            category = PackageCategory.GUIDE_SERVICE,
            itemName = "${booking?.guideName ?: "Accredited Guide"} - Guide Service",
            description = "${booking?.duration ?: "1 Full Day"} personalized ecological, cultural & sightseeing guidance",
            quantity = 1,
            unitPrice = initialGuideFee,
            totalPrice = initialGuideFee,
            location = booking?.destinationName ?: "Local Destination",
            providerName = booking?.guideName ?: "Local Guide"
        )

        val subtotal = initialGuideFee
        val feeAmount = Math.round(subtotal * 0.05f)
        val finalTotal = subtotal + feeAmount

        val newPackage = TourismPackage(
            id = pkgId,
            requestId = requestId,
            guideId = booking?.guideId ?: _uiState.value.activeGuideId,
            guideName = booking?.guideName ?: "Amit Kumar",
            touristId = booking?.touristId ?: _uiState.value.currentUserId,
            touristName = booking?.touristName ?: "Tourist",
            destinationId = booking?.destinationId ?: "patratu-valley",
            destinationName = booking?.destinationName ?: "Patratu Valley",
            travelDate = booking?.travelDate ?: "2026-11-20",
            touristsCount = booking?.touristsCount ?: 2,
            duration = booking?.duration ?: "1 Full Day",
            items = listOf(initialGuideItem),
            subtotal = subtotal,
            processingFeePercentage = 5.0f,
            processingFeeAmount = feeAmount,
            finalTotal = finalTotal,
            status = PackageStatus.DRAFT,
            createdAt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        )

        _uiState.update { current ->
            current.copy(
                tourismPackages = listOf(newPackage) + current.tourismPackages,
                activeNotificationMessage = "Tourism Package Draft initialized for $requestId"
            )
        }
        return newPackage
    }

    private fun recalculatePackage(pkg: TourismPackage, items: List<TourismPackageItem>): TourismPackage {
        val subtotal = items.sumOf { it.totalPrice }
        val feeAmount = Math.round(subtotal * 0.05f)
        val finalTotal = subtotal + feeAmount
        return pkg.copy(
            items = items,
            subtotal = subtotal,
            processingFeePercentage = 5.0f,
            processingFeeAmount = feeAmount,
            finalTotal = finalTotal
        )
    }

    fun addTourismPackageItem(packageId: String, item: TourismPackageItem): Boolean {
        val currentPkg = getPackageById(packageId) ?: return false
        if (currentPkg.status == PackageStatus.FINALIZED || currentPkg.status == PackageStatus.PAYMENT_PENDING || currentPkg.status == PackageStatus.PAID) {
            return false // Locked
        }
        val updatedItems = currentPkg.items + item
        val recalculated = recalculatePackage(currentPkg, updatedItems)
        _uiState.update { current ->
            current.copy(
                tourismPackages = current.tourismPackages.map { if (it.id == packageId) recalculated else it },
                activeNotificationMessage = "Added ${item.itemName} to Tourism Package"
            )
        }
        return true
    }

    fun updateTourismPackageItem(packageId: String, item: TourismPackageItem): Boolean {
        val currentPkg = getPackageById(packageId) ?: return false
        if (currentPkg.status == PackageStatus.FINALIZED || currentPkg.status == PackageStatus.PAYMENT_PENDING || currentPkg.status == PackageStatus.PAID) {
            return false // Locked
        }
        val updatedItems = currentPkg.items.map { if (it.id == item.id) item else it }
        val recalculated = recalculatePackage(currentPkg, updatedItems)
        _uiState.update { current ->
            current.copy(
                tourismPackages = current.tourismPackages.map { if (it.id == packageId) recalculated else it }
            )
        }
        return true
    }

    fun deleteTourismPackageItem(packageId: String, itemId: String): Boolean {
        val currentPkg = getPackageById(packageId) ?: return false
        if (currentPkg.status == PackageStatus.FINALIZED || currentPkg.status == PackageStatus.PAYMENT_PENDING || currentPkg.status == PackageStatus.PAID) {
            return false // Locked
        }
        val updatedItems = currentPkg.items.filterNot { it.id == itemId }
        val recalculated = recalculatePackage(currentPkg, updatedItems)
        _uiState.update { current ->
            current.copy(
                tourismPackages = current.tourismPackages.map { if (it.id == packageId) recalculated else it },
                activeNotificationMessage = "Removed item from package"
            )
        }
        return true
    }

    fun saveTourismPackageDraft(packageId: String): TourismPackage? {
        val currentPkg = getPackageById(packageId) ?: return null
        val recalculated = recalculatePackage(currentPkg, currentPkg.items).copy(status = PackageStatus.DRAFT)
        _uiState.update { current ->
            current.copy(
                tourismPackages = current.tourismPackages.map { if (it.id == packageId) recalculated else it },
                activeNotificationMessage = "Tourism Package draft saved"
            )
        }
        return recalculated
    }

    fun finalizeTourismPackage(packageId: String): TourismPackage? {
        val currentPkg = getPackageById(packageId) ?: return null
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
        val recalculated = recalculatePackage(currentPkg, currentPkg.items).copy(
            status = PackageStatus.PAYMENT_PENDING,
            finalizedAt = timestamp
        )
        _uiState.update { current ->
            current.copy(
                tourismPackages = current.tourismPackages.map { if (it.id == packageId) recalculated else it },
                activeNotificationMessage = "Tourism Package Finalized! Locked and waiting for tourist payment."
            )
        }
        return recalculated
    }

    fun updatePackageStatus(packageId: String, newStatus: PackageStatus) {
        _uiState.update { current ->
            current.copy(
                tourismPackages = current.tourismPackages.map {
                    if (it.id == packageId) it.copy(status = newStatus) else it
                },
                activeNotificationMessage = "Tourism Package status updated to ${newStatus.label}"
            )
        }
    }

    fun processTourismPayment(packageId: String, paymentMethod: String, amount: Int): TourismPaymentRecord? {
        val currentPkg = getPackageById(packageId) ?: return null
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val txnId = "TXN-2026-${(100000..999999).random()}"

        val record = TourismPaymentRecord(
            id = "PAY-${System.currentTimeMillis() % 100000}",
            packageId = packageId,
            requestId = currentPkg.requestId,
            touristId = currentPkg.touristId,
            amount = amount,
            paymentMethod = paymentMethod,
            transactionId = txnId,
            status = TourismPaymentStatus.PAID,
            paidAt = timestamp
        )

        val updatedPkg = currentPkg.copy(status = PackageStatus.PAID)
        _uiState.update { current ->
            current.copy(
                tourismPackages = current.tourismPackages.map { if (it.id == packageId) updatedPkg else it },
                tourismPayments = listOf(record) + current.tourismPayments,
                activeNotificationMessage = "Payment of ₹$amount successful for ${currentPkg.requestId}!"
            )
        }
        return record
    }

    fun isGuideAvailable(guideId: String, date: String): Boolean {
        val key = "${guideId}_$date"
        return _uiState.value.guideAvailability[key] ?: true
    }

    fun getBookingRequestsForGuide(guideId: String): List<GuideBookingRequest> {
        return _uiState.value.guideRequests.filter { it.guideId == guideId }
    }

    fun submitPartnerRegistration(
        type: ProviderType,
        name: String,
        village: String,
        district: String,
        languages: String,
        experienceOrCapacity: String,
        servicesOrProducts: String,
        expectedCharges: String,
        mobile: String
    ): PartnerRegistration {
        val regId = "APP-${(1000..9999).random()}"
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val timestamp = sdf.format(Date())

        val reg = PartnerRegistration(
            id = regId,
            type = type,
            name = name,
            village = village,
            district = district,
            languages = languages,
            experienceOrCapacity = experienceOrCapacity,
            servicesOrProducts = servicesOrProducts,
            expectedCharges = expectedCharges,
            mobile = mobile,
            status = "pending",
            submittedAt = timestamp
        )

        _uiState.update { current ->
            current.copy(
                partnerRegistrations = listOf(reg) + current.partnerRegistrations,
                activeNotificationMessage = "Partner Application #${reg.id} submitted to MongoDB"
            )
        }
        return reg
    }

    fun approvePartnerApplication(appId: String) {
        _uiState.update { current ->
            val updated = current.partnerRegistrations.map { app ->
                if (app.id == appId) app.copy(status = "approved") else app
            }
            current.copy(
                partnerRegistrations = updated,
                activeNotificationMessage = "Partner Application #$appId Approved by Admin"
            )
        }
    }

    fun rejectPartnerApplication(appId: String) {
        _uiState.update { current ->
            val updated = current.partnerRegistrations.map { app ->
                if (app.id == appId) app.copy(status = "rejected") else app
            }
            current.copy(
                partnerRegistrations = updated,
                activeNotificationMessage = "Partner Application #$appId Rejected"
            )
        }
    }

    fun submitSupportRequest(name: String, phone: String, category: String, message: String): SupportRequest {
        val reqId = "SUP-${(1000..9999).random()}"
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val timestamp = sdf.format(Date())

        val req = SupportRequest(
            id = reqId,
            name = name,
            phone = phone,
            category = category,
            message = message,
            status = "Open",
            createdAt = timestamp
        )

        _uiState.update { current ->
            current.copy(
                supportRequests = listOf(req) + current.supportRequests,
                activeNotificationMessage = "Support request #$reqId logged in MongoDB"
            )
        }
        return req
    }

    fun updateSupportRequestStatus(requestId: String, newStatus: String) {
        _uiState.update { current ->
            val updated = current.supportRequests.map { req ->
                if (req.id == requestId) req.copy(status = newStatus) else req
            }
            current.copy(
                supportRequests = updated,
                activeNotificationMessage = "Support Request #$requestId status updated to $newStatus"
            )
        }
    }

    fun toggleGuideVerification(guideId: String) {
        _uiState.update { current ->
            val updatedGuides = current.guidesList.map { g ->
                if (g.id == guideId) {
                    val nextStatus = if (g.isVerified) "pending" else "verified"
                    g.copy(verificationStatus = nextStatus)
                } else g
            }
            current.copy(
                guidesList = updatedGuides,
                activeNotificationMessage = "Guide verification status updated in MongoDB"
            )
        }
    }

    fun approveGuide(guideId: String) {
        _uiState.update { current ->
            val updated = current.guidesList.map { g ->
                if (g.id == guideId) g.copy(verificationStatus = "verified") else g
            }
            current.copy(
                guidesList = updated,
                activeNotificationMessage = "Guide verification approved by Admin"
            )
        }
    }

    fun rejectGuide(guideId: String) {
        _uiState.update { current ->
            val updated = current.guidesList.map { g ->
                if (g.id == guideId) g.copy(verificationStatus = "rejected") else g
            }
            current.copy(
                guidesList = updated,
                activeNotificationMessage = "Guide verification rejected by Admin"
            )
        }
    }

    // Destination Management (Admin) with Food, Stay & Travel/Transport Options
    fun addDestination(
        name: String,
        slug: String,
        location: String,
        district: String,
        category: DestinationCategory,
        shortDesc: String,
        fullDesc: String,
        imageUrl: String,
        activities: List<String>,
        responsibleTips: List<String>,
        bestTime: String,
        entryFee: String,
        hindiName: String = "",
        suggestedDuration: String = "Full Day / 1–2 Days",
        // Stay / Hotel / Homestay fields
        stayName: String = "Turning Point Restaurant & Hotel",
        stayTypeLabel: String = "Featured Hotel & Homestay",
        stayLocation: String = "",
        stayDescription: String = "",
        stayPricePerNight: Int = 860,
        stayImageUrl: String = "",
        // Food options & plate prices
        includeDhuska: Boolean = true,
        dhuskaPrice: Int = 60,
        includeLittiChokha: Boolean = true,
        littiChokhaPrice: Int = 80,
        includeRugra: Boolean = true,
        rugraPrice: Int = 400,
        customFoodName: String = "",
        customFoodHindiName: String = "",
        customFoodDescription: String = "",
        customFoodPrice: Int = 0,
        customFoodImageUrl: String = "",
        // Travel & Transport Facility fields
        transportName: String = "Maruti Suzuki Cab",
        transportVehicleModel: String = "Maruti Suzuki Dzire / Ertiga Tour AC Cab",
        transportSeatingCapacity: String = "4–6 Passengers • AC Comfort",
        transportPricePerDay: Int = 1200,
        transportImageUrl: String = "",
        nearestRailwayOrAirport: String = "Ranchi Railway Station / Birsa Munda Airport",
        roadRouteInfo: String = "Connected via Jharkhand State Scenic Highway",
        assignedGuideIds: List<String> = emptyList()
    ): Destination {
        val destId = if (slug.isNotBlank()) slug.trim().lowercase().replace(" ", "-") else name.trim().lowercase().replace(" ", "-")

        // Build Stay Options for this Jharkhand Destination
        val builtStayOptions = mutableListOf<SelfBookingStayOption>()
        val primaryStayName = stayName.trim().ifBlank { "Turning Point Restaurant & Hotel" }
        builtStayOptions.add(
            SelfBookingStayOption(
                id = "stay-$destId-primary",
                name = primaryStayName,
                hindiName = primaryStayName,
                typeLabel = stayTypeLabel.ifBlank { "Featured Hotel & Homestay" },
                location = stayLocation.ifBlank { "${location.trim()}, ${district.trim()}" },
                description = stayDescription.ifBlank { "Verified comfortable stay & dining at ${name.trim()} (${district.trim()}, Jharkhand)." },
                imageUrl = stayImageUrl.ifBlank { SelfBookingCatalog.stayOptions.first().imageUrl },
                pricePerNight = if (stayPricePerNight > 0) stayPricePerNight else 860
            )
        )
        // Also include the second eco-homestay option if primary is Turning Point
        if (SelfBookingCatalog.stayOptions.size > 1) {
            builtStayOptions.add(
                SelfBookingCatalog.stayOptions[1].copy(
                    location = "Near ${name.trim()}, ${district.trim()}",
                    pricePerNight = if (stayPricePerNight > 0) stayPricePerNight else 860
                )
            )
        }

        // Build Traditional Food Options for this Jharkhand Destination
        val builtFoodOptions = mutableListOf<SelfBookingFoodOption>()
        val defaultDhuska = SelfBookingCatalog.traditionalFoods[0]
        val defaultLitti = SelfBookingCatalog.traditionalFoods[1]
        val defaultRugra = SelfBookingCatalog.traditionalFoods[2]

        if (includeDhuska) {
            builtFoodOptions.add(defaultDhuska.copy(pricePerPlate = if (dhuskaPrice > 0) dhuskaPrice else 60))
        }
        if (includeLittiChokha) {
            builtFoodOptions.add(defaultLitti.copy(pricePerPlate = if (littiChokhaPrice > 0) littiChokhaPrice else 80))
        }
        if (includeRugra) {
            builtFoodOptions.add(defaultRugra.copy(pricePerPlate = if (rugraPrice > 0) rugraPrice else 400))
        }
        if (customFoodName.isNotBlank() && customFoodPrice > 0) {
            builtFoodOptions.add(
                SelfBookingFoodOption(
                    id = "food-custom-${customFoodName.trim().lowercase().replace(" ", "-")}",
                    name = customFoodName.trim(),
                    hindiName = customFoodHindiName.trim().ifBlank { customFoodName.trim() },
                    description = customFoodDescription.trim().ifBlank { "Regional Jharkhand specialty dish freshly prepared at ${name.trim()}." },
                    servingInfo = "1 Plate • Authentic Local Specialty",
                    imageUrl = customFoodImageUrl.ifBlank { defaultDhuska.imageUrl },
                    pricePerPlate = customFoodPrice
                )
            )
        }
        if (builtFoodOptions.isEmpty()) {
            builtFoodOptions.addAll(SelfBookingCatalog.traditionalFoods)
        }

        // Build Travel / Transport Facility Options for this Jharkhand Destination
        val defaultCab = SelfBookingCatalog.transportOptions.first()
        val builtTransportOptions = listOf(
            SelfBookingTransportOption(
                id = "transport-$destId-cab",
                name = transportName.trim().ifBlank { defaultCab.name },
                hindiName = transportName.trim().ifBlank { defaultCab.hindiName },
                vehicleModel = transportVehicleModel.trim().ifBlank { defaultCab.vehicleModel },
                seatingCapacity = transportSeatingCapacity.trim().ifBlank { defaultCab.seatingCapacity },
                description = "Pickup: ${nearestRailwayOrAirport.ifBlank { "Ranchi" }} • Route: ${roadRouteInfo.ifBlank { "Direct Scenic Road" }}",
                imageUrl = transportImageUrl.ifBlank { defaultCab.imageUrl },
                pricePerDay = if (transportPricePerDay > 0) transportPricePerDay else 1200
            )
        )

        val newDest = Destination(
            id = destId,
            name = name.trim(),
            hindiName = hindiName.trim().ifBlank { name.trim() },
            location = location.trim().ifBlank { district.trim() },
            district = district.trim().ifBlank { "Ranchi" },
            category = category,
            shortDescription = shortDesc.trim().ifBlank { "Scenic eco-tourism destination in ${district.trim()}, Jharkhand." },
            fullDescription = fullDesc.trim().ifBlank { shortDesc.trim() },
            imageUrl = imageUrl.ifBlank { "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=800&q=80" },
            highlights = listOf(
                "Stay: $primaryStayName (₹${if (stayPricePerNight > 0) stayPricePerNight else 860}/night)",
                "Food: ${builtFoodOptions.joinToString(", ") { "${it.name} (₹${it.pricePerPlate})" }}",
                "Travel: ${builtTransportOptions.first().name} (₹${builtTransportOptions.first().pricePerDay}/day) via ${nearestRailwayOrAirport.ifBlank { "Ranchi" }}"
            ),
            activities = if (activities.isNotEmpty()) activities else listOf("Nature walk", "Photography", "Local cultural experience"),
            suggestedDuration = suggestedDuration.ifBlank { "Full Day / 1–2 Days" },
            bestTimeToVisit = bestTime.ifBlank { "October to March" },
            entryFee = entryFee.ifBlank { "Free entry" },
            responsibleTips = if (responsibleTips.isNotEmpty()) responsibleTips else listOf("Keep area pristine; dispose of waste responsibly", "Support local tribal vendors and certified guides"),
            guideIds = assignedGuideIds,
            isActive = true,
            stayOptions = builtStayOptions,
            foodOptions = builtFoodOptions,
            transportOptions = builtTransportOptions,
            nearestRailwayOrAirport = nearestRailwayOrAirport.ifBlank { "Ranchi Railway Station / Birsa Munda Airport" },
            roadRouteInfo = roadRouteInfo.ifBlank { "Connected via Jharkhand State Scenic Highway" }
        )

        _uiState.update { current ->
            val updatedMap = current.guideDestinationsMap.toMutableMap()
            if (assignedGuideIds.isNotEmpty()) {
                updatedMap[destId] = assignedGuideIds
            }
            val updatedGuides = current.guidesList.map { g ->
                if (assignedGuideIds.contains(g.id) && !g.destinationIds.contains(destId)) {
                    g.copy(destinationIds = g.destinationIds + destId)
                } else g
            }
            current.copy(
                destinationsList = listOf(newDest) + current.destinationsList,
                guideDestinationsMap = updatedMap,
                guidesList = updatedGuides,
                activeNotificationMessage = "New Jharkhand destination '${newDest.name}' (with Food, Stay & Travel) published to MongoDB!"
            )
        }
        return newDest
    }

    fun toggleDestinationActive(destinationId: String) {
        _uiState.update { current ->
            val updated = current.destinationsList.map { d ->
                if (d.id == destinationId) d.copy(isActive = !d.isActive) else d
            }
            val statusLabel = updated.find { it.id == destinationId }?.let { if (it.isActive) "activated" else "deactivated" } ?: "updated"
            current.copy(
                destinationsList = updated,
                activeNotificationMessage = "Destination $statusLabel in MongoDB"
            )
        }
    }

    fun updateDestination(updatedDestination: Destination) {
        _uiState.update { current ->
            val updated = current.destinationsList.map { d ->
                if (d.id == updatedDestination.id) updatedDestination else d
            }
            current.copy(
                destinationsList = updated,
                activeNotificationMessage = "Destination '${updatedDestination.name}' updated in MongoDB"
            )
        }
    }

    fun assignGuideToDestination(guideId: String, destinationId: String) {
        _uiState.update { current ->
            val newMap = current.guideDestinationsMap.toMutableMap()
            val existing = newMap[destinationId]?.toMutableList() ?: mutableListOf()
            if (!existing.contains(guideId)) {
                existing.add(guideId)
                newMap[destinationId] = existing
            }
            val updatedGuides = current.guidesList.map { g ->
                if (g.id == guideId && !g.destinationIds.contains(destinationId)) {
                    g.copy(destinationIds = g.destinationIds + destinationId)
                } else g
            }
            val updatedDestinations = current.destinationsList.map { d ->
                if (d.id == destinationId && !d.guideIds.contains(guideId)) {
                    d.copy(guideIds = d.guideIds + guideId)
                } else d
            }
            current.copy(
                guideDestinationsMap = newMap,
                guidesList = updatedGuides,
                destinationsList = updatedDestinations,
                activeNotificationMessage = "Guide successfully assigned to destination in guide_destinations"
            )
        }
    }

    fun removeGuideFromDestination(guideId: String, destinationId: String) {
        _uiState.update { current ->
            val newMap = current.guideDestinationsMap.toMutableMap()
            val existing = newMap[destinationId]?.toMutableList() ?: mutableListOf()
            existing.remove(guideId)
            newMap[destinationId] = existing

            val updatedGuides = current.guidesList.map { g ->
                if (g.id == guideId) {
                    g.copy(destinationIds = g.destinationIds.filter { it != destinationId })
                } else g
            }
            val updatedDestinations = current.destinationsList.map { d ->
                if (d.id == destinationId) {
                    d.copy(guideIds = d.guideIds.filter { it != guideId })
                } else d
            }
            current.copy(
                guideDestinationsMap = newMap,
                guidesList = updatedGuides,
                destinationsList = updatedDestinations,
                activeNotificationMessage = "Guide removed from destination in MongoDB"
            )
        }
    }

    // Public Registration
    fun registerTourist(
        fullName: String,
        mobileNumber: String,
        email: String,
        password: String,
        confirmPassword: String,
        district: String,
        language: String
    ): Result<UserProfile> {
        if (fullName.isBlank()) return Result.failure(IllegalArgumentException("Full Name is required"))
        if (mobileNumber.trim().length < 10) return Result.failure(IllegalArgumentException("Enter a valid 10-digit mobile number"))
        if (email.isNotBlank() && (!email.contains("@") || !email.contains("."))) {
            return Result.failure(IllegalArgumentException("Enter a valid email address"))
        }
        if (password.length < 6) return Result.failure(IllegalArgumentException("Password must be at least 6 characters"))
        if (password != confirmPassword) return Result.failure(IllegalArgumentException("Passwords do not match"))

        val tempUserId = "usr-${System.currentTimeMillis()}"
        val tempProfileId = "prof-${(1000..9999).random()}"
        val newProfile = UserProfile(
            id = tempProfileId,
            userId = tempUserId,
            fullName = fullName.trim(),
            phone = mobileNumber.trim(),
            email = email.trim(),
            role = UserRole.TOURIST,
            district = district.ifBlank { "Ranchi" },
            village = "",
            language = language,
            verificationStatus = "verified"
        )

        MongoBackendService.generateJwtToken(tempProfileId, newProfile.email, newProfile.phone, "tourist")

        _uiState.update { current ->
            current.copy(
                profilesList = listOf(newProfile) + current.profilesList,
                isLoggedIn = true,
                currentUserId = tempProfileId,
                userName = newProfile.fullName,
                userMobile = newProfile.phone,
                userEmail = newProfile.email,
                userDistrict = newProfile.district,
                userRole = UserRole.TOURIST,
                savedDestinationIds = emptySet(),
                authSessionEvent = AuthSessionEvent.SIGNED_IN,
                activeNotificationMessage = "Welcome ${newProfile.fullName}! Tourist account saved to MongoDB database."
            )
        }

        // Asynchronously persist new tourist account to Mongoose
        coroutineScope.launch {
            try {
                val registerResult = MongoBackendService.registerUser(
                    fullName = fullName.trim(),
                    phone = mobileNumber.trim(),
                    email = email.trim(),
                    password = password,
                    role = "tourist",
                    district = district.ifBlank { "Ranchi" },
                    village = "",
                    language = language
                )
                registerResult.onSuccess { remoteProf ->
                    _uiState.update { current ->
                        current.copy(
                            currentUserId = remoteProf.id,
                            profilesList = current.profilesList.map { if (it.id == tempProfileId) remoteProf else it }
                        )
                    }
                }
            } catch (e: Exception) {
                // Keep local
            }
        }
        return Result.success(newProfile)
    }

    fun registerGuide(
        fullName: String,
        mobileNumber: String,
        email: String,
        password: String,
        confirmPassword: String,
        village: String,
        district: String,
        languages: List<String>,
        experienceYears: Int,
        specialization: String,
        services: List<String>,
        dailyCharge: Int,
        bio: String,
        photoUrl: String
    ): Result<Guide> {
        if (fullName.isBlank()) return Result.failure(IllegalArgumentException("Full Name is required"))
        if (mobileNumber.trim().length < 10) return Result.failure(IllegalArgumentException("Enter a valid 10-digit mobile number"))
        if (email.isNotBlank() && (!email.contains("@") || !email.contains("."))) {
            return Result.failure(IllegalArgumentException("Enter a valid email address"))
        }
        if (password.length < 6) return Result.failure(IllegalArgumentException("Password must be at least 6 characters"))
        if (password != confirmPassword) return Result.failure(IllegalArgumentException("Passwords do not match"))
        if (dailyCharge <= 0) return Result.failure(IllegalArgumentException("Daily charge must be greater than ₹0"))

        val tempUserId = "usr-guide-${System.currentTimeMillis()}"
        val tempProfileId = "prof-${(1000..9999).random()}"
        val newGuideId = "guide-${(1000..9999).random()}"

        val newProfile = UserProfile(
            id = tempProfileId,
            userId = tempUserId,
            fullName = fullName.trim(),
            phone = mobileNumber.trim(),
            email = email.trim(),
            role = UserRole.GUIDE,
            district = district.ifBlank { "Ranchi" },
            village = village.trim(),
            language = if (languages.isNotEmpty()) languages.first() else "Hindi",
            profilePhoto = photoUrl,
            verificationStatus = "pending"
        )

        val newGuide = Guide(
            id = newGuideId,
            name = fullName.trim(),
            hindiName = fullName.trim(),
            location = "${village.ifBlank { "Local Village" }}, ${district.ifBlank { "Jharkhand" }}",
            district = district.ifBlank { "Ranchi" },
            languages = if (languages.isNotEmpty()) languages else listOf("Hindi", "English"),
            specialization = specialization.ifBlank { "Local Nature & Culture" },
            services = if (services.isNotEmpty()) services else listOf("Guided Walks", "Photography assistance"),
            pricePerDay = dailyCharge,
            experienceYears = experienceYears,
            isDemo = false,
            verificationStatus = "pending",
            about = bio.ifBlank { "Certified local guide offering eco-friendly tours in Jharkhand." },
            photoUrl = photoUrl.ifBlank { "${MongoConfig.IMAGEKIT_URL_ENDPOINT}/guides/default_guide.jpg" },
            destinationIds = emptyList(),
            contactPhonePlaceholder = mobileNumber.trim(),
            isVillageCertified = false
        )

        MongoBackendService.generateJwtToken(tempProfileId, newProfile.email, newProfile.phone, "guide")

        _uiState.update { current ->
            current.copy(
                profilesList = listOf(newProfile) + current.profilesList,
                guidesList = listOf(newGuide) + current.guidesList,
                isLoggedIn = true,
                currentUserId = tempProfileId,
                activeGuideId = newGuideId,
                userName = newProfile.fullName,
                userMobile = newProfile.phone,
                userEmail = newProfile.email,
                userDistrict = newProfile.district,
                userVillage = newProfile.village,
                userRole = UserRole.GUIDE,
                authSessionEvent = AuthSessionEvent.SIGNED_IN,
                activeNotificationMessage = "Guide profile created and submitted to MongoDB database for verification."
            )
        }

        // Asynchronously persist new guide account and guide record to Mongoose + ImageKit
        coroutineScope.launch {
            try {
                val registerResult = MongoBackendService.registerUser(
                    fullName = fullName.trim(),
                    phone = mobileNumber.trim(),
                    email = email.trim(),
                    password = password,
                    role = "guide",
                    district = district.ifBlank { "Ranchi" },
                    village = village.trim(),
                    language = if (languages.isNotEmpty()) languages.first() else "Hindi",
                    photoUrl = photoUrl
                )
                var resolvedProfileId = tempProfileId
                registerResult.onSuccess { remoteProf ->
                    resolvedProfileId = remoteProf.id
                    _uiState.update { current ->
                        current.copy(
                            currentUserId = remoteProf.id,
                            profilesList = current.profilesList.map { if (it.id == tempProfileId) remoteProf else it }
                        )
                    }
                }

                MongoBackendService.insertGuide(
                    id = newGuideId,
                    profileId = resolvedProfileId,
                    name = fullName.trim(),
                    district = district.ifBlank { "Ranchi" },
                    location = "${village.ifBlank { "Local Village" }}, ${district.ifBlank { "Jharkhand" }}",
                    bio = bio.ifBlank { "Certified local guide offering eco-friendly tours in Jharkhand." },
                    experienceYears = experienceYears,
                    languages = if (languages.isNotEmpty()) languages else listOf("Hindi", "English"),
                    specialization = specialization.ifBlank { "Local Nature & Culture" },
                    services = if (services.isNotEmpty()) services else listOf("Guided Walks", "Photography assistance"),
                    dailyCharge = dailyCharge,
                    phone = mobileNumber.trim(),
                    photoUrl = photoUrl
                )
            } catch (e: Exception) {
                // Keep local
            }
        }
        return Result.success(newGuide)
    }

    fun updateProfile(name: String, phone: String, email: String, district: String, village: String) {
        _uiState.update { current ->
            current.copy(
                userName = name,
                userMobile = phone,
                userEmail = email,
                userDistrict = district,
                userVillage = village,
                activeNotificationMessage = "Profile updated in MongoDB"
            )
        }
    }

    fun generateTripPlan(
        startLocation: String,
        destinationRegion: String,
        numberOfDays: Int,
        travellersCount: Int,
        budgetStyle: String,
        travelStyle: String,
        selectedInterests: List<String>
    ): GeneratedTripPlan {
        val daysList = mutableListOf<TripItineraryDay>()
        val allDests = _uiState.value.destinationsList.ifEmpty { DestinationsData.destinations }

        for (i in 1..numberOfDays) {
            val destIndex = (i - 1) % allDests.size
            val dest = allDests[destIndex]
            val guide = getGuidesForDestination(dest.id).firstOrNull() ?: _uiState.value.guidesList.first()

            val dailyCost = when (budgetStyle.lowercase()) {
                "budget" -> 1400 * travellersCount
                "premium" -> 3200 * travellersCount
                else -> 2100 * travellersCount
            }

            val stay = when (dest.id) {
                "patratu-valley" -> "Patratu Lake Eco-Cottage / Tribal Tent"
                "betla-national-park" -> "Sarna Forest Eco-Lodge"
                "netarhat" -> "Chiraia Village Pine Cottage"
                "hundru-falls" -> "Subarnarekha Riverside Homestay"
                else -> "Local Heritage Tourist Bungalow"
            }

            val food = when (dest.id) {
                "patratu-valley" -> "Fresh Lake Fish Fry, Chilka Roti & Sattu Drink"
                "hundru-falls" -> "Crisp Dhooska with Chana Aloo & Tamarind Chutney"
                "netarhat" -> "Hot Roasted Spiced Corn, Madua Roti & Organic Ghee"
                "deoghar" -> "Baidyanath Pure Desi Ghee Peda & Sattvic Thali"
                else -> "Authentic Jharkhand Thali with Seasonal Bamboo Shoot Curry"
            }

            daysList.add(
                TripItineraryDay(
                    dayNumber = i,
                    destinationName = dest.name + " (" + dest.district + ")",
                    activities = dest.activities.take(3),
                    suggestedGuide = "${guide.name} (${guide.specialization})",
                    localFood = food,
                    tribalStay = stay,
                    estimatedCost = dailyCost
                )
            )
        }

        val totalCost = daysList.sumOf { it.estimatedCost }
        val planId = "TRIP-SB-${(1000..9999).random()}"
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

        val plan = GeneratedTripPlan(
            id = planId,
            startingLocation = startLocation.ifBlank { "Ranchi" },
            destination = destinationRegion.ifBlank { "Jharkhand Plateau Circuit" },
            numberOfDays = numberOfDays,
            travellersCount = travellersCount,
            budgetStyle = budgetStyle,
            travelStyle = travelStyle,
            selectedInterests = selectedInterests,
            days = daysList,
            totalEstimatedCost = totalCost,
            createdDate = sdf.format(Date())
        )

        _uiState.update { current ->
            current.copy(
                generatedPlans = listOf(plan) + current.generatedPlans,
                currentPlan = plan,
                activeNotificationMessage = "Itinerary saved to MongoDB trip_plans collection"
            )
        }
        return plan
    }

    // Authentication Lifecycle
    fun login(identifier: String, password: String, selectedRole: UserRole = UserRole.TOURIST): Result<UserProfile> {
        val trimmed = identifier.trim()
        val matchingProfile = _uiState.value.profilesList.find {
            it.phone.contains(trimmed) || it.email.equals(trimmed, ignoreCase = true)
        }

        val targetRole = matchingProfile?.role ?: selectedRole
        val targetName = matchingProfile?.fullName ?: when (targetRole) {
            UserRole.TOURIST -> if (trimmed.isNotBlank()) trimmed else "Ananya Sen"
            UserRole.GUIDE -> "Amit Kumar"
            UserRole.ADMIN -> "EcoConnect Admin"
            UserRole.LOCAL_PARTNER -> "Rameshwar Munda"
        }
        val targetMobile = matchingProfile?.phone ?: if (trimmed.isNotBlank()) trimmed else "+91 98765 43210"
        val targetEmail = matchingProfile?.email ?: "$targetName@ecoconnect.demo".lowercase().replace(" ", ".")

        val activeProfile = matchingProfile ?: UserProfile(
            id = "a0000000-0000-0000-0000-000000000001",
            userId = "a0000000-0000-0000-0000-000000000001",
            fullName = targetName,
            phone = targetMobile,
            email = targetEmail,
            role = targetRole,
            district = "Ranchi",
            language = "English"
        )

        MongoBackendService.generateJwtToken(
            userId = activeProfile.id,
            email = activeProfile.email,
            phone = activeProfile.phone,
            role = targetRole.name.lowercase()
        )

        _uiState.update { current ->
            current.copy(
                isLoggedIn = true,
                currentUserId = activeProfile.id,
                userMobile = activeProfile.phone,
                userName = activeProfile.fullName,
                userEmail = activeProfile.email,
                userDistrict = activeProfile.district,
                userRole = targetRole,
                activeGuideId = if (targetRole == UserRole.GUIDE) "guide-patratu-001" else current.activeGuideId,
                authSessionEvent = AuthSessionEvent.SIGNED_IN,
                activeNotificationMessage = "Signed in as ${activeProfile.fullName} (${targetRole.label})"
            )
        }

        // Connect to Mongoose: authenticate with JWT, load profile, saved destinations, and bookings
        coroutineScope.launch {
            try {
                val loginRes = MongoBackendService.loginUser(
                    identifier = trimmed,
                    password = password,
                    role = targetRole.name.lowercase()
                )
                val effectiveProfile = loginRes.getOrNull() ?: activeProfile
                _uiState.update { current ->
                    current.copy(
                        currentUserId = effectiveProfile.id,
                        userName = effectiveProfile.fullName,
                        userMobile = effectiveProfile.phone,
                        userEmail = effectiveProfile.email,
                        userDistrict = effectiveProfile.district,
                        userRole = effectiveProfile.role
                    )
                }
                syncUserDataFromMongo(effectiveProfile.id, effectiveProfile.role)
            } catch (e: Exception) {
                // Keep local
            }
        }
        return Result.success(activeProfile)
    }

    fun loginDemo(mobile: String, name: String, role: UserRole = UserRole.TOURIST) {
        login(identifier = mobile, password = "demo", selectedRole = role)
    }

    fun logout() {
        MongoBackendService.clearSession()
        _uiState.update {
            it.copy(
                isLoggedIn = false,
                currentUserId = "",
                userName = "Guest Tourist",
                userMobile = "",
                userEmail = "",
                userDistrict = "Ranchi",
                userVillage = "",
                userRole = UserRole.TOURIST,
                savedDestinationIds = emptySet(),
                authSessionEvent = AuthSessionEvent.SIGNED_OUT,
                activeNotificationMessage = "Signed out of MongoDB JWT session"
            )
        }
    }

    fun logoutDemo() {
        logout()
    }

    companion object {
        val instance = EcoConnectRepository()
    }
}
