
package com.example.boardinghouse.ui.home

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class TenantNavItem(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val route: String
)

@Composable
fun TenantBottomNavigation(
    selectedRoute: String,
    onNavigate: (String) -> Unit
) {
    val teal = Color(0xFF11796F)
    val secondary = Color(0xFF827C76)

    val items = listOf(
        TenantNavItem("Home", Icons.Filled.Home, "home"),
        TenantNavItem("Payments", Icons.Filled.CreditCard, "tenant_billing"),
        TenantNavItem("Requests", Icons.Filled.Assignment, "inquiries"),
        TenantNavItem("News", Icons.Filled.Notifications, "tenant_announcements")
    )

    NavigationBar(
        modifier = Modifier.navigationBarsPadding(),
        containerColor = Color.White,
        contentColor = teal,
        tonalElevation = 4.dp
    ) {
        items.forEach { item ->
            val selected = selectedRoute == item.route

            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (!selected) {
                        onNavigate(item.route)
                    }
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(item.label)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = teal,
                    selectedTextColor = teal,
                    indicatorColor = Color(0xFFCCF7EF),
                    unselectedIconColor = secondary,
                    unselectedTextColor = secondary
                )
            )
        }
    }
}
