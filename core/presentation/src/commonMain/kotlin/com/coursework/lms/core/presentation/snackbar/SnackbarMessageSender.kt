package com.coursework.lms.core.presentation.snackbar

import com.coursework.lms.core.presentation.viewState.StringValue

interface SnackbarMessageSender {

    fun sendSnackbarMessage(message: StringValue)
}
