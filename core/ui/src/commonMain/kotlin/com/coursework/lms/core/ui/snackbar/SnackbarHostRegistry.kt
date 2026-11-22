package com.coursework.lms.core.ui.snackbar

import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.staticCompositionLocalOf

@Stable
class SnackbarHostRegistry {

    private val hosts = mutableStateListOf<Any>()

    fun register(token: Any) {
        hosts.add(token)
    }

    fun unregister(token: Any) {
        hosts.remove(token)
    }

    fun isFrontmost(token: Any): Boolean {
        return hosts.lastOrNull() === token
    }
}

val LocalSnackbarHostRegistry = staticCompositionLocalOf<SnackbarHostRegistry> {
    error("No SnackbarHostRegistry provided")
}
