package com.example.boardinghouse.ui.landlord

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.boardinghouse.data.tenant.Tenant
import com.example.boardinghouse.data.tenant.TenantAssignment
import com.example.boardinghouse.data.tenant.TenantRoom

private val TenantTeal = Color(0xFF11796F)
private val TenantIvory = Color(0xFFFFFBF3)
private val TenantDark = Color(0xFF292524)
private val TenantSecondary = Color(0xFF827C76)
private val TenantMint = Color(0xFFCCF7EF)
private val TenantBorder = Color(0xFFEAE5DC)
private val TenantWarning = Color(0xFFB76B16)
private val TenantWarningBackground = Color(0xFFFFF0DC)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TenantManagementScreen(
    tenants: List<Tenant>,
    rooms: List<TenantRoom>,
    assignments: List<TenantAssignment>,
    isLoading: Boolean,
    errorMessage: String?,
    onRefresh: () -> Unit,
    onAssignRoom: (String, String) -> Unit
) {
    var selectedTenant by remember { mutableStateOf<Tenant?>(null) }
    var selectedRoom by remember { mutableStateOf<TenantRoom?>(null) }
    var expanded by remember { mutableStateOf(false) }

    val tenantsWithRoom = tenants.count { tenant ->
        assignments.any { it.tenantId == tenant.id }
    }
    val tenantsWithoutRoom = (tenants.size - tenantsWithRoom).coerceAtLeast(0)

    Scaffold(
        containerColor = TenantIvory,
        topBar = {
            BoxWithConstraints {
                val horizontalPadding = if (maxWidth >= 600.dp) 36.dp else 20.dp

                TopAppBar(
                    modifier = Modifier.padding(horizontal = horizontalPadding - 16.dp),
                    title = {
                        Text(
                            text = "Tenant Management",
                            fontWeight = FontWeight.Bold,
                            color = TenantDark
                        )
                    },
                    actions = {
                        IconButton(
                            onClick = onRefresh,
                            enabled = !isLoading
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh tenants",
                                tint = TenantTeal
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = TenantIvory,
                        titleContentColor = TenantDark
                    )
                )
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(TenantIvory)
        ) {
            val horizontalPadding = if (maxWidth >= 600.dp) 36.dp else 20.dp

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = horizontalPadding,
                    vertical = 20.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        text = "Your tenants",
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        color = TenantDark
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TenantSummaryCard(
                            title = "Registered tenants",
                            value = tenants.size.toString(),
                            iconIsPerson = true,
                            modifier = Modifier.weight(1f)
                        )
                        TenantSummaryCard(
                            title = "Without a room",
                            value = tenantsWithoutRoom.toString(),
                            iconIsPerson = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (errorMessage != null) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFFEECE9)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = errorMessage,
                                    color = Color(0xFFB42318),
                                    fontSize = 13.sp
                                )
                                TextButton(
                                    onClick = onRefresh,
                                    enabled = !isLoading
                                ) {
                                    Text("Try again", color = TenantTeal)
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Tenant directory",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = TenantDark
                        )
                        Text(
                            text = "${tenants.size} total",
                            fontSize = 12.sp,
                            color = TenantSecondary
                        )
                    }
                }

                if (isLoading && tenants.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = TenantTeal)
                        }
                    }
                } else if (!isLoading && tenants.isEmpty()) {
                    item {
                        TenantEmptyState(
                            title = "No tenants yet",
                            message = "Tenants who join your boarding house will appear here."
                        )
                    }
                } else {
                    items(tenants, key = { it.id }) { tenant ->
                        val assignment = assignments.firstOrNull {
                            it.tenantId == tenant.id
                        }
                        val room = rooms.firstOrNull {
                            it.id == assignment?.roomId
                        }

                        TenantDirectoryCard(
                            tenant = tenant,
                            room = room,
                            hasAssignment = assignment != null,
                            onAssignClick = {
                                selectedTenant = tenant
                                selectedRoom = null
                                expanded = false
                            }
                        )
                    }
                }

                if (isLoading && tenants.isNotEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = TenantTeal,
                                strokeWidth = 2.dp
                            )
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "RentConnect • Your dormitory, connected.",
                        modifier = Modifier.fillMaxWidth(),
                        color = TenantSecondary,
                        fontSize = 12.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }

    selectedTenant?.let { tenant ->
        AlertDialog(
            onDismissRequest = {
                if (!isLoading) {
                    selectedTenant = null
                    selectedRoom = null
                    expanded = false
                }
            },
            title = {
                Text(
                    text = "Assign a room",
                    color = TenantDark,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Tenant: ${tenant.fullName}",
                        color = TenantSecondary,
                        fontSize = 14.sp
                    )

                    if (rooms.isEmpty()) {
                        Surface(
                            color = TenantWarningBackground,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "No rooms are currently available for assignment. Check Room Management and activate an available room.",
                                modifier = Modifier.padding(12.dp),
                                color = TenantWarning,
                                fontSize = 13.sp
                            )
                        }
                    } else {
                        ExposedDropdownMenuBox(
                            expanded = expanded,
                            onExpandedChange = { expanded = !expanded }
                        ) {
                            OutlinedTextField(
                                value = selectedRoom?.let {
                                    "Room ${it.roomNumber} · ₱${it.monthlyRent}"
                                } ?: "",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Select an available room") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(
                                        expanded = expanded
                                    )
                                },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth(),
                            )

                            ExposedDropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                rooms.forEach { room ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(
                                                    text = "Room ${room.roomNumber}",
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(
                                                    text = "₱${room.monthlyRent} monthly",
                                                    color = TenantSecondary,
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                        },
                                        onClick = {
                                            selectedRoom = room
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val selected = selectedRoom
                        if (selected != null) {
                            onAssignRoom(tenant.id, selected.id)
                            selectedTenant = null
                            selectedRoom = null
                            expanded = false
                        }
                    },
                    enabled = selectedRoom != null && !isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TenantTeal
                    )
                ) {
                    Text("Assign room")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        selectedTenant = null
                        selectedRoom = null
                        expanded = false
                    },
                    enabled = !isLoading
                ) {
                    Text("Cancel", color = TenantTeal)
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
private fun TenantSummaryCard(
    title: String,
    value: String,
    iconIsPerson: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier.size(38.dp),
                shape = RoundedCornerShape(12.dp),
                color = TenantMint
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (iconIsPerson) Icons.Default.Person else Icons.Default.MeetingRoom,
                        contentDescription = null,
                        tint = TenantTeal,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(
                text = value,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = TenantDark
            )
            Text(
                text = title,
                fontSize = 12.sp,
                color = TenantSecondary
            )
        }
    }
}

@Composable
private fun TenantDirectoryCard(
    tenant: Tenant,
    room: TenantRoom?,
    hasAssignment: Boolean,
    onAssignClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val initials = tenant.fullName
                    .trim()
                    .split(Regex("\\s+"))
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("") { it.first().uppercase() }
                    .ifBlank { "T" }

                Surface(
                    modifier = Modifier.size(46.dp),
                    shape = CircleShape,
                    color = TenantMint
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = initials,
                            color = TenantTeal,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tenant.fullName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TenantDark
                    )
                    Text(
                        text = if (hasAssignment) "Room assigned" else "Needs room assignment",
                        fontSize = 12.sp,
                        color = TenantSecondary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = if (hasAssignment) TenantMint else TenantWarningBackground
                ) {
                    Text(
                        text = if (hasAssignment) "Assigned" else "Unassigned",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        color = if (hasAssignment) TenantTeal else TenantWarning,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            HorizontalDivider(color = TenantBorder)

            if (hasAssignment) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "CURRENT ROOM",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = TenantSecondary
                    )
                    Text(
                        text = room?.let { "Room ${it.roomNumber}" } ?: "Previously assigned room",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TenantDark
                    )
                    if (room != null) {
                        Text(
                            text = "Monthly rent · ₱${room.monthlyRent}",
                            fontSize = 13.sp,
                            color = TenantSecondary
                        )
                    }
                }
            } else {
                Text(
                    text = "This tenant does not have a room assignment yet.",
                    fontSize = 13.sp,
                    color = TenantSecondary
                )
            }

            OutlinedButton(
                onClick = onAssignClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = TenantTeal
                )
            ) {
                Text(
                    text = if (hasAssignment) "Change Room Assignment" else "Assign Room",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun TenantEmptyState(
    title: String,
    message: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TenantDark
            )
            Text(
                text = message,
                fontSize = 13.sp,
                color = TenantSecondary
            )
        }
    }
}
