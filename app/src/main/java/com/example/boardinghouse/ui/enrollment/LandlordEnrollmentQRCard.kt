package com.example.boardinghouse.ui.enrollment

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.Instant
import java.time.OffsetDateTime

private val EnrollmentTeal = Color(0xFF11796F)
private val EnrollmentSecondary = Color(0xFF827C76)

@Composable
fun LandlordEnrollmentQrCard(
    state: EnrollmentQrUiState,
    onGenerate: () -> Unit
) {
    val expiresAt = remember(state.expiresAt) {
        state.expiresAt?.let { value ->
            runCatching { Instant.parse(value) }.getOrElse {
                runCatching { OffsetDateTime.parse(value).toInstant() }.getOrNull()
            }
        }
    }
    var nowEpoch by remember { mutableLongStateOf(Instant.now().epochSecond) }

    LaunchedEffect(expiresAt) {
        if (expiresAt != null) {
            while (true) {
                nowEpoch = Instant.now().epochSecond
                if (expiresAt.epochSecond <= nowEpoch) break
                delay(1_000L)
            }
        }
    }

    val remainingSeconds = expiresAt?.epochSecond?.minus(nowEpoch)?.coerceAtLeast(0L)
    val expired = expiresAt != null && remainingSeconds == 0L

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Tenant device enrollment",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF292524)
            )
            Text(
                text = "Generate a temporary QR code for a tenant who is signed in to RentConnect. The code can be used once and expires after 10 minutes.",
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = EnrollmentSecondary
            )

            if (state.qrBitmap != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = state.qrBitmap.asImageBitmap(),
                        contentDescription = "Temporary tenant device enrollment QR code",
                        modifier = Modifier
                            .size(240.dp)
                            .background(Color.White, RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    )
                }

                Text(
                    text = if (expired) {
                        "This QR code has expired. Generate a new one."
                    } else {
                        "Expires in ${formatRemaining(remainingSeconds ?: 0L)}"
                    },
                    modifier = Modifier.fillMaxWidth(),
                    color = if (expired) Color(0xFFB45309) else EnrollmentTeal,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Generating a new QR code invalidates the previous unused code for this boarding house.",
                    modifier = Modifier.fillMaxWidth(),
                    color = EnrollmentSecondary,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    textAlign = TextAlign.Center
                )
            }

            if (!state.errorMessage.isNullOrBlank()) {
                Text(
                    text = state.errorMessage,
                    color = Color(0xFFB91C1C),
                    fontSize = 12.sp
                )
            }

            Button(
                onClick = onGenerate,
                enabled = !state.isGenerating,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = EnrollmentTeal)
            ) {
                if (state.isGenerating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(if (state.qrBitmap == null) "Generate enrollment QR" else "Generate new QR")
                }
            }
        }
    }
}

private fun formatRemaining(seconds: Long): String {
    val minutes = seconds / 60
    val remainder = seconds % 60
    return "%02d:%02d".format(minutes, remainder)
}
