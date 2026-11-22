package com.coursework.lms

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.coursework.lms.core.ui.appTheme.LMSTheme
import com.coursework.lms.core.ui.snackbar.LocalSnackbarHostRegistry
import com.coursework.lms.core.ui.snackbar.LocalSnackbarMessageReceiver
import com.coursework.lms.core.ui.snackbar.SnackbarHostRegistry
import com.coursework.lms.root.api.RootComponent
import com.coursework.lms.root.impl.ui.RootScreen
import org.koin.compose.koinInject

@Composable
fun App(
    rootComponent: RootComponent,
) {
    LMSTheme {
        CompositionLocalProvider(
            LocalSnackbarMessageReceiver provides koinInject(),
            LocalSnackbarHostRegistry provides remember { SnackbarHostRegistry() },
        ) {
            RootScreen(rootComponent)
        }
    }
}
