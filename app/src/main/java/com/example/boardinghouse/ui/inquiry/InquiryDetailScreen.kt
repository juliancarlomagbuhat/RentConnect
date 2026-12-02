package com.example.boardinghouse.ui.inquiry

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.boardinghouse.data.inquiry.Inquiry
import com.example.boardinghouse.data.inquiry.InquiryImage
import kotlinx.coroutines.delay

private val InquiryDetailTeal = Color(0xFF11796F)
private val InquiryDetailIvory = Color(0xFFFFFBF3)
private val InquiryDetailDark = Color(0xFF292524)
private val InquiryDetailSecondary = Color(0xFF827C76)
private val InquiryDetailDivider = Color(0xFFECE7DF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InquiryDetailScreen(
    inquiry: Inquiry,
    isLandlord: Boolean,
    isLoading: Boolean,
    errorMessage: String?,
    successMessage: String?,
    images: List<InquiryImage>,
    isLoadingImages: Boolean,
    onSaveChanges: (
        String,
        String,
        String,
        List<Uri>,
        List<InquiryImage>
    ) -> Unit,
    onUpdateStatus: (String) -> Unit,
    onSaveSuccess: () -> Unit,
    onBack: () -> Unit
) {
    var isEditing by remember(inquiry.id) {
        mutableStateOf(false)
    }
    var selectedCategory by remember(inquiry.id) {
        mutableStateOf(inquiry.category)
    }
    var subject by remember(inquiry.id) {
        mutableStateOf(inquiry.subject)
    }
    var description by remember(inquiry.id) {
        mutableStateOf(inquiry.description.orEmpty())
    }
    var categoryExpanded by remember {
        mutableStateOf(false)
    }
    var selectedImage by remember(inquiry.id) {
        mutableStateOf<InquiryImage?>(null)
    }
    var selectedNewImage by remember(inquiry.id) {
        mutableStateOf<Uri?>(null)
    }

    // Images selected for upload during this editing session.
    val selectedImages = remember(inquiry.id) {
        mutableStateListOf<Uri>()
    }

    // Existing images marked for deletion. Actual deletion happens only after Save.
    val removedImages = remember(inquiry.id) {
        mutableStateListOf<InquiryImage>()
    }

    val visibleExistingImages = images.filter { existingImage ->
        removedImages.none { it.id == existingImage.id }
    }
    val totalVisibleImageCount = visibleExistingImages.size + selectedImages.size

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(3)
    ) { uris ->
        val availableSlots = (3 - totalVisibleImageCount).coerceAtLeast(0)
        val uniqueUris = uris.filterNot { it in selectedImages }
        selectedImages.addAll(uniqueUris.take(availableSlots))
    }

    // Keep the edit options aligned with Create Inquiry.
    // If an older inquiry uses a legacy category, retain it as an option
    // so editing the other fields does not silently change its category.
    val supportedCategories = listOf("plumbing", "electrical", "internet", "other")
    val currentCategory = inquiry.category.lowercase()
    val categories = if (currentCategory in supportedCategories) {
        supportedCategories
    } else {
        supportedCategories + currentCategory
    }
    val status = inquiry.status.lowercase()
    val isOpen = status == "open"
    val isInProgress = status == "in_progress"
    val isResolved = status == "resolved"
    val urgency = inquiry.urgency.lowercase()

    val statusColor = when (status) {
        "resolved" -> Color(0xFF21865B)
        "in_progress" -> Color(0xFF3976B9)
        else -> Color(0xFFB76B16)
    }
    val statusBackground = statusColor.copy(alpha = 0.12f)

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

    val canEdit = !isLandlord && isOpen
    val canResolve = !isResolved
    val canChangeStatus = isLandlord && !isResolved

    LaunchedEffect(successMessage) {
        if (successMessage == "Inquiry updated successfully.") {
            // Clear temporary edit selections after the ViewModel has refreshed images.
            selectedImages.clear()
            removedImages.clear()
            selectedNewImage = null
            delay(1500)
            onSaveSuccess()
        }
    }

    Scaffold(
        containerColor = InquiryDetailIvory,
        topBar = {
            BoxWithConstraints {
                val horizontalPadding = if (maxWidth >= 600.dp) 36.dp else 20.dp

                TopAppBar(
                    modifier = Modifier.padding(horizontal = horizontalPadding - 16.dp),
                    title = {
                        Text(
                            text = "Inquiry Details",
                            fontWeight = FontWeight.Bold,
                            color = InquiryDetailDark
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = InquiryDetailTeal
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = InquiryDetailIvory,
                        titleContentColor = InquiryDetailDark,
                        navigationIconContentColor = InquiryDetailTeal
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
                    .padding(horizontal = horizontalPadding)
                    .padding(vertical = 16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // STATUS SUMMARY
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "INQUIRY STATUS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = InquiryDetailSecondary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50.dp),
                                color = statusBackground
                            ) {
                                Text(
                                    text = status.replace("_", " ").replaceFirstChar { it.uppercase() },
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    color = statusColor,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(50.dp),
                                color = urgencyBackground
                            ) {
                                Text(
                                    text = urgencyLabel,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    color = urgencyColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                // REQUEST DETAILS
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Request Details",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = InquiryDetailDark
                            )

                            if (canEdit) {
                                if (!isEditing) {
                                    TextButton(
                                        onClick = { isEditing = true },
                                        colors = ButtonDefaults.textButtonColors(
                                            contentColor = InquiryDetailTeal
                                        )
                                    ) {
                                        Text("Edit Inquiry", fontWeight = FontWeight.SemiBold)
                                    }
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        TextButton(
                                            onClick = {
                                                isEditing = false
                                                selectedCategory = inquiry.category
                                                subject = inquiry.subject
                                                description = inquiry.description.orEmpty()
                                                selectedImages.clear()
                                                removedImages.clear()
                                                selectedNewImage = null
                                            },
                                            enabled = !isLoading,
                                            colors = ButtonDefaults.textButtonColors(
                                                contentColor = InquiryDetailSecondary
                                            )
                                        ) {
                                            Text("Cancel")
                                        }

                                        TextButton(
                                            onClick = {
                                                onSaveChanges(
                                                    selectedCategory,
                                                    subject.trim(),
                                                    description.trim(),
                                                    selectedImages.toList(),
                                                    removedImages.toList()
                                                )
                                            },
                                            enabled = !isLoading &&
                                                    !isLoadingImages &&
                                                    subject.isNotBlank() &&
                                                    description.isNotBlank(),
                                            colors = ButtonDefaults.textButtonColors(
                                                contentColor = InquiryDetailTeal
                                            )
                                        ) {
                                            Text("Save", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = InquiryDetailDivider)

                        // CATEGORY
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            DetailFieldLabel("CATEGORY")

                            if (isEditing) {
                                Box {
                                    OutlinedButton(
                                        onClick = { categoryExpanded = true },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = InquiryDetailDark
                                        )
                                    ) {
                                        Text(
                                            text = selectedCategory.replaceFirstChar { it.uppercase() },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }

                                    DropdownMenu(
                                        expanded = categoryExpanded,
                                        onDismissRequest = { categoryExpanded = false }
                                    ) {
                                        categories.forEach { category ->
                                            DropdownMenuItem(
                                                text = {
                                                    Text(category.replaceFirstChar { it.uppercase() })
                                                },
                                                onClick = {
                                                    selectedCategory = category
                                                    categoryExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    text = inquiry.category.replaceFirstChar { it.uppercase() },
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = InquiryDetailDark
                                )
                            }
                        }

                        HorizontalDivider(color = InquiryDetailDivider)

                        // SUBJECT
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            DetailFieldLabel("SUBJECT")
                            if (isEditing) {
                                OutlinedTextField(
                                    value = subject,
                                    onValueChange = { subject = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = InquiryDetailTeal,
                                        cursorColor = InquiryDetailTeal
                                    )
                                )
                            } else {
                                Text(
                                    text = inquiry.subject,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InquiryDetailDark
                                )
                            }
                        }

                        HorizontalDivider(color = InquiryDetailDivider)

                        // DESCRIPTION
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            DetailFieldLabel("DESCRIPTION")
                            if (isEditing) {
                                OutlinedTextField(
                                    value = description,
                                    onValueChange = { description = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    minLines = 4,
                                    maxLines = 8,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = InquiryDetailTeal,
                                        cursorColor = InquiryDetailTeal
                                    )
                                )
                            } else {
                                Text(
                                    text = inquiry.description?.takeIf { it.isNotBlank() }
                                        ?: "No description provided.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = InquiryDetailDark,
                                    lineHeight = 24.sp
                                )
                            }
                        }
                    }
                }

                // IMAGE ATTACHMENTS
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Attached Images",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = InquiryDetailDark
                        )

                        if (isLoadingImages) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 18.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = InquiryDetailTeal)
                            }
                        } else {
                            if (visibleExistingImages.isEmpty() && selectedImages.isEmpty()) {
                                Text(
                                    text = if (isEditing && canEdit) {
                                        "No images attached. You can add up to 3 images."
                                    } else {
                                        "No images attached to this inquiry."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InquiryDetailSecondary
                                )
                            }

                            if (visibleExistingImages.isNotEmpty() || selectedImages.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    visibleExistingImages.forEachIndexed { index, image ->
                                        Box(
                                            modifier = Modifier.size(132.dp)
                                        ) {
                                            AsyncImage(
                                                model = image.bytes,
                                                contentDescription = "Inquiry attachment ${index + 1}",
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .clickable { selectedImage = image },
                                                contentScale = ContentScale.Crop
                                            )

                                            if (isEditing && canEdit) {
                                                IconButton(
                                                    onClick = {
                                                        removedImages.add(image)
                                                        selectedImage = null
                                                    },
                                                    enabled = !isLoading,
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(4.dp)
                                                        .size(32.dp)
                                                        .background(
                                                            Color.Black.copy(alpha = 0.68f),
                                                            CircleShape
                                                        )
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = "Remove existing image",
                                                        tint = Color.White
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    selectedImages.forEachIndexed { index, uri ->
                                        Box(
                                            modifier = Modifier.size(132.dp)
                                        ) {
                                            AsyncImage(
                                                model = uri,
                                                contentDescription = "New inquiry image ${index + 1}",
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .clickable { selectedNewImage = uri },
                                                contentScale = ContentScale.Crop
                                            )

                                            IconButton(
                                                onClick = { selectedImages.remove(uri) },
                                                enabled = !isLoading,
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(4.dp)
                                                    .size(32.dp)
                                                    .background(
                                                        Color.Black.copy(alpha = 0.68f),
                                                        CircleShape
                                                    )
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Remove newly selected image",
                                                    tint = Color.White
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (isEditing && canEdit) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            imagePicker.launch(
                                                PickVisualMediaRequest(
                                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                                )
                                            )
                                        },
                                        enabled = !isLoading && totalVisibleImageCount < 3,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = InquiryDetailTeal
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = null
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Add Images")
                                    }

                                    Text(
                                        text = "$totalVisibleImageCount / 3",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = InquiryDetailSecondary
                                    )
                                }

                                if (removedImages.isNotEmpty()) {
                                    Text(
                                        text = "${removedImages.size} existing image(s) will be removed when you save.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InquiryDetailSecondary
                                    )
                                }
                            } else {
                                Text(
                                    text = "${visibleExistingImages.size} image(s) attached",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InquiryDetailSecondary
                                )
                            }
                        }
                    }
                }

                // STATUS ACTIONS
                if (canChangeStatus && isOpen) {
                    Button(
                        onClick = { onUpdateStatus("in_progress") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = InquiryDetailTeal,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Mark as In Progress", modifier = Modifier.padding(vertical = 4.dp))
                    }
                }

                if (canChangeStatus) {
                    Button(
                        onClick = { onUpdateStatus("resolved") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = InquiryDetailTeal,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Mark as Resolved", modifier = Modifier.padding(vertical = 4.dp))
                    }
                }

                if (!isLandlord && canResolve) {
                    Button(
                        onClick = { onUpdateStatus("resolved") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = InquiryDetailTeal,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Mark as Resolved", modifier = Modifier.padding(vertical = 4.dp))
                    }
                }

                if (isInProgress) {
                    DetailNotice(
                        text = "This inquiry is being handled. Editing is disabled.",
                        color = Color(0xFF3976B9)
                    )
                }

                if (isResolved) {
                    DetailNotice(
                        text = "This inquiry has been resolved. It can no longer be edited or reopened.",
                        color = InquiryDetailTeal
                    )
                }

                errorMessage?.let { message ->
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                successMessage?.let { message ->
                    Text(
                        text = message,
                        color = InquiryDetailTeal,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = InquiryDetailTeal)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    selectedImage?.let { image ->
        Dialog(onDismissRequest = { selectedImage = null }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black)
            ) {
                AsyncImage(
                    model = image.bytes,
                    contentDescription = "Full inquiry attachment",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )

                IconButton(
                    onClick = { selectedImage = null },
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close preview",
                        tint = Color.White
                    )
                }
            }
        }
    }

    selectedNewImage?.let { uri ->
        Dialog(onDismissRequest = { selectedNewImage = null }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black)
            ) {
                AsyncImage(
                    model = uri,
                    contentDescription = "Preview newly selected inquiry image",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )

                IconButton(
                    onClick = { selectedNewImage = null },
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close preview",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailFieldLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = InquiryDetailSecondary
    )
}

@Composable
private fun DetailNotice(
    text: String,
    color: Color
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.09f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(14.dp),
            color = color,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
