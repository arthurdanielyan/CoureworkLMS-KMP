package com.coursework.lms.featureLogin.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import com.coursework.lms.core.ui.KeyboardAwareColumn
import com.coursework.lms.core.ui.PrimaryButton
import com.coursework.lms.core.ui.SecondaryButton
import com.coursework.lms.core.ui.SpacerHeight
import com.coursework.lms.core.ui.TextField
import com.coursework.lms.core.ui.clickableWithoutIndication
import com.coursework.lms.core.ui.hideKeyboardOnTap
import com.coursework.lms.featureLogin.api.LoginComponent
import com.coursework.lms.featureLogin.api.LoginUiCallbacks
import com.coursework.lms.featureLogin.api.LoginViewState
import com.coursework.lms.core.presentation.resources.email
import com.coursework.lms.core.presentation.resources.enter_email
import com.coursework.lms.core.presentation.resources.signup
import lms.featurelogin.generated.resources.enter_password
import lms.featurelogin.generated.resources.forgot_password
import lms.featurelogin.generated.resources.login
import lms.featurelogin.generated.resources.password
import lms.featurelogin.generated.resources.welcome_back
import org.jetbrains.compose.resources.stringResource
import com.coursework.lms.core.presentation.resources.Res.string as CoreStrings
import lms.featurelogin.generated.resources.Res.string as Strings

@Composable
fun LoginScreen(
    component: LoginComponent,
) {
    val state by component.uiState.collectAsState()

    LoginScreen(
        state = state,
        callbacks = component.uiCallbacks,
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun LoginScreen(
    state: LoginViewState,
    callbacks: LoginUiCallbacks
) {
    KeyboardAwareColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .hideKeyboardOnTap()
            .systemBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Strings.welcome_back),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.weight(1f))
        TextField(
            modifier = Modifier
                .fillMaxWidth(),
            value = state.emailInput,
            onValueChange = callbacks::onEmailType,
            isError = state.isEmailInputError,
            errorMessage = state.emailErrorMessage?.get(),
            label = stringResource(CoreStrings.email),
            placeholder = stringResource(CoreStrings.enter_email),
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
            singleLine = true,
            errorMessageEnabled = true,
        )
        SpacerHeight(8.dp)
        TextField(
            modifier = Modifier
                .fillMaxWidth(),
            value = state.passwordInput,
            onValueChange = callbacks::onPasswordType,
            label = stringResource(Strings.password),
            placeholder = stringResource(Strings.enter_password),
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            singleLine = true,
        )
        SpacerHeight(8.dp)
        Text(
            text = stringResource(Strings.forgot_password),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.Start)
                .clickableWithoutIndication(
                    onClick = callbacks::onForgotPasswordClick
                )
        )

        SpacerHeight(16.dp)
        PrimaryButton(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(Strings.login),
            onClick = callbacks::onLoginClick,
            enabled = state.isLoginButtonEnabled,
            isLoading = state.isLoading,
        )
        Spacer(Modifier.weight(1f))
        SecondaryButton(
            text = stringResource(CoreStrings.signup),
            onClick = callbacks::onSignUpClick
        )


        /*
        SpacerHeight(32.dp)
        Text(
            text = "For testing purposes only",
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.bodyLarge,
        )
        PrimaryButton(
            modifier = Modifier.fillMaxWidth(),
            text = "Simulate login as a student",
            onClick = callbacks::onLoginAsStudentClick
        )
        SpacerHeight(8.dp)
        PrimaryButton(
            modifier = Modifier.fillMaxWidth(),
            text = "Simulate login as a teacher",
            onClick = callbacks::onLoginAsTeacherClick
        )*/
    }
}
