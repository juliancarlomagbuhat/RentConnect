
package com.example.boardinghouse.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val RentConnectLightColors = lightColorScheme(

    primary = RentTeal,
    onPrimary = RentSurface,

    secondary = RentOrange,
    onSecondary = RentTextPrimary,

    background = RentBackground,
    onBackground = RentTextPrimary,

    surface = RentSurface,
    onSurface = RentTextPrimary,

    surfaceVariant = RentSurfaceVariant,
    onSurfaceVariant = RentTextSecondary,

    error = RentError,
    onError = RentSurface,

    outline = RentBorder
)

@Composable
fun RentConnectTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RentConnectLightColors,
        typography = RentConnectTypography,
        content = content
    )
}
