package com.coursework.lms.root.impl.snackbar

import com.coursework.lms.core.presentation.snackbar.SnackbarAction
import com.coursework.lms.core.presentation.snackbar.SnackbarMessageSender
import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.resolve
import com.coursework.lms.core.ui.snackbar.SnackbarMessage
import com.coursework.lms.core.ui.snackbar.SnackbarMessageReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class SnackbarMessageHandler : SnackbarMessageSender, SnackbarMessageReceiver {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val currentMessageState = MutableStateFlow<SnackbarMessage?>(null)
    override val currentMessage = currentMessageState.asStateFlow()

    private var nextId = 0L
    private var expiryJob: Job? = null

    override fun sendSnackbarMessage(message: StringValue, action: SnackbarAction?) {
        applicationScope.launch {
            val next = SnackbarMessage(
                id = nextId++,
                text = message.resolve(),
                actionLabel = action?.label?.resolve(),
                onAction = action?.onClick,
            )
            currentMessageState.value = next

            expiryJob?.cancel()
            expiryJob = applicationScope.launch {
                delay(if (action == null) SnackbarDurationMillis else ActionSnackbarDurationMillis)
                clearIfCurrent(next.id)
            }
        }
    }

    override fun markUserAware(id: Long) {
        currentMessageState.update { current ->
            if (current?.id == id) current.copy(isUserAware = true) else current
        }
    }

    override fun dismiss(id: Long) {
        clearIfCurrent(id)
    }

    private fun clearIfCurrent(id: Long) {
        currentMessageState.update { current ->
            current?.takeIf { it.id != id }
        }
    }

    private companion object {
        const val SnackbarDurationMillis = 3000L
        // Long enough to read the message and reach for the button.
        const val ActionSnackbarDurationMillis = 6000L
    }
}
