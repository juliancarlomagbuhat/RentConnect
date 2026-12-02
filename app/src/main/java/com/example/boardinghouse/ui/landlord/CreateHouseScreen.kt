
package com.example.boardinghouse.ui.landlord

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.boardinghouse.data.house.CreatedHouse

@Composable
fun CreateHouseScreen(
    onCreateHouse: (String, String) -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    createdHouse: CreatedHouse? = null
) {
    var houseName by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Set Up Your Boarding House",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = houseName,
            onValueChange = { houseName = it },
            label = { Text("Boarding House Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !isLoading
        )

        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            label = { Text("Complete Address") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            enabled = !isLoading
        )

        Button(
            onClick = {
                onCreateHouse(houseName.trim(), address.trim())
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = houseName.isNotBlank() && !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator()
            } else {
                Text("Create Boarding House")
            }
        }

        errorMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        createdHouse?.let { house ->
            Text(
                text = "Boarding house created successfully!",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )

            Text("House: ${house.name}")
            Text("Invite Code: ${house.inviteCode}")
        }
    }
}
