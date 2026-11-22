package com.coursework.lms

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.arkivanov.decompose.retainedComponent
import com.coursework.lms.core.decompose.DefaultAppComponentContext
import com.coursework.lms.root.api.RootComponent
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.init
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val rootComponentFactory by inject<RootComponent.Factory>()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        FileKit.init(this)

        val rootComponent = retainedComponent { componentContext ->
            rootComponentFactory(DefaultAppComponentContext(componentContext))
        }

        splashScreen.setKeepOnScreenCondition {
            rootComponent.uiState.value.showSplash
        }

        setContent {
            App(rootComponent)
        }
    }
}
