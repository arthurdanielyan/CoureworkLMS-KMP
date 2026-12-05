package com.coursework.lms.core.ui.snackbar

import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.snapTo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalWindowInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlin.math.roundToLong
import kotlin.time.Duration.Companion.milliseconds

internal enum class SnackbarState {
    Visible, SwipedRight, SwipedLeft;

    val isDismissed: Boolean
        get() = this == SwipedRight || this == SwipedLeft
}

@Stable
internal class SnackbarHost(
    private val snackbarMessageReceiver: SnackbarMessageReceiver,
    private val scope: CoroutineScope,
    private val isFrontmost: () -> Boolean,
    screenWidth: Float,
) {

    val anchoredDraggable = AnchoredDraggableState(
        initialValue = SnackbarState.Visible,
        anchors = DraggableAnchors {
            SnackbarState.Visible at 0f
            SnackbarState.SwipedRight at screenWidth
            SnackbarState.SwipedLeft at -screenWidth
        },
    )

    var currentMessage by mutableStateOf<SnackbarMessage?>(null)
        private set

    var isVisible by mutableStateOf(false)
        private set

    private var shownMessageId: Long? = null

    init {
        observeSnackbarMessage()
        observeSnackbarDrag()
    }

    private fun observeSnackbarMessage() {
        scope.launch {
            combine(
                snackbarMessageReceiver.currentMessage,
                snapshotFlow(isFrontmost),
                ::Pair,
            ).collectLatest { (message, frontmost) ->
                val isMine = message != null && message.id == shownMessageId
                if (message == null || frontmost.not() || (message.isUserAware && isMine.not())) {
                    isVisible = false
                    return@collectLatest
                }
                if (isVisible && message.id != shownMessageId) {
                    isVisible = false
                    if (anchoredDraggable.settledValue.isDismissed.not()) {
                        delay((SnackbarAnimDuration * ExitAnimWaitFraction).roundToLong().milliseconds)
                    }
                }
                anchoredDraggable.snapTo(SnackbarState.Visible)
                shownMessageId = message.id
                currentMessage = message
                isVisible = true

                if (message.isUserAware.not()) {
                    delay(UserAwareThreshold.milliseconds)
                    snackbarMessageReceiver.markUserAware(message.id)
                }
            }
        }
    }

    fun onActionClick() {
        val message = currentMessage ?: return
        message.onAction?.invoke()
        snackbarMessageReceiver.dismiss(message.id)
    }

    private fun observeSnackbarDrag() {
        scope.launch {
            snapshotFlow { anchoredDraggable.settledValue }.collectLatest { state ->
                if (state.isDismissed) {
                    shownMessageId?.let(snackbarMessageReceiver::dismiss)
                }
            }
        }
    }

    companion object {
        const val SnackbarAnimDuration = 300

        private const val ExitAnimWaitFraction = 0.8f
        private const val UserAwareThreshold = 500L
    }
}

@Composable
internal fun rememberSnackbarHost(
    snackbarMessageReceiver: SnackbarMessageReceiver,
    isFrontmost: () -> Boolean,
): SnackbarHost {
    val screenWidth = LocalWindowInfo.current.containerSize.width.toFloat()
    val scope = rememberCoroutineScope()

    return remember(screenWidth) {
        SnackbarHost(
            snackbarMessageReceiver = snackbarMessageReceiver,
            scope = scope,
            isFrontmost = isFrontmost,
            screenWidth = screenWidth,
        )
    }
}
