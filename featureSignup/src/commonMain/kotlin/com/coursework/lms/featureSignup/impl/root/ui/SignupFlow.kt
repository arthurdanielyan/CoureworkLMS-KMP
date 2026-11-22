package com.coursework.lms.featureSignup.impl.root.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.coursework.lms.core.decompose.rememberAppStackAnimation
import com.coursework.lms.featureSignup.api.SignupRootComponent
import com.coursework.lms.featureSignup.impl.createAccount.api.CreateAccountComponent
import com.coursework.lms.featureSignup.impl.createAccount.ui.CreateAccountScreen
import com.coursework.lms.featureSignup.impl.verifyEmail.api.VerifyEmailComponent
import com.coursework.lms.featureSignup.impl.verifyEmail.ui.VerifyEmailScreen

@Composable
fun SignupFlow(
    component: SignupRootComponent,
) {
    val stack by component.childStack.subscribeAsState()

    Children(
        modifier = Modifier.fillMaxSize(),
        stack = stack,
        animation = rememberAppStackAnimation(
            stack = stack,
            backHandler = component.backHandler,
            onBack = component::onBackClicked,
        ),
    ) {
        when (val child = it.instance) {
            is CreateAccountComponent -> CreateAccountScreen(child)
            is VerifyEmailComponent -> VerifyEmailScreen(child)
        }
    }
}
