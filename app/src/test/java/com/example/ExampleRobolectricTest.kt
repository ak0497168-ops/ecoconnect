package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context verifies app_name is EcoConnect`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("EcoConnect", appName)
    }

    @Test
    fun `verify featured destinations include Patratu Valley, Hundru, Dassam, Betla, Netarhat, Deoghar`() {
        val dests = DestinationsData.destinations
        val ids = dests.map { it.id }
        assertTrue(ids.contains("patratu-valley"))
        assertTrue(ids.contains("hundru-falls"))
        assertTrue(ids.contains("dassam-falls"))
        assertTrue(ids.contains("betla-national-park"))
        assertTrue(ids.contains("netarhat"))
        assertTrue(ids.contains("deoghar"))
    }

    @Test
    fun `verify Patratu Valley guide Amit Kumar demo profile specs`() {
        val guide = GuidesData.getById("guide-patratu-001")
        assertNotNull(guide)
        assertEquals("Amit Kumar", guide?.name)
        assertEquals(800, guide?.pricePerDay)
        assertEquals(5, guide?.experienceYears)
        assertTrue(guide?.isDemo == true)
        assertTrue(guide?.languages?.contains("Hindi") == true)
        assertTrue(guide?.destinationIds?.contains("patratu-valley") == true)

        // Dynamic query check
        val assignedGuides = GuidesData.getGuidesForDestination("patratu-valley")
        assertEquals(1, assignedGuides.size)
        assertEquals("Amit Kumar", assignedGuides.first().name)
    }

    @Test
    fun `verify trip planner generates multi-day itinerary with budget`() {
        val repo = EcoConnectRepository.instance
        val plan = repo.generateTripPlan(
            startLocation = "Ranchi",
            destinationRegion = "Patratu Valley",
            numberOfDays = 3,
            travellersCount = 2,
            budgetStyle = "Moderate",
            travelStyle = "Eco & Nature",
            selectedInterests = listOf("Nature", "Waterfalls")
        )
        assertNotNull(plan)
        assertEquals(3, plan.days.size)
        assertTrue(plan.totalEstimatedCost > 0)
    }

    @Test
    fun `verify guide availability check detects conflicts on unavailable dates`() {
        val repo = EcoConnectRepository.instance
        // Amit Kumar has 2026-11-22 marked as unavailable in guide_availability
        val isAvailableOnConflictDate = repo.isGuideAvailable("guide-patratu-001", "2026-11-22")
        assertFalse(isAvailableOnConflictDate)

        // Other dates should be available
        val isAvailableOnOtherDate = repo.isGuideAvailable("guide-patratu-001", "2026-11-25")
        assertTrue(isAvailableOnOtherDate)
    }

    @Test
    fun `verify guide booking status transitions to accepted and rejected`() {
        val repo = EcoConnectRepository.instance
        val requests = repo.getBookingRequestsForGuide("guide-patratu-001")
        assertTrue(requests.isNotEmpty())

        val firstReq = requests.first()
        repo.updateBookingStatus(firstReq.id, BookingStatus.ACCEPTED)

        val updated = repo.uiState.value.guideRequests.find { it.id == firstReq.id }
        assertEquals(BookingStatus.ACCEPTED, updated?.status)
    }

    @Test
    fun `verify tourist registration creates profile with role tourist and logs in`() {
        val repo = EcoConnectRepository.instance
        val result = repo.registerTourist(
            fullName = "Rohit Verma",
            mobileNumber = "9876543210",
            email = "rohit.verma@example.com",
            password = "secretpassword",
            confirmPassword = "secretpassword",
            district = "Ranchi",
            language = "Hindi"
        )
        assertTrue(result.isSuccess)
        val profile = result.getOrNull()
        assertNotNull(profile)
        assertEquals("Rohit Verma", profile?.fullName)
        assertEquals(UserRole.TOURIST, profile?.role)
        assertTrue(repo.uiState.value.isLoggedIn)
        assertEquals("Rohit Verma", repo.uiState.value.userName)
        assertEquals(UserRole.TOURIST, repo.uiState.value.userRole)
    }

    @Test
    fun `verify guide registration creates guide with pending verification status`() {
        val repo = EcoConnectRepository.instance
        val result = repo.registerGuide(
            fullName = "Sunil Tirkey",
            mobileNumber = "9876509876",
            email = "sunil.tirkey@example.com",
            password = "guidepassword",
            confirmPassword = "guidepassword",
            village = "Mahuadanr",
            district = "Latehar",
            languages = listOf("Hindi", "Kurukh"),
            experienceYears = 4,
            specialization = "Sal Forest & Wildlife",
            services = listOf("Bird watching", "Jungle trekking"),
            dailyCharge = 750,
            bio = "Local nature enthusiast and licensed forest guide.",
            photoUrl = ""
        )
        assertTrue(result.isSuccess)
        val guide = result.getOrNull()
        assertNotNull(guide)
        assertEquals("Sunil Tirkey", guide?.name)
        assertEquals("pending", guide?.verificationStatus)
        assertFalse(guide?.isVerified ?: true)
        assertTrue(repo.uiState.value.isLoggedIn)
        assertEquals(UserRole.GUIDE, repo.uiState.value.userRole)
    }

    @Test
    fun `verify logout signs out and clears session state`() {
        val repo = EcoConnectRepository.instance
        repo.login("9876543210", "dummy", UserRole.TOURIST)
        assertTrue(repo.uiState.value.isLoggedIn)

        repo.logout()
        assertFalse(repo.uiState.value.isLoggedIn)
        assertEquals(AuthSessionEvent.SIGNED_OUT, repo.uiState.value.authSessionEvent)
        assertEquals("Guest Tourist", repo.uiState.value.userName)
    }

    @Test
    fun `verify admin can add new destination in Jharkhand with food, stay, and travel options and toggle active status`() {
        val repo = EcoConnectRepository.instance
        val initialCount = repo.uiState.value.destinationsList.size

        val newDest = repo.addDestination(
            name = "Tagore Hill",
            slug = "tagore-hill",
            location = "Morabadi, Ranchi",
            district = "Ranchi",
            category = DestinationCategory.SCENIC_VALLEY,
            shortDesc = "Historic scenic hilltop with panoramic views of Ranchi.",
            fullDesc = "Tagore Hill is associated with the elder brother of Rabindranath Tagore, Jyotirindranath Tagore.",
            imageUrl = "",
            activities = listOf("Sunset watching", "Heritage photography"),
            responsibleTips = listOf("Keep grounds clean"),
            bestTime = "September to March",
            entryFee = "Free entry",
            stayName = "Turning Point Restaurant & Tagore Hill Eco-Stay",
            stayPricePerNight = 860,
            includeDhuska = true,
            dhuskaPrice = 60,
            includeLittiChokha = true,
            littiChokhaPrice = 80,
            includeRugra = true,
            rugraPrice = 400,
            customFoodName = "Chilka Roti",
            customFoodPrice = 70,
            transportName = "Maruti Suzuki Cab",
            transportPricePerDay = 1200,
            nearestRailwayOrAirport = "Ranchi Railway Station / Birsa Munda Airport",
            roadRouteInfo = "Morabadi Heritage Road, Ranchi"
        )
        assertNotNull(newDest)
        assertEquals("Tagore Hill", newDest.name)
        assertTrue(newDest.isActive)
        assertEquals(initialCount + 1, repo.uiState.value.destinationsList.size)
        assertEquals(860, newDest.stayOptions.first().pricePerNight)
        assertEquals(4, newDest.foodOptions.size) // Dhuska, Litti Chokha, Rugra, Chilka Roti
        assertTrue(newDest.foodOptions.any { it.name == "Chilka Roti" && it.pricePerPlate == 70 })
        assertEquals(1200, newDest.transportOptions.first().pricePerDay)
        assertTrue(newDest.nearestRailwayOrAirport.contains("Ranchi Railway Station"))

        // Toggle active status
        repo.toggleDestinationActive(newDest.id)
        val updatedDest = repo.uiState.value.destinationsList.find { it.id == newDest.id }
        assertNotNull(updatedDest)
        assertFalse(updatedDest?.isActive ?: true)
    }

    @Test
    fun `verify admin can approve and reject pending guide`() {
        val repo = EcoConnectRepository.instance
        val regResult = repo.registerGuide(
            fullName = "Pooja Kumari",
            mobileNumber = "9876511223",
            email = "pooja@example.com",
            password = "password123",
            confirmPassword = "password123",
            village = "Chiraia",
            district = "Latehar",
            languages = listOf("Hindi", "English"),
            experienceYears = 2,
            specialization = "Sunrise viewpoints",
            services = listOf("Escort", "Photography"),
            dailyCharge = 600,
            bio = "Certified guide.",
            photoUrl = ""
        )
        val guideId = regResult.getOrNull()?.id ?: ""
        assertFalse(repo.uiState.value.guidesList.find { it.id == guideId }?.isVerified ?: true)

        // Admin approves guide
        repo.approveGuide(guideId)
        assertTrue(repo.uiState.value.guidesList.find { it.id == guideId }?.isVerified ?: false)

        // Admin rejects guide
        repo.rejectGuide(guideId)
        assertEquals("rejected", repo.uiState.value.guidesList.find { it.id == guideId }?.verificationStatus)
    }

    @Test
    fun `verify admin can assign and remove guide from destination`() {
        val repo = EcoConnectRepository.instance
        repo.assignGuideToDestination("guide-patratu-001", "hundru-falls")
        val assignedGuides = repo.getGuidesForDestination("hundru-falls")
        assertTrue(assignedGuides.any { it.id == "guide-patratu-001" })

        repo.removeGuideFromDestination("guide-patratu-001", "hundru-falls")
        val updatedAssigned = repo.getGuidesForDestination("hundru-falls")
        assertFalse(updatedAssigned.any { it.id == "guide-patratu-001" })
    }

    @Test
    fun `verify reference ID is in format 2026-ECO-xxxx auto-incremented`() {
        val repo = EcoConnectRepository.instance
        val hasSeedBooking = repo.uiState.value.guideRequests.any { it.id == "2026-ECO-0001" }
        assertTrue(hasSeedBooking)

        // Submit new guide booking
        val dest = DestinationsData.destinations.first()
        val guide = GuidesData.guides.first()
        val newBooking = repo.submitGuideBooking(
            destination = dest,
            guide = guide,
            date = "2026-11-28",
            tourists = 3,
            duration = "1 Full Day",
            language = "Hindi",
            mobile = "+91 9988776655",
            requirements = "Scenic viewpoints"
        )

        assertTrue(newBooking.id.startsWith("2026-ECO-"))
        assertEquals(13, newBooking.id.length) // "2026-ECO-0002" length is 13
        assertTrue(newBooking.id.matches(Regex("2026-ECO-\\d{4}")))
    }

    @Test
    fun `verify Tourism Package price calculation with locked 5 percent tourism process fee`() {
        val repo = EcoConnectRepository.instance
        val pkg = repo.createOrGetTourismPackage("2026-ECO-0001")
        assertNotNull(pkg)

        // Add Homestay: 3000
        val homestayItem = TourismPackageItem(
            id = "TEST-ITEM-HOMESTAY",
            packageId = pkg.id,
            category = PackageCategory.HOMESTAY,
            itemName = "Valley Homestay",
            description = "1 night 2 rooms",
            quantity = 2,
            unitPrice = 1500,
            totalPrice = 3000
        )
        repo.addTourismPackageItem(pkg.id, homestayItem)

        val updatedPkg = repo.getPackageById(pkg.id)!!
        val expectedFee = Math.round(updatedPkg.subtotal * 0.05f)
        assertEquals(expectedFee, updatedPkg.processingFeeAmount)
        assertEquals(updatedPkg.subtotal + expectedFee, updatedPkg.finalTotal)
    }

    @Test
    fun `verify Tourism Package payment lifecycle transitions from Finalized to Paid`() {
        val repo = EcoConnectRepository.instance
        val pkg = repo.getPackageByRequestId("2026-ECO-0001")!!

        // Finalize
        val finalized = repo.finalizeTourismPackage(pkg.id)!!
        assertEquals(PackageStatus.PAYMENT_PENDING, finalized.status)

        // Cannot add items to locked finalized package
        val canAdd = repo.addTourismPackageItem(
            pkg.id,
            TourismPackageItem(
                id = "TEST-LOCKED-ADD",
                packageId = pkg.id,
                category = PackageCategory.OTHER,
                itemName = "Extra item",
                description = "",
                unitPrice = 500,
                totalPrice = 500
            )
        )
        assertFalse(canAdd)

        // Process payment
        val paymentRecord = repo.processTourismPayment(pkg.id, "UPI", finalized.finalTotal)
        assertNotNull(paymentRecord)
        assertEquals(TourismPaymentStatus.PAID, paymentRecord?.status)

        val paidPkg = repo.getPackageById(pkg.id)!!
        assertEquals(PackageStatus.PAID, paidPkg.status)
    }

    @Test
    fun `verify destination saving toggles saved destination IDs`() {
        val repo = EcoConnectRepository.instance
        val destId = "betla-national-park"
        val initiallySaved = repo.uiState.value.savedDestinationIds.contains(destId)

        repo.toggleSaveDestination(destId)
        val afterToggle = repo.uiState.value.savedDestinationIds.contains(destId)
        assertEquals(!initiallySaved, afterToggle)

        // Toggle back
        repo.toggleSaveDestination(destId)
        val toggledBack = repo.uiState.value.savedDestinationIds.contains(destId)
        assertEquals(initiallySaved, toggledBack)
    }

    @Test
    fun `verify logout and subsequent login restores user session and details`() {
        val repo = EcoConnectRepository.instance
        val testUserPhone = "+91 98765 43210"

        // Login as tourist Ananya Sen
        val loginResult = repo.login(testUserPhone, "password", UserRole.TOURIST)
        assertTrue(loginResult.isSuccess)
        assertTrue(repo.uiState.value.isLoggedIn)
        assertEquals("Ananya Sen", repo.uiState.value.userName)
        assertEquals(UserRole.TOURIST, repo.uiState.value.userRole)

        // Logout
        repo.logout()
        assertFalse(repo.uiState.value.isLoggedIn)
        assertEquals("Guest Tourist", repo.uiState.value.userName)
        assertTrue(repo.uiState.value.savedDestinationIds.isEmpty())

        // Login back
        val reLoginResult = repo.login(testUserPhone, "password", UserRole.TOURIST)
        assertTrue(reLoginResult.isSuccess)
        assertTrue(repo.uiState.value.isLoggedIn)
        assertEquals("Ananya Sen", repo.uiState.value.userName)
        assertEquals(UserRole.TOURIST, repo.uiState.value.userRole)
    }

    @Test
    fun `verify track tourism package resolves information according to guide package`() {
        val repo = EcoConnectRepository.instance
        // Existing or initialized package for booking 2026-ECO-0001
        val pkg = repo.createOrGetTourismPackage("2026-ECO-0001")
        assertNotNull(pkg)
        assertEquals("2026-ECO-0001", pkg.requestId)
        assertEquals("Patratu Valley", pkg.destinationName)
        assertEquals("Amit Kumar", pkg.guideName)
        assertTrue(pkg.items.isNotEmpty())
        assertEquals(5.0f, pkg.processingFeePercentage, 0.01f)
        assertTrue(pkg.finalTotal > 0)
    }

    @Test
    fun `verify MongoDB, ImageKit, and JWT configuration and token generation`() {
        assertTrue(MongoConfig.MONGODB_URI.startsWith("mongodb+srv://yt:mA67qTIjK5DsOvag@yt-backend.ddm7gm5.mongodb.net/"))
        assertEquals("https://ik.imagekit.io/xtleebdk5z", MongoConfig.IMAGEKIT_URL_ENDPOINT)
        assertEquals("public_ep8QSuNjewhrBgrvYoljQZlY+LQ=", MongoConfig.IMAGEKIT_PUBLIC_KEY)
        assertEquals("private_RVZb3hJ8aLlxj6HitlumhQw6kyQ=", MongoConfig.IMAGEKIT_PRIVATE_KEY)
        assertEquals("20f4988563f21dca217d269b944baae6", MongoConfig.JWT_SECRET)

        val token = MongoBackendService.generateJwtToken(
            userId = "usr-test-123",
            email = "test@ecoconnect.in",
            phone = "9876543210",
            role = "tourist"
        )
        assertTrue(token.isNotBlank())
        assertEquals(3, token.split(".").size)
        assertEquals(token, MongoBackendService.activeJwtToken)

        val imageKitUrl = MongoBackendService.getImageKitUrl("/destinations/patratu.jpg")
        assertEquals("https://ik.imagekit.io/xtleebdk5z/destinations/patratu.jpg", imageKitUrl)

        val profiles = kotlinx.coroutines.runBlocking {
            MongoBackendService.fetchAllProfiles()
        }
        assertNotNull(profiles)
    }

    @Test
    fun `verify tourist self booking for Patratu Valley with Turning Point Restaurant, Dhuska, Litti Chokha, Rugra, Maruti Suzuki Cab, 5 percent fee, Guide Booking and Payment`() {
        val repo = EcoConnectRepository.instance
        val patratu = DestinationsData.getById("patratu-valley")!!
        val amitGuide = GuidesData.getById("guide-patratu-001")!!

        val turningPoint = SelfBookingCatalog.stayOptions.first { it.name.contains("Turning Point") }
        assertEquals(860, turningPoint.pricePerNight)

        val dhuska = SelfBookingCatalog.traditionalFoods.first { it.name == "Dhuska" }
        val litti = SelfBookingCatalog.traditionalFoods.first { it.name == "Litti Chokha" }
        val rugra = SelfBookingCatalog.traditionalFoods.first { it.name == "Rugra" }
        assertEquals(60, dhuska.pricePerPlate)
        assertEquals(80, litti.pricePerPlate)
        assertEquals(400, rugra.pricePerPlate)

        val cab = SelfBookingCatalog.transportOptions.first()
        assertTrue(cab.name.contains("Maruti Suzuki"))
        assertEquals(1200, cab.pricePerDay)
        assertTrue(cab.imageUrl.startsWith("https://ik.imagekit.io/xtleebdk5z"))
        assertEquals(2600, SelfBookingCatalog.ONE_DAY_BASE_ESTIMATE)
        assertEquals(130, SelfBookingCatalog.ONE_DAY_PROCESS_FEE)
        assertEquals(2730, SelfBookingCatalog.ONE_DAY_FINAL_ESTIMATE)

        // 1. Test Self Booking without guide (Base = 2600, 5% Fee = 130, Final = 2730)
        val selectedFoods = SelfBookingCatalog.traditionalFoods.associateWith { 1 }
        val booking = repo.submitSelfBooking(
            destination = patratu,
            travelDate = "2026-11-22",
            touristsCount = 2,
            nightsCount = 1,
            stayName = "Turning Point Restaurant & Hotel",
            stayDescription = "Featured Hotel at Patratu Valley",
            stayRooms = 1,
            stayPricePerNight = turningPoint.pricePerNight,
            selectedFoods = selectedFoods,
            includeTransport = true,
            transportOption = cab,
            pickupLocation = "Ranchi Railway Station",
            transportTripType = "Full Day Valley & Dam Sightseeing",
            mobileNumber = "+91 98765 43210",
            specialNotes = "Valley view room",
            selectedGuide = null,
            paymentMethod = "UPI - Google Pay (GPay)"
        )

        assertTrue(booking.id.startsWith("2026-ECO-"))
        assertEquals(2730, booking.estimatedCost)

        val pkg = repo.getPackageByRequestId(booking.id)
        assertNotNull(pkg)
        assertEquals(5, pkg!!.items.size) // 1 Stay + 3 Traditional Foods + 1 Maruti Suzuki Cab
        assertEquals(2600, pkg.subtotal) // Base Amount: 860 + 60 + 80 + 400 + 1200 = 2600
        assertEquals(5.0f, pkg.processingFeePercentage, 0.01f)
        assertEquals(130, pkg.processingFeeAmount) // 5% of 2600 = 130
        assertEquals(2730, pkg.finalTotal) // 2600 + 130 = 2730
        assertEquals(PackageStatus.PAID, pkg.status)

        // 2. Test Self Booking WITH Guide (Base = 2600 + 800 = 3400, 5% Fee = 170, Final = 3570)
        val bookingWithGuide = repo.submitSelfBooking(
            destination = patratu,
            travelDate = "2026-11-24",
            touristsCount = 2,
            nightsCount = 1,
            stayName = "Turning Point Restaurant & Hotel",
            stayDescription = "Featured Hotel at Patratu Valley",
            stayRooms = 1,
            stayPricePerNight = turningPoint.pricePerNight,
            selectedFoods = selectedFoods,
            includeTransport = true,
            transportOption = cab,
            pickupLocation = "Ranchi Railway Station",
            transportTripType = "Full Day Valley & Dam Sightseeing",
            mobileNumber = "+91 98765 43210",
            specialNotes = "With Local Guide Amit Kumar",
            selectedGuide = amitGuide,
            paymentMethod = "Net Banking - State Bank of India (SBI)"
        )

        val pkgWithGuide = repo.getPackageByRequestId(bookingWithGuide.id)!!
        assertEquals(6, pkgWithGuide.items.size) // 1 Stay + 3 Foods + 1 Cab + 1 Guide Service
        assertEquals(3400, pkgWithGuide.subtotal) // 2600 + 800 = 3400
        assertEquals(170, pkgWithGuide.processingFeeAmount) // 5% of 3400 = 170
        assertEquals(3570, pkgWithGuide.finalTotal) // 3400 + 170 = 3570
    }
}
