package com.coursework.lms.data.user

import com.coursework.lms.data.user.response.AccountResponse
import com.coursework.lms.data.user.response.ChangePasswordRequest
import com.coursework.lms.data.user.response.RenameRequest
import com.coursework.lms.data.user.response.TokenPairResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

internal class UserApi(
    private val httpClient: HttpClient,
) {

    suspend fun getMe(): AccountResponse {
        return httpClient.get("/api/v1/me").body()
    }

    suspend fun rename(request: RenameRequest): AccountResponse {
        return httpClient.put("/api/v1/me/name") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun changePassword(request: ChangePasswordRequest): TokenPairResponse {
        return httpClient.post("/api/v1/me/password") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }
}
