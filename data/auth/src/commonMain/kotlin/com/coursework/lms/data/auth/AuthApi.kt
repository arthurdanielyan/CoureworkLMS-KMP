package com.coursework.lms.data.auth

import com.coursework.lms.data.auth.request.LoginBody
import com.coursework.lms.data.auth.request.LogoutBody
import com.coursework.lms.data.auth.response.PendingRegistrationResponse
import com.coursework.lms.data.auth.request.ResendCodeBody
import com.coursework.lms.data.auth.request.StartRegistrationBody
import com.coursework.lms.data.auth.response.TokenPairResponse
import com.coursework.lms.data.auth.request.VerifyCodeBody
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

internal class AuthApi(
    private val httpClient: HttpClient,
) {

    suspend fun startRegistration(body: StartRegistrationBody): PendingRegistrationResponse {
        return post("/api/v1/auth/registrations", body)
    }

    suspend fun resendCode(body: ResendCodeBody): PendingRegistrationResponse {
        return post("/api/v1/auth/registrations/resend", body)
    }

    suspend fun verifyCode(body: VerifyCodeBody): TokenPairResponse {
        return post("/api/v1/auth/registrations/verify", body)
    }

    suspend fun login(body: LoginBody): TokenPairResponse {
        return post("/api/v1/auth/login", body)
    }

    suspend fun logout(body: LogoutBody) {
        httpClient.post("/api/v1/auth/logout") {
            contentType(ContentType.Application.Json)
            setBody(body)
        }
    }

    private suspend inline fun <reified B, reified R> post(
        path: String,
        body: B,
    ): R {
        return httpClient.post(path) {
            contentType(ContentType.Application.Json)
            setBody(body)
        }.body()
    }
}
