package com.bwi.fmcgmob.presentation.notifications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bwi.fmcgmob.presentation.components.AppCard
import com.bwi.fmcgmob.presentation.components.AppSpacing
import com.bwi.fmcgmob.presentation.components.EmptyState
import com.bwi.fmcgmob.presentation.components.ErrorBanner
import com.bwi.fmcgmob.presentation.components.LoadingBox
import com.bwi.fmcgmob.presentation.components.ScreenBackground
import com.bwi.fmcgmob.ui.theme.FmcgSecondary

@Composable
fun NotificationsScreen(state: NotificationsUiState, onIntent: (NotificationsIntent) -> Unit) {
    ScreenBackground {
        when {
            state.isLoading -> LoadingBox()
            state.error != null -> ErrorBanner(state.error, Modifier.padding(AppSpacing.screenHorizontal))
            else -> Column(Modifier.fillMaxSize()) {
                OutlinedButton(
                    onClick = { onIntent(NotificationsIntent.MarkAllRead) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.screenVertical),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text("Mark all as read")
                }
                if (state.items.isEmpty()) {
                    EmptyState(
                        title = "All caught up",
                        subtitle = "You have no notifications right now",
                        icon = Icons.Outlined.Notifications,
                    )
                } else {
                    LazyColumn(contentPadding = PaddingValues(bottom = AppSpacing.bottomNavClearance)) {
                        items(state.items, key = { it.id }) { item ->
                            AppCard(
                                modifier = Modifier.padding(
                                    horizontal = AppSpacing.screenHorizontal,
                                    vertical = 5.dp,
                                ),
                            ) {
                                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Icon(
                                        Icons.Outlined.Notifications,
                                        contentDescription = null,
                                        tint = if (item.isRead) MaterialTheme.colorScheme.onSurfaceVariant else FmcgSecondary,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    Column(Modifier.weight(1f)) {
                                        Text(item.title, style = MaterialTheme.typography.titleSmall)
                                        Spacer(Modifier.height(4.dp))
                                        Text(item.body, style = MaterialTheme.typography.bodyMedium)
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            item.createdAt,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    if (!item.isRead) {
                                        Spacer(
                                            Modifier
                                                .size(8.dp)
                                                .padding(top = 6.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
