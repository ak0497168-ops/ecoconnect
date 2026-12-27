package com.example.data

enum class DestinationCategory(val label: String, val hindiLabel: String) {
    ALL("All", "सभी"),
    WATERFALL("Waterfalls", "जलप्रपात"),
    WILDLIFE("Wildlife & Parks", "वन्यजीव और पार्क"),
    SCENIC_VALLEY("Scenic Valleys", "सुंदर घाटियाँ"),
    CULTURAL_TRIBAL("Tribal & Cultural", "आदिवासी व संस्कृति"),
    SPIRITUAL("Spiritual & Heritage", "आध्यात्मिक स्थल")
}

enum class GuideCategory(val label: String, val hindiLabel: String) {
    ALL("All Guides", "सभी गाइड"),
    NATURE("Nature Guide", "प्रकृति गाइड"),
    WILDLIFE("Wildlife Guide", "वन्यजीव गाइड"),
    CULTURAL("Cultural Guide", "सांस्कृतिक गाइड"),
    ADVENTURE("Adventure Guide", "रोमांच गाइड"),
    LOCAL_SIGHTSEEING("Local Sightseeing Guide", "स्थानीय दर्शनीय गाइड")
}

enum class ProviderType(val label: String, val hindiLabel: String) {
    GUIDE("Local Guide", "स्थानीय गाइड"),
    HOMESTAY("Tribal Homestay", "आदिवासी होमस्टे"),
    ARTISAN("Local Artisan", "स्थानीय शिल्पी"),
    FOOD("Local Food Provider", "स्थानीय भोजन"),
    TRANSPORT("Eco Transport", "पर्यावरण अनुकूल परिवहन")
}

enum class UserRole(val label: String) {
    TOURIST("Tourist"),
    GUIDE("Local Guide"),
    LOCAL_PARTNER("Local Partner"),
    ADMIN("Administrator")
}

enum class BookingStatus(val label: String, val colorHex: Long) {
    PENDING("Pending", 0xFFF4A261),
    ACCEPTED("Accepted", 0xFF2A9D8F),
    REJECTED("Rejected", 0xFFE63946),
    CANCELLED("Cancelled", 0xFF6C757D),
    COMPLETED("Completed", 0xFF1B4332)
}

data class Destination(
    val id: String,
    val name: String,
    val hindiName: String,
    val location: String,
    val district: String,
    val category: DestinationCategory,
    val shortDescription: String,
    val fullDescription: String,
    val imageUrl: String,
    val highlights: List<String>,
    val activities: List<String>,
    val suggestedDuration: String,
    val bestTimeToVisit: String,
    val entryFee: String,
    val responsibleTips: List<String>,
    val guideIds: List<String>,
    val rating: Float = 4.8f,
    val reviewsCount: Int = 124,
    val isActive: Boolean = true,
    val stayOptions: List<SelfBookingStayOption> = SelfBookingCatalog.stayOptions,
    val foodOptions: List<SelfBookingFoodOption> = SelfBookingCatalog.traditionalFoods,
    val transportOptions: List<SelfBookingTransportOption> = SelfBookingCatalog.transportOptions,
    val nearestRailwayOrAirport: String = "Ranchi Railway Station / Birsa Munda Airport",
    val roadRouteInfo: String = "Well-connected via Jharkhand State Scenic Highway"
)

enum class RegistrationRole(val label: String) {
    TOURIST("Tourist"),
    GUIDE("Local Guide")
}

enum class AuthSessionEvent {
    INITIAL_SESSION,
    SIGNED_IN,
    SIGNED_OUT,
    TOKEN_REFRESHED
}

data class UserProfile(
    val id: String,
    val userId: String,
    val fullName: String,
    val phone: String,
    val email: String,
    val role: UserRole,
    val district: String,
    val village: String = "",
    val language: String = "English",
    val profilePhoto: String = "",
    val verificationStatus: String = "verified",
    val createdAt: String = "2026-10-25"
)

data class Guide(
    val id: String,
    val name: String,
    val hindiName: String,
    val location: String,
    val district: String,
    val languages: List<String>,
    val specialization: String,
    val services: List<String>,
    val pricePerDay: Int,
    val experienceYears: Int,
    val isDemo: Boolean = true,
    val verificationStatus: String = "verified", // "verified", "pending", "rejected"
    val about: String,
    val photoUrl: String,
    val destinationIds: List<String>,
    val rating: Float = 4.9f,
    val reviewsCount: Int = 89,
    val contactPhonePlaceholder: String = "+91 98XXX XXXXX",
    val isVillageCertified: Boolean = true,
    val category: GuideCategory = GuideCategory.NATURE
) {
    val isVerified: Boolean get() = verificationStatus.equals("verified", ignoreCase = true)
}

data class GuideAvailability(
    val id: String,
    val guideId: String,
    val date: String,
    val isAvailable: Boolean = true
)

data class CommunityProvider(
    val id: String,
    val type: ProviderType,
    val name: String,
    val village: String,
    val district: String,
    val description: String,
    val offering: String,
    val priceRange: String,
    val contactPlaceholder: String = "+91 XXXXX XXXXX",
    val badge: String = "Eco-Certified",
    val verificationStatus: String = "verified"
)

data class GuideBookingRequest(
    val id: String,
    val touristId: String = "tourist-01",
    val touristName: String = "Ananya Sen",
    val destinationId: String,
    val destinationName: String,
    val guideId: String,
    val guideName: String,
    val travelDate: String,
    val touristsCount: Int,
    val duration: String,
    val preferredLanguage: String,
    val mobileNumber: String,
    val specialRequirements: String,
    val estimatedCost: Int,
    val status: BookingStatus = BookingStatus.PENDING,
    val createdAt: String
)

data class PartnerRegistration(
    val id: String,
    val type: ProviderType,
    val name: String,
    val village: String,
    val district: String,
    val languages: String,
    val experienceOrCapacity: String,
    val servicesOrProducts: String,
    val expectedCharges: String,
    val mobile: String,
    val status: String = "pending", // "pending", "approved", "rejected"
    val submittedAt: String
)

data class SupportRequest(
    val id: String,
    val name: String,
    val phone: String,
    val category: String,
    val message: String,
    val status: String = "pending",
    val createdAt: String
)

data class TripItineraryDay(
    val dayNumber: Int,
    val destinationName: String,
    val activities: List<String>,
    val suggestedGuide: String,
    val localFood: String,
    val tribalStay: String,
    val estimatedCost: Int
)

data class GeneratedTripPlan(
    val id: String,
    val startingLocation: String,
    val destination: String,
    val numberOfDays: Int,
    val travellersCount: Int,
    val budgetStyle: String,
    val travelStyle: String,
    val selectedInterests: List<String>,
    val days: List<TripItineraryDay>,
    val totalEstimatedCost: Int,
    val createdDate: String
)

enum class AppLanguage {
    ENGLISH, HINDI
}

enum class PackageCategory(val label: String, val hindiLabel: String) {
    HOMESTAY("Homestay", "होमस्टे"),
    TRANSPORTATION("Transportation", "परिवहन"),
    FOOD("Traditional Food", "पारंपरिक भोजन"),
    GUIDE_SERVICE("Guide Service", "गाइड सेवा"),
    EXPERIENCE("Local Experience", "स्थानीय अनुभव"),
    OTHER("Other Service", "अन्य सेवा")
}

enum class PackageStatus(val label: String, val colorHex: Long) {
    DRAFT("Draft", 0xFF6C757D),
    READY_FOR_REVIEW("Ready for Review", 0xFF4A90E2),
    FINALIZED("Finalized", 0xFF2A9D8F),
    PAYMENT_PENDING("Payment Pending", 0xFFF4A261),
    PARTIALLY_PAID("Partially Paid", 0xFFE76F51),
    PAID("Paid", 0xFF2D6A4F),
    TRIP_IN_PROGRESS("Trip In Progress", 0xFF1B4332),
    COMPLETED("Completed", 0xFF007F5F),
    CANCELLED("Cancelled", 0xFFE63946)
}

enum class TourismPaymentStatus(val label: String) {
    PENDING("Pending"),
    PAYMENT_PROCESSING("Processing"),
    PAID("Paid"),
    FAILED("Failed"),
    REFUNDED("Refunded"),
    CANCELLED("Cancelled")
}

data class TourismPackageItem(
    val id: String,
    val packageId: String,
    val category: PackageCategory,
    val itemName: String,
    val description: String,
    val quantity: Int = 1,
    val unitPrice: Int,
    val totalPrice: Int,
    val location: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val providerName: String = "",
    val imageUrl: String = "",
    val createdAt: String = "2026-10-25"
)

data class TourismPackage(
    val id: String,
    val requestId: String, // format: 2026-ECO-xxxx
    val guideId: String,
    val guideName: String,
    val touristId: String,
    val touristName: String,
    val destinationId: String,
    val destinationName: String,
    val travelDate: String,
    val touristsCount: Int,
    val duration: String,
    val pickupLocation: String = "Ranchi",
    val dropLocation: String = "Ranchi",
    val items: List<TourismPackageItem> = emptyList(),
    val subtotal: Int = 0,
    val processingFeePercentage: Float = 5.0f,
    val processingFeeAmount: Int = 0,
    val finalTotal: Int = 0,
    val status: PackageStatus = PackageStatus.DRAFT,
    val finalizedAt: String? = null,
    val createdAt: String = "2026-10-25"
)

data class TourismPaymentRecord(
    val id: String,
    val packageId: String,
    val requestId: String,
    val touristId: String,
    val amount: Int,
    val currency: String = "INR",
    val paymentMethod: String,
    val transactionId: String,
    val status: TourismPaymentStatus = TourismPaymentStatus.PAID,
    val paidAt: String
)

data class SelfBookingStayOption(
    val id: String,
    val name: String,
    val hindiName: String,
    val typeLabel: String,
    val location: String,
    val description: String,
    val imageUrl: String,
    val pricePerNight: Int = 860
)

data class SelfBookingFoodOption(
    val id: String,
    val name: String,
    val hindiName: String,
    val description: String,
    val servingInfo: String,
    val imageUrl: String,
    val pricePerPlate: Int = 60
)

data class SelfBookingTransportOption(
    val id: String,
    val name: String,
    val hindiName: String,
    val vehicleModel: String,
    val seatingCapacity: String,
    val description: String,
    val imageUrl: String,
    val pricePerDay: Int = 1200
)

object SelfBookingCatalog {
    const val DEFAULT_STAY_PRICE_PER_NIGHT = 860
    const val DHUSKA_PRICE_PER_PLATE = 60
    const val LITTI_CHOKHA_PRICE_PER_PLATE = 80
    const val RUGRA_PRICE_PER_PLATE = 400
    const val MARUTI_CAB_PRICE_PER_DAY = 1200
    const val TOURISM_PROCESS_FEE_PERCENT = 5.0f
    const val ONE_DAY_BASE_ESTIMATE = 860 + 60 + 80 + 400 + 1200 // ₹2,600
    const val ONE_DAY_PROCESS_FEE = 130 // 5% of ₹2,600 = ₹130
    const val ONE_DAY_FINAL_ESTIMATE = ONE_DAY_BASE_ESTIMATE + ONE_DAY_PROCESS_FEE // ₹2,730

    val jharkhandDistricts = listOf(
        "Ranchi",
        "Ramgarh",
        "Latehar",
        "Palamu",
        "Deoghar",
        "Hazaribagh",
        "East Singhbhum (Jamshedpur)",
        "West Singhbhum (Chaibasa)",
        "Dumka",
        "Giridih",
        "Bokaro",
        "Dhanbad",
        "Gumla",
        "Khunti",
        "Lohardaga",
        "Simdega",
        "Chatra",
        "Koderma",
        "Jamtara",
        "Pakur",
        "Godda",
        "Sahibganj",
        "Garhwa",
        "Saraikela Kharsawan"
    )

    val stayOptions = listOf(
        SelfBookingStayOption(
            id = "turning-point-restaurant",
            name = "Turning Point Restaurant & Hotel",
            hindiName = "टर्निंग पॉइंट रेस्टोरेंट एंड होटल",
            typeLabel = "Featured Hotel & Restaurant",
            location = "Patratu Valley Ghati Viewpoint Road",
            description = "Signature valley-side hotel & restaurant offering comfort stays, valley view rooms, and fresh dining at Patratu Valley.",
            imageUrl = "https://ik.imagekit.io/xtleebdk5z/ecoconnect/selfbooking/turning_point_restaurant_hotel_E5ZpRC_cD.jpg",
            pricePerNight = 860
        ),
        SelfBookingStayOption(
            id = "patratu-eco-homestay",
            name = "Patratu Lake View Eco-Homestay",
            hindiName = "पतरातु लेक व्यू इको-होमस्टे",
            typeLabel = "Community Homestay",
            location = "Near Patratu Reservoir, Ramgarh",
            description = "Locally hosted eco-friendly mud & timber cottage with lake breeze and organic courtyard.",
            imageUrl = "https://images.unsplash.com/photo-1587061949409-02df41d5e562?auto=format&fit=crop&w=800&q=80",
            pricePerNight = 860
        )
    )

    val traditionalFoods = listOf(
        SelfBookingFoodOption(
            id = "food-dhuska",
            name = "Dhuska",
            hindiName = "धुस्का (झारखंड विशेष)",
            description = "Crispy golden deep-fried rice & chana dal batter delicacy served piping hot with spicy black gram ghugni & potato curry.",
            servingInfo = "1 Plate • 2 Pieces + Ghugni & Aloo Chana Curry",
            imageUrl = "https://ik.imagekit.io/xtleebdk5z/ecoconnect/selfbooking/dhuska_jharkhand_uggzneJGN.jpg",
            pricePerPlate = 60
        ),
        SelfBookingFoodOption(
            id = "food-litti-chokha",
            name = "Litti Chokha",
            hindiName = "लिट्टी चोखा",
            description = "Wood-fire roasted whole wheat balls stuffed with spiced sattu & herbs, dipped in pure desi ghee with smoky roasted brinjal-tomato chokha.",
            servingInfo = "1 Plate • 2 Desi Ghee Littis + Chokha & Green Chutney",
            imageUrl = "https://ik.imagekit.io/xtleebdk5z/ecoconnect/selfbooking/litti_chokha_pD7MkFNXs.jpg",
            pricePerPlate = 80
        ),
        SelfBookingFoodOption(
            id = "food-rugra",
            name = "Rugra",
            hindiName = "रुगड़ा (देसी मशरूम)",
            description = "Rare indigenous Sal-forest puffball mushroom delicacy native to Jharkhand, slow-cooked in rich traditional tribal spices.",
            servingInfo = "1 Plate • Authentic Tribal Rugra Masala Bowl",
            imageUrl = "https://ik.imagekit.io/xtleebdk5z/ecoconnect/selfbooking/rugra_mushroom_curry_vCfzJkRKw.jpg",
            pricePerPlate = 400
        )
    )

    val transportOptions = listOf(
        SelfBookingTransportOption(
            id = "transport-maruti-suzuki-cab",
            name = "Maruti Suzuki Cab",
            hindiName = "मारुति सुजुकी कैब",
            vehicleModel = "Maruti Suzuki Dzire / Ertiga Tour AC Cab",
            seatingCapacity = "4–6 Passengers • AC Comfort",
            description = "Dedicated Maruti Suzuki tourist cab with experienced hill-road driver for Patratu Valley hairpin bends, dam viewpoints & station pickup/drop.",
            imageUrl = "https://ik.imagekit.io/xtleebdk5z/ecoconnect/selfbooking/maruti_suzuki_cab_aQMP5UxZB.jpg",
            pricePerDay = 1200
        )
    )
}

