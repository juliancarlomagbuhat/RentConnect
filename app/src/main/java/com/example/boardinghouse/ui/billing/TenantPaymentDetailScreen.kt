package com.example.boardinghouse.ui.billing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.boardinghouse.data.billing.BillingRecord
import java.util.Locale

private val BillingCream = Color(0xFFFFFBF3)
private val BillingTeal = Color(0xFF11796F)
private val BillingCharcoal = Color(0xFF292524)
private val BillingSecondary = Color(0xFF827C76)
private val BillingCard = Color.White

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TenantPaymentDetailScreen(
    bill: BillingRecord,
    onBack: () -> Unit
) {
    val remainingBalance = (bill.amountDue - bill.amountReceived).coerceAtLeast(0.0)
    val description = bill.description
    val normalizedStatus = bill.status.lowercase()

    val statusColor = when (normalizedStatus) {
        "paid" -> Color(0xFF21865B)
        "partial" -> Color(0xFFD68A25)
        else -> Color(0xFFD97757)
    }

    val statusLabel = when (normalizedStatus) {
        "paid" -> "Paid"
        "partial" -> "Partial"
        else -> "Unpaid"
    }

    Scaffold(
        containerColor = BillingCream,
        topBar = {
            BoxWithConstraints {
                val horizontalPadding = if (maxWidth >= 600.dp) 36.dp else 20.dp

                TopAppBar(
                    modifier = Modifier.padding(horizontal = horizontalPadding - 16.dp),
                    title = {
                        Text(
                            text = "Payment Details",
                            fontWeight = FontWeight.Bold,
                            color = BillingCharcoal
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = BillingTeal
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = BillingCream,
                        titleContentColor = BillingCharcoal
                    )
                )
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val horizontalPadding = if (maxWidth >= 600.dp) 36.dp else 20.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = horizontalPadding)
                    .padding(top = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = BillingCard),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = bill.title,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = BillingCharcoal
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Surface(
                                shape = RoundedCornerShape(50.dp),
                                color = statusColor.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = statusLabel,
                                    color = statusColor,
                                    fontWeight = FontWeight.SemiBold,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(
                                        horizontal = 12.dp,
                                        vertical = 6.dp
                                    )
                                )
                            }
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Total amount due",
                                color = BillingSecondary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = formatPaymentAmount(bill.amountDue),
                                fontSize = 30.sp,
                                lineHeight = 36.sp,
                                fontWeight = FontWeight.Bold,
                                color = BillingTeal
                            )
                        }

                        Spacer(modifier = Modifier.height(2.dp))
                        HorizontalDivider(color = Color(0xFFEAE5DC))

                        PaymentDetailRow(
                            label = "Due date",
                            value = bill.dueDate
                        )

                        PaymentDetailRow(
                            label = "Amount received",
                            value = formatPaymentAmount(bill.amountReceived)
                        )

                        HorizontalDivider(color = Color(0xFFEAE5DC))

                        PaymentDetailRow(
                            label = "Remaining balance",
                            value = formatPaymentAmount(remainingBalance),
                            valueColor = if (remainingBalance == 0.0) {
                                Color(0xFF21865B)
                            } else {
                                Color(0xFFD97757)
                            },
                            emphasize = true
                        )
                    }
                }

                if (!description.isNullOrBlank()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = BillingCard),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Description",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = BillingCharcoal
                            )
                            Text(
                                text = description,
                                color = BillingSecondary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentDetailRow(
    label: String,
    value: String,
    valueColor: Color = BillingCharcoal,
    emphasize: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            color = BillingSecondary,
            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            text = value,
            modifier = Modifier.weight(1f),
            color = valueColor,
            fontWeight = if (emphasize) FontWeight.Bold else FontWeight.SemiBold,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.End
        )
    }
}

private fun formatPaymentAmount(amount: Double): String {
    return "₱" + String.format(Locale.US, "%,.2f", amount)
}
