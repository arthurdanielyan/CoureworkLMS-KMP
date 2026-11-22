package com.coursework.lms.featureRecoverPassword.impl.verifyPasswordRecovery.ui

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import com.coursework.lms.core.ui.KeyboardAwareColumn
import com.coursework.lms.core.ui.PrimaryButton
import com.coursework.lms.core.ui.SpacerHeight
import com.coursework.lms.core.ui.TextField
import com.coursework.lms.core.ui.hideKeyboardOnTap
import com.coursework.lms.core.ui.topBar.TopBarBackButton
import com.coursework.lms.featureRecoverPassword.impl.verifyPasswordRecovery.api.VerifyPasswordRecoveryComponent
import com.coursework.lms.featureRecoverPassword.impl.verifyPasswordRecovery.api.VerifyPasswordRecoveryUiCallbacks
import com.coursework.lms.featureRecoverPassword.impl.verifyPasswordRecovery.api.VerifyPasswordRecoveryViewState
import com.coursework.lms.core.presentation.resources.next
import lms.featurerecoverpassword.generated.resources.enter_email
import org.jetbrains.compose.resources.stringResource
import com.coursework.lms.core.presentation.resources.Res.string as CoreStrings
import lms.featurerecoverpassword.generated.resources.Res.string as Strings

@Composable
internal fun VerifyPasswordRecoveryScreen(
    component: VerifyPasswordRecoveryComponent,
) {
    val state by component.uiState.collectAsState()

    VerifyPasswordRecoveryScreen(
        state = state,
        callbacks = component.uiCallbacks,
    )
}

@Composable
private fun VerifyPasswordRecoveryScreen(
    state: VerifyPasswordRecoveryViewState,
    callbacks: VerifyPasswordRecoveryUiCallbacks
) {
    KeyboardAwareColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .hideKeyboardOnTap()
            .systemBarsPadding(),
        contentPadding = PaddingValues(16.dp),
    ) {
        TopBarBackButton(
            onClick = callbacks::onBackClick
        )
        Spacer(Modifier.weight(1f))

        Text(
            text = stringResource(Strings.enter_email),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        SpacerHeight(16.dp)
        TextField(
            modifier = Modifier
                .fillMaxWidth(),
            value = state.emailInput,
            onValueChange = callbacks::onCodeInput,
            placeholder = stringResource(Strings.enter_email),
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Done,
            singleLine = true,
            isError = state.emailMessageError != null,
            errorMessage = state.emailMessageError?.get(),
            errorMessageEnabled = true,
        )
        SpacerHeight(16.dp)
        PrimaryButton(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(CoreStrings.next),
            enabled = state.isNextButtonEnabled,
            onClick = callbacks::onNextClick,
        )

        Spacer(Modifier.weight(2f))
    }
}
