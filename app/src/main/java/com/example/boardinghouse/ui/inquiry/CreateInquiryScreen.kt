package com.example.boardinghouse.ui.inquiry

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

private val InquiryTeal = Color(0xFF11796F)
private val InquiryCream = Color(0xFFFFFBF3)
private val InquiryCharcoal = Color(0xFF292524)
private val InquirySecondary = Color(0xFF827C76)
private val InquiryMint = Color(0xFFCCF7EF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateInquiryScreen(
    isLoading: Boolean,
    errorMessage: String?,
    successMessage: String?,
    onSubmit: (String, String, String, String, List<Uri>) -> Unit,
    onBack: () -> Unit
) {
    var selectedCategory by remember {
        mutableStateOf("plumbing")
    }
    var selectedUrgency by remember {
        mutableStateOf("normal")
    }
    var subject by remember {
        mutableStateOf("")
    }
    var description by remember {
        mutableStateOf("")
    }

    val selectedImages = remember {
        mutableStateListOf<Uri>()
    }

    val categories = listOf(
        "plumbing" to "Plumbing",
        "electrical" to "Electrical",
        "internet" to "Internet",
        "other" to "Other"
    )

    val urgencies = listOf(
        "low" to "Low",
        "normal" to "Normal",
        "urgent" to "Urgent"
    )

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(3)
    ) { uris ->
        selectedImages.clear()
        selectedImages.addAll(uris.take(3))
    }

    Scaffold(
        containerColor = InquiryCream,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "New Inquiry",
                        color = InquiryCharcoal
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = InquiryTeal
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = InquiryCream
                )
            )
        },
        bottomBar = {
            Surface(
                color = InquiryCream,
                shadowElevation = 8.dp
            ) {
                Button(
                    onClick = {
                        onSubmit(
                            selectedCategory,
                            subject.trim(),
                            description.trim(),
                            selectedUrgency,
                            selectedImages.toList()
                        )
                    },
                    enabled = !isLoading &&
                            subject.isNotBlank() &&
                            description.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 16.dp,
                            vertical = 12.dp
                        )
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = InquiryTeal
                    )
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Submit Request")
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // INTRODUCTION
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    "Submit an Inquiry",
                    style = MaterialTheme.typography.headlineSmall,
                    color = InquiryCharcoal
                )

                Text(
                    "Tell your landlord about a concern or problem in your boarding house.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InquirySecondary
                )
            }

            // CATEGORY
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "What is this about?",
                    style = MaterialTheme.typography.titleMedium,
                    color = InquiryCharcoal
                )

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.chunked(2).forEach { categoryRow ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            categoryRow.forEach { (value, label) ->
                                FilterChip(
                                    selected = selectedCategory == value,
                                    onClick = {
                                        selectedCategory = value
                                    },
                                    label = {
                                        Text(label)
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = InquiryMint,
                                        selectedLabelColor = InquiryTeal
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // SUBJECT
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Request Title",
                    style = MaterialTheme.typography.titleMedium,
                    color = InquiryCharcoal
                )

                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Example: Leaking bathroom ceiling")
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    enabled = !isLoading
                )
            }

            // DESCRIPTION
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Description",
                    style = MaterialTheme.typography.titleMedium,
                    color = InquiryCharcoal
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Describe the issue in detail...")
                    },
                    minLines = 4,
                    maxLines = 6,
                    shape = RoundedCornerShape(14.dp),
                    enabled = !isLoading
                )

                Text(
                    "Provide enough details to help your landlord understand the issue.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InquirySecondary
                )
            }

            HorizontalDivider(color = Color(0xFFE8E2D9))

            // PHOTO ATTACHMENTS
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Attach Photos",
                    style = MaterialTheme.typography.titleMedium,
                    color = InquiryCharcoal
                )

                Text(
                    "Add up to 3 photos to help explain the problem.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InquirySecondary
                )

                OutlinedButton(
                    onClick = {
                        imagePicker.launch(
                            PickVisualMediaRequest(
                                ActivityResultContracts.PickVisualMedia.ImageOnly
                            )
                        )
                    },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        Icons.Default.AddPhotoAlternate,
                        contentDescription = null
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        if (selectedImages.isEmpty()) {
                            "Choose Photos"
                        } else {
                            "Change Selected Photos"
                        }
                    )
                }

                if (selectedImages.isNotEmpty()) {
                    Text(
                        "${selectedImages.size} of 3 photos selected",
                        style = MaterialTheme.typography.bodySmall,
                        color = InquirySecondary
                    )

                    selectedImages.forEach { uri ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Color.White,
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = uri,
                                contentDescription = "Selected inquiry photo",
                                modifier = Modifier.size(76.dp)
                            )

                            Spacer(Modifier.width(12.dp))

                            Text(
                                "Attached photo",
                                modifier = Modifier.weight(1f),
                                color = InquiryCharcoal
                            )

                            IconButton(
                                onClick = {
                                    selectedImages.remove(uri)
                                },
                                enabled = !isLoading
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Remove photo",
                                    tint = InquirySecondary
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = Color(0xFFE8E2D9))

            // URGENCY
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Priority Level",
                    style = MaterialTheme.typography.titleMedium,
                    color = InquiryCharcoal
                )

                Text(
                    "How urgent is this request?",
                    style = MaterialTheme.typography.bodySmall,
                    color = InquirySecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    urgencies.forEach { (value, label) ->
                        FilterChip(
                            selected = selectedUrgency == value,
                            onClick = {
                                selectedUrgency = value
                            },
                            label = {
                                Text(label)
                            },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = InquiryMint,
                                selectedLabelColor = InquiryTeal
                            )
                        )
                    }
                }
            }

            // FRIENDLY ERROR MESSAGE
            errorMessage?.let { message ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFEE2E2)
                ) {
                    Text(
                        text = friendlyInquiryError(message),
                        modifier = Modifier.padding(14.dp),
                        color = Color(0xFFB91C1C),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // SUCCESS MESSAGE
            successMessage?.let { message ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFD1FAE5)
                ) {
                    Text(
                        text = message,
                        modifier = Modifier.padding(14.dp),
                        color = Color(0xFF047857),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

/**
 * Keeps backend request details, URLs, and headers out of the user interface.
 */
private fun friendlyInquiryError(rawMessage: String): String {
    val message = rawMessage.lowercase()

    return when {
        message.contains("invalid input value for enum inquiry_category") ||
                message.contains("22p02") -> {
            "This inquiry category is not supported yet. Please try again or contact your landlord."
        }

        message.contains("network") ||
                message.contains("unable to resolve host") ||
                message.contains("failed to connect") ||
                message.contains("sockettimeoutexception") ||
                message.contains("unknownhostexception") ||
                message.contains("timeout") -> {
            "Unable to submit your inquiry. Please check your internet connection and try again."
        }

        message.contains("5 mb") ||
                message.contains("5mb") ||
                message.contains("image must not exceed") -> {
            "One of your photos is too large. Please choose an image smaller than 5 MB."
        }

        message.contains("only jpg") ||
                message.contains("only jpeg") ||
                message.contains("unsupported image") -> {
            "One of your photos has an unsupported format. Please use JPG, PNG, or WebP."
        }

        message.contains("signed in") ||
                message.contains("jwt") ||
                message.contains("unauthorized") -> {
            "Your session may have expired. Please sign in again and retry."
        }

        else -> {
            "We couldn't submit your inquiry right now. Please try again."
        }
    }
}
