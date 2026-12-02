
package com.example.boardinghouse.ui.billing

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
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
import com.example.boardinghouse.data.billing.BillingRecord
import java.util.Locale
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TenantBillingScreen(
    billingRecords: List<BillingRecord>,
    isLoading: Boolean,
    errorMessage: String?,
    onRefresh: () -> Unit,
    onBack: () -> Unit,
    onBillingClick: (BillingRecord) -> Unit
) {
    val ongoingRecords = billingRecords.filter {
        it.status.lowercase() != "paid"
    }

    val paidRecords = billingRecords.filter {
        it.status.lowercase() == "paid"
    }

    var showPaidRecords by remember {
        mutableStateOf(false)
    }

    Scaffold(
        containerColor = Color(0xFFFFFBF3),
        topBar = {
            BoxWithConstraints {
                val horizontalPadding = if (maxWidth >= 600.dp) {
                    36.dp
                } else {
                    20.dp
                }

                TopAppBar(
                    modifier = Modifier.padding(
                        horizontal = horizontalPadding - 16.dp
                    ),
                    title = {
                        Text(
                            text = "Payments",
                            fontWeight = FontWeight.Bold
                        )
                    },
                    actions = {
                        IconButton(onClick = onRefresh) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh",
                                tint = Color(0xFF11796F)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFFFFFBF3),
                        titleContentColor = Color(0xFF292524)
                    )
                )
            }
        }
    ) { padding ->

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            val isTablet = maxWidth >= 600.dp
            val horizontalPadding = if (isTablet) 36.dp else 20.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = horizontalPadding)
                    .padding(vertical = 16.dp)
            ) {

                Spacer(modifier = Modifier.height(16.dp))

                errorMessage?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    ongoingRecords.isEmpty() && paidRecords.isEmpty() -> {
                        Text("You don't have any payment records yet.")
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {

                            // ONGOING PAYMENTS
                            if (ongoingRecords.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "Ongoing Payments",
                                        fontSize = 25.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF292524)
                                    )
                                }

                                items(
                                    items = ongoingRecords,
                                    key = { it.id }
                                ) { bill ->

                                    val balance =
                                        (bill.amountDue - bill.amountReceived)
                                            .coerceAtLeast(0.0)

                                    val status = bill.status.lowercase()

                                    val statusColor = when (status) {
                                        "partial" -> Color(0xFFE58A18)
                                        else -> Color(0xFFE87516)
                                    }

                                    val statusLabel = if (status == "partial") {
                                        "Partial"
                                    } else {
                                        "Unpaid"
                                    }

                                    Card(
                                        onClick = {
                                            onBillingClick(bill)
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(18.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surface
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(18.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = bill.title,
                                                    style = MaterialTheme.typography.titleMedium
                                                )

                                                Surface(
                                                    color = statusColor.copy(alpha = 0.12f),
                                                    shape = RoundedCornerShape(50)
                                                ) {
                                                    Text(
                                                        text = statusLabel,
                                                        color = statusColor,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        modifier = Modifier.padding(
                                                            horizontal = 12.dp,
                                                            vertical = 6.dp
                                                        )
                                                    )
                                                }
                                            }

                                            Text(
                                                text = formatTenantAmount(bill.amountDue),
                                                style = MaterialTheme.typography.headlineMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )

                                            Text(
                                                text = "Due date: ${bill.dueDate}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )

                                            if (!bill.description.isNullOrBlank()) {
                                                Text(
                                                    text = bill.description,
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                            }

                                            HorizontalDivider()

                                            Text(
                                                text = "Remaining balance: ${formatTenantAmount(balance)}",
                                                style = MaterialTheme.typography.bodyMedium
                                            )

                                            Text(
                                                text = "Tap to view payment details",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            } else {
                                item {
                                    Text("You have no ongoing payments.")
                                }
                            }

                            // PAID RECORDS DROPDOWN
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surface
                                    )
                                ) {
                                    Column {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = "Paid Records",
                                                    style = MaterialTheme.typography.titleMedium
                                                )

                                                Text(
                                                    text = "${paidRecords.size} completed payments",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }

                                            IconButton(
                                                onClick = {
                                                    showPaidRecords = !showPaidRecords
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (showPaidRecords) {
                                                        Icons.Default.KeyboardArrowUp
                                                    } else {
                                                        Icons.Default.KeyboardArrowDown
                                                    },
                                                    contentDescription = if (showPaidRecords) {
                                                        "Collapse paid records"
                                                    } else {
                                                        "Expand paid records"
                                                    }
                                                )
                                            }
                                        }

                                        if (showPaidRecords) {
                                            HorizontalDivider()

                                            if (paidRecords.isEmpty()) {
                                                Text(
                                                    text = "No paid records yet.",
                                                    modifier = Modifier.padding(16.dp),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            } else {
                                                paidRecords.forEach { bill ->
                                                    Card(
                                                        onClick = {
                                                            onBillingClick(bill)
                                                        },
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(
                                                                horizontal = 12.dp,
                                                                vertical = 6.dp
                                                            ),
                                                        shape = RoundedCornerShape(12.dp),
                                                        colors = CardDefaults.cardColors(
                                                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                                                        )
                                                    ) {
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(14.dp),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Column(
                                                                modifier = Modifier.weight(1f)
                                                            ) {
                                                                Text(
                                                                    text = bill.title,
                                                                    style = MaterialTheme.typography.titleSmall
                                                                )

                                                                Text(
                                                                    text = formatTenantAmount(bill.amountDue),
                                                                    style = MaterialTheme.typography.bodyMedium,
                                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                                )
                                                            }

                                                            Surface(
                                                                color = Color(0xFF16834A)
                                                                    .copy(alpha = 0.12f),
                                                                shape = RoundedCornerShape(50)
                                                            ) {
                                                                Text(
                                                                    text = "Paid",
                                                                    color = Color(0xFF16834A),
                                                                    style = MaterialTheme.typography.labelMedium,
                                                                    modifier = Modifier.padding(
                                                                        horizontal = 12.dp,
                                                                        vertical = 6.dp
                                                                    )
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatTenantAmount(amount: Double): String {
    return "₱" + String.format(
        Locale.US,
        "%,.2f",
        amount
    )
}
