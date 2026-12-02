package com.example.boardinghouse.core.navigation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.boardinghouse.core.ble.TenantPresenceMonitoringService

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import com.example.boardinghouse.data.auth.AuthRepository
import com.example.boardinghouse.data.announcement.AnnouncementViewModel
import com.example.boardinghouse.ui.announcement.AnnouncementListScreen
import com.example.boardinghouse.ui.announcement.CreateAnnouncementScreen
import com.example.boardinghouse.ui.auth.AuthScreen
import com.example.boardinghouse.ui.home.SignedInScreen
import com.example.boardinghouse.ui.home.SignedInViewModel
import com.example.boardinghouse.ui.landlord.CreateHouseScreen
import com.example.boardinghouse.ui.landlord.HouseViewModel
import com.example.boardinghouse.ui.landlord.LandlordDashboardScreen
import com.example.boardinghouse.ui.landlord.RoomViewModel
import com.example.boardinghouse.ui.landlord.RoomManagementScreen
import com.example.boardinghouse.ui.landlord.TenantViewModel
import com.example.boardinghouse.ui.landlord.TenantManagementScreen
import com.example.boardinghouse.ui.presence.TenantPresenceScreen
import com.example.boardinghouse.ui.presence.TenantPresenceViewModel
import com.example.boardinghouse.ui.enrollment.LandlordEnrollmentViewModel
import com.example.boardinghouse.ui.enrollment.TenantQrScannerScreen
import com.example.boardinghouse.ui.presence.TenantBleMonitorScreen
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

import com.example.boardinghouse.ui.billing.BillingViewModel
import com.example.boardinghouse.ui.billing.BillingManagementScreen

import com.example.boardinghouse.ui.billing.TenantBillingViewModel
import com.example.boardinghouse.ui.billing.TenantBillingScreen
import com.example.boardinghouse.ui.billing.TenantPaymentDetailScreen

import com.example.boardinghouse.ui.inquiry.InquiryViewModel
import com.example.boardinghouse.ui.inquiry.InquiryListScreen
import com.example.boardinghouse.ui.inquiry.CreateInquiryScreen
import com.example.boardinghouse.ui.inquiry.InquiryDetailScreen
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Scaffold
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.boardinghouse.ui.home.TenantBottomNavigation
import androidx.compose.foundation.layout.padding
import com.example.boardinghouse.ui.announcement.AnnouncementDetailScreen
import com.example.boardinghouse.ui.announcement.EditAnnouncementScreen

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.graphics.Color
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import com.example.boardinghouse.data.remote.SupabaseProvider
@Serializable
private data class SignedInProfileHeader(
    @SerialName("full_name")
    val fullName: String
)

private suspend fun loadLandlordDisplayName(): String {
    return try {
        val userId = SupabaseProvider.client.auth.currentUserOrNull()?.id
            ?: return "Landlord"

        SupabaseProvider.client
            .from("profiles")
            .select {
                filter {
                    eq("id", userId)
                }
            }
            .decodeSingle<SignedInProfileHeader>()
            .fullName
            .ifBlank { "Landlord" }
    } catch (_: Exception) {
        "Landlord"
    }
}

private object Routes {
    const val AUTH = "auth"
    const val HOME = "home"
    const val CREATE_HOUSE = "create_house"
    const val ROOM_MANAGEMENT = "room_management/{houseId}"
    const val TENANT_MANAGEMENT = "tenant_management"
    const val TENANT_PRESENCE = "tenant_presence/{houseId}"
    const val ANNOUNCEMENTS = "announcements"
    const val CREATE_ANNOUNCEMENT = "create_announcement"
    const val TENANT_ANNOUNCEMENTS = "tenant_announcements"
    const val ANNOUNCEMENT_DETAIL = "announcement_detail/{announcementId}"
    const val EDIT_ANNOUNCEMENT = "edit_announcement/{announcementId}"
    const val BILLING_MANAGEMENT = "billing_management"
    const val TENANT_BILLING = "tenant_billing"
    const val TENANT_DEVICE_ENROLLMENT = "tenant_device_enrollment"
    const val TENANT_BLE_MONITOR = "tenant_ble_monitor"
    const val TENANT_PAYMENT_DETAIL = "tenant_payment_detail/{billingId}"
    const val INQUIRIES = "inquiries"
    const val CREATE_INQUIRY = "create_inquiry"
    const val INQUIRY_DETAIL = "inquiry_detail/{inquiryId}"


}

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val navController = rememberNavController()
    val repository = remember { AuthRepository() }
    val scope = rememberCoroutineScope()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    var currentUserRole by remember {
        mutableStateOf<String?>(null)
    }
    var landlordDisplayName by remember {
        mutableStateOf("Landlord")
    }
    var startDestination by remember {
        mutableStateOf<String?>(null)
    }

    // Wait until Supabase has finished restoring its saved Android session
    // before deciding whether to show the login screen or the user's home.
    LaunchedEffect(Unit) {
        try {
            if (SupabaseProvider.isConfigured) {
                SupabaseProvider.client.auth.awaitInitialization()
            }

            if (repository.isSignedIn()) {
                val role = repository.getCurrentUserRole()
                currentUserRole = role

                if (role == "landlord") {
                    landlordDisplayName = loadLandlordDisplayName()
                    startDestination = Routes.CREATE_HOUSE
                } else if (role == "tenant") {
                    startDestination = Routes.HOME
                    val prefs = context.getSharedPreferences(
                        TenantPresenceMonitoringService.PREFS,
                        android.content.Context.MODE_PRIVATE
                    )
                    val optedIn = prefs.getBoolean(TenantPresenceMonitoringService.KEY_ENABLED, false)
                    val houseId = prefs.getString(TenantPresenceMonitoringService.KEY_HOUSE_ID, null)
                    val blePermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        listOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
                    } else listOf(Manifest.permission.ACCESS_FINE_LOCATION)
                    val permissionsGranted = blePermissions.all {
                        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
                    }
                    if (optedIn && permissionsGranted && !houseId.isNullOrBlank()) {
                        runCatching { TenantPresenceMonitoringService.start(context, houseId) }
                    }
                } else {
                    startDestination = Routes.AUTH
                }
            } else {
                currentUserRole = null
                startDestination = Routes.AUTH
            }
        } catch (e: Exception) {
            // Keep the app out of the main navigation until Auth restoration
            // and role resolution have completed. If role lookup fails, let
            // the existing HOME route display its own retry/error state.
            currentUserRole = null
            startDestination = if (repository.isSignedIn()) {
                Routes.HOME
            } else {
                Routes.AUTH
            }
        }
    }

    // Shared by the announcement list and create screens.
    val announcementViewModel: AnnouncementViewModel = viewModel()
    val inquiryViewModel: InquiryViewModel = viewModel()

    Scaffold(
        bottomBar = {
            // Keep the tenant bottom navigation visible on the main feature
            // screens and their detail/create screens, so tenants can switch
            // tabs without repeatedly pressing Back.
            val tenantRoutes = setOf(
                Routes.HOME,
                Routes.TENANT_BILLING,
                Routes.TENANT_PAYMENT_DETAIL,
                Routes.INQUIRIES,
                Routes.CREATE_INQUIRY,
                Routes.INQUIRY_DETAIL,
                Routes.TENANT_ANNOUNCEMENTS,
                Routes.ANNOUNCEMENT_DETAIL
            )

            // Detail screens highlight their parent tab.
            val selectedTenantTab = when (currentRoute) {
                Routes.TENANT_PAYMENT_DETAIL -> Routes.TENANT_BILLING
                Routes.CREATE_INQUIRY,
                Routes.INQUIRY_DETAIL -> Routes.INQUIRIES
                Routes.ANNOUNCEMENT_DETAIL -> Routes.TENANT_ANNOUNCEMENTS
                else -> currentRoute ?: Routes.HOME
            }

            if (
                currentUserRole == "tenant" &&
                currentRoute in tenantRoutes
            ) {
                TenantBottomNavigation(
                    selectedRoute = selectedTenantTab,
                    onNavigate = { route ->
                        // Return to the tenant home root first, then open the
                        // selected tab. This removes stale detail screens from
                        // the previous feature and makes Home reliably usable.
                        if (route != currentRoute) {
                            navController.navigate(route) {
                                popUpTo(Routes.HOME) {
                                    inclusive = false
                                }
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->

        if (startDestination == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF11796F))
            }
        } else {
            NavHost(
                navController = navController,
                startDestination = startDestination!!,
                modifier = Modifier.padding(innerPadding)
            ) {

                // AUTHENTICATION
                composable(Routes.AUTH) {
                    AuthScreen(
                        onAuthenticated = {
                            scope.launch {
                                try {
                                    val role = repository.getCurrentUserRole()
                                    currentUserRole = role
                                    if (role == "landlord") {
                                        landlordDisplayName = loadLandlordDisplayName()
                                    }

                                    val destination = when (role) {
                                        "landlord" -> Routes.CREATE_HOUSE
                                        "tenant" -> Routes.HOME
                                        else -> Routes.AUTH
                                    }

                                    navController.navigate(destination) {
                                        popUpTo(Routes.AUTH) {
                                            inclusive = true
                                        }
                                    }
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }
                        }
                    )
                }

                // LANDLORD DASHBOARD
                composable(Routes.CREATE_HOUSE) {
                    val houseViewModel: HouseViewModel = viewModel()

                    val isLoading by houseViewModel.isLoading.collectAsState()
                    val errorMessage by houseViewModel.errorMessage.collectAsState()
                    val createdHouse by houseViewModel.createdHouse.collectAsState()

                    LaunchedEffect(Unit) {
                        houseViewModel.loadMyHouse()
                    }

                    if (isLoading && createdHouse == null) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    } else if (createdHouse != null) {
                        LandlordDashboardScreen(
                            house = createdHouse!!,
                            landlordName = landlordDisplayName,
                            onSignOut = {
                                scope.launch {
                                    try {
                                        repository.signOut()
                                        currentUserRole = null
                                        landlordDisplayName = "Landlord"

                                        navController.navigate(Routes.AUTH) {
                                            popUpTo(Routes.CREATE_HOUSE) {
                                                inclusive = true
                                            }
                                            launchSingleTop = true
                                        }
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }
                                }
                            },
                            onRoomManagementClick = {
                                navController.navigate(
                                    "room_management/${createdHouse!!.id}"
                                )
                            },
                            onTenantManagementClick = {
                                navController.navigate(Routes.TENANT_MANAGEMENT)
                            },
                            onTenantPresenceClick = {
                                navController.navigate("tenant_presence/${createdHouse!!.id}")
                            },
                            onAnnouncementsClick = {
                                announcementViewModel.clearMessages()
                                navController.navigate(Routes.ANNOUNCEMENTS)
                            },
                            onBillingClick = {
                                navController.navigate(Routes.BILLING_MANAGEMENT)
                            },
                            onInquiriesClick = {
                                inquiryViewModel.clearMessages()
                                navController.navigate(Routes.INQUIRIES)
                            }
                        )
                    } else {
                        CreateHouseScreen(
                            onCreateHouse = { name, address ->
                                houseViewModel.createHouse(name, address)
                            },
                            isLoading = isLoading,
                            errorMessage = errorMessage,
                            createdHouse = createdHouse
                        )
                    }
                }

                // ROOM MANAGEMENT
                composable(
                    route = Routes.ROOM_MANAGEMENT,
                    arguments = listOf(
                        navArgument("houseId") {
                            type = NavType.StringType
                        }
                    )
                ) { backStackEntry ->

                    val houseId = backStackEntry.arguments?.getString("houseId")

                    val roomViewModel: RoomViewModel = viewModel()

                    val rooms by roomViewModel.rooms.collectAsState()
                    val isLoading by roomViewModel.isLoading.collectAsState()
                    val errorMessage by roomViewModel.errorMessage.collectAsState()
                    val successMessage by roomViewModel.successMessage.collectAsState()

                    LaunchedEffect(houseId) {
                        houseId?.let {
                            roomViewModel.loadRooms(it)
                        }
                    }

                    if (houseId != null) {
                        RoomManagementScreen(
                            houseId = houseId,
                            rooms = rooms,
                            isLoading = isLoading,
                            errorMessage = errorMessage,
                            successMessage = successMessage,
                            onAddRoom = { roomNumber, rent ->
                                roomViewModel.addRoom(
                                    houseId = houseId,
                                    roomNumber = roomNumber,
                                    monthlyRent = rent
                                )
                            },
                            onUpdateRoom = { roomId, roomNumber, monthlyRent, isActive ->
                                roomViewModel.updateRoom(
                                    roomId = roomId,
                                    roomNumber = roomNumber,
                                    monthlyRent = monthlyRent,
                                    isActive = isActive,
                                    houseId = houseId
                                )
                            }
                        )
                    } else {
                        Text("Unable to retrieve boarding house.")
                    }
                }

                // TENANT MANAGEMENT
                composable(Routes.TENANT_MANAGEMENT) {

                    val tenantViewModel: TenantViewModel = viewModel()

                    val tenants by tenantViewModel.tenants.collectAsState()
                    val isLoading by tenantViewModel.isLoading.collectAsState()
                    val errorMessage by tenantViewModel.errorMessage.collectAsState()

                    LaunchedEffect(Unit) {
                        tenantViewModel.loadTenants()
                    }

                    TenantManagementScreen(
                        tenants = tenants,
                        rooms = tenantViewModel.rooms.collectAsState().value,
                        assignments = tenantViewModel.assignments.collectAsState().value,
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        onRefresh = {
                            tenantViewModel.loadTenants()
                        },
                        onAssignRoom = { tenantId, roomId ->
                            tenantViewModel.assignTenant(tenantId, roomId)
                        }
                    )
                }

                // TENANT PRESENCE MONITORING
                composable(
                    route = Routes.TENANT_PRESENCE,
                    arguments = listOf(
                        navArgument("houseId") {
                            type = NavType.StringType
                        }
                    )
                ) { backStackEntry ->
                    val houseId = backStackEntry.arguments?.getString("houseId")
                    val presenceViewModel: TenantPresenceViewModel = viewModel()
                    val enrollmentViewModel: LandlordEnrollmentViewModel = viewModel()

                    val tenants by presenceViewModel.tenants.collectAsState()
                    val isLoading by presenceViewModel.isLoading.collectAsState()
                    val errorMessage by presenceViewModel.errorMessage.collectAsState()
                    val enrollmentQrState by enrollmentViewModel.state.collectAsState()

                    LaunchedEffect(houseId) {
                        if (houseId != null) {
                            while (true) {
                                presenceViewModel.loadPresence(houseId)
                                delay(15_000L)
                            }
                        }
                    }

                    if (houseId != null) {
                        TenantPresenceScreen(
                            houseId = houseId,
                            tenants = tenants,
                            isLoading = isLoading,
                            errorMessage = errorMessage,
                            enrollmentQrState = enrollmentQrState,
                            onGenerateEnrollmentQr = {
                                enrollmentViewModel.generateQr(houseId)
                            },
                            onRefresh = {
                                presenceViewModel.loadPresence(houseId)
                            },
                        )
                    } else {
                        Text("Unable to retrieve boarding house.")
                    }
                }

                // ANNOUNCEMENT LIST
                composable(Routes.ANNOUNCEMENTS) {

                    val announcements by announcementViewModel.announcements.collectAsState()
                    val announcementImageUrls by announcementViewModel.announcementImageUrls.collectAsState()
                    val isLoading by announcementViewModel.isLoading.collectAsState()
                    val errorMessage by announcementViewModel.errorMessage.collectAsState()

                    LaunchedEffect(Unit) {
                        announcementViewModel.loadAnnouncements()
                    }

                    LaunchedEffect(announcements) {
                        announcementViewModel.loadAnnouncementImages(announcements)
                    }

                    AnnouncementListScreen(
                        announcements = announcements,
                        imageUrls = announcementImageUrls,
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        isLandlord = true,
                        onCreateClick = {
                            announcementViewModel.clearMessages()
                            navController.navigate(Routes.CREATE_ANNOUNCEMENT)
                        },
                        onRefresh = {
                            announcementViewModel.loadAnnouncements()
                        },
                        onAnnouncementClick = { announcement ->
                            navController.navigate(
                                "announcement_detail/${announcement.id}"
                            )
                        },
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }

                // CREATE ANNOUNCEMENT
                composable(Routes.CREATE_ANNOUNCEMENT) {
                    val context = LocalContext.current
                    val isLoading by announcementViewModel.isLoading.collectAsState()
                    val errorMessage by announcementViewModel.errorMessage.collectAsState()
                    val successMessage by announcementViewModel.successMessage.collectAsState()

                    LaunchedEffect(successMessage) {
                        if (successMessage != null) {
                            announcementViewModel.loadAnnouncements()
                            announcementViewModel.clearMessages()
                            navController.popBackStack()
                        }
                    }

                    CreateAnnouncementScreen(
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        successMessage = successMessage,
                        onPublish = { title, body, imageUri ->
                            announcementViewModel.createAnnouncement(
                                title = title,
                                body = body,
                                context = context,
                                imageUri = imageUri
                            )
                        },
                        onBack = {
                            announcementViewModel.clearMessages()
                            navController.popBackStack()
                        }
                    )
                }
                // TENANT ANNOUNCEMENTS
                composable(Routes.TENANT_DEVICE_ENROLLMENT) {
                    TenantQrScannerScreen(
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.TENANT_BLE_MONITOR) {
                    TenantBleMonitorScreen(
                        onBack = { navController.popBackStack() },
                        onRegisterDevice = { navController.navigate(Routes.TENANT_DEVICE_ENROLLMENT) }
                    )
                }

                composable(Routes.TENANT_ANNOUNCEMENTS) {

                    val announcements by announcementViewModel.announcements.collectAsState()
                    val announcementImageUrls by announcementViewModel.announcementImageUrls.collectAsState()
                    val isLoading by announcementViewModel.isLoading.collectAsState()
                    val errorMessage by announcementViewModel.errorMessage.collectAsState()

                    LaunchedEffect(Unit) {
                        announcementViewModel.loadAnnouncements()
                    }

                    LaunchedEffect(announcements) {
                        announcementViewModel.loadAnnouncementImages(announcements)
                    }

                    AnnouncementListScreen(
                        announcements = announcements,
                        imageUrls = announcementImageUrls,
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        isLandlord = false,
                        onCreateClick = {},
                        onRefresh = {
                            announcementViewModel.loadAnnouncements()
                        },
                        onAnnouncementClick = { announcement ->
                            navController.navigate(
                                "announcement_detail/${announcement.id}"
                            )
                        },
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }

                // ANNOUNCEMENT DETAILS
                composable(
                    route = Routes.ANNOUNCEMENT_DETAIL,
                    arguments = listOf(
                        navArgument("announcementId") {
                            type = NavType.StringType
                        }
                    )
                ) { backStackEntry ->

                    val announcementId = backStackEntry.arguments
                        ?.getString("announcementId")

                    val announcements by announcementViewModel.announcements.collectAsState()
                    val isLoading by announcementViewModel.isLoading.collectAsState()
                    val announcementImageUrls by announcementViewModel.announcementImageUrls.collectAsState()

                    val selectedAnnouncement = announcements.firstOrNull {
                        it.id == announcementId
                    }

                    LaunchedEffect(selectedAnnouncement?.id) {
                        selectedAnnouncement?.let {
                            announcementViewModel.loadAnnouncementImage(it)
                        }
                    }

                    if (selectedAnnouncement != null) {
                        AnnouncementDetailScreen(
                            announcement = selectedAnnouncement,
                            imageUrl = announcementImageUrls[selectedAnnouncement.id],
                            isLandlord = currentUserRole == "landlord",
                            onEdit = {
                                navController.navigate(
                                    "edit_announcement/${selectedAnnouncement.id}"
                                )
                            },
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    } else if (isLoading) {
                        CircularProgressIndicator()
                    } else {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("Announcement not found.")
                        }
                    }
                }

                // EDIT ANNOUNCEMENT
                composable(
                    route = Routes.EDIT_ANNOUNCEMENT,
                    arguments = listOf(
                        navArgument("announcementId") {
                            type = NavType.StringType
                        }
                    )
                ) { backStackEntry ->

                    val context = LocalContext.current
                    val announcementId = backStackEntry.arguments
                        ?.getString("announcementId")

                    val announcements by announcementViewModel.announcements.collectAsState()
                    val announcementImageUrls by announcementViewModel.announcementImageUrls.collectAsState()
                    val isLoading by announcementViewModel.isLoading.collectAsState()
                    val errorMessage by announcementViewModel.errorMessage.collectAsState()
                    val successMessage by announcementViewModel.successMessage.collectAsState()

                    val selectedAnnouncement = announcements.firstOrNull {
                        it.id == announcementId
                    }

                    LaunchedEffect(selectedAnnouncement?.id) {
                        selectedAnnouncement?.let {
                            announcementViewModel.loadAnnouncementImage(it)
                        }
                    }

                    LaunchedEffect(successMessage) {
                        if (successMessage == "Announcement updated successfully.") {
                            announcementViewModel.clearMessages()
                            navController.popBackStack()
                        }
                    }

                    if (selectedAnnouncement != null) {
                        EditAnnouncementScreen(
                            announcement = selectedAnnouncement,
                            imageUrl = announcementImageUrls[selectedAnnouncement.id],
                            isLoading = isLoading,
                            errorMessage = errorMessage,
                            successMessage = successMessage,
                            onSave = { title, body, newImageUri, removeExistingImage ->
                                announcementViewModel.updateAnnouncement(
                                    announcement = selectedAnnouncement,
                                    title = title,
                                    body = body,
                                    context = context,
                                    newImageUri = newImageUri,
                                    removeExistingImage = removeExistingImage
                                )
                            },
                            onBack = {
                                announcementViewModel.clearMessages()
                                navController.popBackStack()
                            }
                        )
                    } else if (isLoading) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("Announcement not found.")
                        }
                    }
                }

                // TENANT BILLING
                composable(Routes.TENANT_BILLING) {

                    val billingViewModel: TenantBillingViewModel = viewModel()

                    val billingRecords by billingViewModel.billingRecords.collectAsState()
                    val isLoading by billingViewModel.isLoading.collectAsState()
                    val errorMessage by billingViewModel.errorMessage.collectAsState()

                    LaunchedEffect(Unit) {
                        billingViewModel.loadBillingRecords()
                    }

                    TenantBillingScreen(
                        billingRecords = billingRecords,
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        onRefresh = {
                            billingViewModel.loadBillingRecords()
                        },
                        onBack = {
                            navController.popBackStack()
                        },
                        onBillingClick = { bill ->
                            navController.currentBackStackEntry
                                ?.savedStateHandle
                                ?.set("selected_billing_record", bill.id)

                            navController.navigate("tenant_payment_detail/${bill.id}")
                        }
                    )
                }
                // TENANT PAYMENT DETAILS
                composable(Routes.TENANT_PAYMENT_DETAIL) { backStackEntry ->

                    val billingId = backStackEntry.arguments?.getString("billingId")

                    val selectedBillingId = navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.get<String>("selected_billing_record")

                    val billingViewModel: TenantBillingViewModel = viewModel()
                    val billingRecords by billingViewModel.billingRecords.collectAsState()

                    LaunchedEffect(Unit) {
                        billingViewModel.loadBillingRecords()
                    }

                    val selectedBill = billingRecords.firstOrNull {
                        it.id == (selectedBillingId ?: billingId)
                    }

                    if (selectedBill != null) {
                        TenantPaymentDetailScreen(
                            bill = selectedBill,
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    } else {
                        androidx.compose.material3.Text("Loading payment details...")
                    }
                }

// INQUIRY LIST
                composable(Routes.INQUIRIES) {
                    val inquiries by inquiryViewModel.inquiries.collectAsState()
                    val isLoading by inquiryViewModel.isLoading.collectAsState()
                    val errorMessage by inquiryViewModel.errorMessage.collectAsState()

                    var isLandlord by remember { mutableStateOf(false) }

                    LaunchedEffect(Unit) {
                        isLandlord = repository.getCurrentUserRole() == "landlord"
                        inquiryViewModel.loadInquiries()
                    }

                    InquiryListScreen(
                        inquiries = inquiries,
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        isLandlord = isLandlord,
                        onCreateClick = {
                            navController.navigate(Routes.CREATE_INQUIRY)
                        },
                        onInquiryClick = { inquiry ->
                            inquiryViewModel.clearMessages()
                            navController.navigate(
                                "inquiry_detail/${inquiry.id}"
                            )
                        },
                        onRefresh = { inquiryViewModel.loadInquiries() },
                        onBack = { navController.popBackStack() }
                    )
                }

// CREATE INQUIRY
                composable(Routes.CREATE_INQUIRY) {
                    val context = LocalContext.current
                    val isLoading by inquiryViewModel.isLoading.collectAsState()
                    val errorMessage by inquiryViewModel.errorMessage.collectAsState()
                    val successMessage by inquiryViewModel.successMessage.collectAsState()

                    // Navigate back only after successful submission
                    LaunchedEffect(successMessage) {
                        if (successMessage != null) {
                            inquiryViewModel.clearMessages()
                            navController.popBackStack()
                        }
                    }

                    CreateInquiryScreen(
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        successMessage = successMessage,
                        onSubmit = { category, subject, description, urgency, imageUris ->
                            inquiryViewModel.createInquiry(
                                context = context,
                                category = category,
                                subject = subject,
                                description = description,
                                urgency = urgency,
                                imageUris = imageUris
                            )
                        },
                        onBack = {
                            inquiryViewModel.clearMessages()
                            navController.popBackStack()
                        }
                    )
                }

// INQUIRY DETAILS
                composable(
                    route = Routes.INQUIRY_DETAIL,
                    arguments = listOf(
                        navArgument("inquiryId") {
                            type = NavType.StringType
                        }
                    )
                ) { backStackEntry ->

                    val inquiryId = backStackEntry.arguments
                        ?.getString("inquiryId")

                    val inquiries by inquiryViewModel.inquiries.collectAsState()
                    val isLoading by inquiryViewModel.isLoading.collectAsState()
                    val errorMessage by inquiryViewModel.errorMessage.collectAsState()
                    val successMessage by inquiryViewModel.successMessage.collectAsState()
                    val inquiryImages by inquiryViewModel.inquiryImages.collectAsState()
                    val isLoadingImages by inquiryViewModel.isLoadingImages.collectAsState()

                    var isLandlord by remember {
                        mutableStateOf(false)
                    }

                    LaunchedEffect(inquiryId) {
                        isLandlord = repository.getCurrentUserRole() == "landlord"
                        inquiryViewModel.loadInquiries()

                        if (inquiryId != null) {
                            inquiryViewModel.loadInquiryImages(inquiryId)
                        }
                    }

                    val inquiry = inquiries.firstOrNull {
                        it.id == inquiryId
                    }

                    if (inquiry != null) {
                        val context = LocalContext.current
                        InquiryDetailScreen(
                            inquiry = inquiry,
                            isLandlord = isLandlord,
                            isLoading = isLoading,
                            errorMessage = errorMessage,
                            successMessage = successMessage,
                            images = inquiryImages,
                            isLoadingImages = isLoadingImages,

                            onSaveChanges = {
                                    category,
                                    subject,
                                    description,
                                    newImageUris,
                                    removedImages ->

                                inquiryViewModel.updateInquiryDetailsWithImages(
                                    context = context,
                                    inquiry = inquiry,
                                    category = category,
                                    subject = subject,
                                    description = description,
                                    newImageUris = newImageUris,
                                    removedImages = removedImages
                                )
                            },

                            onSaveSuccess = {
                                inquiryViewModel.clearMessages()
                                navController.popBackStack()
                            },

                            onUpdateStatus = { status ->
                                inquiryViewModel.updateInquiryStatus(
                                    inquiryId = inquiry.id,
                                    status = status
                                )
                            },

                            onBack = {
                                inquiryViewModel.clearMessages()
                                navController.popBackStack()
                            }
                        )

                    } else if (isLoading) {

                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator()
                        }

                    } else {

                        Text("Unable to load inquiry details.")
                    }
                }




                // SIGNED-IN HOME
                composable(Routes.HOME) {
                    var userRole by remember { mutableStateOf<String?>(null) }
                    var roleError by remember { mutableStateOf<String?>(null) }

                    LaunchedEffect(Unit) {
                        try {
                            userRole = repository.getCurrentUserRole()
                            currentUserRole = userRole
                        } catch (e: Exception) {
                            roleError = e.message ?: "Unable to retrieve account role."
                        }
                    }

                    when (userRole) {
                        "landlord" -> {
                            LaunchedEffect(userRole) {
                                navController.navigate(Routes.CREATE_HOUSE) {
                                    popUpTo(Routes.HOME) {
                                        inclusive = true
                                    }
                                }
                            }
                        }

                        "tenant" -> {
                            val signedInViewModel: SignedInViewModel = hiltViewModel()

                            SignedInScreen(
                                onSignOut = {
                                    signedInViewModel.signOut {
                                        currentUserRole = null
                                        navController.navigate(Routes.AUTH) {
                                            popUpTo(Routes.HOME) {
                                                inclusive = true
                                            }
                                        }
                                    }
                                },
                                onAnnouncementsClick = {
                                    announcementViewModel.clearMessages()
                                    navController.navigate(Routes.TENANT_ANNOUNCEMENTS)
                                },
                                onBillingClick = {
                                    navController.navigate(Routes.TENANT_BILLING)
                                },
                                onInquiriesClick = {
                                    inquiryViewModel.clearMessages()
                                    navController.navigate(Routes.INQUIRIES)
                                },
                                onDeviceRegistrationClick = {
                                    navController.navigate(Routes.TENANT_DEVICE_ENROLLMENT)
                                },
                                onPresenceMonitoringClick = {
                                    navController.navigate(Routes.TENANT_BLE_MONITOR)
                                }
                            )
                        }

                        null -> {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                if (roleError == null) {
                                    CircularProgressIndicator()
                                } else {
                                    Text(roleError!!)
                                }
                            }
                        }

                        else -> {
                            Text("Unrecognized account role: $userRole")
                        }
                    }
                }
                // BILLING MANAGEMENT
                composable(Routes.BILLING_MANAGEMENT) {

                    val billingViewModel: BillingViewModel = viewModel()
                    val tenantViewModel: TenantViewModel = viewModel()

                    val billingRecords by billingViewModel.billingRecords.collectAsState()
                    val tenants by tenantViewModel.tenants.collectAsState()
                    val isLoading by billingViewModel.isLoading.collectAsState()
                    val errorMessage by billingViewModel.errorMessage.collectAsState()
                    val successMessage by billingViewModel.successMessage.collectAsState()

                    LaunchedEffect(Unit) {
                        billingViewModel.loadBillingRecords()
                        tenantViewModel.loadTenants()
                    }

                    BillingManagementScreen(
                        billingRecords = billingRecords,
                        tenants = tenants,
                        isLoading = isLoading,
                        errorMessage = errorMessage,
                        successMessage = successMessage,

                        onCreateBill = { tenantId, title, description, amount, dueDate ->
                            billingViewModel.createBillingRecord(
                                tenantId = tenantId,
                                roomId = null,
                                title = title,
                                description = description,
                                amountDue = amount,
                                dueDate = dueDate
                            )
                        },

                        onUpdatePayment = { billingId, amountReceived, amountDue ->
                            billingViewModel.updatePayment(
                                billingId = billingId,
                                amountReceived = amountReceived,
                                amountDue = amountDue
                            )
                        },

                        onRefresh = {
                            billingViewModel.loadBillingRecords()
                        },

                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }
}
