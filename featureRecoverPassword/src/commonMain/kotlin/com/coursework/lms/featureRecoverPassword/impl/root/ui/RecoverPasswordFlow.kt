package com.coursework.lms.featureRecoverPassword.impl.root.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.coursework.lms.core.decompose.rememberAppStackAnimation
import com.coursework.lms.featureRecoverPassword.api.RecoverPasswordRootComponent
import com.coursework.lms.featureRecoverPassword.impl.createNewPassword.api.CreateNewPasswordComponent
import com.coursework.lms.featureRecoverPassword.impl.createNewPassword.ui.CreateNewPasswordScreen
import com.coursework.lms.featureRecoverPassword.impl.verifyCode.api.VerifyCodeComponent
import com.coursework.lms.featureRecoverPassword.impl.verifyCode.ui.VerifyCodeScreen
import com.coursework.lms.featureRecoverPassword.impl.verifyPasswordRecovery.api.VerifyPasswordRecoveryComponent
import com.coursework.lms.featureRecoverPassword.impl.verifyPasswordRecovery.ui.VerifyPasswordRecoveryScreen

@Composable
fun RecoverPasswordFlow(
    component: RecoverPasswordRootComponent,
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
            is VerifyPasswordRecoveryComponent -> VerifyPasswordRecoveryScreen(child)
            is VerifyCodeComponent -> VerifyCodeScreen(child)
            is CreateNewPasswordComponent -> CreateNewPasswordScreen(child)
        }
    }
}
