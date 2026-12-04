package com.coursework.lms.root.impl

import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.pushNew
import com.arkivanov.decompose.router.stack.replaceAll
import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.decompose.appChildStack
import com.coursework.lms.domain.auth.AuthEventBus
import com.coursework.lms.domain.auth.usecase.IsAuthenticatedUseCase
import com.coursework.lms.domain.auth.usecase.LogoutUseCase
import com.coursework.lms.domain.user.usecase.RefreshUserTypeUseCase
import com.coursework.lms.featureBookDetails.api.BookDetailsRootComponent
import com.coursework.lms.featureEditBook.api.EditBookComponent
import com.coursework.lms.featureNotifications.api.NotificationsComponent
import com.coursework.lms.featureLogin.api.LoginComponent
import com.coursework.lms.featureMain.api.MainComponent
import com.coursework.lms.featureRecoverPassword.api.RecoverPasswordRootComponent
import com.coursework.lms.featureSignup.api.SignupRootComponent
import com.coursework.lms.root.api.RootComponent
import com.coursework.lms.root.api.RootScreenConfig
import com.coursework.lms.root.api.RootViewState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

internal class RootComponentImpl(
    appComponentContext: AppComponentContext,
    private val isAuthenticatedUseCase: IsAuthenticatedUseCase,
    private val refreshUserTypeUseCase: RefreshUserTypeUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val authEventBus: AuthEventBus,
    loginComponentFactory: LoginComponent.Factory,
    signupRootComponentFactory: SignupRootComponent.Factory,
    recoverPasswordRootComponentFactory: RecoverPasswordRootComponent.Factory,
    mainComponentFactory: MainComponent.Factory,
    bookDetailsRootComponentFactory: BookDetailsRootComponent.Factory,
    editBookComponentFactory: EditBookComponent.Factory,
    notificationsComponentFactory: NotificationsComponent.Factory,
) : RootComponent, AppComponentContext by appComponentContext {

    private companion object {
        val SPLASH_TIMEOUT = 500.milliseconds
        val USER_TYPE_TIMEOUT = 3.seconds
    }

    private val _uiState = MutableStateFlow(RootViewState())
    override val uiState = _uiState.asStateFlow()

    private val stackNavigation = StackNavigation<RootScreenConfig>()

    override val childStack = appChildStack(
        source = stackNavigation,
        serializer = RootScreenConfig.serializer(),
        initialConfiguration = RootScreenConfig.LoginConfig(),
        childFactory = { config, childContext ->
            when (config) {
                is RootScreenConfig.LoginConfig -> loginComponentFactory(
                    appComponentContext = childContext,
                    params = LoginComponent.Params(
                        isSessionExpired = config.isSessionExpired,
                    ),
                )

                RootScreenConfig.SignupConfig -> signupRootComponentFactory(
                    appComponentContext = childContext,
                )

                is RootScreenConfig.RecoverPasswordConfig -> recoverPasswordRootComponentFactory(
                    appComponentContext = childContext,
                    params = RecoverPasswordRootComponent.Params(
                        email = config.email,
                    ),
                )

                RootScreenConfig.MainConfig -> mainComponentFactory(
                    appComponentContext = childContext,
                )

                is RootScreenConfig.BookDetailsConfig -> bookDetailsRootComponentFactory(
                    appComponentContext = childContext,
                    params = BookDetailsRootComponent.Params(
                        bookId = config.bookId,
                        bookTitle = config.bookTitle,
                    ),
                )

                is RootScreenConfig.EditBookConfig -> editBookComponentFactory(
                    appComponentContext = childContext,
                    params = EditBookComponent.Params(
                        bookId = config.bookId,
                        bookTitle = config.bookTitle,
                        isNewBook = config.isNewBook,
                    ),
                )

                RootScreenConfig.NotificationsConfig -> notificationsComponentFactory(
                    appComponentContext = childContext,
                )
            }
        },
        onNavigate = { config, onComplete ->
            when (config) {
                is RootScreenConfig.LoginConfig,
                RootScreenConfig.SignupConfig,
                RootScreenConfig.MainConfig -> {
                    stackNavigation.replaceAll(config) {
                        onComplete(true)
                    }
                }

                is RootScreenConfig.RecoverPasswordConfig,
                is RootScreenConfig.BookDetailsConfig,
                is RootScreenConfig.EditBookConfig,
                RootScreenConfig.NotificationsConfig -> {
                    stackNavigation.pushNew(config) {
                        onComplete(true)
                    }
                }
            }
        },
        onPop = { onComplete ->
            stackNavigation.pop(onComplete)
        },
    )

    init {
        determineInitialScreen()
        observeAuthEventBus()
    }

    override fun onBackClicked() {
        stackNavigation.pop()
    }

    private fun determineInitialScreen() {
        componentScope.launch {
            if (isAuthenticatedUseCase()) {
                withTimeoutOrNull(USER_TYPE_TIMEOUT) { refreshUserTypeUseCase() }
                if (isAuthenticatedUseCase()) {
                    stackNavigation.replaceAll(RootScreenConfig.MainConfig)
                }
            }
            delay(SPLASH_TIMEOUT)
            _uiState.update { it.copy(showSplash = false) }
        }
    }

    private fun observeAuthEventBus() {
        componentScope.launch {
            authEventBus.sessionExpirationEvent.collect {
                logoutUseCase()
                stackNavigation.replaceAll(
                    RootScreenConfig.LoginConfig(
                        isSessionExpired = true,
                    )
                )
            }
        }
    }
}
