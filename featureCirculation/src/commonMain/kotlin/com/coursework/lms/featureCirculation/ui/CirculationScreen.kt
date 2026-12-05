package com.coursework.lms.featureCirculation.ui

import androidx.compose.foundation.background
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
import androidx.compose.material3.MaterialTheme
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
import com.coursework.lms.core.paging.PagingLoadState
import com.coursework.lms.core.paging.pagedItems
import com.coursework.lms.core.presentation.LoadingStatePresenter
import com.coursework.lms.core.presentation.filters.FilterChipRow
import com.coursework.lms.core.presentation.filters.FilterViewState
import com.coursework.lms.core.presentation.paging.pagingAppendSlot
import com.coursework.lms.core.presentation.paging.toDataLoadingState
import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.toComposeList
import com.coursework.lms.core.ui.AsyncImage
import com.coursework.lms.core.ui.PrimaryButton
import com.coursework.lms.core.ui.PullToRefresh
import com.coursework.lms.core.ui.SpacerHeight
import com.coursework.lms.core.ui.SpacerWidth
import com.coursework.lms.core.ui.contrastClickable
import com.coursework.lms.featureCirculation.api.CirculationComponent
import com.coursework.lms.featureCirculation.api.CirculationFilter
import com.coursework.lms.featureCirculation.api.CirculationItemAction
import com.coursework.lms.featureCirculation.api.CirculationItemViewState
import com.coursework.lms.featureCirculation.api.CirculationUiCallbacks
import lms.featurecirculation.generated.resources.all
import lms.featurecirculation.generated.resources.borrowed
import lms.featurecirculation.generated.resources.hand_over
import lms.featurecirculation.generated.resources.mark_returned
import lms.featurecirculation.generated.resources.no_reservations
import lms.featurecirculation.generated.resources.overdue
import lms.featurecirculation.generated.resources.reserved
import org.jetbrains.compose.resources.stringResource
import lms.featurecirculation.generated.resources.Res.string as Strings

@Composable
fun CirculationScreen(
    component: CirculationComponent,
) {
    val state by component.uiState.collectAsState()
    val callbacks = component.uiCallbacks
    val pager = component.reservationsPager

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val filters = CirculationFilter.entries.map { filter ->
            FilterViewState(
                id = filter.ordinal,
                displayName = StringValue.StringResource(
                    when (filter) {
                        CirculationFilter.All -> Strings.all
                        CirculationFilter.Reserved -> Strings.reserved
                        CirculationFilter.Borrowed -> Strings.borrowed
                        CirculationFilter.Overdue -> Strings.overdue
                    }
                ),
                isSelected = filter == state.selectedFilter,
            )
        }.toComposeList()
        FilterChipRow(
            filters = filters,
            onFilterSelect = { callbacks.onFilterSelect(CirculationFilter.entries[it.id]) },
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        )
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
                            text = stringResource(Strings.no_reservations),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        pagedItems(pager = pager, key = { it.id }) { item ->
                            CirculationItem(
                                item = item,
                                isBusy = state.busyReservationId == item.id,
                                callbacks = callbacks,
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
private fun CirculationItem(
    item: CirculationItemViewState,
    isBusy: Boolean,
    callbacks: CirculationUiCallbacks,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .contrastClickable(onClick = { callbacks.onBookClick(item) })
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(width = 56.dp, height = 80.dp)
                .clip(MaterialTheme.shapes.small)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            if (item.coverImageUrl != null) {
                AsyncImage(
                    model = item.coverImageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
        }
        SpacerWidth(12.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            item.borrower?.let { borrower ->
                SpacerHeight(2.dp)
                Text(
                    text = borrower,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            SpacerHeight(4.dp)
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
            item.action?.let { action ->
                SpacerHeight(8.dp)
                PrimaryButton(
                    text = stringResource(
                        when (action) {
                            CirculationItemAction.HandOver -> Strings.hand_over
                            CirculationItemAction.Return -> Strings.mark_returned
                        }
                    ),
                    onClick = { callbacks.onActionClick(item) },
                    isLoading = isBusy,
                )
            }
        }
    }
}
