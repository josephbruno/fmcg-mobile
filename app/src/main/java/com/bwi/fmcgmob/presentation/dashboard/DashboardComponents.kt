package com.bwi.fmcgmob.presentation.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bwi.fmcgmob.presentation.components.AppSpacing
import com.bwi.fmcgmob.ui.theme.FmcgOnSurfaceVariant
import com.bwi.fmcgmob.ui.theme.FmcgOutline
import com.bwi.fmcgmob.ui.theme.FmcgPrimary
import com.bwi.fmcgmob.ui.theme.FmcgPrimaryContainer
import com.bwi.fmcgmob.ui.theme.FmcgPrimaryLight
import com.bwi.fmcgmob.ui.theme.FmcgSecondary
import com.bwi.fmcgmob.ui.theme.FmcgSecondaryContainer
import com.bwi.fmcgmob.ui.theme.FmcgSuccess
import com.bwi.fmcgmob.ui.theme.FmcgSurface
import com.bwi.fmcgmob.ui.theme.FmcgSurfaceCard

private val DashboardSheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
private val KpiCardShape = RoundedCornerShape(16.dp)
private val VisitsIconBg = Color(0xFFD1FAE5)
private val OrdersIconBg = Color(0xFFFCE8EC)
private val WatermarkGreen = Color(0xFF10B981)
private val WatermarkPink = Color(0xFFC02D44)

@Composable
fun DashboardContentSheet(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier
            .fillMaxSize()
            .offset(y = (-14).dp),
        shape = DashboardSheetShape,
        color = FmcgSurface,
        shadowElevation = 6.dp,
    ) {
        content()
    }
}

@Composable
fun DashboardVisitsCard(
    completed: Int,
    total: Int,
    modifier: Modifier = Modifier,
) {
    val progress = if (total > 0) completed.toFloat() / total else 0f
    DashboardKpiCard(
        modifier = modifier,
        label = "VISITS",
        value = "$completed/$total",
        subtitle = "Completed today",
        icon = Icons.Outlined.Visibility,
        iconBackground = VisitsIconBg,
        iconTint = FmcgSuccess,
        valueColor = Color(0xFF111827),
        watermarkIcons = listOf(
            Icons.Outlined.Storefront to WatermarkGreen,
            Icons.Outlined.Place to WatermarkGreen,
        ),
        footer = {
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = FmcgSuccess,
                trackColor = VisitsIconBg,
            )
        },
    )
}

@Composable
fun DashboardOrdersCard(
    orders: Int,
    valueText: String,
    modifier: Modifier = Modifier,
) {
    DashboardKpiCard(
        modifier = modifier,
        label = "ORDERS",
        value = orders.toString(),
        subtitle = valueText,
        icon = Icons.Outlined.ShoppingCart,
        iconBackground = OrdersIconBg,
        iconTint = FmcgSecondary,
        valueColor = Color(0xFF111827),
        watermarkIcons = listOf(
            Icons.Outlined.ShoppingBag to WatermarkPink,
            Icons.Outlined.ShoppingBag to WatermarkPink.copy(alpha = 0.6f),
        ),
    )
}

@Composable
fun DashboardLocationCard(
    permissionGranted: Boolean,
    latitude: Double?,
    longitude: Double?,
    accuracyMeters: Float?,
    updatedAt: Long?,
    isFetching: Boolean,
    error: String?,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = KpiCardShape,
        colors = CardDefaults.cardColors(containerColor = FmcgSurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .width(4.dp)
                    .background(FmcgPrimaryLight),
            )
            Column(
                Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(FmcgPrimaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Outlined.MyLocation,
                            contentDescription = null,
                            tint = FmcgPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column {
                        Text(
                            "CURRENT LOCATION",
                            style = MaterialTheme.typography.labelSmall,
                            color = FmcgOnSurfaceVariant,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(
                            when {
                                !permissionGranted -> "Permission required"
                                isFetching && latitude == null -> "Fetching GPS…"
                                latitude != null && longitude != null ->
                                    "${"%.6f".format(latitude)}, ${"%.6f".format(longitude)}"
                                else -> "Location unavailable"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = FmcgPrimary,
                        )
                    }
                }
                if (permissionGranted && latitude != null && longitude != null) {
                    val accuracyText = accuracyMeters?.let { "±${it.toInt()} m" } ?: "Accuracy unknown"
                    val timeText = updatedAt?.let {
                        SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(it))
                    } ?: "—"
                    Text(
                        "$accuracyText · Updated $timeText · refreshes every 5s",
                        style = MaterialTheme.typography.bodySmall,
                        color = FmcgOnSurfaceVariant,
                    )
                }
                error?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = FmcgSecondary)
                }
            }
        }
    }
}

@Composable
fun DashboardCollectionsCard(
    amountText: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = KpiCardShape,
        colors = CardDefaults.cardColors(containerColor = FmcgSurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .width(4.dp)
                    .background(FmcgSuccess),
            )
            Box(Modifier.weight(1f)) {
                DashboardKpiCardInner(
                    modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 14.dp),
                    label = "COLLECTIONS",
                    value = amountText,
                    subtitle = "Collected today",
                    icon = Icons.Outlined.Payments,
                    iconBackground = VisitsIconBg,
                    iconTint = FmcgSuccess,
                    valueColor = FmcgPrimary,
                    watermarkIcons = listOf(Icons.Outlined.Payments to WatermarkGreen),
                )
            }
        }
    }
}

@Composable
private fun DashboardKpiCard(
    label: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    iconBackground: Color,
    iconTint: Color,
    valueColor: Color,
    watermarkIcons: List<Pair<ImageVector, Color>>,
    modifier: Modifier = Modifier,
    footer: (@Composable () -> Unit)? = null,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = KpiCardShape,
        colors = CardDefaults.cardColors(containerColor = FmcgSurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Box(Modifier.fillMaxWidth()) {
            watermarkIcons.forEachIndexed { index, (wmIcon, tint) ->
                Icon(
                    wmIcon,
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-8 - index * 20).dp, y = (-4).dp)
                        .size(52.dp),
                    tint = tint.copy(alpha = 0.12f),
                )
            }
            Column(Modifier.padding(14.dp)) {
                DashboardKpiCardInner(
                    label = label,
                    value = value,
                    subtitle = subtitle,
                    icon = icon,
                    iconBackground = iconBackground,
                    iconTint = iconTint,
                    valueColor = valueColor,
                    watermarkIcons = emptyList(),
                )
                footer?.invoke()
            }
        }
    }
}

@Composable
private fun DashboardKpiCardInner(
    label: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    iconBackground: Color,
    iconTint: Color,
    valueColor: Color,
    watermarkIcons: List<Pair<ImageVector, Color>>,
    modifier: Modifier = Modifier,
) {
    Box(modifier) {
        watermarkIcons.forEachIndexed { index, (wmIcon, tint) ->
            Icon(
                wmIcon,
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = (-index * 12).dp)
                    .size(56.dp),
                tint = tint.copy(alpha = 0.1f),
            )
        }
        Column {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBackground),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = FmcgOnSurfaceVariant,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = valueColor,
            )
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = FmcgOnSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardBeatPlanHeader(
    onViewCalendar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "Today's beat plan",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = FmcgPrimary,
        )
        Surface(
            onClick = onViewCalendar,
            shape = RoundedCornerShape(20.dp),
            color = FmcgPrimaryContainer,
        ) {
            Row(
                Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    Icons.Outlined.CalendarMonth,
                    contentDescription = null,
                    tint = FmcgPrimaryLight,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    "View calendar",
                    style = MaterialTheme.typography.labelMedium,
                    color = FmcgPrimaryLight,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
fun DashboardBeatPlanEmptyCard(
    onExploreRetailers: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.screenHorizontal),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = FmcgSurfaceCard),
        elevation = CardDefaults.cardElevation(0.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, FmcgOutline),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BeatPlanIllustration()
            Text(
                "No beat plan",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = FmcgPrimary,
            )
            Text(
                "No beat plan for today. Routes are scheduled by weekday — check with your distributor that a plan exists for this day.",
                style = MaterialTheme.typography.bodySmall,
                color = FmcgOnSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = onExploreRetailers,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = FmcgPrimary,
                    contentColor = Color.White,
                ),
            ) {
                Icon(Icons.Outlined.Explore, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Explore nearby retailers", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun BeatPlanIllustration() {
    Box(
        modifier = Modifier.size(120.dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            Icons.Outlined.Map,
            contentDescription = null,
            modifier = Modifier.size(100.dp),
            tint = FmcgPrimaryLight.copy(alpha = 0.25f),
        )
        Box(
            modifier = Modifier
                .size(44.dp)
                .offset(y = (-8).dp)
                .clip(CircleShape)
                .background(FmcgPrimaryContainer)
                .border(2.dp, FmcgPrimaryLight.copy(alpha = 0.3f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Outlined.Place,
                contentDescription = null,
                tint = FmcgPrimary,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}
