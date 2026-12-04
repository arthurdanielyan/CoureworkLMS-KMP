package com.coursework.lms.featureProfile.api

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.presentation.password.PasswordRulesState
import com.coursework.lms.core.presentation.password.passwordsMismatch
import com.coursework.lms.core.presentation.password.validatePasswordRules
import com.coursework.lms.core.presentation.viewState.DataLoadingState
import com.coursework.lms.core.presentation.viewState.StringValue
import kotlinx.coroutines.flow.StateFlow

interface ProfileComponent {

    val uiState: StateFlow<ProfileViewState>
    val uiCallbacks: ProfileUiCallbacks

    fun interface Factory {
        operator fun invoke(
            appComponentContext: AppComponentContext
        ): ProfileComponent
    }
}

@Immutable
data class AccountViewState(
    val name: String,
    val email: String,
    val role: StringValue,
)

@Immutable
data class ProfileViewState(
    val dataLoadingState: DataLoadingState = DataLoadingState.Loading,
    val account: AccountViewState? = null,
    val dialog: ProfileDialog? = null,
)

@Immutable
sealed interface ProfileDialog {

    data class ChangeName(
        val name: String,
        val isSaving: Boolean = false,
    ) : ProfileDialog {
        val canSave = name.trim().length >= 2 && !isSaving
    }

    data class ChangePassword(
        val currentPassword: String = "",
        val newPassword: String = "",
        val confirmPassword: String = "",
        val isSaving: Boolean = false,
    ) : ProfileDialog {
        val rules: PasswordRulesState = validatePasswordRules(newPassword)
        val isMismatch = passwordsMismatch(newPassword, confirmPassword)
        val canSave = currentPassword.isNotEmpty() &&
            newPassword.isNotEmpty() &&
            newPassword == confirmPassword &&
            !rules.isPasswordError &&
            !isSaving
    }

    data object ConfirmLogout : ProfileDialog
}

@Immutable
interface ProfileUiCallbacks {

    fun onRefresh()
    fun onChangeNameClick()
    fun onNameType(name: String)
    fun onChangePasswordClick()
    fun onCurrentPasswordType(value: String)
    fun onNewPasswordType(value: String)
    fun onConfirmPasswordType(value: String)
    fun onLogoutClick()
    fun onConfirmDialog()
    fun onDismissDialog()
}
