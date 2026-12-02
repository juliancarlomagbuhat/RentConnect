
package com.example.boardinghouse.ui.inquiry

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.boardinghouse.data.inquiry.Inquiry
import com.example.boardinghouse.data.inquiry.InquiryMessage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InquiryChatScreen(
    inquiry: Inquiry,
    messages: List<InquiryMessage>,
    currentUserId: String,
    isLoading: Boolean,
    errorMessage: String?,
    successMessage: String?,
    isLandlord: Boolean,
    onSendMessage: (String) -> Unit,
    onUpdateStatus: (String) -> Unit,
    onRefresh: () -> Unit,
    onBack: () -> Unit
) {
    var messageText by remember { mutableStateOf("") }
    var statusMenuExpanded by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(inquiry.subject) },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Back")
                    }
                },
                actions = {
                    TextButton(onClick = onRefresh) {
                        Text("Refresh")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                "Category: ${inquiry.category}",
                style = MaterialTheme.typography.labelLarge
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Status: ${inquiry.status}")

                if (isLandlord) {
                    Box {
                        TextButton(
                            onClick = {
                                statusMenuExpanded = true
                            }
                        ) {
                            Text("Change")
                        }

                        DropdownMenu(
                            expanded = statusMenuExpanded,
                            onDismissRequest = {
                                statusMenuExpanded = false
                            }
                        ) {
                            listOf(
                                "open",
                                "in_progress",
                                "resolved"
                            ).forEach { status ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            status.replace("_", " ")
                                                .uppercase()
                                        )
                                    },
                                    onClick = {
                                        onUpdateStatus(status)
                                        statusMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp)
            )

            errorMessage?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.error
                )
            }

            successMessage?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (isLoading && messages.isEmpty()) {
                CircularProgressIndicator()
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    state = listState,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = messages,
                        key = { it.id }
                    ) { chatMessage ->

                        val isMine =
                            chatMessage.senderId == currentUserId

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = if (isMine) {
                                androidx.compose.ui.Alignment.End
                            } else {
                                androidx.compose.ui.Alignment.Start
                            }
                        ) {
                            Surface(
                                color = if (isMine) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.secondaryContainer
                                },
                                shape = MaterialTheme.shapes.large
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Text(
                                        if (isMine) "You"
                                        else if (isLandlord) "Tenant"
                                        else "Landlord",
                                        style = MaterialTheme.typography.labelSmall
                                    )

                                    Text(chatMessage.message)

                                    Text(
                                        chatMessage.createdAt,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Type a message") }
                )

                Button(
                    onClick = {
                        if (messageText.isNotBlank()) {
                            onSendMessage(messageText.trim())
                            messageText = ""
                        }
                    },
                    enabled = messageText.isNotBlank()
                ) {
                    Text("Send")
                }
            }
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }
}
