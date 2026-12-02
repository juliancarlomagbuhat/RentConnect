
package com.example.boardinghouse.ui.presence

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.boardinghouse.data.presence.TenantPresenceRecord
import com.example.boardinghouse.ui.enrollment.EnrollmentQrUiState
import com.example.boardinghouse.ui.enrollment.LandlordEnrollmentQrCard
import java.time.Duration
import java.time.Instant
import java.time.OffsetDateTime
import kotlinx.coroutines.delay

private val PresenceTeal = Color(0xFF11796F)
private val PresenceIvory = Color(0xFFFFFBF3)
private val PresenceDark = Color(0xFF292524)
private val PresenceSecondary = Color(0xFF827C76)
private val PresenceGreen = Color(0xFF16A34A)
private val PresenceGray = Color(0xFF9CA3AF)
private val PresenceBorder = Color(0xFFEAE5DC)

private enum class TenantPresenceStatus {
    PRESENT, SIGNAL_LOST, BLUETOOTH_OFF, MONITORING_STOPPED,
    MONITORING_INTERRUPTED, AWAITING_DETECTION, NOT_ENROLLED
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TenantPresenceScreen(
    houseId: String,
    tenants: List<TenantPresenceRecord>,
    isLoading: Boolean,
    errorMessage: String?,
    enrollmentQrState: EnrollmentQrUiState,
    onGenerateEnrollmentQr: () -> Unit,
    onRefresh: () -> Unit
) {
    var currentTime by remember { mutableStateOf(Instant.now()) }

    // Update relative-time labels while this screen is visible.
    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000L)
            currentTime = Instant.now()
        }
    }

    val presentCount = tenants.count {
        statusFor(it, currentTime) == TenantPresenceStatus.PRESENT
    }

    val signalLostCount = tenants.count {
        statusFor(it, currentTime) == TenantPresenceStatus.SIGNAL_LOST
    }

    val monitoringOffCount = tenants.count {
        statusFor(it, currentTime) in setOf(
            TenantPresenceStatus.MONITORING_STOPPED,
            TenantPresenceStatus.MONITORING_INTERRUPTED
        )
    }

    val awaitingDetectionCount = tenants.count {
        statusFor(it, currentTime) in setOf(
            TenantPresenceStatus.AWAITING_DETECTION,
            TenantPresenceStatus.NOT_ENROLLED
        )
    }

    val bluetoothOffCount = tenants.count {
        statusFor(it, currentTime) == TenantPresenceStatus.BLUETOOTH_OFF
    }

    Scaffold(
        containerColor = PresenceIvory,
        topBar = {
            BoxWithConstraints {
                // Match Tenant Management and Inquiry Details.
                val horizontalPadding =
                    if (maxWidth >= 600.dp) 36.dp else 20.dp

                TopAppBar(
                    modifier = Modifier.padding(
                        horizontal = horizontalPadding - 16.dp
                    ),
                    title = {
                        Text(
                            text = "Tenant Presence",
                            color = PresenceDark,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    actions = {
                        IconButton(
                            onClick = onRefresh,
                            enabled = !isLoading
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh tenant presence",
                                tint = PresenceTeal
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = PresenceIvory,
                        titleContentColor = PresenceDark
                    )
                )
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(PresenceIvory)
        ) {
            // Match the responsive content margins of the other screens.
            val horizontalPadding =
                if (maxWidth >= 600.dp) 36.dp else 20.dp

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = horizontalPadding,
                    vertical = 18.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    BeaconSetupCard(houseId = houseId)
                }

                item {
                    LandlordEnrollmentQrCard(
                        state = enrollmentQrState,
                        onGenerate = onGenerateEnrollmentQr
                    )
                }

                item {
                    Text(
                        text = "Who is currently detected?",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = PresenceDark
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PresenceSummaryCard(
                            title = "Present",
                            value = presentCount.toString(),
                            indicatorColor = PresenceGreen,
                            modifier = Modifier.weight(1f)
                        )

                        PresenceSummaryCard(
                            title = "Away",
                            value = signalLostCount.toString(),
                            indicatorColor = PresenceGray,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (
                    monitoringOffCount > 0 ||
                    awaitingDetectionCount > 0 ||
                    bluetoothOffCount > 0
                ) {
                    item {
                        Text(
                            text = buildString {
                                if (bluetoothOffCount > 0) {
                                    append(
                                        "$bluetoothOffCount ${
                                            if (bluetoothOffCount == 1)
                                                "tenant has"
                                            else
                                                "tenants have"
                                        } Bluetooth turned off. "
                                    )
                                }

                                if (monitoringOffCount > 0) {
                                    append(
                                        "$monitoringOffCount ${
                                            if (monitoringOffCount == 1)
                                                "tenant has"
                                            else
                                                "tenants have"
                                        } stopped or interrupted monitoring. "
                                    )
                                }

                                if (awaitingDetectionCount > 0) {
                                    append(
                                        "$awaitingDetectionCount ${
                                            if (awaitingDetectionCount == 1)
                                                "tenant is"
                                            else
                                                "tenants are"
                                        } not enrolled or awaiting the first detection."
                                    )
                                }
                            },
                            color = PresenceSecondary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }

                if (errorMessage != null) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFFFF0DC)
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                text = errorMessage,
                                modifier = Modifier.padding(16.dp),
                                color = Color(0xFF8A4B08),
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )
                        }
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
                            CircularProgressIndicator(color = PresenceTeal)
                        }
                    }
                } else if (tenants.isEmpty() && errorMessage == null) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = "No active tenant room assignments were found for this boarding house.",
                                modifier = Modifier.padding(18.dp),
                                color = PresenceSecondary,
                                fontSize = 14.sp,
                                lineHeight = 21.sp
                            )
                        }
                    }
                } else {
                    val roomGroups = tenants
                        .groupBy { it.roomId }
                        .values
                        .sortedBy { group ->
                            group.firstOrNull()
                                ?.roomNumber
                                .orEmpty()
                                .lowercase()
                        }

                    items(roomGroups) { roomTenants ->
                        RoomPresenceCard(
                            roomNumber = roomTenants.firstOrNull()
                                ?.roomNumber.orEmpty(),
                            tenants = roomTenants.sortedBy {
                                it.tenantName.lowercase()
                            },
                            currentTime = currentTime
                        )
                    }
                }

            }
        }
    }
}

@Composable
private fun PresenceSummaryCard(
    title: String,
    value: String,
    indicatorColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(9.dp),
                    shape = CircleShape,
                    color = indicatorColor
                ) {}

                Text(
                    text = title,
                    modifier = Modifier.padding(start = 7.dp),
                    color = PresenceSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Text(
                text = value,
                color = PresenceDark,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun RoomPresenceCard(
    roomNumber: String,
    tenants: List<TenantPresenceRecord>,
    currentTime: Instant
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 16.dp,
                vertical = 14.dp
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Room $roomNumber",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = PresenceDark
                )

                Text(
                    text = "${tenants.size} ${
                        if (tenants.size == 1) "tenant" else "tenants"
                    }",
                    fontSize = 12.sp,
                    color = PresenceSecondary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            tenants.forEachIndexed { index, tenant ->
                TenantPresenceRow(
                    tenant = tenant,
                    currentTime = currentTime
                )

                if (index < tenants.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = PresenceBorder
                    )
                }
            }
        }
    }
}

@Composable
private fun TenantPresenceRow(
    tenant: TenantPresenceRecord,
    currentTime: Instant
) {
    val status = statusFor(tenant, currentTime)

    val indicatorColor = when (status) {
        TenantPresenceStatus.PRESENT -> PresenceGreen

        TenantPresenceStatus.SIGNAL_LOST,
        TenantPresenceStatus.AWAITING_DETECTION,
        TenantPresenceStatus.NOT_ENROLLED,
        TenantPresenceStatus.MONITORING_STOPPED,
        TenantPresenceStatus.MONITORING_INTERRUPTED,
        TenantPresenceStatus.BLUETOOTH_OFF -> PresenceGray
    }

    val statusLabel = when (status) {
        TenantPresenceStatus.PRESENT -> "Present"
        TenantPresenceStatus.SIGNAL_LOST -> "Away"
        TenantPresenceStatus.BLUETOOTH_OFF -> "Bluetooth off"
        TenantPresenceStatus.MONITORING_STOPPED -> "Monitoring stopped"
        TenantPresenceStatus.MONITORING_INTERRUPTED -> "Interrupted"
        TenantPresenceStatus.AWAITING_DETECTION -> "Waiting"
        TenantPresenceStatus.NOT_ENROLLED -> "Not enrolled"
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Text(
                text = tenant.tenantName,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = PresenceDark
            )

            when (status) {
                TenantPresenceStatus.PRESENT -> Unit

                TenantPresenceStatus.SIGNAL_LOST -> Text(
                    text = "Last detected ${
                        relativeTime(
                            tenant.lastDetectedAt.orEmpty(),
                            currentTime
                        )
                    }",
                    fontSize = 11.sp,
                    color = PresenceSecondary
                )

                TenantPresenceStatus.BLUETOOTH_OFF -> Text(
                    "The tenant phone reported Bluetooth is off.",
                    fontSize = 11.sp,
                    color = PresenceSecondary
                )

                TenantPresenceStatus.MONITORING_STOPPED -> Text(
                    "The tenant explicitly stopped monitoring.",
                    fontSize = 11.sp,
                    color = PresenceSecondary
                )

                TenantPresenceStatus.MONITORING_INTERRUPTED -> Text(
                    "Bluetooth permission or monitoring was interrupted.",
                    fontSize = 11.sp,
                    color = PresenceSecondary
                )

                TenantPresenceStatus.AWAITING_DETECTION -> Text(
                    "Monitoring is active but no beacon detection has been recorded yet.",
                    fontSize = 11.sp,
                    color = PresenceSecondary
                )

                TenantPresenceStatus.NOT_ENROLLED -> Text(
                    "No active enrolled device is registered.",
                    fontSize = 11.sp,
                    color = PresenceSecondary
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.size(9.dp),
                shape = CircleShape,
                color = indicatorColor
            ) {}

            Text(
                text = statusLabel,
                modifier = Modifier.padding(start = 7.dp),
                color = if (status == TenantPresenceStatus.PRESENT)
                    PresenceGreen
                else
                    PresenceSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private fun statusFor(
    tenant: TenantPresenceRecord,
    currentTime: Instant
): TenantPresenceStatus {

    // Use explicit server-provided statuses when available.
    when (tenant.effectiveStatus) {
        "present" -> return TenantPresenceStatus.PRESENT
        "signal_lost" -> return TenantPresenceStatus.SIGNAL_LOST
        "bluetooth_off" -> return TenantPresenceStatus.BLUETOOTH_OFF
        "monitoring_stopped" -> return TenantPresenceStatus.MONITORING_STOPPED
        "monitoring_interrupted" -> return TenantPresenceStatus.MONITORING_INTERRUPTED
        "awaiting_detection" -> return TenantPresenceStatus.AWAITING_DETECTION
        "not_enrolled" -> return TenantPresenceStatus.NOT_ENROLLED
    }

    // Fallback for the current six-column Supabase RPC response.
    if (!tenant.monitoringEnabled) {
        return TenantPresenceStatus.NOT_ENROLLED
    }

    val lastDetection = parseInstant(tenant.lastDetectedAt)
        ?: return TenantPresenceStatus.AWAITING_DETECTION

    val elapsedSeconds = Duration.between(
        lastDetection,
        currentTime
    ).seconds

    return if (elapsedSeconds in 0..180) {
        TenantPresenceStatus.PRESENT
    } else {
        TenantPresenceStatus.SIGNAL_LOST
    }
}

private fun parseInstant(value: String?): Instant? {
    if (value.isNullOrBlank()) return null

    return runCatching {
        Instant.parse(value)
    }.getOrElse {
        runCatching {
            OffsetDateTime.parse(value).toInstant()
        }.getOrNull()
    }
}

private fun relativeTime(value: String, now: Instant): String {
    val detectedAt = parseInstant(value) ?: return "some time ago"

    val seconds = Duration.between(
        detectedAt,
        now
    ).seconds.coerceAtLeast(0)

    return when {
        seconds < 60 -> "just now"

        seconds < 60 * 60 -> {
            val minutes = (seconds / 60).coerceAtLeast(1)
            "$minutes ${
                if (minutes == 1L) "minute" else "minutes"
            } ago"
        }

        seconds < 24 * 60 * 60 -> {
            val hours = seconds / (60 * 60)
            "$hours ${
                if (hours == 1L) "hour" else "hours"
            } ago"
        }

        seconds < 30 * 24 * 60 * 60 -> {
            val days = seconds / (24 * 60 * 60)
            "$days ${
                if (days == 1L) "day" else "days"
            } ago"
        }

        else -> {
            val days = seconds / (24 * 60 * 60)
            val months = days / 30
            "$months ${
                if (months == 1L) "month" else "months"
            } ago"
        }
    }
}
