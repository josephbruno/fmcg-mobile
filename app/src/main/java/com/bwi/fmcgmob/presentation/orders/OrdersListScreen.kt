package com.bwi.fmcgmob.presentation.orders

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import com.bwi.fmcgmob.domain.model.SalesOrder
import com.bwi.fmcgmob.presentation.components.AppCard
import com.bwi.fmcgmob.presentation.components.AppSpacing
import com.bwi.fmcgmob.presentation.components.EmptyState
import com.bwi.fmcgmob.presentation.components.ErrorBanner
import com.bwi.fmcgmob.presentation.components.LoadingBox
import com.bwi.fmcgmob.presentation.components.ScreenBackground
import com.bwi.fmcgmob.presentation.components.formatInr
import com.bwi.fmcgmob.ui.theme.FmcgSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersListScreen(
    state: OrdersListUiState,
    onIntent: (OrdersListIntent) -> Unit,
    onPlaceOrder: () -> Unit,
    onOpenOrder: (Long) -> Unit,
) {
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onPlaceOrder, containerColor = FmcgSecondary) {
                androidx.compose.material3.Icon(Icons.Default.Add, contentDescription = "Place order")
            }
        },
    ) { padding ->
        ScreenBackground(Modifier.padding(padding)) {
            when {
                state.isLoading && state.orders.isEmpty() -> LoadingBox()
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = AppSpacing.screenVertical),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
                    ) {
                        item {
                            FilterRow(state, onIntent, Modifier.padding(horizontal = AppSpacing.screenHorizontal))
                        }
                        state.error?.let { error ->
                            item { ErrorBanner(error, Modifier.padding(horizontal = AppSpacing.screenHorizontal)) }
                        }
                        if (!state.isLoading && state.orders.isEmpty()) {
                            item {
                                EmptyState(
                                    title = "No orders yet",
                                    subtitle = "Book your first order for a retailer on today's beat",
                                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                                    icon = Icons.Outlined.ShoppingCart,
                                )
                            }
                        } else {
                            items(state.orders, key = { it.id }) { order ->
                                OrderRow(order, onOpenOrder, Modifier.padding(horizontal = AppSpacing.screenHorizontal))
                            }
                            if (state.lastPage > 1) {
                                item {
                                    Row(
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = AppSpacing.screenHorizontal),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        TextButton(
                                            onClick = { onIntent(OrdersListIntent.PageChanged(state.currentPage - 1)) },
                                            enabled = state.currentPage > 1,
                                        ) { Text("Previous") }
                                        Text("Page ${state.currentPage}/${state.lastPage}")
                                        TextButton(
                                            onClick = { onIntent(OrdersListIntent.PageChanged(state.currentPage + 1)) },
                                            enabled = state.currentPage < state.lastPage,
                                        ) { Text("Next") }
                                    }
                                }
                            }
                        }
                        item { Spacer(Modifier.height(72.dp)) }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterRow(state: OrdersListUiState, onIntent: (OrdersListIntent) -> Unit, modifier: Modifier = Modifier) {
    AppCard(modifier) {
        OutlinedTextField(
            value = state.filterDate,
            onValueChange = { onIntent(OrdersListIntent.DateChanged(it)) },
            label = { Text("Date (YYYY-MM-DD)") },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        StatusDropdown(
            label = "Order status",
            value = state.filterOrderStatus,
            options = listOf("" to "All", "pending" to "Pending", "confirmed" to "Confirmed", "dispatched" to "Dispatched", "delivered" to "Delivered"),
            onSelected = { onIntent(OrdersListIntent.OrderStatusChanged(it)) },
        )
        Spacer(Modifier.height(8.dp))
        StatusDropdown(
            label = "Payment status",
            value = state.filterPaymentStatus,
            options = listOf("" to "All", "unpaid" to "Unpaid", "partial" to "Partial", "paid" to "Paid"),
            onSelected = { onIntent(OrdersListIntent.PaymentStatusChanged(it)) },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StatusDropdown(
    label: String,
    value: String,
    options: List<Pair<String, String>>,
    onSelected: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = options.find { it.first == value }?.second ?: "All"
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selectedLabel,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (api, display) ->
                DropdownMenuItem(
                    text = { Text(display) },
                    onClick = {
                        onSelected(api)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun OrderRow(order: SalesOrder, onOpenOrder: (Long) -> Unit, modifier: Modifier = Modifier) {
    AppCard(modifier.clickable { onOpenOrder(order.id) }) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text(order.orderNumber, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(order.retailerName, style = MaterialTheme.typography.bodyMedium)
                Text(order.orderDate.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                Text(formatInr(order.totalAmount), fontWeight = FontWeight.Bold)
                Text(order.orderStatus, style = MaterialTheme.typography.labelSmall)
                if (order.balanceDue > 0) {
                    Text("Due ${formatInr(order.balanceDue)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                }
                Text("${order.deliveredQtyTotal}/${order.orderedQtyTotal} delivered", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
