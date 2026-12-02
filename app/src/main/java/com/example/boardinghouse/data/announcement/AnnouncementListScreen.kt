
package com.example.boardinghouse.ui.announcement

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.boardinghouse.data.announcement.Announcement
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val Teal = Color(0xFF11796F)
private val Charcoal = Color(0xFF292524)
private val SecondaryText = Color(0xFF827C76)
private val LightMint = Color(0xFFE9F5F0)
private val Cream = Color(0xFFFFFBF3)

private fun getAnnouncementDate(announcement: Announcement): LocalDate? {
    return try {
        Instant.parse(announcement.createdAt)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
    } catch (e: Exception) {
        null
    }
}

private fun getAnnouncementTime(announcement: Announcement): String {
    return try {
        Instant.parse(announcement.createdAt)
            .atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("h:mm a"))
    } catch (e: Exception) {
        ""
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnnouncementListScreen(
    announcements: List<Announcement>,
    imageUrls: Map<String, String>,
    isLoading: Boolean,
    errorMessage: String?,
    isLandlord: Boolean,
    onCreateClick: () -> Unit,
    onRefresh: () -> Unit,
    onAnnouncementClick: (Announcement) -> Unit,
    onBack: () -> Unit
) {
    val today = LocalDate.now()

    val sortedAnnouncements = remember(announcements) {
        announcements.sortedByDescending {
            runCatching {
                Instant.parse(it.createdAt)
            }.getOrNull()
        }
    }

    val todayItems = sortedAnnouncements.filter {
        getAnnouncementDate(it) == today
    }

    val yesterdayItems = sortedAnnouncements.filter {
        getAnnouncementDate(it) == today.minusDays(1)
    }

    val previousWeekItems = sortedAnnouncements.filter {
        val date = getAnnouncementDate(it)
        date != null &&
                date < today.minusDays(1) &&
                date >= today.minusDays(7)
    }

    val earlierItems = sortedAnnouncements.filter {
        val date = getAnnouncementDate(it)
        date == null || date < today.minusDays(7)
    }

    Scaffold(
        containerColor = Cream,
        topBar = {
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth()
            ) {
                val headerHorizontalPadding = if (maxWidth >= 600.dp) {
                    36.dp
                } else {
                    20.dp
                }

                TopAppBar(
                    modifier = Modifier.padding(
                        horizontal = headerHorizontalPadding - 16.dp
                    ),
                    title = {
                        Text(
                            text = "Announcements",
                            fontWeight = FontWeight.Bold,
                            color = Charcoal
                        )
                    },
                    actions = {
                        IconButton(onClick = onRefresh) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh",
                                tint = Teal
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Cream,
                        titleContentColor = Charcoal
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
            val horizontalPadding = if (maxWidth >= 600.dp) {
                36.dp
            } else {
                20.dp
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = horizontalPadding),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // LANDLORD CREATE BUTTON
                if (isLandlord) {
                    Button(
                        onClick = onCreateClick,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("＋  Create Announcement")
                    }
                }

                // ERROR MESSAGE
                errorMessage?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                // ANNOUNCEMENT FEED
                if (isLoading && announcements.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(color = Teal)
                    }

                } else if (announcements.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "No announcements yet.",
                            style = MaterialTheme.typography.titleMedium,
                            color = Charcoal
                        )

                        Text(
                            text = "New updates from your boarding house will appear here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SecondaryText
                        )
                    }

                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        // TODAY
                        if (todayItems.isNotEmpty()) {
                            item {
                                DateSectionHeader(
                                    title = "Today",
                                    subtitle = "${todayItems.size} announcement(s)",
                                    isToday = true
                                )
                            }

                            items(
                                items = todayItems,
                                key = { it.id }
                            ) { announcement ->
                                if (announcement.id == sortedAnnouncements.firstOrNull()?.id) {
                                    FeaturedAnnouncementCard(
                                        announcement = announcement,
                                        onClick = {
                                            onAnnouncementClick(announcement)
                                        }
                                    )
                                } else {
                                    CompactAnnouncementCard(
                                        announcement = announcement,
                                        onClick = {
                                            onAnnouncementClick(announcement)
                                        }
                                    )
                                }
                            }
                        }

                        // YESTERDAY
                        if (yesterdayItems.isNotEmpty()) {
                            item {
                                DateSectionHeader(
                                    title = "Yesterday",
                                    subtitle = "${yesterdayItems.size} announcement(s)"
                                )
                            }

                            items(
                                items = yesterdayItems,
                                key = { it.id }
                            ) { announcement ->
                                CompactAnnouncementCard(
                                    announcement = announcement,
                                    onClick = {
                                        onAnnouncementClick(announcement)
                                    }
                                )
                            }
                        }

                        // PREVIOUS 7 DAYS
                        if (previousWeekItems.isNotEmpty()) {
                            item {
                                DateSectionHeader(
                                    title = "Previous 7 Days",
                                    subtitle = "${previousWeekItems.size} announcement(s)"
                                )
                            }

                            items(
                                items = previousWeekItems,
                                key = { it.id }
                            ) { announcement ->
                                CompactAnnouncementCard(
                                    announcement = announcement,
                                    onClick = {
                                        onAnnouncementClick(announcement)
                                    }
                                )
                            }
                        }

                        // EARLIER
                        if (earlierItems.isNotEmpty()) {
                            item {
                                DateSectionHeader(
                                    title = "Earlier",
                                    subtitle = "${earlierItems.size} announcement(s)"
                                )
                            }

                            items(
                                items = earlierItems,
                                key = { it.id }
                            ) { announcement ->
                                CompactAnnouncementCard(
                                    announcement = announcement,
                                    onClick = {
                                        onAnnouncementClick(announcement)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DateSectionHeader(
    title: String,
    subtitle: String,
    isToday: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Charcoal
            )

            if (isToday) {
                Text(
                    text = "LATEST",
                    style = MaterialTheme.typography.labelSmall,
                    color = Teal,
                    modifier = Modifier
                        .background(
                            LightMint,
                            RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 7.dp, vertical = 4.dp)
                )
            }
        }

        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = SecondaryText
        )
    }
}

@Composable
private fun FeaturedAnnouncementCard(
    announcement: Announcement,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = LightMint
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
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
                    text = "LATEST ANNOUNCEMENT",
                    style = MaterialTheme.typography.labelSmall,
                    color = Teal
                )

                Text(
                    text = getAnnouncementTime(announcement),
                    style = MaterialTheme.typography.labelSmall,
                    color = SecondaryText
                )
            }

            Text(
                text = announcement.title,
                style = MaterialTheme.typography.headlineSmall,
                color = Charcoal
            )

            Text(
                text = announcement.body,
                style = MaterialTheme.typography.bodyMedium,
                color = Charcoal,
                maxLines = 3
            )

            Text(
                text = "Read announcement  →",
                style = MaterialTheme.typography.labelLarge,
                color = Teal
            )
        }
    }
}

@Composable
private fun CompactAnnouncementCard(
    announcement: Announcement,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = announcement.title,
                style = MaterialTheme.typography.titleMedium,
                color = Charcoal
            )

            Text(
                text = announcement.body,
                style = MaterialTheme.typography.bodyMedium,
                color = SecondaryText,
                maxLines = 2
            )

            Text(
                text = getAnnouncementTime(announcement).let {
                    if (it.isNotBlank()) it else announcement.createdAt
                },
                style = MaterialTheme.typography.labelSmall,
                color = Teal
            )
        }
    }
}
