package com.coursework.lms.core.ui.snackbar

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.flow.StateFlow

@Immutable
data class SnackbarMessage(
    val id: Long,
    val text: String,
    val isUserAware: Boolean = false,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null,
)

@Stable
interface SnackbarMessageReceiver {

    val currentMessage: StateFlow<SnackbarMessage?>

    fun markUserAware(id: Long)

    fun dismiss(id: Long)
}

val LocalSnackbarMessageReceiver = staticCompositionLocalOf<SnackbarMessageReceiver> {
    error("No SnackbarMessageReceiver provided")
}
