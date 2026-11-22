package com.coursework.lms.data.tokenStore.impl.tokenRefresher

import com.coursework.lms.core.utils.runSuspendCatching
import com.coursework.lms.data.tokenStore.api.TokenPair
import com.coursework.lms.data.tokenStore.api.TokenRefresher
import com.coursework.lms.data.tokenStore.api.TokenStore
import com.coursework.lms.data.tokenStore.impl.tokenRefresher.request.RefreshTokenRequest
import com.coursework.lms.data.tokenStore.impl.tokenRefresher.response.RefreshTokenResponse
import com.coursework.lms.domain.auth.AuthEventBus
import com.coursework.lms.domain.common.error.ApiException
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

internal class TokenRefresherImpl(
    private val httpClient: HttpClient,
    private val tokenStore: TokenStore,
    private val authEventBus: AuthEventBus,
) : TokenRefresher {

    override suspend fun refresh(): TokenPair? {
        val current = tokenStore.getTokens() ?: return null
        return runSuspendCatching {
            httpClient.post("/api/v1/auth/refresh") {
                contentType(ContentType.Application.Json)
                setBody(RefreshTokenRequest(refreshToken = current.refreshToken))
            }.body<RefreshTokenResponse>()
        }.fold(
            onSuccess = { response ->
                val newTokens = TokenPair(response.accessToken, response.refreshToken)
                // A login or logout may have landed while the refresh was in flight; don't bring the old session back.
                newTokens.takeIf { tokenStore.replace(current.refreshToken, it) }
            },
            onFailure = { error ->
                // The server rejected the refresh token, so the session is over. A network failure keeps it.
                if (error is ApiException) {
                    tokenStore.clear()
                    authEventBus.triggerSessionExpiration()
                }
                null
            },
        )
    }
}
