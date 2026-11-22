package com.coursework.lms

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.ComposeUIViewController
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.decompose.ExperimentalDecomposeApi
import com.arkivanov.decompose.extensions.compose.stack.animation.predictiveback.PredictiveBackGestureOverlay
import com.arkivanov.essenty.backhandler.BackDispatcher
import com.arkivanov.essenty.lifecycle.ApplicationLifecycle
import com.coursework.lms.core.decompose.DefaultAppComponentContext
import com.coursework.lms.root.api.RootComponent
import org.koin.mp.KoinPlatform
import platform.UIKit.UIViewController

@OptIn(ExperimentalDecomposeApi::class)
fun MainViewController(): UIViewController {
    initKoin()

    val backDispatcher = BackDispatcher()
    val rootComponent = KoinPlatform.getKoin().get<RootComponent.Factory>()(
        DefaultAppComponentContext(
            DefaultComponentContext(
                lifecycle = ApplicationLifecycle(),
                backHandler = backDispatcher,
            )
        )
    )

    return ComposeUIViewController {
        PredictiveBackGestureOverlay(
            backDispatcher = backDispatcher,
            backIcon = null,
            endEdgeEnabled = false,
            modifier = Modifier.fillMaxSize(),
        ) {
            App(rootComponent)
        }
    }
}
