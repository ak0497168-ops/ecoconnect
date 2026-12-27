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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*

@Composable
fun RegisterScreen(
    language: AppLanguage,
    onRegisterSuccess: (UserRole) -> Unit,
    onNavigateLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val repo = EcoConnectRepository.instance

    var selectedRole by remember { mutableStateOf(RegistrationRole.TOURIST) }

    // Common fields
    var fullName by remember { mutableStateOf("") }
    var mobileNumber by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("Ranchi") }

    // Tourist fields
    var preferredLanguage by remember { mutableStateOf("English") }

    // Guide fields
    var village by remember { mutableStateOf("") }
    var languagesText by remember { mutableStateOf("Hindi, English, Nagpuri") }
    var experienceYears by remember { mutableStateOf("3") }
    var specialization by remember { mutableStateOf("Nature & Waterfalls") }
    var servicesText by remember { mutableStateOf("Guided Walks, Photography assistance") }
    var dailyChargeText by remember { mutableStateOf("800") }
    var shortIntro by remember { mutableStateOf("") }
    var profilePhotoUrl by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    val jharkhandDistricts = listOf(
        "Ranchi", "Ramgarh", "Latehar", "Deoghar", "Khunti", "Gumla",
        "Hazaribagh", "East Singhbhum", "West Singhbhum", "Bokaro", "Dhanbad"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .testTag("register_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // Top Navigation Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onNavigateLogin,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back to Login")
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Create Account",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen900
                        )
                    )
                    Text(
                        text = "Join EcoConnect Jharkhand",
                        style = MaterialTheme.typography.bodySmall.copy(color = ForestGreen700)
                    )
                }
            }
        }

        // Role Selector: Tourist vs Local Guide (Strictly ONLY 2 Roles Allowed)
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
                        .padding(14.dp)
                ) {
                    Text(
                        text = "SELECT ACCOUNT TYPE",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen800,
                            letterSpacing = 1.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Tourist Option
                        val isTourist = selectedRole == RegistrationRole.TOURIST
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isTourist) ForestGreen800 else CreamSurfaceVariant,
                            contentColor = if (isTourist) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedRole = RegistrationRole.TOURIST
                                    errorMessage = null
                                }
                                .testTag("select_tourist_role_button")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    modifier = Modifier.size(28.dp),
                                    tint = if (isTourist) Color.White else ForestGreen800
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Tourist",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Explore & Book",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isTourist) ForestGreen100 else TextSecondary,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }

                        // Local Guide Option
                        val isGuide = selectedRole == RegistrationRole.GUIDE
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isGuide) ForestGreen800 else CreamSurfaceVariant,
                            contentColor = if (isGuide) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    selectedRole = RegistrationRole.GUIDE
                                    errorMessage = null
                                }
                                .testTag("select_guide_role_button")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SupervisorAccount,
                                    contentDescription = null,
                                    modifier = Modifier.size(28.dp),
                                    tint = if (isGuide) Color.White else ForestGreen800
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Local Guide",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Lead Eco Tours",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isGuide) ForestGreen100 else TextSecondary,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // Error message banner
        if (errorMessage != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ErrorRed.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = ErrorRed)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = errorMessage ?: "",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = ErrorRed,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }

        // Form Fields Container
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
                    // Full Name
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it; errorMessage = null },
                        label = { Text("Full Name *") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = ForestGreen700) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("register_fullname_input")
                    )

                    // Mobile Number
                    OutlinedTextField(
                        value = mobileNumber,
                        onValueChange = { mobileNumber = it; errorMessage = null },
                        label = { Text("Mobile Number *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = ForestGreen700) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("register_phone_input")
                    )

                    // Email
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; errorMessage = null },
                        label = { Text("Email Address") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = ForestGreen700) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("register_email_input")
                    )

                    // Password
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; errorMessage = null },
                        label = { Text("Password (Min 6 characters) *") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = ForestGreen700) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("register_password_input")
                    )

                    // Confirm Password
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it; errorMessage = null },
                        label = { Text("Confirm Password *") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        leadingIcon = { Icon(Icons.Default.LockReset, contentDescription = null, tint = ForestGreen700) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("register_confirm_password_input")
                    )

                    // District
                    Text(
                        text = "District in Jharkhand",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                    OutlinedTextField(
                        value = district,
                        onValueChange = { district = it },
                        label = { Text("District") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Place, contentDescription = null, tint = ForestGreen700) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("register_district_input")
                    )

                    // TOURIST SPECIFIC FIELDS
                    if (selectedRole == RegistrationRole.TOURIST) {
                        Text(
                            text = "Preferred Language",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_language_selector"),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            listOf("English", "Hindi").forEach { lang ->
                                val isSelected = preferredLanguage == lang
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { preferredLanguage = lang },
                                    label = { Text(if (lang == "Hindi") "हिन्दी (Hindi)" else "English") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ForestGreen800,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Submit Button for Tourist
                        Button(
                            onClick = {
                                isSubmitting = true
                                val result = repo.registerTourist(
                                    fullName = fullName,
                                    mobileNumber = mobileNumber,
                                    email = email,
                                    password = password,
                                    confirmPassword = confirmPassword,
                                    district = district,
                                    language = preferredLanguage
                                )
                                isSubmitting = false
                                result.onSuccess {
                                    onRegisterSuccess(UserRole.TOURIST)
                                }.onFailure { error ->
                                    errorMessage = error.message ?: "Registration failed"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ForestGreen800,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("create_tourist_account_button")
                        ) {
                            Text(
                                text = "Create Tourist Account",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    // LOCAL GUIDE SPECIFIC FIELDS
                    if (selectedRole == RegistrationRole.GUIDE) {
                        // Village
                        OutlinedTextField(
                            value = village,
                            onValueChange = { village = it },
                            label = { Text("Village / Gram Panchayat *") },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Home, contentDescription = null, tint = ForestGreen700) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_guide_village_input")
                        )

                        // Languages
                        OutlinedTextField(
                            value = languagesText,
                            onValueChange = { languagesText = it },
                            label = { Text("Languages Known (Comma separated) *") },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Translate, contentDescription = null, tint = ForestGreen700) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Experience (Years)
                        OutlinedTextField(
                            value = experienceYears,
                            onValueChange = { experienceYears = it },
                            label = { Text("Experience (Years) *") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            leadingIcon = { Icon(Icons.Default.Star, contentDescription = null, tint = ForestGreen700) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Specialization
                        OutlinedTextField(
                            value = specialization,
                            onValueChange = { specialization = it },
                            label = { Text("Specialization (e.g. Waterfalls, Nature, Tribal Culture) *") },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Park, contentDescription = null, tint = ForestGreen700) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Services
                        OutlinedTextField(
                            value = servicesText,
                            onValueChange = { servicesText = it },
                            label = { Text("Services (e.g. Guided Trek, Photography) *") },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Checklist, contentDescription = null, tint = ForestGreen700) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Expected Daily Charge
                        OutlinedTextField(
                            value = dailyChargeText,
                            onValueChange = { dailyChargeText = it },
                            label = { Text("Expected Daily Charge (₹ / day) *") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            leadingIcon = { Icon(Icons.Default.CurrencyRupee, contentDescription = null, tint = ForestGreen700) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("register_guide_charge_input")
                        )

                        // Short Introduction
                        OutlinedTextField(
                            value = shortIntro,
                            onValueChange = { shortIntro = it },
                            label = { Text("Short Introduction / Bio") },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Profile Photo URL
                        OutlinedTextField(
                            value = profilePhotoUrl,
                            onValueChange = { profilePhotoUrl = it },
                            label = { Text("Profile Photo URL (Optional)") },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Image, contentDescription = null, tint = ForestGreen700) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Verification notice
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = TribalOchre.copy(alpha = 0.15f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = EarthBrown800)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Note: New guide accounts start with 'pending' verification status and must be approved by an administrator before appearing publicly.",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = EarthBrown800,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Submit Button for Guide
                        Button(
                            onClick = {
                                isSubmitting = true
                                val langs = languagesText.split(",").map { it.trim() }.filter { it.isNotBlank() }
                                val srvs = servicesText.split(",").map { it.trim() }.filter { it.isNotBlank() }
                                val charge = dailyChargeText.toIntOrNull() ?: 800
                                val exp = experienceYears.toIntOrNull() ?: 1

                                val result = repo.registerGuide(
                                    fullName = fullName,
                                    mobileNumber = mobileNumber,
                                    email = email,
                                    password = password,
                                    confirmPassword = confirmPassword,
                                    village = village,
                                    district = district,
                                    languages = langs,
                                    experienceYears = exp,
                                    specialization = specialization,
                                    services = srvs,
                                    dailyCharge = charge,
                                    bio = shortIntro,
                                    photoUrl = profilePhotoUrl
                                )
                                isSubmitting = false
                                result.onSuccess {
                                    onRegisterSuccess(UserRole.GUIDE)
                                }.onFailure { error ->
                                    errorMessage = error.message ?: "Registration failed"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ForestGreen800,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("create_guide_account_button")
                        ) {
                            Text(
                                text = "Create Guide Account",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Already have an account? Login
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Already have an account? ",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Login",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = ForestGreen800,
                                fontWeight = FontWeight.Bold
                            ),
                            modifier = Modifier
                                .clickable { onNavigateLogin() }
                                .testTag("register_to_login_link")
                        )
                    }
                }
            }
        }
    }
}
