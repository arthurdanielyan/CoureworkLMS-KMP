package com.coursework.lms.core.presentation.filters

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEach
import com.coursework.lms.core.presentation.resources.more_filters
import com.coursework.lms.core.presentation.viewState.ComposeList
import com.coursework.lms.core.ui.SpacerHeight
import com.coursework.lms.core.ui.resources.ic_more
import org.jetbrains.compose.resources.stringResource
import com.coursework.lms.core.presentation.resources.Res.string as CoreStrings
import com.coursework.lms.core.ui.resources.Res.drawable as CoreDrawables

private const val MaxShownFilters = 5

@Composable
fun FilterSection(
    title: String,
    filters: ComposeList<FilterViewState>,
    onFilterSelect: (FilterViewState) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shownFilters = remember(filters) { filters.shownFilters(MaxShownFilters) }
    val moreFilters = remember(filters) { filters.moreFilters(MaxShownFilters) }
    var isSheetOpen by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        FilterChipFlow(
            filters = shownFilters,
            onFilterSelect = onFilterSelect,
        ) {
            if (moreFilters.isNotEmpty()) {
                ChipButton(
                    text = stringResource(CoreStrings.more_filters, moreFilters.size),
                    onClick = { isSheetOpen = true },
                    leadingIconResId = CoreDrawables.ic_more,
                )
            }
        }
    }

    if (isSheetOpen) {
        MoreFiltersSheet(
            title = title,
            filters = moreFilters,
            onFilterSelect = onFilterSelect,
            onDismiss = { isSheetOpen = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MoreFiltersSheet(
    title: String,
    filters: List<FilterViewState>,
    onFilterSelect: (FilterViewState) -> Unit,
    onDismiss: () -> Unit,
) {
    LaunchedEffect(filters.isEmpty()) {
        if (filters.isEmpty()) onDismiss()
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            SpacerHeight(16.dp)
            FilterChipFlow(
                filters = filters,
                onFilterSelect = onFilterSelect,
            )
        }
    }
}

@Composable
private fun FilterChipFlow(
    filters: List<FilterViewState>,
    onFilterSelect: (FilterViewState) -> Unit,
    trailingContent: @Composable () -> Unit = {},
) {
    FlowRow(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        filters.fastForEach { filter ->
            FilterChip(
                filter = filter,
                onSelect = {
                    onFilterSelect(filter)
                },
            )
        }
        trailingContent()
    }
}
