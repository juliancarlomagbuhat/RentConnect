package com.example.boardinghouse.ui.announcement

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import com.example.boardinghouse.data.announcement.Announcement

private val EditAnnouncementCream = Color(0xFFFFFBF3)
private val EditAnnouncementTeal = Color(0xFF11796F)
private val EditAnnouncementCharcoal = Color(0xFF292524)
private val EditAnnouncementSecondary = Color(0xFF827C76)
private val EditAnnouncementBorder = Color(0xFFEAE5DC)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditAnnouncementScreen(
    announcement: Announcement,
    imageUrl: String?,
    isLoading: Boolean,
    errorMessage: String?,
    successMessage: String?,
    onSave: (String, String, Uri?, Boolean) -> Unit,
    onBack: () -> Unit
) {
    var title by remember(announcement.id) {
        mutableStateOf(announcement.title)
    }
    var body by remember(announcement.id) {
        mutableStateOf(announcement.body)
    }
    var selectedImageUri by remember(announcement.id) {
        mutableStateOf<Uri?>(null)
    }
    var removeExistingImage by remember(announcement.id) {
        mutableStateOf(false)
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
        }
    }

    val hasExistingImage = !announcement.imagePath.isNullOrBlank()
    val displayImageModel: Any? = when {
        selectedImageUri != null -> selectedImageUri
        !removeExistingImage -> imageUrl
        else -> null
    }

    Scaffold(
        containerColor = EditAnnouncementCream,
        topBar = {
            BoxWithConstraints {
                val horizontalPadding = if (maxWidth >= 600.dp) 36.dp else 20.dp

                TopAppBar(
                    modifier = Modifier.padding(
                        horizontal = horizontalPadding - 16.dp
                    ),
                    title = {
                        Text(
                            text = "Edit Announcement",
                            fontWeight = FontWeight.Bold,
                            color = EditAnnouncementCharcoal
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
                                tint = EditAnnouncementTeal
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = EditAnnouncementCream,
                        titleContentColor = EditAnnouncementCharcoal,
                        navigationIconContentColor = EditAnnouncementTeal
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
                    .padding(vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "UPDATE ANNOUNCEMENT",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = EditAnnouncementTeal,
                        letterSpacing = 1.2.sp
                    )

                    Text(
                        text = "Make your announcement changes",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = EditAnnouncementCharcoal
                    )

                    Text(
                        text = "Your changes will be visible to tenants after saving.",
                        fontSize = 14.sp,
                        color = EditAnnouncementSecondary,
                        lineHeight = 21.sp
                    )
                }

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
                            color = EditAnnouncementCharcoal
                        )

                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Announcement Title") },
                            singleLine = true,
                            enabled = !isLoading,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EditAnnouncementTeal,
                                focusedLabelColor = EditAnnouncementTeal,
                                cursorColor = EditAnnouncementTeal
                            )
                        )

                        OutlinedTextField(
                            value = body,
                            onValueChange = { body = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 150.dp),
                            label = { Text("Announcement Details") },
                            minLines = 5,
                            enabled = !isLoading,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = EditAnnouncementTeal,
                                focusedLabelColor = EditAnnouncementTeal,
                                cursorColor = EditAnnouncementTeal
                            )
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    border = BorderStroke(1.dp, EditAnnouncementBorder),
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
                            color = EditAnnouncementCharcoal
                        )

                        Text(
                            text = "Keep the current image, replace it, or remove it.",
                            fontSize = 13.sp,
                            color = EditAnnouncementSecondary,
                            lineHeight = 19.sp
                        )

                        displayImageModel?.let { model ->
                            AsyncImage(
                                model = model,
                                contentDescription = "Announcement image preview",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 280.dp)
                                    .clip(RoundedCornerShape(16.dp)),
                                contentScale = ContentScale.Fit
                            )
                        }

                        if (
                            displayImageModel == null &&
                            hasExistingImage &&
                            !removeExistingImage
                        ) {
                            Text(
                                text = "An image is attached, but its preview is unavailable. You can still replace or remove it.",
                                color = EditAnnouncementSecondary,
                                fontSize = 12.sp
                            )
                        }

                        OutlinedButton(
                            onClick = { imagePicker.launch("image/*") },
                            enabled = !isLoading,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                EditAnnouncementTeal.copy(alpha = 0.55f)
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = EditAnnouncementTeal
                            )
                        ) {
                            Text(
                                text = if (
                                    selectedImageUri != null ||
                                    (hasExistingImage && !removeExistingImage)
                                ) {
                                    "Change Image"
                                } else {
                                    "＋  Add Image"
                                },
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        if (selectedImageUri != null) {
                            TextButton(
                                onClick = { selectedImageUri = null },
                                enabled = !isLoading,
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text(
                                    text = "Cancel Image Replacement",
                                    color = EditAnnouncementSecondary
                                )
                            }
                        } else if (hasExistingImage && !removeExistingImage) {
                            TextButton(
                                onClick = { removeExistingImage = true },
                                enabled = !isLoading,
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text(
                                    text = "Remove Existing Image",
                                    color = EditAnnouncementSecondary
                                )
                            }
                        } else if (removeExistingImage) {
                            Text(
                                text = "The current image will be removed when you save.",
                                color = EditAnnouncementSecondary,
                                fontSize = 12.sp
                            )
                            TextButton(
                                onClick = { removeExistingImage = false },
                                enabled = !isLoading,
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text(
                                    text = "Undo Removal",
                                    color = EditAnnouncementTeal
                                )
                            }
                        }
                    }
                }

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
                        color = EditAnnouncementTeal,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = {
                        onSave(
                            title.trim(),
                            body.trim(),
                            selectedImageUri,
                            removeExistingImage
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
                        containerColor = EditAnnouncementTeal,
                        contentColor = Color.White,
                        disabledContainerColor = EditAnnouncementTeal.copy(alpha = 0.4f)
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
                            text = "Save Changes",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
