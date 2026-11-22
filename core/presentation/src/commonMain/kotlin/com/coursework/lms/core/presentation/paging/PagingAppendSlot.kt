package com.coursework.lms.core.presentation.paging

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.core.paging.PagingLoadState
import com.coursework.lms.core.presentation.resources.retry
import com.coursework.lms.core.presentation.viewState.getErrorMessage
import com.coursework.lms.core.ui.PrimaryButton
import org.jetbrains.compose.resources.stringResource
import com.coursework.lms.core.presentation.resources.Res.string as Strings

fun LazyListScope.pagingAppendSlot(pager: Pager<*, *>) {
    if (pager.isEndReached) return

    item(key = APPEND_SLOT_KEY) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = APPEND_SLOT_HEIGHT),
            contentAlignment = Alignment.Center,
        ) {
            when (val appendState = pager.appendLoadState) {
                is PagingLoadState.Loading -> CircularProgressIndicator()

                is PagingLoadState.Error -> AppendErrorRow(
                    error = appendState.throwable,
                    onRetry = pager::retry,
                )

                is PagingLoadState.Success -> Unit
            }
        }
    }
}

@Composable
private fun AppendErrorRow(
    error: Throwable,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = getErrorMessage(error).get(),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.Center,
        )
        PrimaryButton(
            text = stringResource(Strings.retry),
            onClick = onRetry,
        )
    }
}

private const val APPEND_SLOT_KEY = "paging_append_slot"
private val APPEND_SLOT_HEIGHT = 80.dp
