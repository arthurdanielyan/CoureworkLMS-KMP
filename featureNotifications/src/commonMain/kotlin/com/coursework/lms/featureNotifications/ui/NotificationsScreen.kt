package com.coursework.lms.featureNotifications.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.coursework.lms.core.paging.PagingLoadState
import com.coursework.lms.core.paging.pagedItems
import com.coursework.lms.core.presentation.LoadingStatePresenter
import com.coursework.lms.core.presentation.paging.pagingAppendSlot
import com.coursework.lms.core.presentation.paging.toDataLoadingState
import com.coursework.lms.core.ui.PullToRefresh
import com.coursework.lms.core.ui.SpacerHeight
import com.coursework.lms.core.ui.SpacerWidth
import com.coursework.lms.core.ui.TextButton
import com.coursework.lms.core.ui.contrastClickable
import com.coursework.lms.core.ui.topBar.TopBarBackButton
import com.coursework.lms.featureNotifications.api.NotificationItemViewState
import com.coursework.lms.featureNotifications.api.NotificationsComponent
import com.coursework.lms.featureNotifications.api.NotificationsUiCallbacks
import lms.featurenotifications.generated.resources.mark_all_read
import lms.featurenotifications.generated.resources.no_notifications
import lms.featurenotifications.generated.resources.notifications
import org.jetbrains.compose.resources.stringResource
import lms.featurenotifications.generated.resources.Res.string as Strings

@Composable
fun NotificationsScreen(
    component: NotificationsComponent,
) {
    val state by component.uiState.collectAsState()
    val callbacks = component.uiCallbacks
    val pager = component.notificationsPager

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TopBarBackButton(onClick = callbacks::onBackClick)
            SpacerWidth(12.dp)
            Text(
                text = stringResource(Strings.notifications),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.weight(1f))
            TextButton(
                text = stringResource(Strings.mark_all_read),
                onClick = callbacks::onMarkAllReadClick,
            )
        }
        LoadingStatePresenter(
            modifier = Modifier.fillMaxSize(),
            dataLoadingState = pager.initialLoadState.toDataLoadingState(),
            onRefresh = callbacks::onRefresh,
        ) {
            PullToRefresh(
                modifier = Modifier.fillMaxSize(),
                isRefreshing = state.isRefreshing,
                onRefresh = callbacks::onPullToRefresh,
            ) {
                if (pager.initialLoadState == PagingLoadState.Success && pager.viewStates.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                    ) {
                        Text(
                            text = stringResource(Strings.no_notifications),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = WindowInsets.navigationBars.asPaddingValues(),
                    ) {
                        pagedItems(pager = pager, key = { it.id }) { notification ->
                            NotificationItem(
                                notification = notification,
                                onClick = { callbacks.onNotificationClick(notification) },
                            )
                        }
                        pagingAppendSlot(pager)
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationItem(
    notification: NotificationItemViewState,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .contrastClickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .padding(top = 8.dp)
                .size(8.dp)
                .background(
                    color = if (notification.isUnread) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.background,
                    shape = CircleShape,
                ),
        )
        SpacerWidth(12.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = notification.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (notification.isUnread) FontWeight.Bold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface,
            )
            SpacerHeight(4.dp)
            Text(
                text = notification.message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SpacerHeight(4.dp)
            Text(
                text = notification.time,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
