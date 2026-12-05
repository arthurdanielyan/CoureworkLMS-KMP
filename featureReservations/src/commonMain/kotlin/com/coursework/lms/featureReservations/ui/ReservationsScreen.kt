package com.coursework.lms.featureReservations.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.core.paging.PagingLoadState
import com.coursework.lms.core.paging.pagedItems
import com.coursework.lms.core.presentation.LoadingStatePresenter
import com.coursework.lms.core.presentation.paging.pagingAppendSlot
import com.coursework.lms.core.presentation.paging.toDataLoadingState
import com.coursework.lms.core.ui.AsyncImage
import com.coursework.lms.core.ui.PullToRefresh
import com.coursework.lms.core.ui.SpacerHeight
import com.coursework.lms.core.ui.SpacerWidth
import com.coursework.lms.core.ui.TextButton
import com.coursework.lms.core.ui.contrastClickable
import com.coursework.lms.featureReservations.api.ReservationItemViewState
import com.coursework.lms.featureReservations.api.ReservationsComponent
import com.coursework.lms.featureReservations.api.ReservationsDialog
import com.coursework.lms.featureReservations.api.ReservationsTab
import com.coursework.lms.featureReservations.api.ReservationsUiCallbacks
import com.coursework.lms.featureReservations.api.WaitlistItemViewState
import lms.featurereservations.generated.resources.cancel_reservation
import lms.featurereservations.generated.resources.cancel_reservation_question
import lms.featurereservations.generated.resources.keep
import lms.featurereservations.generated.resources.leave_waitlist
import lms.featurereservations.generated.resources.leave_waitlist_question
import lms.featurereservations.generated.resources.no_reservations
import lms.featurereservations.generated.resources.no_waitlist
import lms.featurereservations.generated.resources.reservations
import lms.featurereservations.generated.resources.waitlist
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import lms.featurereservations.generated.resources.Res.string as Strings

@Composable
fun ReservationsScreen(
    component: ReservationsComponent,
) {
    val state by component.uiState.collectAsState()
    val callbacks = component.uiCallbacks

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        PrimaryTabRow(selectedTabIndex = state.selectedTab.ordinal) {
            ReservationsTab.entries.forEach { tab ->
                Tab(
                    selected = state.selectedTab == tab,
                    onClick = { callbacks.onTabSelect(tab) },
                    text = {
                        Text(
                            text = stringResource(
                                when (tab) {
                                    ReservationsTab.Reservations -> Strings.reservations
                                    ReservationsTab.Waitlist -> Strings.waitlist
                                }
                            )
                        )
                    },
                )
            }
        }
        when (state.selectedTab) {
            ReservationsTab.Reservations -> PagedList(
                pager = component.reservationsPager,
                emptyText = Strings.no_reservations,
                key = { it.id },
                onRefresh = callbacks::onRefresh,
                isRefreshing = state.isRefreshing,
                onPullToRefresh = callbacks::onPullToRefresh,
            ) { item ->
                ReservationItem(item = item, callbacks = callbacks)
            }

            ReservationsTab.Waitlist -> PagedList(
                pager = component.waitlistPager,
                emptyText = Strings.no_waitlist,
                key = { it.bookId },
                onRefresh = callbacks::onRefresh,
                isRefreshing = state.isRefreshing,
                onPullToRefresh = callbacks::onPullToRefresh,
            ) { item ->
                WaitlistItem(item = item, callbacks = callbacks)
            }
        }
    }

    state.dialog?.let { dialog ->
        ConfirmDialog(dialog = dialog, callbacks = callbacks)
    }
}

@Composable
private fun <V : Any> PagedList(
    pager: Pager<*, V>,
    emptyText: StringResource,
    key: (V) -> Any,
    onRefresh: () -> Unit,
    isRefreshing: Boolean,
    onPullToRefresh: () -> Unit,
    itemContent: @Composable (V) -> Unit,
) {
    LoadingStatePresenter(
        modifier = Modifier.fillMaxSize(),
        dataLoadingState = pager.initialLoadState.toDataLoadingState(),
        onRefresh = onRefresh,
    ) {
        PullToRefresh(
            modifier = Modifier.fillMaxSize(),
            isRefreshing = isRefreshing,
            onRefresh = onPullToRefresh,
        ) {
            if (pager.initialLoadState == PagingLoadState.Success && pager.viewStates.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                ) {
                    Text(
                        text = stringResource(emptyText),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp),
                ) {
                    pagedItems(pager = pager, key = key) { item ->
                        itemContent(item)
                    }
                    pagingAppendSlot(pager)
                }
            }
        }
    }
}

@Composable
private fun ReservationItem(
    item: ReservationItemViewState,
    callbacks: ReservationsUiCallbacks,
) {
    BookRow(
        title = item.title,
        coverImageUrl = item.coverImageUrl,
        onClick = { callbacks.onBookClick(item.bookId, item.title) },
    ) {
        Text(
            text = item.status.get(),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        item.detail?.let { detail ->
            SpacerHeight(2.dp)
            Text(
                text = detail.get(),
                style = MaterialTheme.typography.bodyMedium,
                color = if (item.isWarning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (item.canCancel) {
            TextButton(
                text = stringResource(Strings.cancel_reservation),
                onClick = { callbacks.onCancelReservationClick(item.id) },
            )
        }
    }
}

@Composable
private fun WaitlistItem(
    item: WaitlistItemViewState,
    callbacks: ReservationsUiCallbacks,
) {
    BookRow(
        title = item.title,
        coverImageUrl = item.coverImageUrl,
        onClick = { callbacks.onBookClick(item.bookId, item.title) },
    ) {
        item.detail?.let { detail ->
            Text(
                text = detail.get(),
                style = MaterialTheme.typography.bodyMedium,
                color = if (item.isOffer) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        TextButton(
            text = stringResource(Strings.leave_waitlist),
            onClick = { callbacks.onLeaveWaitlistClick(item.bookId) },
        )
    }
}

@Composable
private fun BookRow(
    title: String,
    coverImageUrl: String?,
    onClick: () -> Unit,
    details: @Composable () -> Unit,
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
                .size(width = 56.dp, height = 80.dp)
                .clip(MaterialTheme.shapes.small)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            if (coverImageUrl != null) {
                AsyncImage(
                    model = coverImageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
        }
        SpacerWidth(12.dp)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Top,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            SpacerHeight(4.dp)
            details()
        }
    }
}

@Composable
private fun ConfirmDialog(
    dialog: ReservationsDialog,
    callbacks: ReservationsUiCallbacks,
) {
    val (question, action) = when (dialog) {
        is ReservationsDialog.ConfirmCancel -> Strings.cancel_reservation_question to Strings.cancel_reservation
        is ReservationsDialog.ConfirmLeave -> Strings.leave_waitlist_question to Strings.leave_waitlist
    }
    AlertDialog(
        onDismissRequest = callbacks::onDismissDialog,
        text = { Text(text = stringResource(question)) },
        confirmButton = {
            TextButton(text = stringResource(action), onClick = callbacks::onConfirmDialog)
        },
        dismissButton = {
            TextButton(text = stringResource(Strings.keep), onClick = callbacks::onDismissDialog)
        },
    )
}
