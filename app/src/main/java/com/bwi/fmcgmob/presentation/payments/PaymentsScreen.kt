package com.bwi.fmcgmob.presentation.payments

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bwi.fmcgmob.domain.model.PaymentMethod
import com.bwi.fmcgmob.domain.model.SalesOrder
import com.bwi.fmcgmob.presentation.components.AppCard
import com.bwi.fmcgmob.presentation.components.AppSpacing
import com.bwi.fmcgmob.presentation.components.ErrorBanner
import com.bwi.fmcgmob.presentation.components.LoadingBox
import com.bwi.fmcgmob.presentation.components.PrimaryButton
import com.bwi.fmcgmob.presentation.components.ScreenBackground
import com.bwi.fmcgmob.presentation.components.SuccessBanner
import com.bwi.fmcgmob.presentation.components.formatInr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentsScreen(state: PaymentsUiState, onIntent: (PaymentsIntent) -> Unit) {
    ScreenBackground {
        when {
            state.isLoadingBeat -> LoadingBox()
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = AppSpacing.screenVertical),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
                ) {
                    item {
                        AppCard(Modifier.padding(horizontal = AppSpacing.screenHorizontal)) {
                            Text("Collect Payment", style = MaterialTheme.typography.titleLarge)
                            Text("Select retailer from today's beat, then collect against pending orders", style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(12.dp))
                            var expanded by remember { mutableStateOf(false) }
                            val selected = state.retailers.find { it.id == state.selectedRetailerId }
                            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                                OutlinedTextField(
                                    value = selected?.name ?: "Select retailer",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Retailer") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                                )
                                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    state.retailers.forEach { retailer ->
                                        DropdownMenuItem(
                                            text = { Text(retailer.name) },
                                            onClick = {
                                                onIntent(PaymentsIntent.RetailerSelected(retailer.id))
                                                expanded = false
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (state.success) {
                        item { SuccessBanner("Payment recorded successfully!", Modifier.padding(horizontal = AppSpacing.screenHorizontal)) }
                    }
                    state.error?.let { err ->
                        item { ErrorBanner(err, Modifier.padding(horizontal = AppSpacing.screenHorizontal)) }
                    }
                    if (state.selectedRetailerId != null) {
                        item { Text("Pending Orders", modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal), fontWeight = FontWeight.Bold) }
                        if (state.isLoadingOrders) {
                            item { LoadingBox() }
                        } else if (state.pendingOrders.isEmpty()) {
                            item {
                                Text(
                                    "No pending payments for this retailer",
                                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        } else {
                            items(state.pendingOrders, key = { it.id }) { order ->
                                PendingOrderRow(
                                    order = order,
                                    selected = state.selectedOrderId == order.id,
                                    onSelect = { onIntent(PaymentsIntent.OrderSelected(order.id)) },
                                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                )
                            }
                            item {
                                PrimaryButton(
                                    text = "Record payment",
                                    onClick = { onIntent(PaymentsIntent.OpenDialog) },
                                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                    enabled = state.selectedOrderId != null,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.showDialog) {
        AlertDialog(
            onDismissRequest = { onIntent(PaymentsIntent.CloseDialog) },
            title = { Text("Record payment") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = state.amount,
                        onValueChange = { onIntent(PaymentsIntent.AmountChanged(it)) },
                        label = { Text("Amount (₹)") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    var expanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                        OutlinedTextField(
                            value = state.paymentMethod.name.replace('_', ' '),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Payment method") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                        )
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            PaymentMethod.entries.forEach { method ->
                                DropdownMenuItem(
                                    text = { Text(method.name.replace('_', ' ')) },
                                    onClick = {
                                        onIntent(PaymentsIntent.MethodChanged(method))
                                        expanded = false
                                    },
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = state.referenceNumber,
                        onValueChange = { onIntent(PaymentsIntent.ReferenceChanged(it)) },
                        label = { Text("Reference #") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = state.paymentDate,
                        onValueChange = { onIntent(PaymentsIntent.DateChanged(it)) },
                        label = { Text("Date (YYYY-MM-DD)") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                PrimaryButton(
                    text = if (state.isSaving) "Saving…" else "Save payment",
                    onClick = { onIntent(PaymentsIntent.Submit) },
                    enabled = !state.isSaving,
                )
            },
            dismissButton = {
                TextButton(onClick = { onIntent(PaymentsIntent.CloseDialog) }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun PendingOrderRow(
    order: SalesOrder,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier.clickable(onClick = onSelect).then(modifier),
    ) {
        Text(order.orderNumber, fontWeight = FontWeight.Bold)
        Text("Balance due: ${formatInr(order.balanceDue)}", color = MaterialTheme.colorScheme.error)
        Text("${order.orderStatus} · ${order.paymentStatus}")
        if (selected) Text("Selected", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
    }
}
