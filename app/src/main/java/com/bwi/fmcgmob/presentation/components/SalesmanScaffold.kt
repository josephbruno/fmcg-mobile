package com.bwi.fmcgmob.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.material3.TopAppBarDefaults
import com.bwi.fmcgmob.ui.theme.FmcgSecondaryContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bwi.fmcgmob.navigation.AppRoute
import com.bwi.fmcgmob.presentation.shell.ShellViewModel
import com.bwi.fmcgmob.ui.theme.FmcgPrimary
import com.bwi.fmcgmob.ui.theme.FmcgSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesmanTopBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit,
    shellViewModel: ShellViewModel,
) {
    var unread by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { shellViewModel.loadUnreadCount { unread = it } }

    val title = when (currentRoute) {
        AppRoute.Dashboard.route -> "Dashboard"
        AppRoute.Visits.route -> "Today's Beat"
        AppRoute.Orders.route -> "My Orders"
        AppRoute.PlaceOrder.route -> "Place Order"
        AppRoute.Retailers.route -> "My Retailers"
        AppRoute.Payments.route -> "Collections"
        AppRoute.Attendance.route -> "Attendance"
        AppRoute.DailyReport.route -> "Daily Report"
        AppRoute.Notifications.route -> "Notifications"
        else -> if (currentRoute.startsWith("orders/")) "Order Details" else "FMCG Field"
    }

    TopAppBar(
        title = {
            Text(title, fontWeight = FontWeight.Bold)
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = FmcgPrimary,
            titleContentColor = Color.White,
            actionIconContentColor = Color.White,
        ),
        actions = {
            if (currentRoute != AppRoute.Notifications.route) {
                IconButton(onClick = { onNavigate(AppRoute.Notifications.route) }) {
                    BadgedBox(
                        badge = {
                            if (unread > 0) {
                                Badge(
                                    containerColor = FmcgSecondary,
                                    contentColor = Color.White,
                                ) {
                                    if (unread < 10) Text(unread.toString()) else Text("9+")
                                }
                            }
                        },
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                    }
                }
            }
            if (currentRoute != AppRoute.Retailers.route) {
                IconButton(onClick = { onNavigate(AppRoute.Retailers.route) }) {
                    Icon(Icons.Default.Store, contentDescription = "My retailers")
                }
            }
            if (currentRoute != AppRoute.DailyReport.route) {
                IconButton(onClick = { onNavigate(AppRoute.DailyReport.route) }) {
                    Icon(Icons.AutoMirrored.Filled.Assignment, contentDescription = "Daily report")
                }
            }
            IconButton(onClick = { shellViewModel.logout(onLogout) }) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout")
            }
        },
    )
}

@Composable
fun SalesmanBottomBar(currentRoute: String, onNavigate: (String) -> Unit) {
    val items = listOf(
        Triple(AppRoute.Dashboard.route, "Home", Icons.Default.Apps),
        Triple(AppRoute.Visits.route, "Beat", Icons.Default.Map),
        Triple(AppRoute.Orders.route, "Orders", Icons.Default.ShoppingCart),
        Triple(AppRoute.Payments.route, "Pay", Icons.Default.AttachMoney),
        Triple(AppRoute.Attendance.route, "Time", Icons.Default.Schedule),
    )
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
    ) {
        items.forEach { (route, label, icon) ->
            val selected = currentRoute == route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(route) },
                icon = {
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(FmcgSecondaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(icon, contentDescription = label, tint = FmcgSecondary)
                        }
                    } else {
                        Icon(icon, contentDescription = label)
                    }
                },
                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = FmcgSecondary,
                    selectedTextColor = FmcgSecondary,
                    indicatorColor = Color.Transparent,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}
