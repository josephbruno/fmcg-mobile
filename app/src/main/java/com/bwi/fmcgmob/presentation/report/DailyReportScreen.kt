package com.bwi.fmcgmob.presentation.report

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
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bwi.fmcgmob.presentation.components.AppCard
import com.bwi.fmcgmob.presentation.components.AppSpacing
import com.bwi.fmcgmob.presentation.components.ErrorBanner
import com.bwi.fmcgmob.presentation.components.FmcgAccentSuccess
import com.bwi.fmcgmob.presentation.components.LoadingBox
import com.bwi.fmcgmob.presentation.components.ScreenBackground
import com.bwi.fmcgmob.presentation.components.SectionHeader
import com.bwi.fmcgmob.presentation.components.StatKpiCard
import com.bwi.fmcgmob.presentation.components.VisitStatusChip
import com.bwi.fmcgmob.presentation.components.formatInr
import com.bwi.fmcgmob.presentation.components.FmcgAccentSecondary
import com.bwi.fmcgmob.ui.theme.FmcgPrimary

@Composable
fun DailyReportScreen(state: DailyReportUiState, onIntent: (DailyReportIntent) -> Unit) {
    ScreenBackground {
        when {
            state.isLoading -> LoadingBox()
            state.error != null -> ErrorBanner(state.error, Modifier.padding(AppSpacing.screenHorizontal))
            else -> {
                val report = state.report
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = AppSpacing.screenVertical),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
                ) {
                    item {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = AppSpacing.screenHorizontal),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
                        ) {
                            StatKpiCard(
                                label = "Visits",
                                value = "${report?.visitsCompleted ?: 0}/${report?.visitsTotal ?: 0}",
                                icon = Icons.Outlined.Visibility,
                                accentColor = FmcgAccentSuccess,
                                modifier = Modifier.weight(1f),
                            )
                            StatKpiCard(
                                label = "Orders",
                                value = "${report?.ordersPlaced ?: 0}",
                                icon = Icons.Outlined.ShoppingCart,
                                accentColor = FmcgAccentSecondary,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    item {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = AppSpacing.screenHorizontal),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
                        ) {
                            StatKpiCard(
                                label = "Order value",
                                value = formatInr(report?.ordersValue ?: 0.0),
                                icon = Icons.Outlined.Assignment,
                                accentColor = FmcgPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            StatKpiCard(
                                label = "Collections",
                                value = formatInr(report?.paymentsCollected ?: 0.0),
                                icon = Icons.Outlined.Payments,
                                accentColor = FmcgAccentSuccess,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    if (report?.paymentLog?.isNotEmpty() == true) {
                        item { SectionHeader(title = "Today's collections") }
                        items(report.paymentLog, key = { it.id }) { payment ->
                            AppCard(Modifier.padding(horizontal = AppSpacing.screenHorizontal, vertical = 4.dp)) {
                                Text(formatInr(payment.amount), style = MaterialTheme.typography.titleSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                                Text(
                                    "${payment.retailerName.orEmpty()} · ${payment.orderNumber.orEmpty()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    payment.paymentMethod.replace('_', ' '),
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                    item { SectionHeader(title = "Visit log") }
                    items(report?.visitLog.orEmpty(), key = { it.id }) { entry ->
                        AppCard(Modifier.padding(horizontal = AppSpacing.screenHorizontal, vertical = 4.dp)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(entry.retailerName, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        entry.notes ?: "No notes",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                VisitStatusChip(entry.status)
                            }
                        }
                    }
                    item { Spacer(Modifier.height(AppSpacing.bottomNavClearance)) }
                }
            }
        }
    }
}
