package com.bwi.fmcgmob.presentation.attendance

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.bwi.fmcgmob.presentation.components.AppSpacing
import com.bwi.fmcgmob.presentation.components.ErrorBanner
import com.bwi.fmcgmob.presentation.components.ScreenBackground
import com.bwi.fmcgmob.presentation.location.LocationHelper
import com.bwi.fmcgmob.ui.theme.FmcgSuccess
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AttendanceScreen(state: AttendanceUiState, onIntent: (AttendanceIntent) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            scope.launch { fetchLocationAndCheckIn(context, onIntent) }
        } else {
            onIntent(AttendanceIntent.CheckIn(lat = null, lng = null))
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            onIntent(AttendanceIntent.Tick)
            delay(1000)
        }
    }

    val checkInDisplay = formatAttendanceTime(state.attendance?.checkInTime)
    val checkOutDisplay = formatAttendanceTime(state.attendance?.checkOutTime)
    val hasCheckedIn = state.attendance?.checkInTime != null
    val hasCheckedOut = state.attendance?.checkOutTime != null
    val busy = state.isProcessing || state.isFetchingLocation

    ScreenBackground {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = AppSpacing.screenHorizontal,
                    vertical = AppSpacing.screenVertical,
                ),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
        ) {
            AttendanceClockCard(
                currentTime = state.currentTime,
                currentDate = state.currentDate,
            )
            AttendanceStatusCard(
                checkInTime = checkInDisplay,
                checkOutTime = checkOutDisplay,
            )
            Text(
                "Check-in records your current GPS location.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AttendanceActionButtons(
                canCheckIn = !hasCheckedIn,
                canCheckOut = hasCheckedIn && !hasCheckedOut,
                isProcessing = busy,
                onCheckIn = {
                    if (LocationHelper.hasPermission(context)) {
                        scope.launch { fetchLocationAndCheckIn(context, onIntent) }
                    } else {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                            ),
                        )
                    }
                },
                onCheckOut = { onIntent(AttendanceIntent.CheckOut) },
            )
            AttendanceMotivationCard()
            state.message?.let {
                Text(it, color = FmcgSuccess, style = MaterialTheme.typography.bodyMedium)
            }
            state.error?.let { ErrorBanner(it) }
            Spacer(Modifier.height(AppSpacing.bottomNavClearance))
        }
    }
}

private suspend fun fetchLocationAndCheckIn(
    context: android.content.Context,
    onIntent: (AttendanceIntent) -> Unit,
) {
    onIntent(AttendanceIntent.LocationFetchStarted)
    val location = LocationHelper.getCurrentLocation(context)
    onIntent(
        AttendanceIntent.CheckIn(
            lat = location?.latitude,
            lng = location?.longitude,
        ),
    )
}

private fun formatAttendanceTime(raw: String?): String {
    if (raw.isNullOrBlank()) return "—"
    val timePart = raw.takeLast(8).takeIf { it.contains(':') } ?: raw
    return timePart.take(8)
}
