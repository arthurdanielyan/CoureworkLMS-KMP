package com.coursework.lms.data.admin

import com.coursework.lms.data.admin.response.AddTeacherEmailRequest
import com.coursework.lms.data.admin.response.CatalogItemRequest
import com.coursework.lms.data.admin.response.ChangeRoleRequest
import com.coursework.lms.data.admin.response.TeacherEmailResponse
import com.coursework.lms.data.admin.response.UserSummaryResponse
import com.coursework.lms.data.common.response.NamedItemResponse
import com.coursework.lms.data.common.response.PageResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

internal class AdminApi(
    private val httpClient: HttpClient,
) {

    suspend fun getUsers(query: String, page: Int, size: Int): PageResponse<UserSummaryResponse> {
        return httpClient.get("/api/v1/users") {
            if (query.isNotBlank()) parameter("q", query.trim())
            parameter("page", page)
            parameter("size", size)
        }.body()
    }

    suspend fun changeRole(userId: Long, request: ChangeRoleRequest): UserSummaryResponse {
        return httpClient.put("/api/v1/users/$userId/role") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun deleteUser(userId: Long) {
        httpClient.delete("/api/v1/users/$userId")
    }

    suspend fun getTeacherEmails(page: Int, size: Int): PageResponse<TeacherEmailResponse> {
        return httpClient.get("/api/v1/teacher-emails") {
            parameter("page", page)
            parameter("size", size)
        }.body()
    }

    suspend fun addTeacherEmail(request: AddTeacherEmailRequest): TeacherEmailResponse {
        return httpClient.post("/api/v1/teacher-emails") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun removeTeacherEmail(id: Long) {
        httpClient.delete("/api/v1/teacher-emails/$id")
    }

    suspend fun addCatalogItem(path: String, request: CatalogItemRequest): NamedItemResponse {
        return httpClient.post("/api/v1/$path") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun renameCatalogItem(path: String, id: Int, request: CatalogItemRequest): NamedItemResponse {
        return httpClient.put("/api/v1/$path/$id") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun deleteCatalogItem(path: String, id: Int) {
        httpClient.delete("/api/v1/$path/$id")
    }
}
