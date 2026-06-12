package com.bwi.fmcgmob.presentation.orders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bwi.fmcgmob.domain.model.PaymentMethod
import com.bwi.fmcgmob.presentation.components.AppCard
import com.bwi.fmcgmob.presentation.components.AppSpacing
import com.bwi.fmcgmob.presentation.components.ErrorBanner
import com.bwi.fmcgmob.presentation.components.LoadingBox
import com.bwi.fmcgmob.presentation.components.PrimaryButton
import com.bwi.fmcgmob.presentation.components.ScreenBackground
import com.bwi.fmcgmob.presentation.components.SuccessBanner
import com.bwi.fmcgmob.presentation.components.formatInr
import com.bwi.fmcgmob.ui.theme.FmcgPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
    state: OrderDetailUiState,
    onIntent: (OrderDetailIntent) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.order?.orderNumber ?: "Order Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = FmcgPrimary,
                    titleContentColor = androidx.compose.ui.graphics.Color.White,
                    navigationIconContentColor = androidx.compose.ui.graphics.Color.White,
                ),
            )
        },
    ) { padding ->
        ScreenBackground(Modifier.padding(padding)) {
            when {
                state.isLoading -> LoadingBox()
                state.order == null -> ErrorBanner(state.error ?: "Order not found")
                else -> {
                    val order = state.order
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = AppSpacing.screenVertical),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
                    ) {
                        state.successMessage?.let { msg ->
                            item { SuccessBanner(msg, Modifier.padding(horizontal = AppSpacing.screenHorizontal)) }
                        }
                        state.error?.let { err ->
                            item { ErrorBanner(err, Modifier.padding(horizontal = AppSpacing.screenHorizontal)) }
                        }
                        item {
                            AppCard(Modifier.padding(horizontal = AppSpacing.screenHorizontal)) {
                                Text(order.retailerName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Status: ${order.orderStatus} · Payment: ${order.paymentStatus}")
                                Text("Delivery: ${order.deliveryStatus} (${order.deliveredQtyTotal}/${order.orderedQtyTotal})")
                                Text("Total ${formatInr(order.totalAmount)} · Paid ${formatInr(order.paidAmount)} · Due ${formatInr(order.balanceDue)}")
                                Spacer(Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (order.balanceDue > 0) {
                                        PrimaryButton(text = "Record Payment", onClick = { onIntent(OrderDetailIntent.OpenPayment) })
                                    }
                                    if (order.deliveryStatus != "delivered" && order.orderStatus != "cancelled") {
                                        TextButton(onClick = { onIntent(OrderDetailIntent.OpenDelivery) }) {
                                            Text("Mark Delivery")
                                        }
                                    }
                                }
                            }
                        }
                        item { Text("Items", modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal), fontWeight = FontWeight.Bold) }
                        items(order.items, key = { it.id }) { item ->
                            AppCard(Modifier.padding(horizontal = AppSpacing.screenHorizontal)) {
                                Text(item.productName, fontWeight = FontWeight.SemiBold)
                                Text("Ordered ${item.qty} · Delivered ${item.deliveredQty} · ${formatInr(item.lineTotal)}")
                            }
                        }
                        if (order.payments.isNotEmpty()) {
                            item { Text("Payments", modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal), fontWeight = FontWeight.Bold) }
                            items(order.payments, key = { it.id }) { payment ->
                                AppCard(Modifier.padding(horizontal = AppSpacing.screenHorizontal)) {
                                    Text(formatInr(payment.amount), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Text("${payment.paymentMethod.replace('_', ' ')} · ${payment.paymentDate.orEmpty()}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.showPaymentDialog) {
        PaymentDialog(state, onIntent)
    }
    if (state.showDeliveryDialog) {
        DeliveryDialog(state, onIntent)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaymentDialog(state: OrderDetailUiState, onIntent: (OrderDetailIntent) -> Unit) {
    AlertDialog(
        onDismissRequest = { onIntent(OrderDetailIntent.ClosePayment) },
        title = { Text("Record Payment") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = state.paymentAmount,
                    onValueChange = { onIntent(OrderDetailIntent.PaymentAmountChanged(it)) },
                    label = { Text("Amount") },
                    modifier = Modifier.fillMaxWidth(),
                )
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                    OutlinedTextField(
                        value = state.paymentMethod.name.replace('_', ' '),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Method") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        PaymentMethod.entries.forEach { method ->
                            DropdownMenuItem(
                                text = { Text(method.name.replace('_', ' ')) },
                                onClick = {
                                    onIntent(OrderDetailIntent.PaymentMethodChanged(method))
                                    expanded = false
                                },
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = state.paymentReference,
                    onValueChange = { onIntent(OrderDetailIntent.PaymentReferenceChanged(it)) },
                    label = { Text("Reference") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = state.paymentDate,
                    onValueChange = { onIntent(OrderDetailIntent.PaymentDateChanged(it)) },
                    label = { Text("Date") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            PrimaryButton(
                text = if (state.isSaving) "Saving…" else "Save",
                onClick = { onIntent(OrderDetailIntent.SubmitPayment) },
                enabled = !state.isSaving,
            )
        },
        dismissButton = {
            TextButton(onClick = { onIntent(OrderDetailIntent.ClosePayment) }) { Text("Cancel") }
        },
    )
}

@Composable
private fun DeliveryDialog(state: OrderDetailUiState, onIntent: (OrderDetailIntent) -> Unit) {
    AlertDialog(
        onDismissRequest = { onIntent(OrderDetailIntent.CloseDelivery) },
        title = { Text("Mark Delivery") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Enter quantity to deliver now (supports partial delivery)", style = MaterialTheme.typography.bodySmall)
                state.deliveryLines.forEach { line ->
                    val max = line.qty - line.currentDelivered
                    Column {
                        Text(line.productName, fontWeight = FontWeight.SemiBold)
                        Text("Ordered ${line.qty} · Already ${line.currentDelivered}")
                        OutlinedTextField(
                            value = if (line.deliverNow == 0) "" else line.deliverNow.toString(),
                            onValueChange = {
                                val qty = it.toIntOrNull() ?: 0
                                onIntent(OrderDetailIntent.DeliveryQtyChanged(line.orderItemId, qty.coerceIn(0, max)))
                            },
                            label = { Text("Deliver now (max $max)") },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = max > 0,
                        )
                    }
                }
            }
        },
        confirmButton = {
            PrimaryButton(
                text = if (state.isSaving) "Saving…" else "Update",
                onClick = { onIntent(OrderDetailIntent.SubmitDelivery) },
                enabled = !state.isSaving,
            )
        },
        dismissButton = {
            TextButton(onClick = { onIntent(OrderDetailIntent.CloseDelivery) }) { Text("Cancel") }
        },
    )
}
