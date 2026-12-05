package com.coursework.lms.core.ui.snackbar

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.AnchoredDraggableDefaults
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.coursework.lms.core.ui.snackbar.SnackbarHost.Companion.SnackbarAnimDuration

@Composable
fun SnackbarView(
    modifier: Modifier = Modifier,
    snackbarMessageReceiver: SnackbarMessageReceiver = LocalSnackbarMessageReceiver.current,
) {
    val registry = LocalSnackbarHostRegistry.current
    val token = remember { Any() }
    DisposableEffect(registry, token) {
        registry.register(token)
        onDispose { registry.unregister(token) }
    }

    val snackbarHost = rememberSnackbarHost(
        snackbarMessageReceiver = snackbarMessageReceiver,
        isFrontmost = { registry.isFrontmost(token) },
    )
    Snackbar(
        snackbarHost = snackbarHost,
        modifier = modifier.windowInsetsPadding(
            WindowInsets.ime.union(WindowInsets.navigationBars)
        ),
    )
}

@Composable
private fun Snackbar(
    snackbarHost: SnackbarHost,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        modifier = modifier
            .anchoredDraggable(
                state = snackbarHost.anchoredDraggable,
                orientation = Orientation.Horizontal,
                flingBehavior = AnchoredDraggableDefaults.flingBehavior(
                    state = snackbarHost.anchoredDraggable,
                    positionalThreshold = { distance: Float -> distance * PositionalThresholdFraction },
                )
            )
            .graphicsLayer {
                translationX = snackbarHost.anchoredDraggable.requireOffset()
            },
        visible = snackbarHost.isVisible,
        enter = SnackbarEnterAnim,
        exit = SnackbarExitAnim,
    ) {
        SnackbarContent(
            message = snackbarHost.currentMessage?.text.orEmpty(),
            actionLabel = snackbarHost.currentMessage?.actionLabel,
            onActionClick = snackbarHost::onActionClick,
        )
    }
}

@Composable
private fun SnackbarContent(
    message: String,
    actionLabel: String?,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(HorizontalMargin)
            .shadow(ShadowElevation, MaterialTheme.shapes.medium)
            .background(
                color = MaterialTheme.colorScheme.inverseSurface,
                shape = MaterialTheme.shapes.medium,
            )
            .padding(
                start = ContentPadding,
                end = if (actionLabel == null) ContentPadding else ActionEndPadding,
                top = if (actionLabel == null) ContentPadding else ActionVerticalPadding,
                bottom = if (actionLabel == null) ContentPadding else ActionVerticalPadding,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            modifier = Modifier.weight(1f),
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.inverseOnSurface,
            maxLines = MaxLineCount,
            overflow = TextOverflow.Ellipsis,
        )
        if (actionLabel != null) {
            TextButton(
                onClick = onActionClick,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.inversePrimary,
                ),
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

private const val MaxLineCount = 3
private val HorizontalMargin = 16.dp
private val ContentPadding = 16.dp
private val ActionEndPadding = 4.dp
private val ActionVerticalPadding = 6.dp
private val ShadowElevation = 4.dp

private const val PositionalThresholdFraction = 0.1f

private val SnackbarEnterAnim = slideInVertically(
    animationSpec = tween(SnackbarAnimDuration),
) { it } + fadeIn(tween(SnackbarAnimDuration))

private val SnackbarExitAnim = slideOutVertically(
    animationSpec = tween(SnackbarAnimDuration),
) { it } + fadeOut(tween(SnackbarAnimDuration))
