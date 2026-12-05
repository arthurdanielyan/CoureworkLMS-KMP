package com.coursework.lms.core.presentation.snackbar

import com.coursework.lms.core.presentation.viewState.StringValue

interface SnackbarMessageSender {

    fun sendSnackbarMessage(message: StringValue, action: SnackbarAction? = null)
}

/** A button shown in the snackbar; tapping it runs [onClick] and closes the snackbar. */
class SnackbarAction(
    val label: StringValue,
    val onClick: () -> Unit,
)
