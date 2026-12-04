package com.coursework.lms.featureProfile.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.coursework.lms.core.presentation.LoadingStatePresenter
import com.coursework.lms.core.presentation.password.PasswordRulesBlock
import com.coursework.lms.core.ui.PrimaryButton
import com.coursework.lms.core.ui.SecondaryButton
import com.coursework.lms.core.ui.SpacerHeight
import com.coursework.lms.core.ui.TextButton
import com.coursework.lms.core.ui.TextField
import com.coursework.lms.featureProfile.api.AccountViewState
import com.coursework.lms.featureProfile.api.ProfileComponent
import com.coursework.lms.featureProfile.api.ProfileDialog
import com.coursework.lms.featureProfile.api.ProfileUiCallbacks
import lms.featureprofile.generated.resources.cancel
import lms.featureprofile.generated.resources.change_name
import lms.featureprofile.generated.resources.change_password
import lms.featureprofile.generated.resources.confirm_password
import lms.featureprofile.generated.resources.current_password
import lms.featureprofile.generated.resources.email
import lms.featureprofile.generated.resources.full_name
import lms.featureprofile.generated.resources.log_out
import lms.featureprofile.generated.resources.log_out_question
import lms.featureprofile.generated.resources.name
import lms.featureprofile.generated.resources.new_password
import lms.featureprofile.generated.resources.passwords_mismatch
import lms.featureprofile.generated.resources.role
import lms.featureprofile.generated.resources.save
import org.jetbrains.compose.resources.stringResource
import lms.featureprofile.generated.resources.Res.string as Strings

@Composable
fun ProfileScreen(
    component: ProfileComponent,
) {
    val state by component.uiState.collectAsState()
    val callbacks = component.uiCallbacks

    LoadingStatePresenter(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        dataLoadingState = state.dataLoadingState,
        onRefresh = callbacks::onRefresh,
    ) {
        state.account?.let { account ->
            ProfileContent(account = account, callbacks = callbacks)
        }
    }

    state.dialog?.let { dialog ->
        ProfileDialogContent(dialog = dialog, callbacks = callbacks)
    }
}

@Composable
private fun ProfileContent(
    account: AccountViewState,
    callbacks: ProfileUiCallbacks,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        ProfileField(title = stringResource(Strings.name), value = account.name)
        SpacerHeight(16.dp)
        ProfileField(title = stringResource(Strings.email), value = account.email)
        SpacerHeight(16.dp)
        ProfileField(title = stringResource(Strings.role), value = account.role.get())
        SpacerHeight(32.dp)
        SecondaryButton(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(Strings.change_name),
            onClick = callbacks::onChangeNameClick,
        )
        SpacerHeight(8.dp)
        SecondaryButton(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(Strings.change_password),
            onClick = callbacks::onChangePasswordClick,
        )
        SpacerHeight(24.dp)
        PrimaryButton(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(Strings.log_out),
            onClick = callbacks::onLogoutClick,
        )
    }
}

@Composable
private fun ProfileField(
    title: String,
    value: String,
) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
    )
}

@Composable
private fun ProfileDialogContent(
    dialog: ProfileDialog,
    callbacks: ProfileUiCallbacks,
) {
    when (dialog) {
        is ProfileDialog.ChangeName -> AlertDialog(
            onDismissRequest = callbacks::onDismissDialog,
            title = { Text(text = stringResource(Strings.change_name)) },
            text = {
                TextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = dialog.name,
                    onValueChange = callbacks::onNameType,
                    label = stringResource(Strings.full_name),
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(
                    text = stringResource(Strings.save),
                    onClick = callbacks::onConfirmDialog,
                    enabled = dialog.canSave,
                    isLoading = dialog.isSaving,
                )
            },
            dismissButton = {
                TextButton(text = stringResource(Strings.cancel), onClick = callbacks::onDismissDialog)
            },
        )

        is ProfileDialog.ChangePassword -> AlertDialog(
            onDismissRequest = callbacks::onDismissDialog,
            title = { Text(text = stringResource(Strings.change_password)) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    TextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = dialog.currentPassword,
                        onValueChange = callbacks::onCurrentPasswordType,
                        label = stringResource(Strings.current_password),
                        keyboardType = KeyboardType.Password,
                        singleLine = true,
                    )
                    SpacerHeight(8.dp)
                    TextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = dialog.newPassword,
                        onValueChange = callbacks::onNewPasswordType,
                        label = stringResource(Strings.new_password),
                        keyboardType = KeyboardType.Password,
                        singleLine = true,
                        isError = dialog.rules.isPasswordError,
                    )
                    SpacerHeight(8.dp)
                    PasswordRulesBlock(state = dialog.rules)
                    SpacerHeight(8.dp)
                    TextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = dialog.confirmPassword,
                        onValueChange = callbacks::onConfirmPasswordType,
                        label = stringResource(Strings.confirm_password),
                        keyboardType = KeyboardType.Password,
                        singleLine = true,
                        isError = dialog.isMismatch,
                        errorMessage = stringResource(Strings.passwords_mismatch),
                        errorMessageEnabled = true,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    text = stringResource(Strings.save),
                    onClick = callbacks::onConfirmDialog,
                    enabled = dialog.canSave,
                    isLoading = dialog.isSaving,
                )
            },
            dismissButton = {
                TextButton(text = stringResource(Strings.cancel), onClick = callbacks::onDismissDialog)
            },
        )

        ProfileDialog.ConfirmLogout -> AlertDialog(
            onDismissRequest = callbacks::onDismissDialog,
            text = { Text(text = stringResource(Strings.log_out_question)) },
            confirmButton = {
                TextButton(text = stringResource(Strings.log_out), onClick = callbacks::onConfirmDialog)
            },
            dismissButton = {
                TextButton(text = stringResource(Strings.cancel), onClick = callbacks::onDismissDialog)
            },
        )
    }
}
