package com.coursework.featureSignup.createAccountScreen.ui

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.coursework.lms.core.presentation.ShowMessages
import com.coursework.lms.core.ui.KeyboardAwareColumn
import com.coursework.lms.core.ui.PrimaryButton
import com.coursework.lms.core.ui.SecondaryButton
import com.coursework.lms.core.ui.SpacerHeight
import com.coursework.lms.core.ui.TextField
import com.coursework.lms.core.ui.hideKeyboardOnTap
import com.coursework.lms.core.presentation.password.PasswordRulesBlock
import com.coursework.featureSignup.createAccountScreen.presentation.CreateAccountUiCallbacks
import com.coursework.featureSignup.createAccountScreen.presentation.CreateAccountViewModel
import com.coursework.featureSignup.createAccountScreen.presentation.CreateAccountViewState
import com.coursework.lms.core.presentation.resources.confirm_password
import com.coursework.lms.core.presentation.resources.create_password
import com.coursework.lms.core.presentation.resources.email
import com.coursework.lms.core.presentation.resources.enter_email
import com.coursework.lms.core.presentation.resources.next
import com.coursework.lms.core.presentation.resources.passwords_match
import com.coursework.lms.core.presentation.resources.signup
import lms.featuresignup.generated.resources.enter_full_name
import lms.featuresignup.generated.resources.enter_polytech_email
import lms.featuresignup.generated.resources.full_name
import lms.featuresignup.generated.resources.sign_in
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import com.coursework.lms.core.presentation.resources.Res.string as CoreStrings
import lms.featuresignup.generated.resources.Res.string as Strings

@Composable
fun CreateAccountScreen() {
    val viewModel = koinViewModel<CreateAccountViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ShowMessages(viewModel.errorMessages)

    CreateAccountScreen(
        state = state,
        callbacks = viewModel,
    )
}

@Composable
private fun CreateAccountScreen(
    state: CreateAccountViewState,
    callbacks: CreateAccountUiCallbacks,
) {
    KeyboardAwareColumn(
        modifier = Modifier
            .fillMaxSize()
            .hideKeyboardOnTap()
            .systemBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            text = stringResource(CoreStrings.signup),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.weight(1f))
        Text(
            text = stringResource(Strings.enter_polytech_email),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        SpacerHeight(16.dp)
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
        TextField(
            modifier = Modifier
                .fillMaxWidth(),
            value = state.fullNameInput,
            onValueChange = callbacks::onFullNameType,
            label = stringResource(Strings.full_name),
            placeholder = stringResource(Strings.enter_full_name),
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Next,
            singleLine = true,
        )
        TextField(
            modifier = Modifier
                .fillMaxWidth(),
            value = state.passwordInput,
            onValueChange = callbacks::onPasswordType,
            isError = state.isPasswordError,
            label = stringResource(CoreStrings.create_password),
            placeholder = stringResource(CoreStrings.create_password),
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Next,
            singleLine = true,
            errorMessageEnabled = true,
        )
        PasswordRulesBlock(
            state = state.passwordRulesState,
        )
        TextField(
            modifier = Modifier
                .fillMaxWidth(),
            value = state.passwordConfirmInput,
            onValueChange = callbacks::onPasswordConfirmType,
            isError = state.passwordsMatchError,
            label = stringResource(CoreStrings.confirm_password),
            placeholder = stringResource(CoreStrings.confirm_password),
            errorMessage = stringResource(CoreStrings.passwords_match),
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            singleLine = true,
            errorMessageEnabled = true,
        )
        PrimaryButton(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(CoreStrings.next),
            onClick = callbacks::onNextClick,
            enabled = state.isNextButtonEnabled,
            isLoading = state.isLoading,
        )
        Spacer(Modifier.weight(1f))
        SecondaryButton(
            text = stringResource(Strings.sign_in),
            onClick = callbacks::onLoginClick
        )
    }
}
