package com.bwi.fmcgmob.presentation.attendance

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Login
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bwi.fmcgmob.presentation.components.AppSpacing
import com.bwi.fmcgmob.ui.theme.FmcgOnSurfaceVariant
import com.bwi.fmcgmob.ui.theme.FmcgOutline
import com.bwi.fmcgmob.ui.theme.FmcgPrimary
import com.bwi.fmcgmob.ui.theme.FmcgPrimaryContainer
import com.bwi.fmcgmob.ui.theme.FmcgPrimaryLight
import com.bwi.fmcgmob.ui.theme.FmcgSuccess
import com.bwi.fmcgmob.ui.theme.FmcgSurface
import com.bwi.fmcgmob.ui.theme.FmcgSurfaceCard
import com.bwi.fmcgmob.ui.theme.FmcgSurfaceMuted

private val CardShape = RoundedCornerShape(16.dp)
private val CheckInGreen = Color(0xFF10B981)
private val CheckOutRed = Color(0xFFEF4444)
private val CheckOutRedBg = Color(0xFFFEE2E2)
private val CheckInIconBg = Color(0xFFD1FAE5)
private val MotivationBg = Color(0xFFECFDF5)
private val MotivationIconBg = Color(0xFFD1FAE5)

@Composable
fun AttendanceClockCard(
    currentTime: String,
    currentDate: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = FmcgSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Box(Modifier.fillMaxWidth().padding(20.dp)) {
            AttendanceClockIllustration(
                modifier = Modifier.align(Alignment.CenterEnd),
            )
            Column(Modifier.fillMaxWidth(0.72f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = FmcgPrimaryLight,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        "Current time",
                        style = MaterialTheme.typography.labelMedium,
                        color = FmcgOnSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    currentTime.ifEmpty { "--:--:--" },
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 36.sp,
                        lineHeight = 40.sp,
                    ),
                    fontWeight = FontWeight.Bold,
                    color = FmcgPrimary,
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        Icons.Outlined.CalendarMonth,
                        contentDescription = null,
                        tint = FmcgOnSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        currentDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = FmcgOnSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun AttendanceClockIllustration(modifier: Modifier = Modifier) {
    Box(modifier.size(88.dp), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(FmcgPrimaryContainer.copy(alpha = 0.7f)),
        )
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(FmcgPrimaryLight.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Outlined.Schedule,
                contentDescription = null,
                tint = FmcgPrimaryLight,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}

@Composable
fun AttendanceStatusCard(
    checkInTime: String,
    checkOutTime: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = FmcgSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            AttendanceStatusRow(
                title = "Check in",
                subtitle = "Mark your start time",
                value = checkInTime,
                icon = Icons.Outlined.Login,
                iconBackground = CheckInIconBg,
                iconTint = CheckInGreen,
            )
            HorizontalDivider(color = FmcgOutline.copy(alpha = 0.6f))
            AttendanceStatusRow(
                title = "Check out",
                subtitle = "Mark your end time",
                value = checkOutTime,
                icon = Icons.Outlined.Logout,
                iconBackground = CheckOutRedBg,
                iconTint = CheckOutRed,
            )
        }
    }
}

@Composable
private fun AttendanceStatusRow(
    title: String,
    subtitle: String,
    value: String,
    icon: ImageVector,
    iconBackground: Color,
    iconTint: Color,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBackground),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
            }
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = FmcgPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = FmcgOnSurfaceVariant)
            }
        }
        Spacer(Modifier.width(8.dp))
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = FmcgSurfaceMuted,
        ) {
            Text(
                value,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (value == "—") FmcgOnSurfaceVariant else FmcgPrimary,
            )
        }
    }
}

@Composable
fun AttendanceActionButtons(
    canCheckIn: Boolean,
    canCheckOut: Boolean,
    isProcessing: Boolean,
    onCheckIn: () -> Unit,
    onCheckOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AttendanceActionButton(
            modifier = Modifier.weight(1f),
            title = "Check in",
            subtitle = "Start your work",
            icon = Icons.Outlined.Login,
            containerColor = CheckInGreen,
            contentColor = Color.White,
            enabled = canCheckIn && !isProcessing,
            loading = isProcessing && canCheckIn,
            onClick = onCheckIn,
        )
        AttendanceActionButton(
            modifier = Modifier.weight(1f),
            title = "Check out",
            subtitle = "End your work",
            icon = Icons.Outlined.Logout,
            containerColor = if (canCheckOut) CheckOutRed else FmcgSurfaceCard,
            contentColor = if (canCheckOut) Color.White else FmcgOnSurfaceVariant.copy(alpha = 0.7f),
            enabled = canCheckOut && !isProcessing,
            loading = isProcessing && canCheckOut,
            onClick = onCheckOut,
        )
    }
}

@Composable
private fun AttendanceActionButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    enabled: Boolean,
    loading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(76.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = FmcgSurfaceCard,
            disabledContentColor = FmcgOnSurfaceVariant.copy(alpha = 0.55f),
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = contentColor,
                strokeWidth = 2.dp,
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp))
                Column(horizontalAlignment = Alignment.Start) {
                    Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = contentColor.copy(alpha = 0.9f))
                }
            }
        }
    }
}

@Composable
fun AttendanceMotivationCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = MotivationBg),
        elevation = CardDefaults.cardElevation(0.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MotivationIconBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Outlined.EventAvailable,
                    contentDescription = null,
                    tint = CheckInGreen,
                    modifier = Modifier.size(24.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Stay consistent!",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = FmcgPrimary,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Regular attendance helps you build a great work record.",
                    style = MaterialTheme.typography.bodySmall,
                    color = FmcgOnSurfaceVariant,
                )
            }
            Icon(
                Icons.Outlined.TrendingUp,
                contentDescription = null,
                tint = CheckInGreen.copy(alpha = 0.55f),
                modifier = Modifier.size(36.dp),
            )
        }
    }
}
