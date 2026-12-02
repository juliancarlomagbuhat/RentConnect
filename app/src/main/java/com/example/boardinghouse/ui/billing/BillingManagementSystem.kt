package com.example.boardinghouse.ui.billing

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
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
import com.example.boardinghouse.data.billing.BillingRecord
import com.example.boardinghouse.data.tenant.Tenant
import java.util.Locale
import java.time.LocalDate
import java.time.temporal.ChronoUnit

private val BillingBackground = Color(0xFFFFFBF3)
private val BillingTeal = Color(0xFF11796F)
private val BillingCharcoal = Color(0xFF292524)
private val BillingSecondary = Color(0xFF827C76)
private val BillingMint = Color(0xFFCCF7EF)
private val BillingWhite = Color(0xFFFFFFFF)
private val BillingBorder = Color(0xFFEAE5DC)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillingManagementScreen(
    billingRecords: List<BillingRecord>,
    tenants: List<Tenant>,
    isLoading: Boolean,
    errorMessage: String?,
    successMessage: String?,
    onCreateBill: (
        String, String, String, Double, String
    ) -> Unit,
    onUpdatePayment: (String, Double, Double) -> Unit,
    onRefresh: () -> Unit,
    onBack: () -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedBill by remember { mutableStateOf<BillingRecord?>(null) }
    var isPaidRecordsExpanded by remember { mutableStateOf(false) }

    // Completed payments are collected in their own collapsible section.
    val paidBillingRecords = billingRecords
        .filter { isBillingRecordPaid(it) }
        .sortedByDescending { parseBillingDueDate(it.dueDate) ?: LocalDate.MIN }

    // Unpaid records are prioritized by urgency: overdue, due today, then upcoming.
    val today = LocalDate.now()
    val activeBillingRecords = billingRecords
        .filterNot { isBillingRecordPaid(it) }
        .sortedWith(
            compareBy<BillingRecord> { bill ->
                val dueDate = parseBillingDueDate(bill.dueDate)
                when {
                    dueDate == null -> 3
                    dueDate.isBefore(today) -> 0
                    dueDate.isEqual(today) -> 1
                    else -> 2
                }
            }.thenBy { bill ->
                parseBillingDueDate(bill.dueDate) ?: LocalDate.MAX
            }
        )

    Scaffold(
        containerColor = BillingBackground,
        topBar = {
            BoxWithConstraints {
                val horizontalPadding = if (maxWidth >= 600.dp) 36.dp else 20.dp

                TopAppBar(
                    modifier = Modifier.padding(
                        horizontal = horizontalPadding - 16.dp
                    ),
                    title = {
                        Text(
                            text = "Billing Records",
                            color = BillingCharcoal,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    actions = {
                        IconButton(onClick = onRefresh) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh billing records",
                                tint = BillingTeal
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = BillingBackground
                    )
                )
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateDialog = true },
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null
                    )
                },
                text = { Text("Create Bill", fontWeight = FontWeight.SemiBold) },
                containerColor = BillingTeal,
                contentColor = BillingWhite
            )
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
                    .padding(horizontal = horizontalPadding)
                    .padding(top = 20.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = "Manage tenant billing",
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        color = BillingCharcoal
                    )
                    Text(
                        text = "Create billing notices and keep track of payments received.",
                        fontSize = 14.sp,
                        color = BillingSecondary
                    )
                }

                errorMessage?.let {
                    MessageCard(
                        message = it,
                        messageColor = Color(0xFFB42318),
                        containerColor = Color(0xFFFFEFED)
                    )
                }

                successMessage?.let {
                    MessageCard(
                        message = it,
                        messageColor = BillingTeal,
                        containerColor = BillingMint
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "All billing records",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = BillingCharcoal
                        )
                        Text(
                            text = "${activeBillingRecords.size} unpaid records · nearest deadline first",
                            fontSize = 12.sp,
                            color = BillingSecondary
                        )
                    }
                    TextButton(onClick = onRefresh) {
                        Text("Refresh", color = BillingTeal)
                    }
                }

                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = BillingTeal)
                        }
                    }

                    billingRecords.isEmpty() -> {
                        EmptyBillingState(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            onCreateBill = { showCreateDialog = true }
                        )
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (activeBillingRecords.isEmpty()) {
                                item(key = "no_unpaid_records") {
                                    Text(
                                        text = "There are no outstanding billing records.",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp),
                                        color = BillingSecondary,
                                        fontSize = 13.sp
                                    )
                                }
                            } else {
                                items(
                                    items = activeBillingRecords,
                                    key = { it.id }
                                ) { bill ->
                                    val tenantName = tenants
                                        .firstOrNull { it.id == bill.tenantId }
                                        ?.fullName ?: "Unknown tenant"

                                    BillingRecordCard(
                                        bill = bill,
                                        tenantName = tenantName,
                                        onClick = { selectedBill = bill }
                                    )
                                }
                            }

                            item(key = "paid_records_header") {
                                PaidRecordsSectionHeader(
                                    completedCount = paidBillingRecords.size,
                                    expanded = isPaidRecordsExpanded,
                                    onClick = {
                                        isPaidRecordsExpanded = !isPaidRecordsExpanded
                                    }
                                )
                            }

                            if (isPaidRecordsExpanded) {
                                items(
                                    items = paidBillingRecords,
                                    key = { "paid_${it.id}" }
                                ) { bill ->
                                    val tenantName = tenants
                                        .firstOrNull { it.id == bill.tenantId }
                                        ?.fullName ?: "Unknown tenant"

                                    BillingRecordCard(
                                        bill = bill,
                                        tenantName = tenantName,
                                        onClick = { selectedBill = bill }
                                    )
                                }

                                if (paidBillingRecords.isEmpty()) {
                                    item(key = "no_paid_records") {
                                        Text(
                                            text = "No completed payments yet.",
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 8.dp, vertical = 4.dp),
                                            color = BillingSecondary,
                                            fontSize = 13.sp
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

    if (showCreateDialog) {
        CreateBillDialog(
            tenants = tenants,
            onDismiss = { showCreateDialog = false },
            onCreate = { tenantId, title, description, amount, dueDate ->
                onCreateBill(
                    tenantId,
                    title,
                    description,
                    amount,
                    dueDate
                )
                showCreateDialog = false
            }
        )
    }

    selectedBill?.let { bill ->
        UpdatePaymentDialog(
            bill = bill,
            onDismiss = { selectedBill = null },
            onSave = { amountReceived ->
                onUpdatePayment(
                    bill.id,
                    amountReceived,
                    bill.amountDue
                )
                selectedBill = null
            }
        )
    }
}

@Composable
private fun MessageCard(
    message: String,
    messageColor: Color,
    containerColor: Color
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = containerColor
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            color = messageColor,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun PaidRecordsSectionHeader(
    completedCount: Int,
    expanded: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BillingWhite),
        border = BorderStroke(1.dp, BillingBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "Paid Records",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = BillingCharcoal
                )
                Text(
                    text = "$completedCount completed ${if (completedCount == 1) "payment" else "payments"}",
                    fontSize = 12.sp,
                    color = BillingSecondary
                )
            }

            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Collapse paid records" else "Expand paid records",
                tint = BillingCharcoal
            )
        }
    }
}

@Composable
private fun BillingRecordCard(
    bill: BillingRecord,
    tenantName: String,
    onClick: () -> Unit
) {
    val balance = (bill.amountDue - bill.amountReceived).coerceAtLeast(0.0)
    val normalizedStatus = bill.status.lowercase()

    val statusColor = when (normalizedStatus) {
        "paid" -> Color(0xFF147D55)
        "partial" -> Color(0xFF9A6700)
        else -> Color(0xFFB54736)
    }
    val statusBackground = when (normalizedStatus) {
        "paid" -> Color(0xFFE7F6EE)
        "partial" -> Color(0xFFFFF4D6)
        else -> Color(0xFFFFEFED)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = BillingWhite),
        border = BorderStroke(1.dp, BillingBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = bill.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = BillingCharcoal
                    )
                    Text(
                        text = tenantName,
                        fontSize = 13.sp,
                        color = BillingSecondary
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = statusBackground
                ) {
                    Text(
                        text = normalizedStatus.replaceFirstChar {
                            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        color = statusColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BillingAmountItem(
                    modifier = Modifier.weight(1f),
                    label = "Amount due",
                    amount = formatAmount(bill.amountDue)
                )
                BillingAmountItem(
                    modifier = Modifier.weight(1f),
                    label = "Received",
                    amount = formatAmount(bill.amountReceived)
                )
                BillingAmountItem(
                    modifier = Modifier.weight(1f),
                    label = "Balance",
                    amount = formatAmount(balance),
                    emphasize = true
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Due: ${bill.dueDate}",
                    color = BillingSecondary,
                    fontSize = 12.sp
                )
                DeadlineIndicator(bill = bill)
            }

            Text(
                text = if (isBillingRecordPaid(bill)) "Tap to view record" else "Tap to record payment",
                modifier = Modifier.align(Alignment.End),
                color = BillingTeal,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun DeadlineIndicator(bill: BillingRecord) {
    val dueDate = parseBillingDueDate(bill.dueDate)
    val balance = (bill.amountDue - bill.amountReceived).coerceAtLeast(0.0)
    val isSettled = bill.status.equals("paid", ignoreCase = true) || balance <= 0.0

    val today = LocalDate.now()
    val daysUntilDue = dueDate?.let { ChronoUnit.DAYS.between(today, it) }

    val (label, foreground, background) = when {
        isSettled -> Triple(
            "Settled",
            Color(0xFF147D55),
            Color(0xFFE7F6EE)
        )
        dueDate == null -> Triple(
            "Check due date",
            BillingSecondary,
            Color(0xFFF1EFEB)
        )
        daysUntilDue != null && daysUntilDue < 0 -> Triple(
            "Overdue by ${-daysUntilDue} ${if (-daysUntilDue == 1L) "day" else "days"}",
            Color(0xFFB42318),
            Color(0xFFFFEFED)
        )
        daysUntilDue == 0L -> Triple(
            "Due today",
            Color(0xFF9A6700),
            Color(0xFFFFF4D6)
        )
        daysUntilDue != null && daysUntilDue <= 3L -> Triple(
            "Due in $daysUntilDue ${if (daysUntilDue == 1L) "day" else "days"}",
            Color(0xFF9A6700),
            Color(0xFFFFF4D6)
        )
        else -> Triple(
            "Due in ${daysUntilDue ?: 0L} days",
            BillingTeal,
            BillingMint
        )
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = background
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            color = foreground,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun isBillingRecordPaid(bill: BillingRecord): Boolean {
    val remainingBalance = bill.amountDue - bill.amountReceived
    return bill.status.equals("paid", ignoreCase = true) || remainingBalance <= 0.0
}

private fun parseBillingDueDate(value: String): LocalDate? {
    return runCatching { LocalDate.parse(value.trim()) }.getOrNull()
}

@Composable
private fun BillingAmountItem(
    modifier: Modifier = Modifier,
    label: String,
    amount: String,
    emphasize: Boolean = false
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            color = BillingSecondary
        )
        Text(
            text = amount,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (emphasize) BillingTeal else BillingCharcoal
        )
    }
}

@Composable
private fun EmptyBillingState(
    modifier: Modifier = Modifier,
    onCreateBill: () -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = BillingWhite),
        border = BorderStroke(1.dp, BillingBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "No billing records yet",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = BillingCharcoal
            )
            Text(
                text = "Create a billing notice for a tenant to start tracking their payments.",
                fontSize = 13.sp,
                color = BillingSecondary
            )
            Button(
                onClick = onCreateBill,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BillingTeal,
                    contentColor = BillingWhite
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Create first bill")
            }
        }
    }
}

@Composable
private fun CreateBillDialog(
    tenants: List<Tenant>,
    onDismiss: () -> Unit,
    onCreate: (
        String, String, String, Double, String
    ) -> Unit
) {
    var selectedTenant by remember { mutableStateOf<Tenant?>(null) }
    var tenantMenuExpanded by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Create Billing Record",
                color = BillingCharcoal,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Select a tenant and enter the billing details.",
                    color = BillingSecondary,
                    fontSize = 13.sp
                )

                Box {
                    OutlinedButton(
                        onClick = { tenantMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = selectedTenant?.fullName ?: "Select tenant",
                            modifier = Modifier.fillMaxWidth(),
                            color = if (selectedTenant == null) BillingSecondary else BillingCharcoal
                        )
                    }

                    DropdownMenu(
                        expanded = tenantMenuExpanded,
                        onDismissRequest = { tenantMenuExpanded = false }
                    ) {
                        tenants.forEach { tenant ->
                            DropdownMenuItem(
                                text = { Text(tenant.fullName) },
                                onClick = {
                                    selectedTenant = tenant
                                    tenantMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Billing title") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Description (optional)") },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Amount due (PHP)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Due date (YYYY-MM-DD)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                error?.let {
                    Text(
                        text = it,
                        color = Color(0xFFB42318),
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedAmount = amount.toDoubleOrNull()

                    when {
                        selectedTenant == null ->
                            error = "Please select a tenant."

                        title.isBlank() ->
                            error = "Please enter a billing title."

                        parsedAmount == null || parsedAmount <= 0 ->
                            error = "Enter a valid amount."

                        !dueDate.matches(Regex("""\d{4}-\d{2}-\d{2}""")) ->
                            error = "Use YYYY-MM-DD for the due date."

                        else -> {
                            onCreate(
                                selectedTenant!!.id,
                                title.trim(),
                                description.trim(),
                                parsedAmount,
                                dueDate.trim()
                            )
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = BillingTeal,
                    contentColor = BillingWhite
                )
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = BillingSecondary)
            }
        },
        containerColor = BillingWhite,
        shape = RoundedCornerShape(22.dp)
    )
}

@Composable
private fun UpdatePaymentDialog(
    bill: BillingRecord,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    var amountReceived by remember {
        mutableStateOf(bill.amountReceived.toString())
    }
    var error by remember { mutableStateOf<String?>(null) }

    val remainingBalance = (bill.amountDue - bill.amountReceived).coerceAtLeast(0.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Record Payment",
                color = BillingCharcoal,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = bill.title,
                    color = BillingCharcoal,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Amount due: ${formatAmount(bill.amountDue)}",
                    color = BillingSecondary,
                    fontSize = 13.sp
                )
                Text(
                    text = "Remaining balance: ${formatAmount(remainingBalance)}",
                    color = BillingTeal,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )

                OutlinedTextField(
                    value = amountReceived,
                    onValueChange = { amountReceived = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Total amount received (PHP)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Text(
                    text = "Enter the total received so far, not just the latest payment.",
                    color = BillingSecondary,
                    fontSize = 12.sp
                )

                error?.let {
                    Text(
                        text = it,
                        color = Color(0xFFB42318),
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedAmount = amountReceived.toDoubleOrNull()

                    when {
                        parsedAmount == null || parsedAmount < 0 ->
                            error = "Enter a valid amount."

                        parsedAmount > bill.amountDue ->
                            error = "Amount cannot exceed the bill."

                        else -> onSave(parsedAmount)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = BillingTeal,
                    contentColor = BillingWhite
                )
            ) {
                Text("Save Payment")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = BillingSecondary)
            }
        },
        containerColor = BillingWhite,
        shape = RoundedCornerShape(22.dp)
    )
}

private fun formatAmount(amount: Double): String {
    return "₱" + String.format(
        Locale.US,
        "%,.2f",
        amount
    )
}
