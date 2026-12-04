package com.coursework.lms.featureProfile.impl

import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.presentation.snackbar.SnackbarMessageSender
import com.coursework.lms.core.presentation.viewState.DataLoadingState
import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.toDataLoadingState
import com.coursework.lms.core.presentation.viewState.toErrorMessage
import com.coursework.lms.domain.auth.usecase.LogoutUseCase
import com.coursework.lms.domain.user.usecase.ChangeNameUseCase
import com.coursework.lms.domain.user.usecase.ChangePasswordUseCase
import com.coursework.lms.domain.user.usecase.GetAccountUseCase
import com.coursework.lms.featureProfile.api.ProfileComponent
import com.coursework.lms.featureProfile.api.ProfileDialog
import com.coursework.lms.featureProfile.api.ProfileUiCallbacks
import com.coursework.lms.featureProfile.api.ProfileViewState
import com.coursework.lms.featureProfile.impl.mapper.AccountViewStateMapper
import com.coursework.lms.root.api.RootScreenConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import lms.featureprofile.generated.resources.name_changed
import lms.featureprofile.generated.resources.password_changed
import lms.featureprofile.generated.resources.Res.string as Strings

internal class ProfileComponentImpl(
    appComponentContext: AppComponentContext,
    private val getAccountUseCase: GetAccountUseCase,
    private val changeNameUseCase: ChangeNameUseCase,
    private val changePasswordUseCase: ChangePasswordUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val accountViewStateMapper: AccountViewStateMapper,
    private val snackbarMessageSender: SnackbarMessageSender,
) : ProfileComponent,
    ProfileUiCallbacks,
    AppComponentContext by appComponentContext {

    private val _uiState = MutableStateFlow(ProfileViewState())
    override val uiState = _uiState.asStateFlow()

    override val uiCallbacks = this

    init {
        loadAccount()
    }

    private fun loadAccount() {
        componentScope.launch {
            _uiState.update { it.copy(dataLoadingState = DataLoadingState.Loading) }
            getAccountUseCase()
                .onSuccess { account ->
                    _uiState.update {
                        it.copy(
                            account = accountViewStateMapper.map(account),
                            dataLoadingState = DataLoadingState.Success,
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update { it.copy(dataLoadingState = throwable.toDataLoadingState()) }
                }
        }
    }

    override fun onRefresh() {
        loadAccount()
    }

    override fun onChangeNameClick() {
        val name = _uiState.value.account?.name.orEmpty()
        _uiState.update { it.copy(dialog = ProfileDialog.ChangeName(name = name)) }
    }

    override fun onNameType(name: String) {
        updateDialog<ProfileDialog.ChangeName> { it.copy(name = name) }
    }

    override fun onChangePasswordClick() {
        _uiState.update { it.copy(dialog = ProfileDialog.ChangePassword()) }
    }

    override fun onCurrentPasswordType(value: String) {
        updateDialog<ProfileDialog.ChangePassword> { it.copy(currentPassword = value) }
    }

    override fun onNewPasswordType(value: String) {
        updateDialog<ProfileDialog.ChangePassword> { it.copy(newPassword = value) }
    }

    override fun onConfirmPasswordType(value: String) {
        updateDialog<ProfileDialog.ChangePassword> { it.copy(confirmPassword = value) }
    }

    override fun onLogoutClick() {
        _uiState.update { it.copy(dialog = ProfileDialog.ConfirmLogout) }
    }

    override fun onDismissDialog() {
        val dialog = _uiState.value.dialog
        val isSaving = (dialog as? ProfileDialog.ChangeName)?.isSaving == true ||
            (dialog as? ProfileDialog.ChangePassword)?.isSaving == true
        if (isSaving) return
        _uiState.update { it.copy(dialog = null) }
    }

    override fun onConfirmDialog() {
        when (val dialog = _uiState.value.dialog) {
            is ProfileDialog.ChangeName -> saveName(dialog)
            is ProfileDialog.ChangePassword -> savePassword(dialog)
            ProfileDialog.ConfirmLogout -> logout()
            null -> Unit
        }
    }

    private fun saveName(dialog: ProfileDialog.ChangeName) {
        if (!dialog.canSave) return
        updateDialog<ProfileDialog.ChangeName> { it.copy(isSaving = true) }
        componentScope.launch {
            changeNameUseCase(dialog.name)
                .onSuccess { account ->
                    _uiState.update { it.copy(account = accountViewStateMapper.map(account), dialog = null) }
                    snackbarMessageSender.sendSnackbarMessage(StringValue.StringResource(Strings.name_changed))
                }
                .onFailure { throwable ->
                    updateDialog<ProfileDialog.ChangeName> { it.copy(isSaving = false) }
                    snackbarMessageSender.sendSnackbarMessage(throwable.toErrorMessage())
                }
        }
    }

    private fun savePassword(dialog: ProfileDialog.ChangePassword) {
        if (!dialog.canSave) return
        updateDialog<ProfileDialog.ChangePassword> { it.copy(isSaving = true) }
        componentScope.launch {
            changePasswordUseCase(dialog.currentPassword, dialog.newPassword)
                .onSuccess {
                    _uiState.update { it.copy(dialog = null) }
                    snackbarMessageSender.sendSnackbarMessage(StringValue.StringResource(Strings.password_changed))
                }
                .onFailure { throwable ->
                    updateDialog<ProfileDialog.ChangePassword> { it.copy(isSaving = false) }
                    snackbarMessageSender.sendSnackbarMessage(throwable.toErrorMessage())
                }
        }
    }

    private fun logout() {
        _uiState.update { it.copy(dialog = null) }
        componentScope.launch {
            logoutUseCase()
            appRouter.navigate(RootScreenConfig.LoginConfig())
        }
    }

    private inline fun <reified T : ProfileDialog> updateDialog(crossinline transform: (T) -> T) {
        _uiState.update { state ->
            val dialog = state.dialog as? T ?: return@update state
            state.copy(dialog = transform(dialog))
        }
    }
}
