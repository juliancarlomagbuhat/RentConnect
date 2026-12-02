package com.example.boardinghouse.ui.announcement

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.boardinghouse.data.announcement.Announcement

private val AnnouncementCream = Color(0xFFFFFBF3)
private val AnnouncementTeal = Color(0xFF11796F)
private val AnnouncementCharcoal = Color(0xFF292524)
private val AnnouncementSecondary = Color(0xFF827C76)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnnouncementDetailScreen(
    announcement: Announcement,
    imageUrl: String?,
    onBack: () -> Unit,
    isLandlord: Boolean = false,
    onEdit: () -> Unit = {}
) {
    var showFullScreenImage by remember(announcement.id) {
        mutableStateOf(false)
    }

    Scaffold(
        containerColor = AnnouncementCream,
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
                            text = "Announcement Details",
                            fontWeight = FontWeight.Bold,
                            color = AnnouncementCharcoal
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = AnnouncementTeal
                            )
                        }
                    },
                    actions = {
                        if (isLandlord) {
                            TextButton(onClick = onEdit) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = AnnouncementTeal
                                )
                                Text(
                                    text = "Edit",
                                    color = AnnouncementTeal,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = AnnouncementCream,
                        titleContentColor = AnnouncementCharcoal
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = horizontalPadding)
                    .padding(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (!imageUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = imageUrl,
                                contentDescription = "Announcement image",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 550.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        showFullScreenImage = true
                                    },
                                contentScale = ContentScale.Fit
                            )
                        }

                        Text(
                            text = announcement.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = AnnouncementCharcoal
                        )

                        Text(
                            text = "Posted: ${announcement.createdAt}",
                            style = MaterialTheme.typography.labelMedium,
                            color = AnnouncementSecondary
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = announcement.body,
                            style = MaterialTheme.typography.bodyLarge,
                            color = AnnouncementCharcoal
                        )
                    }
                }
            }
        }
    }

    if (showFullScreenImage && !imageUrl.isNullOrBlank()) {
        Dialog(
            onDismissRequest = {
                showFullScreenImage = false
            },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = "Full-screen announcement image",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )

                IconButton(
                    onClick = {
                        showFullScreenImage = false
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close image viewer",
                        tint = Color.White
                    )
                }
            }
        }
    }
}
