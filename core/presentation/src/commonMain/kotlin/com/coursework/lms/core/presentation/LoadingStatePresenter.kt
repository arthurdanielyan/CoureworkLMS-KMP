package com.coursework.lms.core.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.coursework.lms.core.ui.PrimaryButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.coursework.lms.core.presentation.viewState.DataLoadingState
import com.coursework.lms.core.presentation.resources.network_error_message
import com.coursework.lms.core.presentation.resources.refresh
import com.coursework.lms.core.presentation.resources.unknown_error_message
import org.jetbrains.compose.resources.stringResource
import com.coursework.lms.core.presentation.resources.Res.string as Strings


@Composable
fun LoadingStatePresenter(
    modifier: Modifier = Modifier,
    dataLoadingState: DataLoadingState,
    onRefresh: () -> Unit,
    loadingContent: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    when (dataLoadingState) {
        DataLoadingState.Loading -> {
            if (loadingContent == null) {
                DefaultLoadingView(
                    modifier = modifier
                )
            } else {
                loadingContent()
            }
        }

        DataLoadingState.Error -> {
            ErrorContent(
                modifier = modifier,
                errorMessage = stringResource(Strings.unknown_error_message),
                onRefresh = onRefresh,
            )
        }

        DataLoadingState.NetworkError -> {
            ErrorContent(
                modifier = modifier,
                errorMessage = stringResource(Strings.network_error_message),
                onRefresh = onRefresh,
            )
        }

        DataLoadingState.Success -> {
            content()
        }
    }
}

@Composable
private fun DefaultLoadingView(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorContent(
    modifier: Modifier = Modifier,
    errorMessage: String,
    onRefresh: () -> Unit,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement
            .spacedBy(
                alignment = Alignment.CenterVertically,
                space = 8.dp
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = errorMessage,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.headlineLarge
        )
        PrimaryButton(
            text = stringResource(Strings.refresh),
            onClick = onRefresh
        )
    }
}
