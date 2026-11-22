package com.coursework.lms.data.auth

import com.coursework.lms.data.auth.request.LoginBody
import com.coursework.lms.data.auth.request.LogoutBody
import com.coursework.lms.data.auth.request.ResendCodeBody
import com.coursework.lms.data.auth.request.StartRegistrationBody
import com.coursework.lms.data.auth.response.TokenPairResponse
import com.coursework.lms.data.auth.request.VerifyCodeBody
import com.coursework.lms.network.AuthTokenCache
import com.coursework.lms.data.tokenStore.api.TokenPair
import com.coursework.lms.data.tokenStore.api.TokenStore
import com.coursework.lms.domain.auth.repository.AuthRepository
import com.coursework.lms.core.utils.runSuspendCatching

internal class AuthRepositoryImpl(
    private val authApi: AuthApi,
    private val tokenStore: TokenStore,
    private val authTokenCache: AuthTokenCache,
) : AuthRepository {

    override suspend fun startRegistration(
        email: String,
        fullName: String,
        password: String,
    ): Result<Unit> {
        return runSuspendCatching {
            authApi.startRegistration(
                StartRegistrationBody(
                    email = email,
                    fullName = fullName,
                    password = password,
                ),
            )
        }.map { }
    }

    override suspend fun resendVerificationCode(email: String): Result<Unit> {
        return runSuspendCatching {
            authApi.resendCode(ResendCodeBody(email = email))
        }.map { }
    }

    override suspend fun verifyEmail(
        email: String,
        code: String,
    ): Result<Unit> {
        return runSuspendCatching {
            startSession(authApi.verifyCode(VerifyCodeBody(email = email, code = code)))
        }
    }

    override suspend fun login(
        email: String,
        password: String,
    ): Result<Unit> {
        return runSuspendCatching {
            startSession(authApi.login(LoginBody(email = email, password = password)))
        }
    }

    override suspend fun isAuthenticated(): Boolean {
        return tokenStore.getTokens() != null
    }

    override suspend fun logout() {
        tokenStore.getTokens()?.let { tokens ->
            runSuspendCatching {
                authApi.logout(LogoutBody(refreshToken = tokens.refreshToken))
            }
        }
        tokenStore.clear()
        authTokenCache.clear()
    }

    private suspend fun startSession(tokens: TokenPairResponse) {
        tokenStore.save(TokenPair(tokens.accessToken, tokens.refreshToken))
        authTokenCache.clear()
    }
}
