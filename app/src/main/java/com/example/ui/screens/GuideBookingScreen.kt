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
fun GuideBookingScreen(
    guide: Guide,
    defaultDestination: Destination?,
    uiState: EcoConnectUiState,
    onBackClick: () -> Unit,
    onSubmitSuccess: (GuideBookingRequest) -> Unit,
    modifier: Modifier = Modifier
) {
    val language = uiState.language
    val destinations = DestinationsData.destinations

    var selectedDestination by remember {
        mutableStateOf(
            defaultDestination ?: destinations.find { guide.destinationIds.contains(it.id) } ?: destinations.first()
        )
    }
    var travelDate by remember { mutableStateOf("2026-11-20") }
    var touristsCount by remember { mutableStateOf(2) }
    var duration by remember { mutableStateOf("1 Full Day") }
    var preferredLanguage by remember { mutableStateOf(guide.languages.firstOrNull() ?: "Hindi") }
    var mobileNumber by remember { mutableStateOf(uiState.userMobile) }
    var specialRequirements by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val multiplier = if (duration.contains("2")) 2 else 1
    val estimatedTotal = guide.pricePerDay * multiplier

    Scaffold(
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = Translations.get("estimated_charges", language),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                            Text(
                                text = "₹$estimatedTotal",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreen800
                                )
                            )
                        }

                        Button(
                            onClick = {
                                if (mobileNumber.length < 8) {
                                    errorMessage = "Please enter a valid mobile number."
                                } else {
                                    errorMessage = null
                                    val request = EcoConnectRepository.instance.submitGuideBooking(
                                        destination = selectedDestination,
                                        guide = guide,
                                        date = travelDate,
                                        tourists = touristsCount,
                                        duration = duration,
                                        language = preferredLanguage,
                                        mobile = mobileNumber,
                                        requirements = specialRequirements
                                    )
                                    onSubmitSuccess(request)
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ForestGreen800,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                            modifier = Modifier.testTag("submit_guide_booking_button")
                        ) {
                            Text(
                                text = Translations.get("submit_request", language),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("guide_booking_screen"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .testTag("booking_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = Translations.get("request_guide_title", language),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Text(
                            text = "Assigned Guide: ${guide.name}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = ForestGreen800,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }

            // Demo disclaimer notice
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
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Frontend Demo Mode: Guide request is recorded locally without actual online payments or SMS gateways.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = EarthBrown800,
                                fontSize = 12.sp
                            )
                        )
                    }
                }
            }

            // Error display if any
            if (errorMessage != null) {
                item {
                    Text(
                        text = errorMessage!!,
                        color = ErrorRed,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            // Destination Field (Selectable)
            item {
                Column {
                    Text(
                        text = "Destination",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, ForestGreen600),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = ForestGreen800
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "${selectedDestination.name} (${selectedDestination.district})",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }
            }

            // Travel Date Field
            item {
                Column {
                    Text(
                        text = Translations.get("travel_date", language),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val isDateAvailable = EcoConnectRepository.instance.checkGuideAvailability(guide.id, travelDate)

                    OutlinedTextField(
                        value = travelDate,
                        onValueChange = { travelDate = it },
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = null,
                                tint = ForestGreen700
                            )
                        },
                        trailingIcon = {
                            if (isDateAvailable) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Available", tint = SuccessGreen)
                            } else {
                                Icon(Icons.Default.Warning, contentDescription = "Unavailable", tint = WarningAmber)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_date_field")
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    if (!isDateAvailable) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = WarningAmber.copy(alpha = 0.15f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = EarthBrown800, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Guide is marked Busy on $travelDate in MongoDB availability calendar. You can still submit a tentative request.",
                                    style = MaterialTheme.typography.bodySmall.copy(color = EarthBrown800, fontSize = 11.sp)
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "✓ Guide is Available on this date in MongoDB calendar",
                            style = MaterialTheme.typography.labelSmall.copy(color = ForestGreen800, fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }

            // Number of Tourists Stepper
            item {
                Column {
                    Text(
                        text = Translations.get("tourists_count", language),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Group,
                                    contentDescription = null,
                                    tint = ForestGreen800
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "$touristsCount Tourist${if (touristsCount > 1) "s" else ""}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IconButton(
                                    onClick = { if (touristsCount > 1) touristsCount-- },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(CreamSurfaceVariant)
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = ForestGreen800)
                                }
                                IconButton(
                                    onClick = { if (touristsCount < 15) touristsCount++ },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(CreamSurfaceVariant)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Increase", tint = ForestGreen800)
                                }
                            }
                        }
                    }
                }
            }

            // Tour Duration Radio/Chips
            item {
                Column {
                    Text(
                        text = Translations.get("duration", language),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val durations = listOf("Half Day (4 hrs)", "1 Full Day", "2 Days Trip")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        durations.forEach { dur ->
                            val isSelected = duration == dur
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) ForestGreen800 else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { duration = dur }
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dur,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Preferred Language Selector
            item {
                Column {
                    Text(
                        text = Translations.get("preferred_language", language),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val langs = guide.languages + listOf("Santhali", "Mundari")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        langs.distinct().forEach { l ->
                            val isSelected = preferredLanguage == l
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) ForestGreen700 else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { preferredLanguage = l }
                            ) {
                                Text(
                                    text = l,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Mobile Number Input
            item {
                Column {
                    Text(
                        text = Translations.get("mobile_number", language),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = mobileNumber,
                        onValueChange = { mobileNumber = it },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = null,
                                tint = ForestGreen700
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_mobile_field")
                    )
                }
            }

            // Special Requirements Input
            item {
                Column {
                    Text(
                        text = Translations.get("special_requirements", language),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = specialRequirements,
                        onValueChange = { specialRequirements = it },
                        placeholder = { Text("e.g., Elder family member with slow pace, vegetarian tribal food preferences, camera viewpoints") },
                        minLines = 3,
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_requirements_field")
                    )
                }
            }
        }
    }
}
