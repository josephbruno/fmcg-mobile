package com.bwi.fmcgmob.presentation.retailers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Store
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bwi.fmcgmob.presentation.components.AppCard
import com.bwi.fmcgmob.presentation.components.AppSpacing
import com.bwi.fmcgmob.presentation.components.EmptyState
import com.bwi.fmcgmob.presentation.components.ErrorBanner
import com.bwi.fmcgmob.presentation.components.LoadingBox
import com.bwi.fmcgmob.presentation.components.PrimaryButton
import com.bwi.fmcgmob.presentation.components.ScreenBackground
import com.bwi.fmcgmob.presentation.components.SuccessBanner

@Composable
fun RetailersScreen(state: RetailersUiState, onIntent: (RetailersIntent) -> Unit) {
    ScreenBackground {
        when {
            state.isLoading && state.retailers.isEmpty() -> LoadingBox()
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = AppSpacing.screenVertical),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
                ) {
                    item {
                        AppCard(Modifier.padding(horizontal = AppSpacing.screenHorizontal)) {
                            Text("My Retailers", style = MaterialTheme.typography.titleLarge)
                            Text("Retailers assigned to you for visits and orders", style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(12.dp))
                            PrimaryButton(text = "Add Retailer", onClick = { onIntent(RetailersIntent.OpenDialog) })
                        }
                    }
                    if (state.success) {
                        item { SuccessBanner("Retailer added", Modifier.padding(horizontal = AppSpacing.screenHorizontal)) }
                    }
                    state.error?.let { err ->
                        item { ErrorBanner(err, Modifier.padding(horizontal = AppSpacing.screenHorizontal)) }
                    }
                    if (!state.isLoading && state.retailers.isEmpty()) {
                        item {
                            EmptyState(
                                title = "No retailers yet",
                                subtitle = "Add retailers to your territory",
                                modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                icon = Icons.Outlined.Store,
                            )
                        }
                    } else {
                        items(state.retailers, key = { it.id }) { retailer ->
                            AppCard(Modifier.padding(horizontal = AppSpacing.screenHorizontal)) {
                                Text(retailer.name, fontWeight = FontWeight.Bold)
                                retailer.email?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                                Text(retailer.phone.orEmpty().ifEmpty { "—" }, style = MaterialTheme.typography.bodySmall)
                                Text(retailer.address.orEmpty().ifEmpty { "—" }, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.showDialog) {
        AlertDialog(
            onDismissRequest = { onIntent(RetailersIntent.CloseDialog) },
            title = { Text("Add Retailer") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(state.name, { onIntent(RetailersIntent.NameChanged(it)) }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(state.email, { onIntent(RetailersIntent.EmailChanged(it)) }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(state.phone, { onIntent(RetailersIntent.PhoneChanged(it)) }, label = { Text("Phone") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(state.address, { onIntent(RetailersIntent.AddressChanged(it)) }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(state.password, { onIntent(RetailersIntent.PasswordChanged(it)) }, label = { Text("Password (optional)") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                PrimaryButton(
                    text = if (state.isSaving) "Creating…" else "Create",
                    onClick = { onIntent(RetailersIntent.Submit) },
                    enabled = !state.isSaving,
                )
            },
            dismissButton = {
                TextButton(onClick = { onIntent(RetailersIntent.CloseDialog) }) { Text("Cancel") }
            },
        )
    }
}
