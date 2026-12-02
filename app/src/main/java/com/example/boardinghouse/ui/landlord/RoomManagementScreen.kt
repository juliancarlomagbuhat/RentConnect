package com.example.boardinghouse.ui.landlord

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.boardinghouse.data.room.BoardingRoom
import java.util.Locale

private val RoomTeal = Color(0xFF11796F)
private val RoomIvory = Color(0xFFFFFBF3)
private val RoomDark = Color(0xFF292524)
private val RoomSecondary = Color(0xFF827C76)
private val RoomMint = Color(0xFFCCF7EF)
private val RoomBorder = Color(0xFFEAE5DC)
private val RoomError = Color(0xFFB42318)

@Composable
fun RoomManagementScreen(
    houseId: String,
    rooms: List<BoardingRoom>,
    isLoading: Boolean,
    errorMessage: String?,
    successMessage: String?,
    onAddRoom: (String, String) -> Unit,
    onUpdateRoom: (String, String, String, Boolean) -> Unit
) {
    var roomNumber by remember { mutableStateOf("") }
    var monthlyRent by remember { mutableStateOf("") }

    var editingRoomId by remember { mutableStateOf<String?>(null) }
    var editRoomNumber by remember { mutableStateOf("") }
    var editMonthlyRent by remember { mutableStateOf("") }
    var editIsActive by remember { mutableStateOf(true) }

    val activeRoomCount = rooms.count { it.isActive }
    val inactiveRoomCount = rooms.size - activeRoomCount

    // Close the editor only after the repository reports a successful update.
    LaunchedEffect(successMessage) {
        if (successMessage == "Room updated successfully!") {
            editingRoomId = null
            editRoomNumber = ""
            editMonthlyRent = ""
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(RoomIvory)
    ) {
        val isTablet = maxWidth >= 600.dp
        val horizontalPadding = if (isTablet) 36.dp else 20.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = horizontalPadding,
                vertical = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Room Management",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = RoomDark
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Add a physical room",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoomDark
                        )

                        if (isTablet) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                    value = roomNumber,
                                    onValueChange = { roomNumber = it },
                                    label = { Text("Room Number") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    enabled = !isLoading,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                OutlinedTextField(
                                    value = monthlyRent,
                                    onValueChange = { monthlyRent = it },
                                    label = { Text("Monthly Rent (₱)") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    enabled = !isLoading,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    shape = RoundedCornerShape(14.dp)
                                )
                            }
                        } else {
                            OutlinedTextField(
                                value = roomNumber,
                                onValueChange = { roomNumber = it },
                                label = { Text("Room Number") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                enabled = !isLoading,
                                shape = RoundedCornerShape(14.dp)
                            )
                            OutlinedTextField(
                                value = monthlyRent,
                                onValueChange = { monthlyRent = it },
                                label = { Text("Monthly Rent (₱)") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                enabled = !isLoading,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(14.dp)
                            )
                        }

                        Button(
                            onClick = {
                                onAddRoom(roomNumber.trim(), monthlyRent.trim())
                                roomNumber = ""
                                monthlyRent = ""
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = roomNumber.isNotBlank() &&
                                    monthlyRent.isNotBlank() && !isLoading,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RoomTeal)
                        ) {
                            Text(
                                text = "Add Room",
                                modifier = Modifier.padding(vertical = 4.dp),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            if (errorMessage != null) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFFFEECEB),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = errorMessage,
                            modifier = Modifier.padding(14.dp),
                            color = RoomError,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            if (successMessage != null) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = RoomMint,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = successMessage,
                            modifier = Modifier.padding(14.dp),
                            color = RoomTeal,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Your Rooms",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = RoomDark
                        )
                        Surface(color = RoomMint, shape = RoundedCornerShape(50.dp)) {
                            Text(
                                text = "${rooms.size} total",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                color = RoomTeal,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(color = RoomMint, shape = RoundedCornerShape(50.dp)) {
                            Text(
                                text = "$activeRoomCount active",
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                color = RoomTeal,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Surface(color = Color(0xFFF3F0ED), shape = RoundedCornerShape(50.dp)) {
                            Text(
                                text = "$inactiveRoomCount inactive",
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                color = RoomSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            if (isLoading && rooms.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = RoomTeal)
                    }
                }
            } else if (rooms.isEmpty()) {
                item {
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
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "No rooms yet",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = RoomDark
                            )
                            Text(
                                text = "Add your first physical room using the form above.",
                                fontSize = 13.sp,
                                color = RoomSecondary
                            )
                        }
                    }
                }
            } else {
                val orderedRooms = rooms.sortedWith(
                    compareByDescending<BoardingRoom> { it.isActive }
                        .thenBy { it.roomNumber.lowercase() }
                )

                items(orderedRooms, key = { it.id }) { room ->
                    val isEditing = editingRoomId == room.id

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
                            if (isEditing) {
                                Text(
                                    text = "Edit Room ${room.roomNumber}",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RoomDark
                                )

                                OutlinedTextField(
                                    value = editRoomNumber,
                                    onValueChange = { editRoomNumber = it },
                                    label = { Text("Room Number") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    enabled = !isLoading,
                                    shape = RoundedCornerShape(14.dp)
                                )

                                OutlinedTextField(
                                    value = editMonthlyRent,
                                    onValueChange = { editMonthlyRent = it },
                                    label = { Text("Monthly Rent (₱)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    enabled = !isLoading,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    shape = RoundedCornerShape(14.dp)
                                )

                                HorizontalDivider(color = RoomBorder)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = "Room Availability",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = RoomDark
                                        )
                                        Text(
                                            text = if (editIsActive) {
                                                "Active — available for new tenant assignments."
                                            } else {
                                                "Inactive — unavailable for new tenant assignments."
                                            },
                                            fontSize = 12.sp,
                                            color = RoomSecondary,
                                            lineHeight = 18.sp
                                        )
                                    }
                                    Switch(
                                        checked = editIsActive,
                                        onCheckedChange = { editIsActive = it },
                                        enabled = !isLoading
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            onUpdateRoom(
                                                room.id,
                                                editRoomNumber.trim(),
                                                editMonthlyRent.trim(),
                                                editIsActive
                                            )
                                        },
                                        modifier = Modifier.weight(1f),
                                        enabled = editRoomNumber.isNotBlank() &&
                                                editMonthlyRent.isNotBlank() && !isLoading,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = RoomTeal)
                                    ) {
                                        Text("Save Changes")
                                    }
                                    TextButton(
                                        onClick = {
                                            editingRoomId = null
                                            editRoomNumber = ""
                                            editMonthlyRent = ""
                                            editIsActive = room.isActive
                                        },
                                        enabled = !isLoading
                                    ) {
                                        Text("Cancel", color = RoomSecondary)
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Text(
                                            text = "ROOM",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = RoomSecondary,
                                            letterSpacing = 1.sp
                                        )
                                        Text(
                                            text = room.roomNumber,
                                            fontSize = 21.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = RoomDark
                                        )
                                    }
                                    Surface(
                                        color = if (room.isActive) RoomMint else Color(0xFFF3F0ED),
                                        shape = RoundedCornerShape(50.dp)
                                    ) {
                                        Text(
                                            text = if (room.isActive) "Active" else "Inactive",
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                            color = if (room.isActive) RoomTeal else RoomSecondary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                HorizontalDivider(color = RoomBorder)

                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = "Monthly Rent",
                                        fontSize = 12.sp,
                                        color = RoomSecondary
                                    )
                                    Text(
                                        text = formatRoomRent(room.monthlyRent),
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = RoomTeal
                                    )
                                }

                                Button(
                                    onClick = {
                                        editingRoomId = room.id
                                        editRoomNumber = room.roomNumber
                                        editMonthlyRent = room.monthlyRent.toString()
                                        editIsActive = room.isActive
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    enabled = !isLoading,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = RoomTeal)
                                ) {
                                    Text("Edit Room")
                                }
                            }
                        }
                    }
                }
            }

            if (isLoading && rooms.isNotEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = RoomTeal,
                            strokeWidth = 2.dp
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "RentConnect • Your dormitory, connected.",
                    modifier = Modifier.fillMaxWidth(),
                    color = RoomSecondary,
                    fontSize = 12.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}

private fun formatRoomRent(amount: Any): String {
    val numericAmount = amount.toString().toDoubleOrNull()
    return if (numericAmount != null) {
        "₱" + String.format(Locale.US, "%,.2f", numericAmount)
    } else {
        "₱$amount"
    }
}
