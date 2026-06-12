package com.bwi.fmcgmob.presentation.visits

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.bwi.fmcgmob.domain.model.VisitStatus
import com.bwi.fmcgmob.presentation.components.AppSpacing
import com.bwi.fmcgmob.presentation.components.EmptyState
import com.bwi.fmcgmob.presentation.components.ErrorBanner
import com.bwi.fmcgmob.presentation.components.LoadingBox
import com.bwi.fmcgmob.presentation.components.RetailerListItem
import com.bwi.fmcgmob.presentation.components.ScreenBackground
import com.bwi.fmcgmob.presentation.components.SectionHeader
import com.bwi.fmcgmob.presentation.location.LocationHelper
import com.bwi.fmcgmob.ui.theme.FmcgSecondary
import com.bwi.fmcgmob.ui.theme.FmcgSuccess
import kotlinx.coroutines.launch

@Composable
fun VisitsScreen(state: VisitsUiState, onIntent: (VisitsIntent) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            scope.launch { fetchLocationAndSubmit(context, onIntent) }
        } else if (state.visitStatus == VisitStatus.VISITED) {
            onIntent(VisitsIntent.SubmitVisit(lat = null, lng = null))
        } else {
            onIntent(VisitsIntent.SubmitVisit(lat = null, lng = null))
        }
    }

    ScreenBackground {
        when {
            state.isLoading -> LoadingBox()
            else -> {
                LazyColumn(contentPadding = PaddingValues(vertical = AppSpacing.screenVertical)) {
                    item { SectionHeader(title = "Today's route") }
                    state.error?.let { err ->
                        item {
                            ErrorBanner(err, Modifier.padding(horizontal = AppSpacing.screenHorizontal))
                        }
                    }
                    if (state.retailers.isEmpty()) {
                        item {
                            EmptyState(
                                title = "Empty beat",
                                subtitle = "No retailers in today's beat plan",
                                icon = Icons.Outlined.Map,
                            )
                        }
                    } else {
                        itemsIndexed(state.retailers, key = { _, r -> r.id }) { index, retailer ->
                            RetailerListItem(
                                sequence = index + 1,
                                name = retailer.name,
                                phone = retailer.phone,
                                visitStatus = retailer.visitStatus,
                                trailing = {
                                    if (retailer.visitStatus == VisitStatus.PENDING) {
                                        Button(
                                            onClick = { onIntent(VisitsIntent.OpenVisit(retailer)) },
                                            colors = ButtonDefaults.buttonColors(containerColor = FmcgSecondary),
                                            shape = MaterialTheme.shapes.small,
                                        ) {
                                            Text("Mark visit")
                                        }
                                    }
                                },
                            )
                        }
                    }
                    item { Spacer(Modifier.height(AppSpacing.bottomNavClearance)) }
                }
            }
        }
    }

    if (state.showVisitDialog) {
        AlertDialog(
            onDismissRequest = { onIntent(VisitsIntent.DismissVisit) },
            title = { Text("Visit — ${state.selectedRetailer?.name}") },
            shape = MaterialTheme.shapes.large,
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Status", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = state.visitStatus == VisitStatus.VISITED,
                            onClick = { onIntent(VisitsIntent.StatusChanged(VisitStatus.VISITED)) },
                            label = { Text("Visited") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FmcgSuccess.copy(alpha = 0.15f),
                            ),
                        )
                        FilterChip(
                            selected = state.visitStatus == VisitStatus.MISSED,
                            onClick = { onIntent(VisitsIntent.StatusChanged(VisitStatus.MISSED)) },
                            label = { Text("Missed") },
                        )
                    }
                    if (state.visitStatus == VisitStatus.VISITED) {
                        Text(
                            "Your current GPS coordinates will be saved to this retailer's location.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    OutlinedTextField(
                        value = state.visitNotes,
                        onValueChange = { onIntent(VisitsIntent.NotesChanged(it)) },
                        label = { Text("Notes (optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                    )
                }
            },
            confirmButton = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (state.isFetchingLocation) {
                        CircularProgressIndicator(modifier = Modifier.height(20.dp))
                    }
                    Button(
                        onClick = {
                            if (state.visitStatus == VisitStatus.MISSED) {
                                onIntent(VisitsIntent.SubmitVisit(lat = null, lng = null))
                                return@Button
                            }
                            if (LocationHelper.hasPermission(context)) {
                                scope.launch { fetchLocationAndSubmit(context, onIntent) }
                            } else {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION,
                                    ),
                                )
                            }
                        },
                        enabled = !state.isSaving && !state.isFetchingLocation,
                        colors = ButtonDefaults.buttonColors(containerColor = FmcgSecondary),
                    ) {
                        Text(
                            when {
                                state.isFetchingLocation -> "Getting GPS…"
                                state.isSaving -> "Saving…"
                                else -> "Submit"
                            },
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { onIntent(VisitsIntent.DismissVisit) }) { Text("Cancel") }
            },
        )
    }
}

private suspend fun fetchLocationAndSubmit(
    context: android.content.Context,
    onIntent: (VisitsIntent) -> Unit,
) {
    onIntent(VisitsIntent.LocationFetchStarted)
    if (!LocationHelper.hasPermission(context)) {
        onIntent(VisitsIntent.SubmitVisit(lat = null, lng = null))
        return
    }
    val location = LocationHelper.getCurrentLocation(context)
    onIntent(
        VisitsIntent.SubmitVisit(
            lat = location?.latitude,
            lng = location?.longitude,
        ),
    )
}
