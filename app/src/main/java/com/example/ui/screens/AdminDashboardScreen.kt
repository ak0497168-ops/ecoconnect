package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*

@Composable
fun AdminDashboardScreen(
    uiState: EcoConnectUiState,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val repo = EcoConnectRepository.instance

    // Tabs: 0: Destinations, 1: Guide Verification, 2: Assign Guides, 3: Bookings, 4: Users, 5: Support Tickets
    var adminTab by remember { mutableStateOf(0) }

    var showAddDestinationDialog by remember { mutableStateOf(false) }

    // New Jharkhand Destination fields (Basic + Stay + Food + Travel/Transport + Guide)
    var newDestName by remember { mutableStateOf("") }
    var newDestHindiName by remember { mutableStateOf("") }
    var newDestSlug by remember { mutableStateOf("") }
    var newDestLocation by remember { mutableStateOf("") }
    var newDestDistrict by remember { mutableStateOf("Ranchi") }
    var newDestCategory by remember { mutableStateOf(DestinationCategory.SCENIC_VALLEY) }
    var newDestShortDesc by remember { mutableStateOf("") }
    var newDestFullDesc by remember { mutableStateOf("") }
    var newDestImageUrl by remember { mutableStateOf("") }
    var newDestDuration by remember { mutableStateOf("Full Day / 1–2 Days") }
    var newDestBestTime by remember { mutableStateOf("October to March") }
    var newDestEntryFee by remember { mutableStateOf("Free entry") }
    var newDestActivities by remember { mutableStateOf("Nature walk, Photography, Trekking") }
    var newDestTips by remember { mutableStateOf("Leave no trace, Support local tribal guides") }

    // Stay / Hotel / Homestay fields for the destination
    var newDestStayName by remember { mutableStateOf("Turning Point Restaurant & Hotel") }
    var newDestStayType by remember { mutableStateOf("Featured Hotel & Homestay") }
    var newDestStayLocation by remember { mutableStateOf("") }
    var newDestStayDesc by remember { mutableStateOf("Comfortable valley-view rooms, local hospitality & traditional dining.") }
    var newDestStayPrice by remember { mutableStateOf("860") }
    var newDestStayImageUrl by remember { mutableStateOf("https://ik.imagekit.io/xtleebdk5z/ecoconnect/selfbooking/turning_point_restaurant_hotel_E5ZpRC_cD.jpg") }

    // Traditional Food fields & prices for the destination
    var includeDhuska by remember { mutableStateOf(true) }
    var dhuskaPriceInput by remember { mutableStateOf("60") }
    var includeLittiChokha by remember { mutableStateOf(true) }
    var littiChokhaPriceInput by remember { mutableStateOf("80") }
    var includeRugra by remember { mutableStateOf(true) }
    var rugraPriceInput by remember { mutableStateOf("400") }
    var customFoodName by remember { mutableStateOf("") }
    var customFoodHindiName by remember { mutableStateOf("") }
    var customFoodPriceInput by remember { mutableStateOf("") }
    var customFoodDesc by remember { mutableStateOf("") }

    // Travel, Connectivity & Transport Facility fields for the destination
    var newDestTransportName by remember { mutableStateOf("Maruti Suzuki Cab") }
    var newDestTransportModel by remember { mutableStateOf("Maruti Suzuki Dzire / Ertiga Tour AC Cab") }
    var newDestTransportSeats by remember { mutableStateOf("4–6 Passengers • AC Comfort") }
    var newDestTransportPrice by remember { mutableStateOf("1200") }
    var newDestTransportImageUrl by remember { mutableStateOf("https://ik.imagekit.io/xtleebdk5z/ecoconnect/selfbooking/maruti_suzuki_cab_aQMP5UxZB.jpg") }
    var newDestNearestHub by remember { mutableStateOf("Ranchi Railway Station / Birsa Munda Airport") }
    var newDestRoadRoute by remember { mutableStateOf("Connected via NH-33 / Jharkhand State Scenic Highway") }
    var newDestAssignedGuideId by remember { mutableStateOf("guide-patratu-001") }

    // Assign guide state
    var selectedDestForAssignment by remember { mutableStateOf(uiState.destinationsList.firstOrNull()?.id ?: "patratu-valley") }
    var selectedGuideForAssignment by remember { mutableStateOf(uiState.guidesList.firstOrNull()?.id ?: "guide-patratu-001") }

    // Bookings filter
    var selectedBookingFilter by remember { mutableStateOf<BookingStatus?>(null) }
    val filteredBookings = remember(uiState.guideRequests, selectedBookingFilter) {
        if (selectedBookingFilter == null) uiState.guideRequests
        else uiState.guideRequests.filter { it.status == selectedBookingFilter }
    }

    // Tourism Packages filter
    var selectedPackageFilter by remember { mutableStateOf<PackageStatus?>(null) }
    val filteredPackages = remember(uiState.tourismPackages, selectedPackageFilter) {
        if (selectedPackageFilter == null) uiState.tourismPackages
        else uiState.tourismPackages.filter { it.status == selectedPackageFilter }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("admin_dashboard_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Admin Management Portal",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Text(
                        text = "Role: Admin • MongoDB & JWT Auth Enforced",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = ForestGreen800,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }

        // Admin Navigation Scrollable Tabs
        item {
            val tabs = listOf(
                "Destinations",
                "Guide Verification",
                "Assign Guides",
                "Bookings",
                "Tourism Packages",
                "Users",
                "Support Tickets"
            )
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tabs.indices.toList()) { index ->
                    val isSelected = adminTab == index
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) ForestGreen800 else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { adminTab = index }
                            .testTag("admin_tab_$index")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tabs[index],
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // TAB 0: DESTINATIONS MANAGEMENT
        if (adminTab == 0) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Destinations (${uiState.destinationsList.size})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Published directly to MongoDB destinations collection & ImageKit CDN",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    }

                    Button(
                        onClick = { showAddDestinationDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen800),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("admin_add_destination_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add New", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            items(uiState.destinationsList) { dest ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = dest.name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "${dest.location} • ${dest.category.label}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (dest.isActive) ForestGreen100 else Color.LightGray.copy(alpha = 0.5f)
                            ) {
                                Text(
                                    text = if (dest.isActive) "ACTIVE" else "INACTIVE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (dest.isActive) ForestGreen800 else Color.DarkGray,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = dest.shortDescription,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Stay, Food & Travel/Transport Summary Strip for Jharkhand Destination
                        val primaryStay = dest.stayOptions.firstOrNull()
                        val primaryCab = dest.transportOptions.firstOrNull()
                        val foodSummaryText = dest.foodOptions.joinToString(", ") { "${it.name} ₹${it.pricePerPlate}" }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ForestGreen100.copy(alpha = 0.45f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "Stay: ${primaryStay?.name ?: "Turning Point Hotel"} (₹${primaryStay?.pricePerNight ?: 860}/night)",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = ForestGreen900,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "Food: $foodSummaryText",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = EarthBrown800,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                Text(
                                    text = "Travel: ${primaryCab?.name ?: "Maruti Suzuki Cab"} (₹${primaryCab?.pricePerDay ?: 1200}/day) • Hub: ${dest.nearestRailwayOrAirport}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = ForestGreen800,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "District: ${dest.district}, Jharkhand",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = EarthBrown700,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            OutlinedButton(
                                onClick = { repo.toggleDestinationActive(dest.id) },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text(
                                    text = if (dest.isActive) "Deactivate" else "Activate",
                                    fontSize = 11.sp,
                                    color = if (dest.isActive) ErrorRed else ForestGreen800
                                )
                            }
                        }
                    }
                }
            }
        }

        // TAB 1: GUIDE VERIFICATION
        if (adminTab == 1) {
            item {
                Column {
                    Text(
                        text = "Guide Accreditation & Verification",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Review submitted guide applications and approve or reject in MongoDB",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                }
            }

            items(uiState.guidesList) { guide ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = guide.name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "${guide.location} • ₹${guide.pricePerDay}/day",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                )
                                Text(
                                    text = "Specialization: ${guide.specialization} (${guide.experienceYears} yrs exp)",
                                    style = MaterialTheme.typography.bodySmall.copy(color = ForestGreen800)
                                )
                            }

                            val vStatus = guide.verificationStatus.lowercase()
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = when (vStatus) {
                                    "verified" -> ForestGreen100
                                    "pending" -> LowDataBadgeBg
                                    else -> ErrorRed.copy(alpha = 0.15f)
                                }
                            ) {
                                Text(
                                    text = guide.verificationStatus.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = when (vStatus) {
                                            "verified" -> ForestGreen800
                                            "pending" -> EarthBrown800
                                            else -> ErrorRed
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!guide.isVerified) {
                                Button(
                                    onClick = { repo.approveGuide(guide.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen800),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .height(34.dp)
                                        .testTag("admin_approve_guide_${guide.id}")
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Approve Guide", fontSize = 11.sp)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                            }

                            if (guide.verificationStatus != "rejected") {
                                OutlinedButton(
                                    onClick = { repo.rejectGuide(guide.id) },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .height(34.dp)
                                        .testTag("admin_reject_guide_${guide.id}")
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(14.dp), tint = ErrorRed)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Reject", fontSize = 11.sp, color = ErrorRed)
                                }
                            }
                        }
                    }
                }
            }
        }

        // TAB 2: ASSIGN GUIDES TO DESTINATIONS
        if (adminTab == 2) {
            item {
                Column {
                    Text(
                        text = "Assign Guides to Destinations (guide_destinations)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Connect certified guides with specific tourist destinations",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "New Assignment Mapping",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )

                        Text("Select Destination:", style = MaterialTheme.typography.labelSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(uiState.destinationsList) { d ->
                                FilterChip(
                                    selected = selectedDestForAssignment == d.id,
                                    onClick = { selectedDestForAssignment = d.id },
                                    label = { Text(d.name, fontSize = 11.sp) }
                                )
                            }
                        }

                        Text("Select Local Guide:", style = MaterialTheme.typography.labelSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(uiState.guidesList) { g ->
                                FilterChip(
                                    selected = selectedGuideForAssignment == g.id,
                                    onClick = { selectedGuideForAssignment = g.id },
                                    label = { Text("${g.name} (${g.district})", fontSize = 11.sp) }
                                )
                            }
                        }

                        Button(
                            onClick = {
                                repo.assignGuideToDestination(selectedGuideForAssignment, selectedDestForAssignment)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen800),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_assign_guide_button")
                        ) {
                            Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Assign Guide to Destination", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Current Active Assignments",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
            }

            items(uiState.destinationsList) { dest ->
                val assignedGuides = repo.getGuidesForDestination(dest.id)
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = dest.name, fontWeight = FontWeight.Bold, color = ForestGreen900)
                        if (assignedGuides.isEmpty()) {
                            Text(
                                text = "No guide assigned yet.",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                            )
                        } else {
                            assignedGuides.forEach { g ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "• ${g.name} (${g.specialization})",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    IconButton(
                                        onClick = { repo.removeGuideFromDestination(g.id, dest.id) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.DeleteOutline, contentDescription = "Remove", tint = ErrorRed, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // TAB 3: BOOKINGS MANAGEMENT
        if (adminTab == 3) {
            item {
                Column {
                    Text(
                        text = "Guide Bookings Overview (${uiState.guideRequests.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Track all tourist booking requests and guide responses",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = selectedBookingFilter == null,
                            onClick = { selectedBookingFilter = null },
                            label = { Text("ALL") }
                        )
                    }
                    BookingStatus.values().forEach { status ->
                        item {
                            FilterChip(
                                selected = selectedBookingFilter == status,
                                onClick = { selectedBookingFilter = status },
                                label = { Text(status.label) }
                            )
                        }
                    }
                }
            }

            if (filteredBookings.isEmpty()) {
                item {
                    Text("No bookings match selected filter.", color = TextSecondary)
                }
            } else {
                items(filteredBookings) { booking ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "#${booking.id}",
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreen800
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(booking.status.colorHex).copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = booking.status.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color(booking.status.colorHex),
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Tourist: ${booking.touristName} (${booking.mobileNumber})")
                            Text(text = "Guide: ${booking.guideName} • Destination: ${booking.destinationName}")
                            Text(text = "Travel Date: ${booking.travelDate} • Est: ₹${booking.estimatedCost}")

                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (booking.status == BookingStatus.PENDING) {
                                    Button(
                                        onClick = { repo.updateBookingStatus(booking.id, BookingStatus.ACCEPTED) },
                                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen800),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Text("Force Accept", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // TAB 4: TOURISM PACKAGES MANAGEMENT
        if (adminTab == 4) {
            item {
                Column {
                    Text(
                        text = "Tourism Packages (${uiState.tourismPackages.size})",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Text(
                        text = "Managed packages, itemized services & 8% platform fee accounting",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = selectedPackageFilter == null,
                            onClick = { selectedPackageFilter = null },
                            label = { Text("ALL") }
                        )
                    }
                    PackageStatus.values().forEach { status ->
                        item {
                            FilterChip(
                                selected = selectedPackageFilter == status,
                                onClick = { selectedPackageFilter = status },
                                label = { Text(status.label) }
                            )
                        }
                    }
                }
            }

            if (filteredPackages.isEmpty()) {
                item {
                    Text("No tourism packages match selected filter.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                items(filteredPackages) { pkg ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = pkg.requestId,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(pkg.status.colorHex).copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        text = pkg.status.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color(pkg.status.colorHex),
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = "Tourist: ${pkg.touristName} • Guide: ${pkg.guideName}", fontWeight = FontWeight.SemiBold)
                            Text(text = "Destination: ${pkg.destinationName} • Date: ${pkg.travelDate}", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                            Text(text = "Services: ${pkg.items.size} item(s) included", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))

                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Base: ₹${pkg.subtotal} + 5% Tourism Process Fee: ₹${pkg.processingFeeAmount}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    )
                                    Text(
                                        text = "Total: ₹${pkg.finalTotal}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    )
                                }

                                if (pkg.status == PackageStatus.PAYMENT_PENDING) {
                                    Button(
                                        onClick = { repo.updatePackageStatus(pkg.id, PackageStatus.PAID) },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("Mark Paid", fontSize = 11.sp)
                                    }
                                } else if (pkg.status == PackageStatus.PAID) {
                                    Button(
                                        onClick = { repo.updatePackageStatus(pkg.id, PackageStatus.COMPLETED) },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("Complete Trip", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // TAB 5: USERS MANAGEMENT
        if (adminTab == 5) {
            item {
                Column {
                    Text(
                        text = "Profiles & Accounts (${uiState.profilesList.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Registered users from MongoDB users collection",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                }
            }

            items(uiState.profilesList) { profile ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(ForestGreen100),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (profile.role) {
                                    UserRole.TOURIST -> Icons.Default.Person
                                    UserRole.GUIDE -> Icons.Default.SupervisorAccount
                                    UserRole.ADMIN -> Icons.Default.AdminPanelSettings
                                    UserRole.LOCAL_PARTNER -> Icons.Default.Handshake
                                },
                                contentDescription = null,
                                tint = ForestGreen800
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = profile.fullName,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = ForestGreen100
                                ) {
                                    Text(
                                        text = profile.role.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = ForestGreen800,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp
                                        ),
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${profile.phone} • ${profile.email}",
                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                            )
                            Text(
                                text = "District: ${profile.district} • Lang: ${profile.language}",
                                style = MaterialTheme.typography.labelSmall.copy(color = EarthBrown800)
                            )
                        }
                    }
                }
            }
        }

        // TAB 6: SUPPORT TICKETS
        if (adminTab == 6) {
            item {
                Column {
                    Text(
                        text = "Support Tickets (${uiState.supportRequests.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Incoming inquiries from keypad users and web/mobile support",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                }
            }

            items(uiState.supportRequests) { req ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#${req.id} • ${req.category}",
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen800
                            )

                            val statusColor = when (req.status) {
                                "Resolved" -> ForestGreen800
                                "In Progress" -> EarthBrown700
                                else -> ErrorRed
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = statusColor.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = req.status.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = statusColor,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "From: ${req.name} (${req.phone})", style = MaterialTheme.typography.bodySmall)
                        Text(text = req.message, style = MaterialTheme.typography.bodyMedium)

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf("Open", "In Progress", "Resolved").forEach { statusOption ->
                                if (req.status != statusOption) {
                                    OutlinedButton(
                                        onClick = { repo.updateSupportRequestStatus(req.id, statusOption) },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .height(30.dp)
                                            .padding(horizontal = 2.dp)
                                    ) {
                                        Text(statusOption, fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Dialog: Add New Destination in Jharkhand (with Stay, Food & Travel/Transport)
    if (showAddDestinationDialog) {
        val stayPriceInt = newDestStayPrice.toIntOrNull() ?: 860
        val dhuskaPriceInt = if (includeDhuska) (dhuskaPriceInput.toIntOrNull() ?: 60) else 0
        val littiPriceInt = if (includeLittiChokha) (littiChokhaPriceInput.toIntOrNull() ?: 80) else 0
        val rugraPriceInt = if (includeRugra) (rugraPriceInput.toIntOrNull() ?: 400) else 0
        val customFoodPriceInt = if (customFoodName.isNotBlank()) (customFoodPriceInput.toIntOrNull() ?: 0) else 0
        val cabPriceInt = newDestTransportPrice.toIntOrNull() ?: 1200
        val previewBase = stayPriceInt + dhuskaPriceInt + littiPriceInt + rugraPriceInt + customFoodPriceInt + cabPriceInt
        val previewFee = Math.round(previewBase * 0.05f)
        val previewFinal = previewBase + previewFee

        AlertDialog(
            onDismissRequest = { showAddDestinationDialog = false },
            title = {
                Column {
                    Text(
                        text = "Add Jharkhand Destination (Food, Stay & Travel)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = ForestGreen900
                        )
                    )
                    Text(
                        text = "Fill destination details, hotel/homestay, traditional food & cab travel options",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                    )
                }
            },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 520.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Quick Fill Jharkhand Presets
                    item {
                        Text(
                            text = "Quick Fill Jharkhand Destination Preset (Optional):",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen800
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            val presets = listOf(
                                Triple("McCluskieganj", "Ranchi", DestinationCategory.CULTURAL_TRIBAL),
                                Triple("Lodh Waterfalls", "Latehar", DestinationCategory.WATERFALL),
                                Triple("Parasnath Hills", "Giridih", DestinationCategory.SPIRITUAL),
                                Triple("Kiriburu Saranda", "West Singhbhum (Chaibasa)", DestinationCategory.WILDLIFE)
                            )
                            items(presets) { (pName, pDist, pCat) ->
                                AssistChip(
                                    onClick = {
                                        newDestName = pName
                                        newDestSlug = pName.lowercase().replace(" ", "-")
                                        newDestDistrict = pDist
                                        newDestLocation = "$pName Eco Zone, $pDist"
                                        newDestCategory = pCat
                                        newDestShortDesc = "Scenic Jharkhand heritage & nature destination in $pDist with local homestay, traditional cuisine, and Maruti Suzuki cab connectivity."
                                        newDestFullDesc = "$pName in $pDist district of Jharkhand offers pristine Sal forests, authentic tribal hospitality, traditional Dhuska, Litti Chokha & Rugra delicacies, and reliable tourist cab transport."
                                        newDestStayName = "Turning Point Restaurant & $pName Eco-Stay"
                                        newDestStayLocation = "Main Viewpoint Road, $pName ($pDist)"
                                        newDestNearestHub = "$pDist / Ranchi Railway Station & Birsa Munda Airport"
                                        newDestRoadRoute = "Scenic State Highway from Ranchi to $pName ($pDist)"
                                    },
                                    label = { Text(pName, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                                )
                            }
                        }
                    }

                    // SECTION 1 HEADER: BASIC DESTINATION DETAILS
                    item {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ForestGreen800,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "1. JHARKHAND DESTINATION DETAILS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = newDestName,
                            onValueChange = {
                                newDestName = it
                                if (newDestSlug.isBlank() || newDestSlug == newDestName.dropLast(1).lowercase().replace(" ", "-")) {
                                    newDestSlug = it.trim().lowercase().replace(" ", "-")
                                }
                            },
                            label = { Text("Destination Name (Jharkhand) *") },
                            placeholder = { Text("e.g., Tagore Hill, McCluskieganj, Lodh Falls") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_dest_name_input")
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = newDestSlug,
                                onValueChange = { newDestSlug = it },
                                label = { Text("Slug *") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_dest_slug_input")
                            )
                            OutlinedTextField(
                                value = newDestHindiName,
                                onValueChange = { newDestHindiName = it },
                                label = { Text("Hindi Name") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        Text(
                            text = "Select Jharkhand District *",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(SelfBookingCatalog.jharkhandDistricts) { dist ->
                                FilterChip(
                                    selected = newDestDistrict == dist,
                                    onClick = { newDestDistrict = dist },
                                    label = { Text(dist, fontSize = 10.sp) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = newDestDistrict,
                            onValueChange = { newDestDistrict = it },
                            label = { Text("District in Jharkhand *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = newDestLocation,
                            onValueChange = { newDestLocation = it },
                            label = { Text("Exact Location / Block / Landmark *") },
                            placeholder = { Text("e.g., Morabadi, Ranchi or NH-33 Valley Viewpoint") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        Text("Destination Category", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            items(DestinationCategory.values().filter { it != DestinationCategory.ALL }) { cat ->
                                FilterChip(
                                    selected = newDestCategory == cat,
                                    onClick = { newDestCategory = cat },
                                    label = { Text(cat.label, fontSize = 10.sp) }
                                )
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = newDestShortDesc,
                            onValueChange = { newDestShortDesc = it },
                            label = { Text("Short Description *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = newDestFullDesc,
                            onValueChange = { newDestFullDesc = it },
                            label = { Text("Full Description & Heritage Info *") },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = newDestImageUrl,
                            onValueChange = { newDestImageUrl = it },
                            label = { Text("Destination Photo URL (ImageKit)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = newDestBestTime,
                                onValueChange = { newDestBestTime = it },
                                label = { Text("Best Season") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = newDestEntryFee,
                                onValueChange = { newDestEntryFee = it },
                                label = { Text("Entry Fee") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // SECTION 2 HEADER: STAY / HOTEL / HOMESTAY DETAILS
                    item {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ForestGreen800,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "2. STAY / HOTEL / HOMESTAY OPTION",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = newDestStayName,
                            onValueChange = { newDestStayName = it },
                            label = { Text("Hotel / Homestay Name *") },
                            placeholder = { Text("e.g., Turning Point Restaurant & Hotel") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_dest_stay_name_input")
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = newDestStayPrice,
                                onValueChange = { newDestStayPrice = it },
                                label = { Text("1 Room / 1 Night Price (₹) *") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_dest_stay_price_input")
                            )
                            OutlinedTextField(
                                value = newDestStayType,
                                onValueChange = { newDestStayType = it },
                                label = { Text("Stay Type") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = newDestStayLocation,
                            onValueChange = { newDestStayLocation = it },
                            label = { Text("Hotel / Homestay Address & Viewpoint") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // SECTION 3 HEADER: TRADITIONAL JHARKHAND FOOD OPTIONS & PRICES
                    item {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EarthBrown700,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "3. TRADITIONAL FOOD OPTIONS & PLATE PRICES",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            // Dhuska
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Checkbox(
                                    checked = includeDhuska,
                                    onCheckedChange = { includeDhuska = it }
                                )
                                Text(
                                    text = "Dhuska (धुस्का)",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = dhuskaPriceInput,
                                    onValueChange = { dhuskaPriceInput = it },
                                    label = { Text("1 Plate (₹)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier
                                        .width(110.dp)
                                        .testTag("admin_dest_dhuska_price_input")
                                )
                            }

                            // Litti Chokha
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Checkbox(
                                    checked = includeLittiChokha,
                                    onCheckedChange = { includeLittiChokha = it }
                                )
                                Text(
                                    text = "Litti Chokha (लिट्टी चोखा)",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = littiChokhaPriceInput,
                                    onValueChange = { littiChokhaPriceInput = it },
                                    label = { Text("1 Plate (₹)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier
                                        .width(110.dp)
                                        .testTag("admin_dest_litti_price_input")
                                )
                            }

                            // Rugra
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Checkbox(
                                    checked = includeRugra,
                                    onCheckedChange = { includeRugra = it }
                                )
                                Text(
                                    text = "Rugra (रुगड़ा मशरूम)",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = rugraPriceInput,
                                    onValueChange = { rugraPriceInput = it },
                                    label = { Text("1 Plate (₹)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier
                                        .width(110.dp)
                                        .testTag("admin_dest_rugra_price_input")
                                )
                            }

                            // Additional Local Food Dish
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = customFoodName,
                                    onValueChange = { customFoodName = it },
                                    label = { Text("Extra Local Food (e.g. Chilka Roti)") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("admin_dest_custom_food_name_input")
                                )
                                OutlinedTextField(
                                    value = customFoodPriceInput,
                                    onValueChange = { customFoodPriceInput = it },
                                    label = { Text("Price (₹)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier
                                        .width(105.dp)
                                        .testTag("admin_dest_custom_food_price_input")
                                )
                            }
                        }
                    }

                    // SECTION 4 HEADER: TRAVEL, CONNECTIVITY & TRANSPORT FACILITY
                    item {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ForestGreen800,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "4. TRAVEL, CONNECTIVITY & CAB TRANSPORT",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = newDestTransportName,
                                onValueChange = { newDestTransportName = it },
                                label = { Text("Transport Cab Name *") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_dest_transport_name_input")
                            )
                            OutlinedTextField(
                                value = newDestTransportPrice,
                                onValueChange = { newDestTransportPrice = it },
                                label = { Text("1 Day Cab (₹) *") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier
                                    .width(120.dp)
                                    .testTag("admin_dest_transport_price_input")
                            )
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = newDestTransportModel,
                            onValueChange = { newDestTransportModel = it },
                            label = { Text("Vehicle Model & Capacity") },
                            placeholder = { Text("e.g., Maruti Suzuki Dzire / Ertiga Tour AC Cab") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = newDestNearestHub,
                            onValueChange = { newDestNearestHub = it },
                            label = { Text("Nearest Railway Station / Airport Pickup Hub *") },
                            placeholder = { Text("e.g., Ranchi Railway Station / Birsa Munda Airport") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_dest_nearest_hub_input")
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = newDestRoadRoute,
                            onValueChange = { newDestRoadRoute = it },
                            label = { Text("Travel Route & Highway Connectivity *") },
                            placeholder = { Text("e.g., 45 km via NH-33 & Patratu Ghati Highway") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_dest_road_route_input")
                        )
                    }

                    // SECTION 5 HEADER: ACTIVITIES, ECO-TIPS & GUIDE ASSIGNMENT
                    item {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = ForestGreen800,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "5. ACTIVITIES, ECO-TIPS & LOCAL GUIDE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = newDestActivities,
                            onValueChange = { newDestActivities = it },
                            label = { Text("Activities (Comma separated)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = newDestTips,
                            onValueChange = { newDestTips = it },
                            label = { Text("Responsible Tourism Tips") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        Text(
                            text = "Assign Verified Local Guide:",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(uiState.guidesList.filter { it.isVerified }) { g ->
                                FilterChip(
                                    selected = newDestAssignedGuideId == g.id,
                                    onClick = { newDestAssignedGuideId = g.id },
                                    label = { Text("${g.name} (₹${g.pricePerDay}/d)", fontSize = 10.sp) }
                                )
                            }
                        }
                    }

                    // Live 1-Day Self-Booking Estimate Preview Banner
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ForestGreen100,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "1-Day Self Booking Preview for this Destination",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = ForestGreen900,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                                Text(
                                    text = "Base: ₹$previewBase + 5% Tourism Fee (₹$previewFee) = Final: ₹$previewFinal",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = ForestGreen800,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newDestName.isNotBlank()) {
                            val acts = newDestActivities.split(",").map { it.trim() }.filter { it.isNotBlank() }
                            val tips = newDestTips.split(",").map { it.trim() }.filter { it.isNotBlank() }
                            repo.addDestination(
                                name = newDestName,
                                slug = newDestSlug,
                                location = newDestLocation,
                                district = newDestDistrict,
                                category = newDestCategory,
                                shortDesc = newDestShortDesc,
                                fullDesc = newDestFullDesc,
                                imageUrl = newDestImageUrl,
                                activities = acts,
                                responsibleTips = tips,
                                bestTime = newDestBestTime,
                                entryFee = newDestEntryFee,
                                hindiName = newDestHindiName,
                                suggestedDuration = newDestDuration,
                                stayName = newDestStayName,
                                stayTypeLabel = newDestStayType,
                                stayLocation = newDestStayLocation,
                                stayDescription = newDestStayDesc,
                                stayPricePerNight = stayPriceInt,
                                stayImageUrl = newDestStayImageUrl,
                                includeDhuska = includeDhuska,
                                dhuskaPrice = dhuskaPriceInt,
                                includeLittiChokha = includeLittiChokha,
                                littiChokhaPrice = littiPriceInt,
                                includeRugra = includeRugra,
                                rugraPrice = rugraPriceInt,
                                customFoodName = customFoodName,
                                customFoodHindiName = customFoodHindiName,
                                customFoodDescription = customFoodDesc,
                                customFoodPrice = customFoodPriceInt,
                                transportName = newDestTransportName,
                                transportVehicleModel = newDestTransportModel,
                                transportSeatingCapacity = newDestTransportSeats,
                                transportPricePerDay = cabPriceInt,
                                transportImageUrl = newDestTransportImageUrl,
                                nearestRailwayOrAirport = newDestNearestHub,
                                roadRouteInfo = newDestRoadRoute,
                                assignedGuideIds = if (newDestAssignedGuideId.isNotBlank()) listOf(newDestAssignedGuideId) else emptyList()
                            )
                            showAddDestinationDialog = false
                            // Reset primary text fields
                            newDestName = ""
                            newDestHindiName = ""
                            newDestSlug = ""
                            newDestLocation = ""
                            newDestShortDesc = ""
                            newDestFullDesc = ""
                            customFoodName = ""
                            customFoodPriceInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForestGreen800),
                    modifier = Modifier.testTag("admin_save_destination_button")
                ) {
                    Text("Save Destination to MongoDB")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDestinationDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
