package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
fun PartnerRegistrationScreen(
    uiState: EcoConnectUiState,
    onBackClick: () -> Unit,
    onSubmitSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val language = uiState.language
    var selectedType by remember { mutableStateOf(ProviderType.GUIDE) }

    var name by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("Ranchi") }
    var languages by remember { mutableStateOf("Hindi, Kurmali") }
    var experienceOrCapacity by remember { mutableStateOf("4 Years") }
    var servicesOrProducts by remember { mutableStateOf("") }
    var expectedCharges by remember { mutableStateOf("₹800/day") }
    var mobile by remember { mutableStateOf("") }
    var submitted by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("partner_registration_screen"),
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
                        text = Translations.get("partner_registration", language),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Text(
                        text = "Join the EcoConnect community network",
                        style = MaterialTheme.typography.bodySmall.copy(color = ForestGreen800)
                    )
                }
            }
        }

        // Demo disclaimer
        item {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = LowDataBadgeBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = EarthBrown800,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Frontend Prototype: Registrations are logged locally in state. Official onboarding will connect to district eco-tourism databases.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = EarthBrown800,
                            fontSize = 11.sp
                        )
                    )
                }
            }
        }

        if (submitted) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = ForestGreen100),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Success",
                            tint = ForestGreen800,
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = Translations.get("registration_success", language),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = ForestGreen900
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Thank you $name. Your partner profile for ${selectedType.label} has been recorded.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = ForestGreen800
                            )
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onBackClick,
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen800)
                        ) {
                            Text("Return to Community")
                        }
                    }
                }
            }
        } else {
            // Category Selection Chips
            item {
                Column {
                    Text(
                        text = "I want to register as:",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProviderType.values().forEach { type ->
                            val isSelected = selectedType == type
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) ForestGreen800 else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedType = type }
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = type.label.replace("Local ", "").replace("Tribal ", ""),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Dynamic Form Fields based on Category
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (validationError != null) {
                            Text(
                                text = validationError!!,
                                color = ErrorRed,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        // Full Name
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Full Name / Business Name") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("partner_name_input")
                        )

                        // Village & District
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = village,
                                onValueChange = { village = it },
                                label = { Text("Village / Town") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("partner_village_input")
                            )

                            OutlinedTextField(
                                value = district,
                                onValueChange = { district = it },
                                label = { Text("District") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("partner_district_input")
                            )
                        }

                        // Category specific fields
                        when (selectedType) {
                            ProviderType.GUIDE -> {
                                OutlinedTextField(
                                    value = languages,
                                    onValueChange = { languages = it },
                                    label = { Text("Languages Spoken") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = experienceOrCapacity,
                                    onValueChange = { experienceOrCapacity = it },
                                    label = { Text("Guiding Experience (Years)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = servicesOrProducts,
                                    onValueChange = { servicesOrProducts = it },
                                    label = { Text("Expertise & Guiding Services") },
                                    placeholder = { Text("e.g., Patratu Ghat, Waterfall safety, birdwatching") },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            ProviderType.HOMESTAY -> {
                                OutlinedTextField(
                                    value = experienceOrCapacity,
                                    onValueChange = { experienceOrCapacity = it },
                                    label = { Text("Number of Guest Rooms / Cottages") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = servicesOrProducts,
                                    onValueChange = { servicesOrProducts = it },
                                    label = { Text("Facilities & Traditional Food Offered") },
                                    placeholder = { Text("e.g., Mud cottage, solar electricity, pure organic meals") },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            ProviderType.ARTISAN -> {
                                OutlinedTextField(
                                    value = servicesOrProducts,
                                    onValueChange = { servicesOrProducts = it },
                                    label = { Text("Craft Type & Products") },
                                    placeholder = { Text("e.g., Dokra bell metal, Sohrai painting, bamboo craft") },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            ProviderType.FOOD -> {
                                OutlinedTextField(
                                    value = servicesOrProducts,
                                    onValueChange = { servicesOrProducts = it },
                                    label = { Text("Traditional Food Items Served") },
                                    placeholder = { Text("e.g., Dhooska, Chilka Roti, Sattu beverages, Forest honey") },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            ProviderType.TRANSPORT -> {
                                OutlinedTextField(
                                    value = experienceOrCapacity,
                                    onValueChange = { experienceOrCapacity = it },
                                    label = { Text("Vehicle Type & Seating Capacity") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = servicesOrProducts,
                                    onValueChange = { servicesOrProducts = it },
                                    label = { Text("Popular Routes Served") },
                                    placeholder = { Text("e.g., Ranchi to Patratu Valley, Netarhat hill transit") },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        // Expected Charges
                        OutlinedTextField(
                            value = expectedCharges,
                            onValueChange = { expectedCharges = it },
                            label = { Text("Expected Charges / Price Range") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Mobile number
                        OutlinedTextField(
                            value = mobile,
                            onValueChange = { mobile = it },
                            label = { Text("Mobile Number (Keypad or Smartphone)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("partner_mobile_input")
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Button(
                            onClick = {
                                if (name.isBlank() || mobile.length < 8) {
                                    validationError = "Please enter your name and valid mobile number."
                                } else {
                                    validationError = null
                                    EcoConnectRepository.instance.submitPartnerRegistration(
                                        type = selectedType,
                                        name = name,
                                        village = village.ifBlank { "Local Village" },
                                        district = district,
                                        languages = languages,
                                        experienceOrCapacity = experienceOrCapacity,
                                        servicesOrProducts = servicesOrProducts.ifBlank { "Standard eco-tourism services" },
                                        expectedCharges = expectedCharges,
                                        mobile = mobile
                                    )
                                    submitted = true
                                    onSubmitSuccess()
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ForestGreen800,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("submit_partner_registration_button")
                        ) {
                            Text(
                                text = "Submit Registration",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }
}
