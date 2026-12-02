package com.example.boardinghouse.ui.inquiry

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.boardinghouse.data.inquiry.Inquiry

private val InquiryTeal = Color(0xFF11796F)
private val InquiryIvory = Color(0xFFFFFBF3)
private val InquiryDark = Color(0xFF292524)
private val InquirySecondary = Color(0xFF827C76)
private val InquiryMint = Color(0xFFCCF7EF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InquiryListScreen(
    inquiries: List<Inquiry>,
    isLoading: Boolean,
    errorMessage: String?,
    isLandlord: Boolean,
    onCreateClick: () -> Unit,
    onInquiryClick: (Inquiry) -> Unit,
    onRefresh: () -> Unit,
    onBack: () -> Unit
) {
    var showResolvedRecords by remember {
        mutableStateOf(false)
    }

    val pendingInquiries = inquiries.filter {
        it.status == "open" || it.status == "in_progress"
    }

    val resolvedInquiries = inquiries.filter {
        it.status == "resolved"
    }

    Scaffold(
        containerColor = InquiryIvory,
        topBar = {
            BoxWithConstraints {
                // Match the Payments screen header alignment:
                // 20.dp content margin on phones and 36.dp on tablets.
                val horizontalPadding = if (maxWidth >= 600.dp) 36.dp else 20.dp

                TopAppBar(
                    modifier = Modifier.padding(
                        horizontal = horizontalPadding - 16.dp
                    ),
                    title = {
                        Text(
                            if (isLandlord) "Tenant Inquiries"
                            else "My Inquiries",
                            fontWeight = FontWeight.Bold,
                            color = InquiryDark
                        )
                    },
                    actions = {
                        IconButton(onClick = onRefresh) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = "Refresh",
                                tint = InquiryTeal
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = InquiryIvory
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
            val horizontalPadding = if (maxWidth >= 600.dp) 36.dp else 20.dp

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = horizontalPadding,
                    vertical = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            if (isLandlord) {
                                "Manage tenant concerns"
                            } else {
                                "How can we help?"
                            },
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold,
                            color = InquiryDark
                        )

                        Text(
                            if (isLandlord) {
                                "Review and monitor maintenance requests from your tenants."
                            } else {
                                "Keep track of your requests and maintenance concerns."
                            },
                            fontSize = 14.sp,
                            color = InquirySecondary,
                            lineHeight = 21.sp
                        )
                    }
                }

                // SUMMARY CARDS
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        InquirySummaryCard(
                            title = "Pending",
                            count = pendingInquiries.size,
                            background = Color(0xFFFFF0DC),
                            countColor = Color(0xFFB76B16),
                            modifier = Modifier.weight(1f)
                        )

                        InquirySummaryCard(
                            title = "Resolved",
                            count = resolvedInquiries.size,
                            background = Color(0xFFE5F5EF),
                            countColor = InquiryTeal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // ADD INQUIRY BUTTON
                if (!isLandlord) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onCreateClick()
                                },
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = InquiryTeal
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 3.dp
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White.copy(alpha = 0.18f),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Add,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        "Create an inquiry",
                                        color = Color.White,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        "Report a problem or send a concern",
                                        color = Color.White.copy(alpha = 0.85f),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // ERROR
                if (errorMessage != null) {
                    item {
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp
                        )
                    }
                }

                // LOADING
                if (isLoading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(30.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = InquiryTeal
                            )
                        }
                    }
                }

                // PENDING SECTION
                item {
                    Text(
                        "Pending inquiries",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = InquiryDark
                    )
                }

                if (!isLoading && pendingInquiries.isEmpty()) {
                    item {
                        InquiryEmptyState(
                            message = if (isLandlord) {
                                "There are no pending tenant inquiries."
                            } else {
                                "You don't have any pending inquiries."
                            }
                        )
                    }
                }

                items(
                    items = pendingInquiries,
                    key = { it.id }
                ) { inquiry ->
                    InquiryCard(
                        inquiry = inquiry,
                        onClick = {
                            onInquiryClick(inquiry)
                        }
                    )
                }

                // RESOLVED SECTION
                item {
                    HorizontalDivider(
                        color = Color(0xFFEAE5DC),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showResolvedRecords = !showResolvedRecords
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                "Resolved inquiries",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = InquiryDark
                            )

                            Text(
                                "${resolvedInquiries.size} resolved records",
                                fontSize = 12.sp,
                                color = InquirySecondary
                            )
                        }

                        TextButton(
                            onClick = {
                                showResolvedRecords = !showResolvedRecords
                            }
                        ) {
                            Icon(
                                Icons.Default.History,
                                contentDescription = null,
                                tint = InquiryTeal
                            )

                            Spacer(Modifier.width(4.dp))

                            Text(
                                if (showResolvedRecords) {
                                    "Hide records"
                                } else {
                                    "View past records"
                                },
                                color = InquiryTeal,
                                fontWeight = FontWeight.SemiBold
                            )

                            Icon(
                                if (showResolvedRecords) {
                                    Icons.Default.KeyboardArrowUp
                                } else {
                                    Icons.Default.KeyboardArrowDown
                                },
                                contentDescription = null,
                                tint = InquiryTeal
                            )
                        }
                    }
                }

                if (showResolvedRecords) {
                    if (resolvedInquiries.isEmpty()) {
                        item {
                            InquiryEmptyState(
                                message = "No resolved inquiries yet."
                            )
                        }
                    } else {
                        items(
                            items = resolvedInquiries,
                            key = { "resolved_${it.id}" }
                        ) { inquiry ->
                            InquiryCard(
                                inquiry = inquiry,
                                onClick = {
                                    onInquiryClick(inquiry)
                                }
                            )
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(12.dp))

                    Text(
                        "RentConnect • Your dormitory, connected.",
                        modifier = Modifier.fillMaxWidth(),
                        color = InquirySecondary,
                        fontSize = 12.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun InquirySummaryCard(
    title: String,
    count: Int,
    background: Color,
    countColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = background
        ),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                count.toString().padStart(2, '0'),
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                color = countColor
            )

            Text(
                title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = InquirySecondary
            )
        }
    }
}


@Composable
private fun InquiryCard(
    inquiry: Inquiry,
    onClick: () -> Unit
) {
    val isResolved = inquiry.status == "resolved"

    val statusColor = when (inquiry.status) {
        "resolved" -> InquiryTeal
        "in_progress" -> Color(0xFF3976B9)
        else -> Color(0xFFB76B16)
    }

    val statusBackground = when (inquiry.status) {
        "resolved" -> Color(0xFFE5F5EF)
        "in_progress" -> Color(0xFFEAF2FC)
        else -> Color(0xFFFFF0DC)
    }

    // PRIORITY COLORS
    val urgency = inquiry.urgency.lowercase()

    val urgencyColor = when (urgency) {
        "urgent" -> Color(0xFFC62828)
        "low" -> Color(0xFF39845B)
        else -> Color(0xFF3976B9)
    }

    val urgencyBackground = when (urgency) {
        "urgent" -> Color(0xFFFCE8E6)
        "low" -> Color(0xFFE5F5EA)
        else -> Color(0xFFEAF2FC)
    }

    val urgencyLabel = when (urgency) {
        "urgent" -> "URGENT"
        "low" -> "LOW"
        else -> "NORMAL"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            // TITLE AND STATUS
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    inquiry.subject,
                    modifier = Modifier.weight(1f),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = InquiryDark
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = statusBackground
                ) {
                    Text(
                        inquiry.status
                            .replace("_", " ")
                            .replaceFirstChar { it.uppercase() },
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 6.dp
                        ),
                        color = statusColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // CATEGORY AND PRIORITY
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    inquiry.category.replaceFirstChar {
                        it.uppercase()
                    },
                    color = InquirySecondary,
                    fontSize = 13.sp
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = urgencyBackground
                ) {
                    Text(
                        urgencyLabel,
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 6.dp
                        ),
                        color = urgencyColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                "Submitted ${inquiry.createdAt.take(10)}",
                color = InquirySecondary,
                fontSize = 12.sp
            )

            Text(
                if (isResolved) {
                    "Tap to view resolved inquiry"
                } else {
                    "Tap to view inquiry details"
                },
                color = InquiryTeal,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun InquiryEmptyState(
    message: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                message,
                color = InquirySecondary,
                fontSize = 13.sp
            )
        }
    }
}
