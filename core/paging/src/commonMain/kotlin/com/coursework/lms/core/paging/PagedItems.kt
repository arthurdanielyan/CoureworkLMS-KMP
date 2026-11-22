package com.coursework.lms.core.paging

import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

fun <V : Any> LazyListScope.pagedItems(
    pager: Pager<*, V>,
    key: (item: V) -> Any,
    itemContent: @Composable LazyItemScope.(V) -> Unit,
) {
    val viewStates = pager.viewStates

    items(
        count = viewStates.size,
        key = { index -> key(viewStates[index]) },
    ) { index ->
        LoadMoreTrigger(
            pager = pager,
            index = index,
            viewStateCount = viewStates.size,
        )
        itemContent(viewStates[index])
    }
}

@Composable
private fun LoadMoreTrigger(
    pager: Pager<*, *>,
    index: Int,
    viewStateCount: Int,
) {
    val shouldLoadMore = index >= viewStateCount - pager.prefetchDistance

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) {
            pager.loadMore()
        }
    }
}
