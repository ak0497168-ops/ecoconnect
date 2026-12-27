package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.components.AppBottomNavigation
import com.example.ui.components.AppHeader
import com.example.ui.components.AppTab
import com.example.ui.screens.*
import com.example.ui.theme.*

sealed class ScreenState {
    data object MainTabs : ScreenState()
    data class DestinationDetails(val destination: Destination) : ScreenState()
    data class GuideProfile(val guide: Guide) : ScreenState()
    data class GuideBooking(val guide: Guide, val defaultDestination: Destination?) : ScreenState()
    data class BookingConfirmation(val request: GuideBookingRequest) : ScreenState()
    data object Community : ScreenState()
    data object PartnerRegistration : ScreenState()
    data object KeypadSupport : ScreenState()
    data object SavedDestinations : ScreenState()
    data object MyRequests : ScreenState()
    data object GlobalSearch : ScreenState()
    data object Login : ScreenState()
    data object Register : ScreenState()
    data object GuideDashboard : ScreenState()
    data object AdminDashboard : ScreenState()
    data object Support : ScreenState()
    data class CreateTourismPackage(val requestId: String) : ScreenState()
    data class TrackTourism(val requestId: String? = null) : ScreenState()
    data class TourismPayment(val packageId: String) : ScreenState()
    data class SelfBooking(val destination: Destination) : ScreenState()
}

@Composable
fun EcoConnectApp(
    repository: EcoConnectRepository = EcoConnectRepository.instance,
    modifier: Modifier = Modifier
) {
    val uiState by repository.uiState.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(AppTab.HOME) }
    var currentScreen by remember {
        mutableStateOf<ScreenState>(
            if (uiState.isLoggedIn) {
                when (uiState.userRole) {
                    UserRole.GUIDE -> ScreenState.GuideDashboard
                    UserRole.ADMIN -> ScreenState.AdminDashboard
                    else -> ScreenState.MainTabs
                }
            } else {
                ScreenState.Login
            }
        )
    }
    val screenStack = remember { mutableStateListOf<ScreenState>() }
    var showRoleDialog by remember { mutableStateOf(false) }

    fun navigateTo(newScreen: ScreenState) {
        screenStack.add(currentScreen)
        currentScreen = newScreen
    }

    fun navigateBack() {
        if (screenStack.isNotEmpty()) {
            currentScreen = screenStack.removeAt(screenStack.lastIndex)
        } else {
            currentScreen = if (uiState.isLoggedIn) ScreenState.MainTabs else ScreenState.Login
        }
    }

    // Hardware/Gesture Back Navigation Handler
    BackHandler(enabled = true) {
        when {
            currentScreen == ScreenState.Login && !uiState.isLoggedIn -> {
                // Prevent going back to authenticated screens after logout
            }
            currentScreen is ScreenState.Register -> {
                navigateBack()
            }
            currentScreen != ScreenState.MainTabs -> {
                navigateBack()
            }
            activeTab != AppTab.HOME -> {
                activeTab = AppTab.HOME
            }
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.activeNotificationMessage) {
        val msg = uiState.activeNotificationMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(
                message = msg,
                duration = SnackbarDuration.Short
            )
            repository.clearNotification()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (currentScreen == ScreenState.MainTabs) {
                AppHeader(
                    language = uiState.language,
                    isLowDataMode = uiState.isLowDataMode,
                    isOnline = uiState.isOnline,
                    userRole = uiState.userRole,
                    onToggleLanguage = { repository.toggleLanguage() },
                    onToggleLowData = { repository.toggleLowDataMode() },
                    onToggleOnline = { repository.toggleOnlineStatus() },
                    onOpenRoleSelector = { showRoleDialog = true },
                    onOpenKeypadSupport = { navigateTo(ScreenState.KeypadSupport) },
                    onOpenSearch = { navigateTo(ScreenState.GlobalSearch) }
                )
            }
        },
        bottomBar = {
            if (currentScreen == ScreenState.MainTabs) {
                AppBottomNavigation(
                    selectedTab = activeTab,
                    onTabSelected = { selected ->
                        activeTab = selected
                    },
                    language = uiState.language
                )
            }
        },
        modifier = modifier.fillMaxSize().testTag("ecoconnect_app_root")
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (val screen = currentScreen) {
                is ScreenState.MainTabs -> {
                    when (activeTab) {
                        AppTab.HOME -> {
                            HomeScreen(
                                uiState = uiState,
                                onSelectDestination = { dest ->
                                    navigateTo(ScreenState.DestinationDetails(dest))
                                },
                                onSaveToggle = { id -> repository.toggleSaveDestination(id) },
                                onNavigateExplore = { activeTab = AppTab.EXPLORE },
                                onNavigatePlanner = { activeTab = AppTab.TRIP_PLANNER },
                                onNavigateCommunity = { navigateTo(ScreenState.Community) },
                                onNavigateKeypadSupport = { navigateTo(ScreenState.KeypadSupport) },
                                onSearchClick = { navigateTo(ScreenState.GlobalSearch) }
                            )
                        }

                        AppTab.EXPLORE -> {
                            ExploreScreen(
                                uiState = uiState,
                                onSelectDestination = { dest ->
                                    navigateTo(ScreenState.DestinationDetails(dest))
                                },
                                onSaveToggle = { id -> repository.toggleSaveDestination(id) },
                                onToggleLowData = { repository.toggleLowDataMode() }
                            )
                        }

                        AppTab.GUIDES -> {
                            GuidesScreen(
                                uiState = uiState,
                                onViewProfile = { guide ->
                                    navigateTo(ScreenState.GuideProfile(guide))
                                },
                                onBookGuide = { guide ->
                                    navigateTo(ScreenState.GuideBooking(guide, null))
                                }
                            )
                        }

                        AppTab.TRIP_PLANNER -> {
                            TripPlannerScreen(
                                uiState = uiState,
                                onGeneratePlan = { start, dest, days, travellers, budget, style, interests ->
                                    repository.generateTripPlan(
                                        startLocation = start,
                                        destinationRegion = dest,
                                        numberOfDays = days,
                                        travellersCount = travellers,
                                        budgetStyle = budget,
                                        travelStyle = style,
                                        selectedInterests = interests
                                    )
                                }
                            )
                        }

                        AppTab.PROFILE -> {
                            ProfileScreen(
                                uiState = uiState,
                                onToggleLanguage = { repository.toggleLanguage() },
                                onToggleLowData = { repository.toggleLowDataMode() },
                                onNavigateSaved = { navigateTo(ScreenState.SavedDestinations) },
                                onNavigateRequests = { navigateTo(ScreenState.MyRequests) },
                                onNavigateKeypadSupport = { navigateTo(ScreenState.KeypadSupport) },
                                onNavigateCommunity = { navigateTo(ScreenState.Community) },
                                onNavigateGuideDashboard = { navigateTo(ScreenState.GuideDashboard) },
                                onNavigateAdminDashboard = { navigateTo(ScreenState.AdminDashboard) },
                                onNavigateSupport = { navigateTo(ScreenState.Support) },
                                onNavigateLogin = { navigateTo(ScreenState.Login) },
                                onNavigateTrackTourism = { navigateTo(ScreenState.TrackTourism(null)) },
                                onLogout = {
                                    repository.logout()
                                    screenStack.clear()
                                    currentScreen = ScreenState.Login
                                }
                            )
                        }
                    }
                }

                is ScreenState.DestinationDetails -> {
                    DestinationDetailsScreen(
                        destination = screen.destination,
                        uiState = uiState,
                        onBackClick = { navigateBack() },
                        onSaveToggle = { repository.toggleSaveDestination(screen.destination.id) },
                        onViewGuideProfile = { guide ->
                            navigateTo(ScreenState.GuideProfile(guide))
                        },
                        onBookGuide = { guide ->
                            navigateTo(ScreenState.GuideBooking(guide, screen.destination))
                        },
                        onSelfBookingClick = { dest ->
                            navigateTo(ScreenState.SelfBooking(dest))
                        }
                    )
                }

                is ScreenState.SelfBooking -> {
                    SelfBookingScreen(
                        destination = screen.destination,
                        uiState = uiState,
                        onBackClick = { navigateBack() },
                        onBookingSuccess = { req ->
                            screenStack.clear()
                            currentScreen = ScreenState.BookingConfirmation(req)
                        },
                        onViewGuideProfile = { guide ->
                            navigateTo(ScreenState.GuideProfile(guide))
                        },
                        onBookGuideSeparately = { guide ->
                            navigateTo(ScreenState.GuideBooking(guide, screen.destination))
                        }
                    )
                }

                is ScreenState.GuideProfile -> {
                    GuideProfileScreen(
                        guide = screen.guide,
                        uiState = uiState,
                        onBackClick = { navigateBack() },
                        onBookGuideClick = { guide ->
                            navigateTo(ScreenState.GuideBooking(guide, null))
                        }
                    )
                }

                is ScreenState.GuideBooking -> {
                    GuideBookingScreen(
                        guide = screen.guide,
                        defaultDestination = screen.defaultDestination,
                        uiState = uiState,
                        onBackClick = { navigateBack() },
                        onSubmitSuccess = { req ->
                            screenStack.clear()
                            currentScreen = ScreenState.BookingConfirmation(req)
                        }
                    )
                }

                is ScreenState.BookingConfirmation -> {
                    BookingConfirmationScreen(
                        request = screen.request,
                        language = uiState.language,
                        onBackHome = {
                            screenStack.clear()
                            activeTab = AppTab.HOME
                            currentScreen = ScreenState.MainTabs
                        },
                        onViewMyRequests = {
                            screenStack.clear()
                            currentScreen = ScreenState.MyRequests
                        },
                        onTrackTourism = { reqId ->
                            navigateTo(ScreenState.TrackTourism(reqId))
                        }
                    )
                }

                is ScreenState.Community -> {
                    CommunityScreen(
                        uiState = uiState,
                        onBackClick = { navigateBack() },
                        onNavigateRegisterPartner = { navigateTo(ScreenState.PartnerRegistration) }
                    )
                }

                is ScreenState.PartnerRegistration -> {
                    PartnerRegistrationScreen(
                        uiState = uiState,
                        onBackClick = { navigateBack() },
                        onSubmitSuccess = {}
                    )
                }

                is ScreenState.KeypadSupport -> {
                    KeypadSupportScreen(
                        language = uiState.language,
                        onBackClick = { navigateBack() }
                    )
                }

                is ScreenState.SavedDestinations -> {
                    SavedDestinationsScreen(
                        uiState = uiState,
                        onSelectDestination = { dest ->
                            navigateTo(ScreenState.DestinationDetails(dest))
                        },
                        onSaveToggle = { id -> repository.toggleSaveDestination(id) },
                        onBackClick = { navigateBack() }
                    )
                }

                is ScreenState.MyRequests -> {
                    MyRequestsScreen(
                        uiState = uiState,
                        onBackClick = { navigateBack() },
                        onTrackTourism = { reqId ->
                            navigateTo(ScreenState.TrackTourism(reqId))
                        }
                    )
                }

                is ScreenState.GlobalSearch -> {
                    GlobalSearchScreen(
                        language = uiState.language,
                        onBackClick = { navigateBack() },
                        onSelectDestination = { dest ->
                            navigateTo(ScreenState.DestinationDetails(dest))
                        },
                        onSelectGuide = { guide ->
                            navigateTo(ScreenState.GuideProfile(guide))
                        }
                    )
                }

                is ScreenState.Login -> {
                    LoginScreen(
                        language = uiState.language,
                        onLoginSuccess = { role ->
                            screenStack.clear()
                            when (role) {
                                UserRole.GUIDE -> currentScreen = ScreenState.GuideDashboard
                                UserRole.ADMIN -> currentScreen = ScreenState.AdminDashboard
                                else -> {
                                    activeTab = AppTab.HOME
                                    currentScreen = ScreenState.MainTabs
                                }
                            }
                        },
                        onNavigateRegister = {
                            navigateTo(ScreenState.Register)
                        },
                        onContinueGuest = {
                            screenStack.clear()
                            activeTab = AppTab.HOME
                            currentScreen = ScreenState.MainTabs
                        },
                        onBackClick = if (screenStack.isNotEmpty()) { { navigateBack() } } else null
                    )
                }

                is ScreenState.Register -> {
                    RegisterScreen(
                        language = uiState.language,
                        onRegisterSuccess = { role ->
                            screenStack.clear()
                            when (role) {
                                UserRole.GUIDE -> currentScreen = ScreenState.GuideDashboard
                                else -> {
                                    activeTab = AppTab.HOME
                                    currentScreen = ScreenState.MainTabs
                                }
                            }
                        },
                        onNavigateLogin = {
                            navigateBack()
                        }
                    )
                }

                is ScreenState.GuideDashboard -> {
                    GuideDashboardScreen(
                        uiState = uiState,
                        onBackClick = { navigateBack() },
                        onCreatePackage = { reqId ->
                            navigateTo(ScreenState.CreateTourismPackage(reqId))
                        }
                    )
                }

                is ScreenState.AdminDashboard -> {
                    AdminDashboardScreen(
                        uiState = uiState,
                        onBackClick = { navigateBack() }
                    )
                }

                is ScreenState.Support -> {
                    SupportScreen(
                        uiState = uiState,
                        onBackClick = { navigateBack() }
                    )
                }

                is ScreenState.CreateTourismPackage -> {
                    CreateTourismPackageScreen(
                        requestId = screen.requestId,
                        uiState = uiState,
                        onBackClick = { navigateBack() }
                    )
                }

                is ScreenState.TrackTourism -> {
                    TrackTourismScreen(
                        initialRequestId = screen.requestId,
                        uiState = uiState,
                        onBackClick = { navigateBack() },
                        onNavigatePayment = { pkgId ->
                            navigateTo(ScreenState.TourismPayment(pkgId))
                        }
                    )
                }

                is ScreenState.TourismPayment -> {
                    TourismPaymentScreen(
                        packageId = screen.packageId,
                        uiState = uiState,
                        onBackClick = { navigateBack() },
                        onViewPackage = { reqId ->
                            navigateTo(ScreenState.TrackTourism(reqId))
                        },
                        onBackToHome = {
                            screenStack.clear()
                            activeTab = AppTab.HOME
                            currentScreen = ScreenState.MainTabs
                        }
                    )
                }
            }
        }
    }

    // Role Switcher Modal Dialog
    if (showRoleDialog) {
        AlertDialog(
            onDismissRequest = { showRoleDialog = false },
            title = { Text("Switch Active User Role", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Select a persona to test MongoDB JWT permissions and role-based screens:")
                    UserRole.values().forEach { role ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (uiState.userRole == role) ForestGreen100 else CreamSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    repository.setUserRole(role)
                                    showRoleDialog = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = when (role) {
                                        UserRole.TOURIST -> Icons.Default.Person
                                        UserRole.GUIDE -> Icons.Default.SupervisorAccount
                                        UserRole.ADMIN -> Icons.Default.AdminPanelSettings
                                        UserRole.LOCAL_PARTNER -> Icons.Default.Handshake
                                    },
                                    contentDescription = null,
                                    tint = ForestGreen800
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(text = role.label, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = when (role) {
                                            UserRole.TOURIST -> "Ananya Sen (Browse & Book)"
                                            UserRole.GUIDE -> "Amit Kumar (Patratu Valley)"
                                            UserRole.ADMIN -> "EcoConnect Administrator"
                                            UserRole.LOCAL_PARTNER -> "Rameshwar Munda (Homestay)"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showRoleDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = ForestGreen800)) {
                    Text("Close")
                }
            }
        )
    }
}
