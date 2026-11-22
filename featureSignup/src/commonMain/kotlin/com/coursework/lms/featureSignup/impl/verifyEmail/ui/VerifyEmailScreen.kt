package com.coursework.lms.featureSignup.impl.verifyEmail.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import com.coursework.lms.core.ui.KeyboardAwareColumn
import com.coursework.lms.core.ui.PrimaryButton
import com.coursework.lms.core.ui.TextButton
import com.coursework.lms.core.ui.TextField
import com.coursework.lms.core.ui.hideKeyboardOnTap
import com.coursework.lms.core.ui.topBar.TopBarWithBackButton
import com.coursework.lms.featureSignup.impl.verifyEmail.api.VerifyEmailComponent
import com.coursework.lms.featureSignup.impl.verifyEmail.api.VerifyEmailUiCallbacks
import com.coursework.lms.featureSignup.impl.verifyEmail.api.VerifyEmailViewState
import lms.featuresignup.generated.resources.code_sent
import lms.featuresignup.generated.resources.enter_code
import lms.featuresignup.generated.resources.register
import lms.featuresignup.generated.resources.resend
import lms.featuresignup.generated.resources.verify_email
import org.jetbrains.compose.resources.stringResource
import lms.featuresignup.generated.resources.Res.string as Strings

@Composable
internal fun VerifyEmailScreen(
    component: VerifyEmailComponent,
) {
    val state by component.uiState.collectAsState()

    VerifyEmailScreen(
        state = state,
        callbacks = component.uiCallbacks,
    )
}

@Composable
private fun VerifyEmailScreen(
    state: VerifyEmailViewState,
    callbacks: VerifyEmailUiCallbacks,
) {
    KeyboardAwareColumn(
        modifier = Modifier
            .fillMaxSize()
            .hideKeyboardOnTap()
            .systemBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TopBarWithBackButton(
            onBackClick = callbacks::onBackClick,
            title = stringResource(Strings.verify_email),
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = stringResource(Strings.code_sent),
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.bodyLarge,
        )
        TextButton(
            text = stringResource(Strings.resend),
            onClick = callbacks::onResendClick,
            isLoading = state.isResending,
        )
        TextField(
            modifier = Modifier
                .fillMaxWidth(),
            value = state.codeInput,
            onValueChange = callbacks::onCodeType,
            label = stringResource(Strings.enter_code),
            placeholder = stringResource(Strings.enter_code),
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done,
            singleLine = true,
        )
        PrimaryButton(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(Strings.register),
            onClick = callbacks::onRegisterClick,
            enabled = state.isRegisterButtonEnabled,
            isLoading = state.isRegistering,
        )
        Spacer(Modifier.weight(1f))
    }
}