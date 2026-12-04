package com.coursework.lms.root.impl.ui

import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.stack.animation.Direction
import com.arkivanov.decompose.extensions.compose.stack.animation.StackAnimator
import com.arkivanov.decompose.extensions.compose.stack.animation.isEnter
import com.arkivanov.decompose.extensions.compose.stack.animation.isExit
import com.arkivanov.decompose.extensions.compose.stack.animation.slide
import com.arkivanov.decompose.extensions.compose.stack.animation.stackAnimator
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.coursework.lms.core.decompose.rememberAppStackAnimation
import com.coursework.lms.core.ui.snackbar.SnackbarView
import com.coursework.lms.featureBookDetails.api.BookDetailsRootComponent
import com.coursework.lms.featureBookDetails.impl.root.ui.BookDetailsFlow
import com.coursework.lms.featureEditBook.api.EditBookComponent
import com.coursework.lms.featureEditBook.ui.EditBookScreen
import com.coursework.lms.featureNotifications.api.NotificationsComponent
import com.coursework.lms.featureNotifications.ui.NotificationsScreen
import com.coursework.lms.featureLogin.api.LoginComponent
import com.coursework.lms.featureLogin.ui.LoginScreen
import com.coursework.lms.featureMain.api.MainComponent
import com.coursework.lms.featureMain.ui.MainScreen
import com.coursework.lms.featureRecoverPassword.api.RecoverPasswordRootComponent
import com.coursework.lms.featureRecoverPassword.impl.root.ui.RecoverPasswordFlow
import com.coursework.lms.featureSignup.api.SignupRootComponent
import com.coursework.lms.featureSignup.impl.root.ui.SignupFlow
import com.coursework.lms.root.api.RootComponent
import com.coursework.lms.root.api.RootScreenConfig

@Composable
fun RootScreen(
    component: RootComponent,
) {
    val state by component.uiState.collectAsState()
    val stack by component.childStack.subscribeAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Children(
            modifier = Modifier.fillMaxSize(),
            stack = stack,
            animation = rememberAppStackAnimation(
                stack = stack,
                backHandler = component.backHandler,
                onBack = component::onBackClicked,
                selector = { child, otherChild, direction ->
                    rootStackAnimator(child.configuration, otherChild?.configuration, direction)
                },
            ),
        ) {
            when (val child = it.instance) {
                is LoginComponent -> LoginScreen(child)
                is SignupRootComponent -> SignupFlow(child)
                is RecoverPasswordRootComponent -> RecoverPasswordFlow(child)
                is MainComponent -> MainScreen(child)
                is BookDetailsRootComponent -> BookDetailsFlow(child)
                is EditBookComponent -> EditBookScreen(child)
                is NotificationsComponent -> NotificationsScreen(child)
            }
        }

        SnackbarView(
            modifier = Modifier.align(Alignment.BottomCenter),
        )

        if (state.showSplash && showsComposeSplash) {
            SplashScreen()
        }
    }
}

private fun rootStackAnimator(
    child: RootScreenConfig,
    other: RootScreenConfig?,
    direction: Direction,
): StackAnimator {
    return when {
        child is RootScreenConfig.LoginConfig && direction.isEnter -> reverseSlide()
        other is RootScreenConfig.LoginConfig && direction.isExit -> reverseSlide()
        else -> slide()
    }
}

private fun reverseSlide(): StackAnimator {
    return stackAnimator(tween()) { factor, _, content ->
        content(
            Modifier.layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)

                layout(placeable.width, placeable.height) {
                    placeable.placeRelative(
                        x = -(placeable.width.toFloat() * factor).toInt(),
                        y = 0
                    )
                }
            }
        )
    }
}
