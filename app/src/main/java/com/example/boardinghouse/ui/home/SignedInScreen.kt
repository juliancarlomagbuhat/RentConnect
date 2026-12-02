
package com.example.boardinghouse.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon

@Composable
fun SignedInScreen(
    onSignOut: () -> Unit,
    onAnnouncementsClick: () -> Unit = {},
    onBillingClick: () -> Unit = {},
    onInquiriesClick: () -> Unit = {},
    onDeviceRegistrationClick: () -> Unit = {},
    onPresenceMonitoringClick: () -> Unit = {},
    selectedRoute: String = "home",
    onNavigate: (String) -> Unit = {},
    tenantHomeViewModel: TenantHomeViewModel = viewModel()
) {
    val homeData by tenantHomeViewModel.homeData.collectAsState()
    val isLoading by tenantHomeViewModel.isLoading.collectAsState()
    val errorMessage by tenantHomeViewModel.errorMessage.collectAsState()

    val teal = Color(0xFF11796F)
    val ivory = Color(0xFFFFFBF3)
    val darkText = Color(0xFF292524)
    val secondaryText = Color(0xFF827C76)

    LaunchedEffect(Unit) {
        tenantHomeViewModel.loadTenantHome()
    }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(ivory)
        ) {
        val isTablet = maxWidth >= 600.dp
        val horizontalPadding = if (isTablet) 36.dp else 20.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = horizontalPadding)
                .padding(vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            // TENANT HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val fullName = homeData?.profile?.fullName.orEmpty()
                val initials = fullName
                    .split(" ")
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("") { it.first().uppercase() }
                    .ifBlank { "T" }

                Surface(
                    modifier = Modifier.size(54.dp),
                    shape = CircleShape,
                    color = teal
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = initials,
                            color = Color.White,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = fullName.ifBlank { "Tenant" },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = darkText
                    )

                    Text(
                        text = "Tenant",
                        fontSize = 14.sp,
                        color = secondaryText
                    )
                }

                TextButton(onClick = onSignOut) {
                    Text(
                        "Sign out",
                        color = teal,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // LOADING
            if (isLoading && homeData == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = teal)
                }
            }

            // ERROR
            errorMessage?.let { message ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFEE2E2)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            message,
                            color = Color(0xFFB91C1C)
                        )

                        TextButton(
                            onClick = {
                                tenantHomeViewModel.loadTenantHome()
                            }
                        ) {
                            Text("Try again", color = teal)
                        }
                    }
                }
            }

            // TENANT CONTENT
            homeData?.let { data ->


// WELCOME CARD
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = teal
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "YOUR RENTCONNECT HOME",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.75f),
                                letterSpacing = 1.2.sp
                            )
                        }

                        Text(
                            text = "Welcome back, ${data.profile.fullName.substringBefore(" ")}!",
                            fontSize = if (isTablet) 30.sp else 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Text(
                            text = "Your boarding house information, all in one place.",
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.9f),
                            lineHeight = 21.sp
                        )

                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = Color.White
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = 16.dp,
                                    vertical = 9.dp
                                ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Home,
                                    contentDescription = null,
                                    tint = teal,
                                    modifier = Modifier.size(18.dp)
                                )

                                Text(
                                    text = data.room?.let {
                                        "Room ${it.roomNumber}"
                                    } ?: "Room not assigned",
                                    color = teal,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }


                // HOUSE INFORMATION
                SectionHeading("My Boarding House")

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = data.house.name,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = darkText
                        )

                        Text(
                            text = data.house.address
                                ?: "No address provided",
                            fontSize = 14.sp,
                            color = secondaryText
                        )
                    }
                }

                // RENT SUMMARY
                SectionHeading("Rental Information")

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                "Monthly Rent",
                                color = secondaryText,
                                fontSize = 14.sp
                            )

                            Spacer(Modifier.height(6.dp))

                            Text(
                                text = data.room?.let {
                                    "₱%,.2f".format(
                                        java.util.Locale.US,
                                        it.monthlyRent.toDouble()
                                    )
                                } ?: "Not assigned",
                                color = teal,
                                fontSize = 27.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "Based on your room assignment",
                                color = secondaryText,
                                fontSize = 12.sp
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFCCF7EF)
                        ) {
                            Text(
                                "RENT",
                                modifier = Modifier.padding(14.dp),
                                color = teal,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // TENANT FEATURE: DEVICE REGISTRATION & PRESENCE MONITORING
                SectionHeading("Device & Presence Monitoring")

                FeatureCard(
                    title = "Device & Presence Monitoring",
                    description = "Register your phone and control Bluetooth presence monitoring.",
                    onClick = onPresenceMonitoringClick
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = "RentConnect • Your dormitory, connected.",
                modifier = Modifier.fillMaxWidth(),
                color = secondaryText,
                fontSize = 12.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
private fun SectionHeading(title: String) {
    Text(
        text = title,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF292524)
    )
}


@Composable
private fun FeatureCard(
    title: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon = when (title) {
        "Announcements" -> Icons.Filled.Notifications
        "Payments" -> Icons.Filled.CreditCard
        "Inquiries" -> Icons.Filled.Build
        else -> Icons.Filled.Home
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(52.dp),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFCCF7EF)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = Color(0xFF11796F),
                        modifier = Modifier.size(27.dp)
                    )
                }
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF292524)
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = description,
                    fontSize = 13.sp,
                    color = Color(0xFF827C76)
                )
            }
        }
    }
}
