package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.example.data.*
import com.example.ui.theme.*
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelfBookingScreen(
    destination: Destination,
    uiState: EcoConnectUiState,
    onBackClick: () -> Unit,
    onBookingSuccess: (GuideBookingRequest) -> Unit,
    onViewGuideProfile: (Guide) -> Unit = {},
    onBookGuideSeparately: (Guide) -> Unit = {}
) {
    val language = uiState.language
    val repo = EcoConnectRepository.instance

    // 1. Stay Selection State (Defaults to Turning Point Hotel 1 room for 1 night = ₹860 or destination's Admin-configured stay)
    var isManualStayMode by remember { mutableStateOf(false) }
    val stayOptions = remember(destination.id, destination.stayOptions) {
        destination.stayOptions.ifEmpty { SelfBookingCatalog.stayOptions }
    }
    var selectedStayOption by remember(stayOptions) { mutableStateOf(stayOptions.first()) }
    var manualHomestayName by remember { mutableStateOf("") }
    var manualHomestayNotes by remember { mutableStateOf("") }
    var stayRoomsCount by remember { mutableIntStateOf(1) }
    var nightsCount by remember { mutableIntStateOf(1) }

    // 2. Traditional Food Selection State (Defaults to Dhuska = ₹60, Litti Chokha = ₹80, Rugra = ₹400 or Admin-configured foods)
    val foodOptions = remember(destination.id, destination.foodOptions) {
        destination.foodOptions.ifEmpty { SelfBookingCatalog.traditionalFoods }
    }
    var selectedFoodQuantities by remember(foodOptions) {
        mutableStateOf(
            foodOptions.associate { it.id to 1 }
        )
    }

    // 3. Transport Facility State (Defaults to Maruti Suzuki Cab = ₹1,200/day or Admin-configured cab)
    val marutiCabOption = remember(destination.id, destination.transportOptions) {
        destination.transportOptions.firstOrNull() ?: SelfBookingCatalog.transportOptions.first()
    }
    var includeTransport by remember { mutableStateOf(true) }
    var pickupLocation by remember(destination.id) {
        mutableStateOf(destination.nearestRailwayOrAirport.ifBlank { "Ranchi / Patratu Entry Checkpost" })
    }
    var transportTripType by remember(destination.id) {
        mutableStateOf("Full Day Sightseeing & ${destination.name} Tour")
    }

    // 4. Local Guide Booking Option in Self Booking Interface
    val destinationGuides = remember(destination.id, uiState.guidesList) {
        val assigned = repo.getGuidesForDestination(destination.id)
        if (assigned.isNotEmpty()) assigned else uiState.guidesList.filter { it.isVerified }.take(3)
    }
    var includeGuide by remember { mutableStateOf(false) }
    var selectedGuide by remember(destinationGuides) {
        mutableStateOf(destinationGuides.firstOrNull())
    }

    // 5. General Trip Info
    var travelDate by remember { mutableStateOf("2026-11-20") }
    var touristsCount by remember { mutableIntStateOf(2) }
    var mobileNumber by remember { mutableStateOf("+91 98765 43210") }
    var specialNotes by remember { mutableStateOf("") }

    // 6. All Payment Options State
    var selectedPaymentCategory by remember { mutableStateOf("UPI") }
    var selectedUpiApp by remember { mutableStateOf("Google Pay (GPay)") }
    var upiIdInput by remember { mutableStateOf("tourist@okaxis") }
    var cardNumberInput by remember { mutableStateOf("4532 •••• •••• 8821") }
    var cardExpiryInput by remember { mutableStateOf("08/29") }
    var cardCvvInput by remember { mutableStateOf("•••") }
    var cardHolderInput by remember { mutableStateOf(uiState.userName.ifBlank { "Ananya Sen" }) }
    var selectedBankName by remember { mutableStateOf("State Bank of India (SBI)") }
    var selectedWalletName by remember { mutableStateOf("Paytm Wallet") }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Live Price Calculation: Base Amount + 5% Tourism Process Fee = Final Payable Amount
    val activeStayUnitPrice = if (isManualStayMode) {
        SelfBookingCatalog.DEFAULT_STAY_PRICE_PER_NIGHT
    } else {
        selectedStayOption.pricePerNight
    }
    val staySubtotal = activeStayUnitPrice * stayRoomsCount * nightsCount
    val foodSubtotal = foodOptions.sumOf { food ->
        val qty = selectedFoodQuantities[food.id] ?: 0
        food.pricePerPlate * qty
    }
    val serviceDays = nightsCount.coerceAtLeast(1)
    val transportSubtotal = if (includeTransport) {
        marutiCabOption.pricePerDay * serviceDays
    } else {
        0
    }
    val guideSubtotal = if (includeGuide && selectedGuide != null) {
        selectedGuide!!.pricePerDay * serviceDays
    } else {
        0
    }

    // Base Amount & 5% Tourism Process Fee
    val baseAmount = staySubtotal + foodSubtotal + transportSubtotal + guideSubtotal
    val tourismProcessFee = (baseAmount * 0.05f).roundToInt()
    val finalPayableAmount = baseAmount + tourismProcessFee

    val formattedPaymentMethod = remember(
        selectedPaymentCategory,
        selectedUpiApp,
        upiIdInput,
        selectedBankName,
        selectedWalletName
    ) {
        when (selectedPaymentCategory) {
            "UPI" -> "UPI - $selectedUpiApp (${upiIdInput.ifBlank { "tourist@okaxis" }})"
            "Card" -> "Debit / Credit Card (Visa / RuPay)"
            "Net Banking" -> "Net Banking - $selectedBankName"
            "Wallets" -> "Wallet - $selectedWalletName"
            "Pay at Hotel" -> "Pay at Hotel / Cash on Arrival"
            else -> selectedPaymentCategory
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (language == AppLanguage.HINDI)
                                "स्वयं बुकिंग (Self Booking)"
                            else
                                "Self Booking — ${destination.name}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = ForestGreen900
                            )
                        )
                        Text(
                            text = if (language == AppLanguage.HINDI)
                                "होटल, भोजन, कैब, गाइड + 5% टूरिज्म प्रोसेस फीस"
                            else
                                "Base ₹$baseAmount + 5% Fee (₹$tourismProcessFee) = Final ₹$finalPayableAmount",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = ForestGreen700,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("self_booking_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ForestGreen900
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CreamBackground
                )
            )
        },
        containerColor = CreamBackground
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Destination Banner Card with 1-Day Estimate + 5% Fee Pill
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = ForestGreen900),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = WarmGold.copy(alpha = 0.2f),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.VerifiedUser,
                                        contentDescription = null,
                                        tint = WarmGold,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (language == AppLanguage.HINDI)
                                        "${destination.hindiName} — टूरिस्ट सेल्फ बुकिंग"
                                    else
                                        "${destination.name} — Tourist Self Booking",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                                Text(
                                    text = "Turning Point Hotel (₹860) • Dhuska (₹60) • Litti Chokha (₹80) • Rugra (₹400) • Cab (₹1,200) • Guide Option",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = ForestGreen100,
                                        lineHeight = 17.sp
                                    )
                                )
                            }
                        }

                        // 1-Day Base + 5% Fee Banner
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = WarmGold.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = if (language == AppLanguage.HINDI)
                                            "1 दिन बेस ₹2,600 + 5% टूरिज्म प्रोसेस फीस (₹130)"
                                        else
                                            "1-Day Base: ₹2,600 + 5% Tourism Process Fee (₹130)",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = WarmGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = "Final Payment = Base Amount + 5% on Base Amount",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = ForestGreen100,
                                            fontSize = 10.sp
                                        )
                                    )
                                }
                                Text(
                                    text = "₹${SelfBookingCatalog.ONE_DAY_FINAL_ESTIMATE}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // SECTION 1: STAY / HOMESTAY / HOTEL TURNING POINT RESTAURANT (₹860 / Room / Night)
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, ForestGreen700.copy(alpha = 0.18f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Hotel,
                                    contentDescription = null,
                                    tint = ForestGreen800,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (language == AppLanguage.HINDI)
                                        "1. ठहरने का विकल्प (Stay / Hotel)"
                                    else
                                        "1. Select Stay / Hotel",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ForestGreen900
                                    )
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = ForestGreen100
                            ) {
                                Text(
                                    text = "₹860 / 1 Room / 1 Night",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = ForestGreen900,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Toggle Tabs: Featured Hotel (Turning Point Restaurant) vs Manual Homestay Entry
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FilterChip(
                                selected = !isManualStayMode,
                                onClick = { isManualStayMode = false },
                                label = {
                                    Text(
                                        text = if (language == AppLanguage.HINDI)
                                            "होटल चुनें (Turning Point)"
                                        else
                                            "Select Hotel / Stay",
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Apartment,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("stay_mode_preset_chip")
                            )

                            FilterChip(
                                selected = isManualStayMode,
                                onClick = { isManualStayMode = true },
                                label = {
                                    Text(
                                        text = if (language == AppLanguage.HINDI)
                                            "मैनुअल होमस्टे (Manual)"
                                        else
                                            "Homestay Manually",
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.EditNote,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("stay_mode_manual_chip")
                            )
                        }

                        if (!isManualStayMode) {
                            stayOptions.forEach { stay ->
                                val isSelected = selectedStayOption.id == stay.id
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected)
                                            ForestGreen100.copy(alpha = 0.55f)
                                        else
                                            CreamSurfaceVariant.copy(alpha = 0.6f)
                                    ),
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) ForestGreen800 else Color.LightGray.copy(alpha = 0.5f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedStayOption = stay }
                                        .testTag("stay_option_${stay.id}")
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(145.dp)
                                        ) {
                                            SubcomposeAsyncImage(
                                                model = stay.imageUrl,
                                                contentDescription = stay.name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
                                                loading = {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .background(ForestGreen100),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        CircularProgressIndicator(
                                                            color = ForestGreen800,
                                                            modifier = Modifier.size(24.dp)
                                                        )
                                                    }
                                                },
                                                error = {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .background(
                                                                Brush.linearGradient(
                                                                    listOf(ForestGreen800, ForestGreen900)
                                                                )
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Hotel,
                                                            contentDescription = null,
                                                            tint = WarmGold,
                                                            modifier = Modifier.size(40.dp)
                                                        )
                                                    }
                                                }
                                            )

                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = ForestGreen900.copy(alpha = 0.88f),
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(10.dp)
                                            ) {
                                                Text(
                                                    text = stay.typeLabel,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = WarmGold,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }

                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = WarmGold,
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(10.dp)
                                            ) {
                                                Text(
                                                    text = "₹${stay.pricePerNight} / room / night",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = ForestGreen900,
                                                        fontWeight = FontWeight.ExtraBold
                                                    ),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }

                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = if (language == AppLanguage.HINDI) stay.hindiName else stay.name,
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = ForestGreen900
                                                    ),
                                                    modifier = Modifier.weight(1f)
                                                )
                                                RadioButton(
                                                    selected = isSelected,
                                                    onClick = { selectedStayOption = stay }
                                                )
                                            }

                                            Text(
                                                text = stay.location,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = EarthBrown700,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            )

                                            Text(
                                                text = stay.description,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            // Manual Homestay Entry
                            OutlinedTextField(
                                value = manualHomestayName,
                                onValueChange = { manualHomestayName = it },
                                label = {
                                    Text(
                                        if (language == AppLanguage.HINDI)
                                            "होमस्टे / होटल का नाम लिखें (₹860/रात)"
                                        else
                                            "Enter Homestay / Hotel Name Manually (₹860/night)"
                                    )
                                },
                                placeholder = {
                                    Text("e.g., Patratu Valley Eco Village Homestay or Turning Point Restaurant")
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.HomeWork, contentDescription = null)
                                },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("manual_homestay_name_input")
                            )

                            OutlinedTextField(
                                value = manualHomestayNotes,
                                onValueChange = { manualHomestayNotes = it },
                                label = {
                                    Text(
                                        if (language == AppLanguage.HINDI)
                                            "पता / संपर्क या कमरे की प्राथमिकता"
                                        else
                                            "Homestay Location / Host Contact / Room Preference"
                                    )
                                },
                                placeholder = {
                                    Text("e.g., Near Patratu Dam Spillway, Valley Facing Cottage")
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("manual_homestay_notes_input")
                            )
                        }

                        // Rooms & Nights Counters
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = CreamSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (language == AppLanguage.HINDI) "कमरे" else "Rooms",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { if (stayRoomsCount > 1) stayRoomsCount-- },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(Icons.Default.Remove, contentDescription = "Decrease rooms", modifier = Modifier.size(16.dp))
                                        }
                                        Text(
                                            text = "$stayRoomsCount",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            modifier = Modifier.padding(horizontal = 6.dp)
                                        )
                                        IconButton(
                                            onClick = { if (stayRoomsCount < 10) stayRoomsCount++ },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = "Increase rooms", modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = CreamSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (language == AppLanguage.HINDI) "रातें" else "Nights",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { if (nightsCount > 1) nightsCount-- },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(Icons.Default.Remove, contentDescription = "Decrease nights", modifier = Modifier.size(16.dp))
                                        }
                                        Text(
                                            text = "$nightsCount",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            modifier = Modifier.padding(horizontal = 6.dp)
                                        )
                                        IconButton(
                                            onClick = { if (nightsCount < 14) nightsCount++ },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = "Increase nights", modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }

                        // Stay Subtotal Strip
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ForestGreen100.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Stay Subtotal ($stayRoomsCount room × $nightsCount night @ ₹$activeStayUnitPrice)",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = ForestGreen900,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                Text(
                                    text = "₹$staySubtotal",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = ForestGreen900,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // SECTION 2: TRADITIONAL JHARKHAND FOOD OPTIONS (Dhuska = ₹60, Litti Chokha = ₹80, Rugra = ₹400)
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, ForestGreen700.copy(alpha = 0.18f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.RestaurantMenu,
                                contentDescription = null,
                                tint = EarthBrown700,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = if (language == AppLanguage.HINDI)
                                        "2. पारंपरिक झारखंडी भोजन (Traditional Food)"
                                    else
                                        "2. Traditional Food Options",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = ForestGreen900
                                    )
                                )
                                Text(
                                    text = "Dhuska (₹60/plate) • Litti Chokha (₹80/plate) • Rugra (₹400/plate)",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }

                        foodOptions.forEach { food ->
                            val qty = selectedFoodQuantities[food.id] ?: 0
                            val isSelected = qty > 0
                            val itemTotal = food.pricePerPlate * qty

                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected)
                                        WarmGold.copy(alpha = 0.14f)
                                    else
                                        CreamSurfaceVariant.copy(alpha = 0.55f)
                                ),
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) EarthBrown700 else Color.LightGray.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("food_item_${food.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SubcomposeAsyncImage(
                                        model = food.imageUrl,
                                        contentDescription = food.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(84.dp)
                                            .clip(RoundedCornerShape(12.dp)),
                                        loading = {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(CreamSurfaceVariant),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                CircularProgressIndicator(
                                                    strokeWidth = 2.dp,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        },
                                        error = {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(EarthBrown700.copy(alpha = 0.2f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Restaurant,
                                                    contentDescription = null,
                                                    tint = EarthBrown700
                                                )
                                            }
                                        }
                                    )

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = "${food.name} (${food.hindiName})",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                color = ForestGreen900
                                            )
                                        )

                                        Text(
                                            text = food.description,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 11.sp,
                                                lineHeight = 15.sp
                                            ),
                                            maxLines = 2
                                        )

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = EarthBrown700.copy(alpha = 0.14f)
                                            ) {
                                                Text(
                                                    text = "1 Plate = ₹${food.pricePerPlate}",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = EarthBrown700,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 10.sp
                                                    ),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }

                                            if (isSelected) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = ForestGreen800
                                                ) {
                                                    Text(
                                                        text = "Total: ₹$itemTotal",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            color = Color.White,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 10.sp
                                                        ),
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    // Plate Quantity Selector
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = if (language == AppLanguage.HINDI) "प्लेट" else "Plates",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 10.sp
                                            )
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            IconButton(
                                                onClick = {
                                                    if (qty > 0) {
                                                        selectedFoodQuantities = selectedFoodQuantities.toMutableMap().apply {
                                                            put(food.id, qty - 1)
                                                        }
                                                    }
                                                },
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .testTag("food_minus_${food.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.RemoveCircleOutline,
                                                    contentDescription = "Remove plate",
                                                    tint = if (qty > 0) EarthBrown700 else Color.Gray,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Text(
                                                text = "$qty",
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = ForestGreen900
                                                ),
                                                modifier = Modifier.padding(horizontal = 4.dp)
                                            )
                                            IconButton(
                                                onClick = {
                                                    selectedFoodQuantities = selectedFoodQuantities.toMutableMap().apply {
                                                        put(food.id, qty + 1)
                                                    }
                                                },
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .testTag("food_plus_${food.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.AddCircle,
                                                    contentDescription = "Add plate",
                                                    tint = ForestGreen800,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Traditional Food Subtotal Strip
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = WarmGold.copy(alpha = 0.2f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Traditional Food Subtotal (Dhuska + Litti Chokha + Rugra)",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = ForestGreen900,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                Text(
                                    text = "₹$foodSubtotal",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = ForestGreen900,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // SECTION 3: TRANSPORT FACILITY (MARUTI SUZUKI CAB PHOTO + ₹1,200 / DAY)
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, ForestGreen700.copy(alpha = 0.18f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.DirectionsCar,
                                    contentDescription = null,
                                    tint = ForestGreen800,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (language == AppLanguage.HINDI)
                                            "3. परिवहन सुविधा (Transport Facility)"
                                        else
                                            "3. Transport Facility (Cab)",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = ForestGreen900
                                        )
                                    )
                                    Text(
                                        text = "Maruti Suzuki Cab • 1 Day = ₹${marutiCabOption.pricePerDay}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = ForestGreen700,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }

                            Switch(
                                checked = includeTransport,
                                onCheckedChange = { includeTransport = it },
                                modifier = Modifier.testTag("transport_cab_switch")
                            )
                        }

                        // Maruti Suzuki Cab Photo Card
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (includeTransport)
                                    ForestGreen100.copy(alpha = 0.45f)
                                else
                                    CreamSurfaceVariant.copy(alpha = 0.4f)
                            ),
                            border = BorderStroke(
                                width = if (includeTransport) 2.dp else 1.dp,
                                color = if (includeTransport) ForestGreen800 else Color.LightGray
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(175.dp)
                                        .background(Color(0xFFEFF4F0))
                                ) {
                                    SubcomposeAsyncImage(
                                        model = marutiCabOption.imageUrl,
                                        contentDescription = "Maruti Suzuki Cab Photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                        loading = {
                                            Image(
                                                painter = painterResource(id = R.drawable.ic_maruti_suzuki_cab),
                                                contentDescription = "Maruti Suzuki Cab",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        },
                                        error = {
                                            Image(
                                                painter = painterResource(id = R.drawable.ic_maruti_suzuki_cab),
                                                contentDescription = "Maruti Suzuki Cab",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    )

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = ForestGreen900.copy(alpha = 0.9f),
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.LocalTaxi,
                                                contentDescription = null,
                                                tint = WarmGold,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = "MARUTI SUZUKI TOUR CAB",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = Color.White,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = WarmGold,
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(10.dp)
                                    ) {
                                        Text(
                                            text = "₹${marutiCabOption.pricePerDay} / Day",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = ForestGreen900,
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (language == AppLanguage.HINDI)
                                                marutiCabOption.hindiName
                                            else
                                                marutiCabOption.name,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                color = ForestGreen900
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = ForestGreen800
                                        ) {
                                            Text(
                                                text = "${marutiCabOption.seatingCapacity} Seats • AC",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = marutiCabOption.vehicleModel,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = EarthBrown700,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )

                                    Text(
                                        text = marutiCabOption.description,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    )
                                }
                            }
                        }

                        if (includeTransport) {
                            OutlinedTextField(
                                value = pickupLocation,
                                onValueChange = { pickupLocation = it },
                                label = {
                                    Text(
                                        if (language == AppLanguage.HINDI)
                                            "पिकअप स्थान (Pickup Point)"
                                        else
                                            "Pickup Location"
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.PinDrop, contentDescription = null)
                                },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("transport_pickup_input")
                            )

                            val tripTypes = listOf(
                                "Full Day Valley & Dam Sightseeing",
                                "Ranchi Pickup & Drop + Valley Tour",
                                "Point-to-Point Hotel Transfer"
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = if (language == AppLanguage.HINDI) "यात्रा प्रकार चुनें:" else "Select Cab Service Type:",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = ForestGreen900
                                    )
                                )
                                tripTypes.forEach { trip ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (transportTripType == trip)
                                                    ForestGreen100.copy(alpha = 0.6f)
                                                else
                                                    CreamSurfaceVariant.copy(alpha = 0.4f)
                                            )
                                            .clickable { transportTripType = trip }
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = transportTripType == trip,
                                            onClick = { transportTripType = trip },
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = trip,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontWeight = if (transportTripType == trip) FontWeight.Bold else FontWeight.Normal,
                                                color = ForestGreen900
                                            )
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ForestGreen100.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Maruti Suzuki Cab Subtotal ($serviceDays day × ₹${marutiCabOption.pricePerDay})",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = ForestGreen900,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                    Text(
                                        text = "₹$transportSubtotal",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = ForestGreen900,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // SECTION 4: LOCAL GUIDE BOOKING OPTION IN SELF BOOKING INTERFACE
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, ForestGreen700.copy(alpha = 0.18f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("self_booking_guide_section")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Badge,
                                    contentDescription = null,
                                    tint = ForestGreen800,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (language == AppLanguage.HINDI)
                                            "4. स्थानीय गाइड बुकिंग विकल्प (Guide Booking)"
                                        else
                                            "4. Local Guide Booking Option",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = ForestGreen900
                                        )
                                    )
                                    Text(
                                        text = if (includeGuide && selectedGuide != null)
                                            "Included: ${selectedGuide!!.name} (₹${selectedGuide!!.pricePerDay}/day)"
                                        else
                                            "Add a verified local guide for ${destination.name} or travel self-guided",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = ForestGreen700,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                }
                            }

                            Switch(
                                checked = includeGuide,
                                onCheckedChange = { checked ->
                                    includeGuide = checked
                                    if (checked && selectedGuide == null) {
                                        selectedGuide = destinationGuides.firstOrNull()
                                    }
                                },
                                modifier = Modifier.testTag("self_booking_guide_switch")
                            )
                        }

                        // Quick Mode Chips: Self-Guided vs Include Local Guide
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FilterChip(
                                selected = !includeGuide,
                                onClick = { includeGuide = false },
                                label = {
                                    Text(
                                        text = if (language == AppLanguage.HINDI) "बिना गाइड (Self-Guided)" else "Self-Guided (₹0)",
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Explore, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                modifier = Modifier.weight(1f)
                            )

                            FilterChip(
                                selected = includeGuide,
                                onClick = {
                                    includeGuide = true
                                    if (selectedGuide == null) {
                                        selectedGuide = destinationGuides.firstOrNull()
                                    }
                                },
                                label = {
                                    Text(
                                        text = if (language == AppLanguage.HINDI) "गाइड जोड़ें (Book Guide)" else "Add Local Guide",
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.PersonPin, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("self_booking_add_guide_chip")
                            )
                        }

                        // List of Verified Local Guides for this Destination
                        destinationGuides.forEach { guide ->
                            val isGuideChosen = includeGuide && selectedGuide?.id == guide.id
                            val guideCostForTrip = guide.pricePerDay * serviceDays

                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isGuideChosen)
                                        ForestGreen100.copy(alpha = 0.55f)
                                    else
                                        CreamSurfaceVariant.copy(alpha = 0.5f)
                                ),
                                border = BorderStroke(
                                    width = if (isGuideChosen) 2.dp else 1.dp,
                                    color = if (isGuideChosen) ForestGreen800 else Color.LightGray.copy(alpha = 0.6f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        includeGuide = true
                                        selectedGuide = guide
                                    }
                                    .testTag("self_booking_guide_card_${guide.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Guide Avatar / Photo
                                        Box(
                                            modifier = Modifier
                                                .size(54.dp)
                                                .clip(CircleShape)
                                                .background(ForestGreen800),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (guide.photoUrl.isNotBlank()) {
                                                SubcomposeAsyncImage(
                                                    model = guide.photoUrl,
                                                    contentDescription = guide.name,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize(),
                                                    error = {
                                                        Text(
                                                            text = guide.name.take(1),
                                                            style = MaterialTheme.typography.titleMedium.copy(
                                                                color = WarmGold,
                                                                fontWeight = FontWeight.ExtraBold
                                                            )
                                                        )
                                                    }
                                                )
                                            } else {
                                                Text(
                                                    text = guide.name.take(1),
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        color = WarmGold,
                                                        fontWeight = FontWeight.ExtraBold
                                                    )
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = if (language == AppLanguage.HINDI) guide.hindiName else guide.name,
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = ForestGreen900
                                                    )
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = ForestGreen800
                                                ) {
                                                    Text(
                                                        text = "Verified",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            color = WarmGold,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 9.sp
                                                        ),
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }

                                            Text(
                                                text = "${guide.specialization} • ${guide.experienceYears} Yrs Exp",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = EarthBrown700,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 11.sp
                                                )
                                            )

                                            Text(
                                                text = "Languages: ${guide.languages.joinToString(", ")}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            )
                                        }

                                        Column(horizontalAlignment = Alignment.End) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = WarmGold
                                            ) {
                                                Text(
                                                    text = "₹${guide.pricePerDay}/day",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = ForestGreen900,
                                                        fontWeight = FontWeight.ExtraBold
                                                    ),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                            RadioButton(
                                                selected = isGuideChosen,
                                                onClick = {
                                                    includeGuide = true
                                                    selectedGuide = guide
                                                }
                                            )
                                        }
                                    }

                                    // Guide Action Buttons: Include in Self Booking OR View Profile / Book Separately
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { onViewGuideProfile(guide) },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(36.dp)
                                        ) {
                                            Icon(Icons.Default.PersonSearch, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Guide Profile",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                            )
                                        }

                                        Button(
                                            onClick = {
                                                includeGuide = !isGuideChosen
                                                selectedGuide = guide
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isGuideChosen) ForestGreen800 else WarmGold,
                                                contentColor = if (isGuideChosen) Color.White else ForestGreen900
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier
                                                .weight(1.3f)
                                                .height(36.dp)
                                                .testTag("toggle_guide_in_self_booking_${guide.id}")
                                        ) {
                                            Icon(
                                                imageVector = if (isGuideChosen) Icons.Default.CheckCircle else Icons.Default.PersonAddAlt1,
                                                contentDescription = null,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = if (isGuideChosen) "Guide Added (+₹$guideCostForTrip)" else "Add Guide (+₹$guideCostForTrip)",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (includeGuide && selectedGuide != null) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ForestGreen100.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Guide Service Subtotal (${selectedGuide!!.name} • $serviceDays day)",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = ForestGreen900,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                    Text(
                                        text = "₹$guideSubtotal",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = ForestGreen900,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // SECTION 5: TRIP DATE, GUESTS & CONTACT DETAILS
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, ForestGreen700.copy(alpha = 0.18f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (language == AppLanguage.HINDI)
                                "5. यात्रा दिनांक और संपर्क विवरण"
                            else
                                "5. Travel Date & Contact Info",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = ForestGreen900
                            )
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = travelDate,
                                onValueChange = { travelDate = it },
                                label = { Text("Check-in Date") },
                                leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("self_booking_date_input")
                            )

                            OutlinedTextField(
                                value = touristsCount.toString(),
                                onValueChange = { value ->
                                    value.toIntOrNull()?.let { if (it in 1..30) touristsCount = it }
                                },
                                label = { Text("Tourists") },
                                leadingIcon = { Icon(Icons.Default.People, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.width(125.dp)
                            )
                        }

                        OutlinedTextField(
                            value = mobileNumber,
                            onValueChange = { mobileNumber = it },
                            label = { Text("Tourist WhatsApp / Mobile Number") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("self_booking_mobile_input")
                        )

                        OutlinedTextField(
                            value = specialNotes,
                            onValueChange = { specialNotes = it },
                            label = { Text("Additional Instructions (Optional)") },
                            placeholder = { Text("e.g., Sunset table at Turning Point Restaurant, spicy Dhuska") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // SECTION 6: ALL PAYMENT OPTIONS (UPI, CARDS, NET BANKING, WALLETS, PAY AT HOTEL)
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, ForestGreen700.copy(alpha = 0.18f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("self_booking_payment_options_section")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Payment,
                                    contentDescription = null,
                                    tint = ForestGreen800,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (language == AppLanguage.HINDI)
                                            "6. सभी भुगतान विकल्प (Payment Options)"
                                        else
                                            "6. Select Payment Option",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = ForestGreen900
                                        )
                                    )
                                    Text(
                                        text = "UPI • Debit/Credit Card • Net Banking • Wallets • Pay at Hotel",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = ForestGreen700,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                }
                            }
                        }

                        val paymentCategories = listOf(
                            Triple("UPI", "Instant via Google Pay, PhonePe, Paytm, BHIM UPI", Icons.Default.QrCodeScanner),
                            Triple("Card", "Visa, Mastercard, RuPay & American Express Cards", Icons.Default.CreditCard),
                            Triple("Net Banking", "SBI, HDFC, ICICI, Axis, Bank of India & PNB", Icons.Default.AccountBalance),
                            Triple("Wallets", "Paytm Wallet, Amazon Pay, PhonePe & MobiKwik", Icons.Default.AccountBalanceWallet),
                            Triple("Pay at Hotel", "Pay via Cash / POS at Turning Point Hotel Check-in", Icons.Default.Payments)
                        )

                        paymentCategories.forEach { (categoryKey, subtitle, iconVec) ->
                            val isSelected = selectedPaymentCategory == categoryKey
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected)
                                        ForestGreen100.copy(alpha = 0.55f)
                                    else
                                        CreamSurfaceVariant.copy(alpha = 0.45f)
                                ),
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) ForestGreen800 else Color.LightGray.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedPaymentCategory = categoryKey }
                                    .testTag("payment_option_${categoryKey.lowercase().replace(" ", "_")}")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { selectedPaymentCategory = categoryKey }
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = iconVec,
                                            contentDescription = null,
                                            tint = if (isSelected) ForestGreen800 else EarthBrown700,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = categoryKey,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = ForestGreen900
                                                )
                                            )
                                            Text(
                                                text = subtitle,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    fontSize = 11.sp
                                                )
                                            )
                                        }
                                        if (isSelected) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = ForestGreen800
                                            ) {
                                                Text(
                                                    text = "₹$finalPayableAmount",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        color = WarmGold,
                                                        fontWeight = FontWeight.ExtraBold
                                                    ),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Interactive details per payment category
                                    if (isSelected) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        when (categoryKey) {
                                            "UPI" -> {
                                                val upiApps = listOf(
                                                    "Google Pay (GPay)",
                                                    "PhonePe",
                                                    "Paytm UPI",
                                                    "BHIM UPI"
                                                )
                                                Text(
                                                    text = "Choose UPI App:",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        color = ForestGreen900
                                                    )
                                                )
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    upiApps.forEach { appName ->
                                                        val appChosen = selectedUpiApp == appName
                                                        Surface(
                                                            shape = RoundedCornerShape(8.dp),
                                                            color = if (appChosen) ForestGreen800 else Color.White,
                                                            border = BorderStroke(1.dp, ForestGreen800),
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .clickable { selectedUpiApp = appName }
                                                        ) {
                                                            Text(
                                                                text = appName.substringBefore(" "),
                                                                style = MaterialTheme.typography.labelSmall.copy(
                                                                    color = if (appChosen) Color.White else ForestGreen900,
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontSize = 10.sp
                                                                ),
                                                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(8.dp))
                                                OutlinedTextField(
                                                    value = upiIdInput,
                                                    onValueChange = { upiIdInput = it },
                                                    label = { Text("UPI ID / VPA") },
                                                    placeholder = { Text("e.g., tourist@okaxis") },
                                                    singleLine = true,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }

                                            "Card" -> {
                                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    OutlinedTextField(
                                                        value = cardNumberInput,
                                                        onValueChange = { cardNumberInput = it },
                                                        label = { Text("Card Number (Visa / Mastercard / RuPay)") },
                                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                        singleLine = true,
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        OutlinedTextField(
                                                            value = cardExpiryInput,
                                                            onValueChange = { cardExpiryInput = it },
                                                            label = { Text("Expiry (MM/YY)") },
                                                            singleLine = true,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        OutlinedTextField(
                                                            value = cardCvvInput,
                                                            onValueChange = { cardCvvInput = it },
                                                            label = { Text("CVV") },
                                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                                            singleLine = true,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                    }
                                                    OutlinedTextField(
                                                        value = cardHolderInput,
                                                        onValueChange = { cardHolderInput = it },
                                                        label = { Text("Cardholder Name") },
                                                        singleLine = true,
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                }
                                            }

                                            "Net Banking" -> {
                                                val banks = listOf(
                                                    "State Bank of India (SBI)",
                                                    "HDFC Bank",
                                                    "ICICI Bank",
                                                    "Axis Bank",
                                                    "Bank of India (Jharkhand)",
                                                    "Punjab National Bank"
                                                )
                                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    banks.forEach { bank ->
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .clickable { selectedBankName = bank }
                                                                .padding(vertical = 4.dp, horizontal = 6.dp)
                                                        ) {
                                                            RadioButton(
                                                                selected = selectedBankName == bank,
                                                                onClick = { selectedBankName = bank },
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                            Spacer(modifier = Modifier.width(8.dp))
                                                            Text(
                                                                text = bank,
                                                                style = MaterialTheme.typography.bodySmall.copy(
                                                                    fontWeight = if (selectedBankName == bank) FontWeight.Bold else FontWeight.Normal,
                                                                    color = ForestGreen900
                                                                )
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            "Wallets" -> {
                                                val wallets = listOf(
                                                    "Paytm Wallet",
                                                    "Amazon Pay Balance",
                                                    "PhonePe Wallet",
                                                    "MobiKwik Wallet"
                                                )
                                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    wallets.forEach { wallet ->
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .clickable { selectedWalletName = wallet }
                                                                .padding(vertical = 4.dp, horizontal = 6.dp)
                                                        ) {
                                                            RadioButton(
                                                                selected = selectedWalletName == wallet,
                                                                onClick = { selectedWalletName = wallet },
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                            Spacer(modifier = Modifier.width(8.dp))
                                                            Text(
                                                                text = wallet,
                                                                style = MaterialTheme.typography.bodySmall.copy(
                                                                    fontWeight = if (selectedWalletName == wallet) FontWeight.Bold else FontWeight.Normal,
                                                                    color = ForestGreen900
                                                                )
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            "Pay at Hotel" -> {
                                                Text(
                                                    text = "Your room, traditional meals, cab & guide are reserved immediately. Pay ₹$finalPayableAmount (Base ₹$baseAmount + 5% Fee ₹$tourismProcessFee) at check-in.",
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        color = ForestGreen900,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // SECTION 7: LIVE SUMMARY, 5% TOURISM PROCESS FEE & FINAL PAYMENT BUTTON
            item {
                val activeStayTitle = if (isManualStayMode) {
                    if (manualHomestayName.isBlank()) "Manual Homestay (Enter Name Above)" else manualHomestayName
                } else {
                    selectedStayOption.name
                }
                val chosenFoodsList = foodOptions.mapNotNull { food ->
                    val q = selectedFoodQuantities[food.id] ?: 0
                    if (q > 0) "${food.name} ($q × ₹${food.pricePerPlate})" else null
                }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = ForestGreen900),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("self_booking_final_summary_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (language == AppLanguage.HINDI)
                                    "भुगतान सारांश (Base + 5% Fee)"
                                else
                                    "Final Bill & Payment Summary",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = WarmGold,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = WarmGold
                            ) {
                                Text(
                                    text = "Final: ₹$finalPayableAmount",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = ForestGreen900,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Stay Line
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "• Stay: $activeStayTitle ($stayRoomsCount room × $nightsCount night)",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color.White),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "₹$staySubtotal",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        // Food Line
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "• Food: ${if (chosenFoodsList.isEmpty()) "None" else chosenFoodsList.joinToString(", ")}",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color.White),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "₹$foodSubtotal",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        // Cab Line
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "• Transport: ${if (includeTransport) "${marutiCabOption.name} ($serviceDays day)" else "Not selected"}",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color.White),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "₹$transportSubtotal",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        // Guide Line
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "• Local Guide: ${if (includeGuide && selectedGuide != null) "${selectedGuide!!.name} ($serviceDays day @ ₹${selectedGuide!!.pricePerDay})" else "Self-Guided (Optional)"}",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color.White),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "₹$guideSubtotal",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        HorizontalDivider(color = Color.White.copy(alpha = 0.2f))

                        // Base Amount Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Base Amount (Total Services)",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = ForestGreen100,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Text(
                                text = "₹$baseAmount",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }

                        // 5% Tourism Process Fee Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Tourism Process Fee (5% on Base Amount)",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = WarmGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "5% × ₹$baseAmount = ₹$tourismProcessFee",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = ForestGreen100,
                                        fontSize = 10.sp
                                    )
                                )
                            }
                            Text(
                                text = "+ ₹$tourismProcessFee",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    color = WarmGold,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }

                        HorizontalDivider(color = Color.White.copy(alpha = 0.25f))

                        // Final Payable Amount Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Final Payment Amount (Base + 5%)",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                                Text(
                                    text = "Method: $formattedPaymentMethod",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = WarmGold,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                            Text(
                                text = "₹$finalPayableAmount",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    color = WarmGold,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }

                        if (errorMessage != null) {
                            Text(
                                text = errorMessage!!,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFFFFB4AB),
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        Button(
                            onClick = {
                                val resolvedStayName = if (isManualStayMode) {
                                    manualHomestayName.trim()
                                } else {
                                    selectedStayOption.name
                                }
                                if (resolvedStayName.isEmpty()) {
                                    errorMessage = "Please enter your homestay/hotel name or select Turning Point Restaurant."
                                    return@Button
                                }
                                if (mobileNumber.isBlank()) {
                                    errorMessage = "Please enter your contact mobile number."
                                    return@Button
                                }
                                errorMessage = null

                                val selectedFoodsMap = foodOptions.mapNotNull { item ->
                                    val count = selectedFoodQuantities[item.id] ?: 0
                                    if (count > 0) item to count else null
                                }.toMap()

                                val stayDesc = if (isManualStayMode) {
                                    manualHomestayNotes.ifBlank { "Manual Homestay Booking" }
                                } else {
                                    "${selectedStayOption.typeLabel} — ${selectedStayOption.location}"
                                }

                                val createdBooking = repo.submitSelfBooking(
                                    destination = destination,
                                    travelDate = travelDate,
                                    touristsCount = touristsCount,
                                    nightsCount = nightsCount,
                                    stayName = resolvedStayName,
                                    stayDescription = stayDesc,
                                    stayRooms = stayRoomsCount,
                                    stayPricePerNight = activeStayUnitPrice,
                                    selectedFoods = selectedFoodsMap,
                                    includeTransport = includeTransport,
                                    transportOption = marutiCabOption,
                                    pickupLocation = pickupLocation,
                                    transportTripType = transportTripType,
                                    mobileNumber = mobileNumber,
                                    specialNotes = specialNotes,
                                    selectedGuide = if (includeGuide) selectedGuide else null,
                                    paymentMethod = formattedPaymentMethod
                                )
                                onBookingSuccess(createdBooking)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WarmGold,
                                contentColor = ForestGreen900
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("confirm_self_booking_button")
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (language == AppLanguage.HINDI)
                                    "भुगतान और बुकिंग कन्फर्म करें (₹$finalPayableAmount)"
                                else
                                    "Pay ₹$finalPayableAmount & Confirm Booking",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
