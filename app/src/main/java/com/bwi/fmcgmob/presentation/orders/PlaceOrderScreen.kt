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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bwi.fmcgmob.presentation.components.AppCard
import com.bwi.fmcgmob.presentation.components.AppSpacing
import com.bwi.fmcgmob.presentation.components.ErrorBanner
import com.bwi.fmcgmob.presentation.components.LoadingBox
import com.bwi.fmcgmob.presentation.components.PrimaryButton
import com.bwi.fmcgmob.presentation.components.ScreenBackground
import com.bwi.fmcgmob.presentation.components.SectionHeader
import com.bwi.fmcgmob.presentation.components.SuccessBanner
import com.bwi.fmcgmob.presentation.components.formatInr
import com.bwi.fmcgmob.ui.theme.FmcgSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceOrderScreen(state: PlaceOrderUiState, onIntent: (PlaceOrderIntent) -> Unit) {
    ScreenBackground {
        if (state.isLoadingBeat) {
            LoadingBox()
            return@ScreenBackground
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = AppSpacing.screenVertical),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
        ) {
            item {
                AppCard(Modifier.padding(horizontal = AppSpacing.screenHorizontal)) {
                    var expanded by remember { mutableStateOf(false) }
                    val selected = state.retailers.find { it.id == state.selectedRetailerId }
                    Text("Retailer", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                        OutlinedTextField(
                            value = selected?.name ?: "Select from today's beat",
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                            shape = MaterialTheme.shapes.small,
                        )
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            state.retailers.forEach { r ->
                                DropdownMenuItem(
                                    text = { Text(r.name) },
                                    onClick = {
                                        onIntent(PlaceOrderIntent.RetailerSelected(r.id))
                                        expanded = false
                                    },
                                )
                            }
                        }
                    }
                }
            }

            if (state.selectedRetailerId != null) {
                item {
                    OutlinedTextField(
                        value = state.search,
                        onValueChange = { onIntent(PlaceOrderIntent.SearchChanged(it)) },
                        label = { Text("Search products") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppSpacing.screenHorizontal),
                        shape = MaterialTheme.shapes.small,
                    )
                }
                if (state.isLoadingProducts) {
                    item { LoadingBox(Modifier.height(140.dp)) }
                } else {
                    items(state.products, key = { it.id }) { product ->
                        AppCard(Modifier.padding(horizontal = AppSpacing.screenHorizontal)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(product.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text(formatInr(product.retailerPrice), color = FmcgSecondary, style = MaterialTheme.typography.bodyMedium)
                                }
                                OutlinedTextField(
                                    value = state.qtyInputs[product.id] ?: "",
                                    onValueChange = { onIntent(PlaceOrderIntent.QtyChanged(product.id, it)) },
                                    modifier = Modifier.width(64.dp),
                                    label = { Text("Qty") },
                                    singleLine = true,
                                )
                                Button(
                                    onClick = { onIntent(PlaceOrderIntent.AddToCart(product)) },
                                    colors = ButtonDefaults.buttonColors(containerColor = FmcgSecondary),
                                    shape = MaterialTheme.shapes.small,
                                ) {
                                    Text("Add")
                                }
                            }
                        }
                    }
                }
                if (state.cart.isNotEmpty()) {
                    item { SectionHeader(title = "Order summary", modifier = Modifier.padding(top = 4.dp)) }
                    items(state.cart, key = { it.productId }) { line ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = AppSpacing.screenHorizontal, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(line.name, style = MaterialTheme.typography.bodyMedium)
                                Text("Qty ${line.qty}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(formatInr(line.lineTotal), fontWeight = FontWeight.SemiBold)
                                TextButton(onClick = { onIntent(PlaceOrderIntent.RemoveFromCart(line.productId)) }) {
                                    Text("Remove")
                                }
                            }
                        }
                    }
                    item {
                        PrimaryButton(
                            text = if (state.isPlacing) "Placing order…" else "Place order",
                            onClick = { onIntent(PlaceOrderIntent.PlaceOrder) },
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            loading = state.isPlacing,
                        )
                    }
                }
            }

            state.error?.let {
                item { ErrorBanner(it, Modifier.padding(horizontal = AppSpacing.screenHorizontal)) }
            }
            state.successOrderNumber?.let { num ->
                item {
                    SuccessBanner(
                        message = "Order placed successfully — $num",
                        modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                        onDismiss = { onIntent(PlaceOrderIntent.DismissSuccess) },
                    )
                }
            }
            item { Spacer(Modifier.height(AppSpacing.bottomNavClearance)) }
        }
    }
}
