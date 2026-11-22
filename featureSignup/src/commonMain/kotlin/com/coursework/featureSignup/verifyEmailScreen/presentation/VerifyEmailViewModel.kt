package com.coursework.featureSignup.verifyEmailScreen.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coursework.lms.core.presentation.navigation.AppRouter
import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.toErrorMessage
import com.coursework.lms.domain.auth.usecase.ResendVerificationCodeUseCase
import com.coursework.lms.domain.auth.usecase.VerifyEmailUseCase
import com.coursework.featureHome.HomeScreenDestination
import com.coursework.featureSignup.verifyEmailScreen.VerifyEmailDestination
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import lms.featuresignup.generated.resources.code_resent
import lms.featuresignup.generated.resources.Res.string as Strings

internal class VerifyEmailViewModel(
    destination: VerifyEmailDestination,
    private val appRouter: AppRouter,
    private val verifyEmailUseCase: VerifyEmailUseCase,
    private val resendVerificationCodeUseCase: ResendVerificationCodeUseCase,
) : ViewModel(), VerifyEmailUiCallbacks {

    private val email = destination.email

    private val _uiState = MutableStateFlow(VerifyEmailViewState())
    val uiState = _uiState.asStateFlow()

    private val _messages = Channel<StringValue>(
        capacity = Channel.BUFFERED,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val messages = _messages.receiveAsFlow()

    override fun onBackClick() {
        appRouter.pop()
    }

    override fun onCodeType(value: String) {
        val code = value.filter { it.isDigit() }.take(VerifyEmailViewState.CODE_LENGTH)
        _uiState.update {
            it.copy(
                codeInput = code
            )
        }
    }

    override fun onRegisterClick() {
        if (_uiState.value.isBusy) return
        viewModelScope.launch {
            _uiState.update { it.copy(isRegistering = true) }
            verifyEmailUseCase(
                email = email,
                code = _uiState.value.codeInput,
            ).onSuccess {
                appRouter.navigate(
                    destination = HomeScreenDestination,
                    popAll = true,
                )
            }.onFailure { error ->
                _messages.trySend(error.toErrorMessage())
            }
            _uiState.update { it.copy(isRegistering = false) }
        }
    }

    override fun onResendClick() {
        if (_uiState.value.isBusy) return
        viewModelScope.launch {
            _uiState.update { it.copy(isResending = true) }
            resendVerificationCodeUseCase(email)
                .onSuccess {
                    _messages.trySend(StringValue.StringResource(Strings.code_resent))
                }
                .onFailure { error ->
                    _messages.trySend(error.toErrorMessage())
                }
            _uiState.update { it.copy(isResending = false) }
        }
    }
}
