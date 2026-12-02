package com.example.boardinghouse.ui.announcement

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

private val CreateAnnouncementCream = Color(0xFFFFFBF3)
private val CreateAnnouncementTeal = Color(0xFF11796F)
private val CreateAnnouncementCharcoal = Color(0xFF292524)
private val CreateAnnouncementSecondary = Color(0xFF827C76)
private val CreateAnnouncementMint = Color(0xFFCCF7EF)
private val CreateAnnouncementBorder = Color(0xFFEAE5DC)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateAnnouncementScreen(
    isLoading: Boolean,
    errorMessage: String?,
    successMessage: String?,
    onPublish: (String, String, Uri?) -> Unit,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        selectedImageUri = uri
    }

    Scaffold(
        containerColor = CreateAnnouncementCream,
        topBar = {
            BoxWithConstraints {
                val horizontalPadding = if (maxWidth >= 600.dp) 36.dp else 20.dp

                TopAppBar(
                    modifier = Modifier.padding(
                        horizontal = horizontalPadding - 16.dp
                    ),
                    title = {
                        Text(
                            text = "Create Announcement",
                            fontWeight = FontWeight.Bold,
                            color = CreateAnnouncementCharcoal
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            enabled = !isLoading
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = CreateAnnouncementTeal
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = CreateAnnouncementCream,
                        titleContentColor = CreateAnnouncementCharcoal,
                        navigationIconContentColor = CreateAnnouncementTeal
                    )
                )
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(CreateAnnouncementCream)
        ) {
            val horizontalPadding = if (maxWidth >= 600.dp) 36.dp else 20.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = horizontalPadding)
                    .padding(vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "SHARE AN UPDATE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CreateAnnouncementTeal,
                        letterSpacing = 1.2.sp
                    )

                    Text(
                        text = "Keep your tenants informed",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = CreateAnnouncementCharcoal
                    )

                    Text(
                        text = "This announcement will be visible to tenants in your boarding house.",
                        fontSize = 14.sp,
                        color = CreateAnnouncementSecondary,
                        lineHeight = 21.sp
                    )
                }

                // ANNOUNCEMENT CONTENT
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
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
                        Text(
                            text = "Announcement Details",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = CreateAnnouncementCharcoal
                        )

                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Announcement Title") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            enabled = !isLoading,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CreateAnnouncementTeal,
                                focusedLabelColor = CreateAnnouncementTeal,
                                cursorColor = CreateAnnouncementTeal
                            )
                        )

                        OutlinedTextField(
                            value = body,
                            onValueChange = { body = it },
                            label = { Text("Announcement Details") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 150.dp),
                            minLines = 5,
                            enabled = !isLoading,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CreateAnnouncementTeal,
                                focusedLabelColor = CreateAnnouncementTeal,
                                cursorColor = CreateAnnouncementTeal
                            )
                        )
                    }
                }

                // OPTIONAL IMAGE ATTACHMENT - SEPARATE FROM PUBLISH ACTION
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 1.dp
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Image Attachment",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = CreateAnnouncementCharcoal
                        )

                        Text(
                            text = "Add one optional image to help illustrate your announcement.",
                            fontSize = 13.sp,
                            color = CreateAnnouncementSecondary,
                            lineHeight = 19.sp
                        )

                        OutlinedButton(
                            onClick = {
                                imagePicker.launch("image/*")
                            },
                            enabled = !isLoading,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                CreateAnnouncementTeal.copy(alpha = 0.55f)
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = CreateAnnouncementTeal
                            )
                        ) {
                            Text(
                                text = if (selectedImageUri == null) {
                                    "＋  Add Image"
                                } else {
                                    "Change Image"
                                },
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        selectedImageUri?.let { uri ->
                            AsyncImage(
                                model = uri,
                                contentDescription = "Selected announcement image",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 280.dp)
                                    .clip(RoundedCornerShape(16.dp)),
                                contentScale = ContentScale.Fit
                            )

                            TextButton(
                                onClick = { selectedImageUri = null },
                                enabled = !isLoading,
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text(
                                    text = "Remove Image",
                                    color = CreateAnnouncementSecondary
                                )
                            }
                        }
                    }
                }

                // FEEDBACK
                errorMessage?.let { message ->
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 13.sp
                    )
                }

                successMessage?.let { message ->
                    Text(
                        text = message,
                        color = CreateAnnouncementTeal,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // PUBLISH ACTION - VISUALLY SEPARATED FROM IMAGE PICKER
                Spacer(modifier = Modifier.height(2.dp))

                Button(
                    onClick = {
                        onPublish(
                            title.trim(),
                            body.trim(),
                            selectedImageUri
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    enabled = !isLoading &&
                            title.isNotBlank() &&
                            body.isNotBlank(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CreateAnnouncementTeal,
                        contentColor = Color.White,
                        disabledContainerColor = CreateAnnouncementTeal.copy(alpha = 0.4f)
                    )
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.height(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Publish Announcement",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }

                Text(
                    text = "You can publish an announcement without attaching an image.",
                    modifier = Modifier.fillMaxWidth(),
                    color = CreateAnnouncementSecondary,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
