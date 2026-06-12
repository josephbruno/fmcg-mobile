package com.bwi.fmcgmob.presentation.dashboard

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.bwi.fmcgmob.presentation.components.AppSpacing
import com.bwi.fmcgmob.presentation.components.ErrorBanner
import com.bwi.fmcgmob.presentation.components.LoadingBox
import com.bwi.fmcgmob.presentation.components.RetailerListItem
import com.bwi.fmcgmob.presentation.components.formatInr
import com.bwi.fmcgmob.presentation.location.LocationHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun DashboardScreen(
    state: DashboardUiState,
    onIntent: (DashboardIntent) -> Unit,
    onNavigateToVisits: () -> Unit = {},
) {
    val context = LocalContext.current
    var permissionGranted by remember { mutableStateOf(LocationHelper.hasPermission(context)) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { permissions ->
        permissionGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        onIntent(DashboardIntent.PermissionChanged(permissionGranted))
    }

    LaunchedEffect(Unit) {
        onIntent(DashboardIntent.PermissionChanged(permissionGranted))
        if (!permissionGranted) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                ),
            )
        }
    }

    LaunchedEffect(permissionGranted) {
        if (!permissionGranted) return@LaunchedEffect
        while (isActive) {
            onIntent(DashboardIntent.LocationFetchStarted)
            val location = LocationHelper.getCurrentLocation(context)
            if (location != null) {
                onIntent(
                    DashboardIntent.LocationUpdated(
                        latitude = location.latitude,
                        longitude = location.longitude,
                        accuracyMeters = location.accuracyMeters,
                    ),
                )
            } else {
                onIntent(
                    DashboardIntent.LocationUpdated(
                        latitude = null,
                        longitude = null,
                        accuracyMeters = null,
                        error = "Could not get GPS location",
                    ),
                )
            }
            delay(5_000)
        }
    }

    when {
        state.isLoading -> LoadingBox()
        state.error != null -> ErrorBanner(
            state.error,
            Modifier.padding(AppSpacing.screenHorizontal),
        )
        else -> {
            val report = state.report
            DashboardContentSheet {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = 20.dp,
                        bottom = AppSpacing.bottomNavClearance,
                    ),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
                ) {
                    item {
                        DashboardLocationCard(
                            permissionGranted = state.locationPermissionGranted,
                            latitude = state.latitude,
                            longitude = state.longitude,
                            accuracyMeters = state.locationAccuracyMeters,
                            updatedAt = state.locationUpdatedAt,
                            isFetching = state.isFetchingLocation,
                            error = state.locationError,
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                    item {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = AppSpacing.screenHorizontal),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
                        ) {
                            DashboardVisitsCard(
                                completed = report?.visitsCompleted ?: 0,
                                total = report?.visitsTotal ?: 0,
                                modifier = Modifier.weight(1f),
                            )
                            DashboardOrdersCard(
                                orders = report?.ordersPlaced ?: 0,
                                valueText = formatInr(report?.ordersValue ?: 0.0),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    item {
                        DashboardCollectionsCard(
                            amountText = formatInr(report?.paymentsCollected ?: 0.0),
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        )
                    }
                    item {
                        DashboardBeatPlanHeader(onViewCalendar = onNavigateToVisits)
                    }
                    if (state.todayRetailers.isEmpty()) {
                        item {
                            DashboardBeatPlanEmptyCard(onExploreRetailers = onNavigateToVisits)
                        }
                    } else {
                        itemsIndexed(
                            items = state.todayRetailers.take(8),
                            key = { _, r -> r.id },
                        ) { index, retailer ->
                            RetailerListItem(
                                sequence = index + 1,
                                name = retailer.name,
                                phone = retailer.phone,
                                visitStatus = retailer.visitStatus,
                            )
                        }
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                }
            }
        }
    }
}
