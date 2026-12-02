package com.example.boardinghouse.ui.landlord

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.boardinghouse.data.house.CreatedHouse

private val LandlordTeal = Color(0xFF11796F)
private val LandlordIvory = Color(0xFFFFFBF3)
private val LandlordDark = Color(0xFF292524)
private val LandlordSecondary = Color(0xFF827C76)
private val LandlordMint = Color(0xFFCCF7EF)

@Composable
fun LandlordDashboardScreen(
    house: CreatedHouse,
    landlordName: String,
    onSignOut: () -> Unit,
    onRoomManagementClick: () -> Unit,
    onTenantManagementClick: () -> Unit,
    onTenantPresenceClick: () -> Unit = {},
    onAnnouncementsClick: () -> Unit,
    onBillingClick: () -> Unit,
    onInquiriesClick: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(LandlordIvory)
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
            // LANDLORD PROFILE HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val displayName = landlordName
                    .trim()
                    .ifBlank { "Landlord" }

                val initials = displayName
                    .split(Regex("\\s+"))
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("") { it.first().uppercase() }
                    .ifBlank { "L" }

                Surface(
                    modifier = Modifier.size(54.dp),
                    shape = CircleShape,
                    color = LandlordTeal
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

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = LandlordDark
                    )
                    Text(
                        text = "Landlord",
                        fontSize = 14.sp,
                        color = LandlordSecondary
                    )
                }

                TextButton(onClick = onSignOut) {
                    Text(
                        text = "Sign out",
                        color = LandlordTeal,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // WELCOME CARD
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = LandlordTeal
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "YOUR RENTCONNECT WORKSPACE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.76f),
                        letterSpacing = 1.2.sp
                    )

                    Text(
                        text = "Welcome, Landlord!",
                        fontSize = if (isTablet) 30.sp else 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        text = "Manage your boarding house, tenants, and daily operations in one place.",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.90f),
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
                                tint = LandlordTeal,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Your boarding house",
                                color = LandlordTeal,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // BOARDING HOUSE INFORMATION
            LandlordSectionHeading("Your Boarding House")

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = house.name,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = LandlordDark
                    )

                    Text(
                        text = house.address ?: "No address provided",
                        fontSize = 14.sp,
                        color = LandlordSecondary,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = LandlordMint
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "TENANT INVITE CODE",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = LandlordTeal,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = house.inviteCode,
                                fontSize = 25.sp,
                                fontWeight = FontWeight.Bold,
                                color = LandlordDark,
                                letterSpacing = 1.1.sp
                            )
                            Text(
                                text = "Share this code with tenants so they can join your boarding house.",
                                fontSize = 12.sp,
                                color = LandlordSecondary,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }
            }

            // MANAGEMENT SHORTCUTS
            LandlordSectionHeading("Manage Your Boarding House")

            if (isTablet) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    ManagementFeatureCard(
                        title = "Room Management",
                        description = "Organize rooms and rental details.",
                        icon = Icons.Filled.Home,
                        onClick = onRoomManagementClick,
                        modifier = Modifier.weight(1f)
                    )
                    ManagementFeatureCard(
                        title = "Announcements",
                        description = "Post updates for your tenants.",
                        icon = Icons.Filled.Notifications,
                        onClick = onAnnouncementsClick,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    ManagementFeatureCard(
                        title = "Tenant Management",
                        description = "View tenants and manage room assignments.",
                        icon = Icons.Filled.Person,
                        onClick = onTenantManagementClick,
                        modifier = Modifier.weight(1f)
                    )
                    ManagementFeatureCard(
                        title = "Tenant Presence",
                        description = "See which tenants are recently detected.",
                        icon = Icons.Filled.Bluetooth,
                        onClick = onTenantPresenceClick,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    ManagementFeatureCard(
                        title = "Billing Records",
                        description = "Create billing notices and update payment records.",
                        icon = Icons.Filled.CreditCard,
                        onClick = onBillingClick,
                        modifier = Modifier.weight(1f)
                    )
                    ManagementFeatureCard(
                        title = "Inquiries",
                        description = "Review and respond to tenant concerns.",
                        icon = Icons.Filled.Build,
                        onClick = onInquiriesClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                ManagementFeatureCard(
                    title = "Room Management",
                    description = "Organize rooms and rental details.",
                    icon = Icons.Filled.Home,
                    onClick = onRoomManagementClick
                )
                ManagementFeatureCard(
                    title = "Announcements",
                    description = "Post updates for your tenants.",
                    icon = Icons.Filled.Notifications,
                    onClick = onAnnouncementsClick
                )
                ManagementFeatureCard(
                    title = "Tenant Management",
                    description = "View tenants and manage room assignments.",
                    icon = Icons.Filled.Person,
                    onClick = onTenantManagementClick
                )
                ManagementFeatureCard(
                    title = "Tenant Presence",
                    description = "See which tenants are recently detected.",
                    icon = Icons.Filled.Bluetooth,
                    onClick = onTenantPresenceClick
                )
                ManagementFeatureCard(
                    title = "Billing Records",
                    description = "Create billing notices and update payment records.",
                    icon = Icons.Filled.CreditCard,
                    onClick = onBillingClick
                )
                ManagementFeatureCard(
                    title = "Inquiries",
                    description = "Review and respond to tenant concerns.",
                    icon = Icons.Filled.Build,
                    onClick = onInquiriesClick
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "RentConnect • Your dormitory, connected.",
                modifier = Modifier.fillMaxWidth(),
                color = LandlordSecondary,
                fontSize = 12.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
private fun LandlordSectionHeading(title: String) {
    Text(
        text = title,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = LandlordDark
    )
}

@Composable
private fun ManagementFeatureCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(52.dp),
                shape = RoundedCornerShape(16.dp),
                color = LandlordMint
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = LandlordTeal,
                        modifier = Modifier.size(27.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.size(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = LandlordDark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    fontSize = 13.sp,
                    color = LandlordSecondary,
                    lineHeight = 18.sp
                )
            }
        }
    }
}
