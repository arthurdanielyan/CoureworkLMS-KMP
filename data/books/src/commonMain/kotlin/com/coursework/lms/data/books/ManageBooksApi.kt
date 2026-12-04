package com.coursework.lms.data.books

import com.coursework.lms.data.books.request.BookIdResponse
import com.coursework.lms.data.books.request.BookRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import com.coursework.lms.data.common.response.NamedItemResponse
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.contentType

internal class ManageBooksApi(
    private val httpClient: HttpClient,
) {

    suspend fun createBook(request: BookRequest): BookIdResponse {
        return httpClient.post("/api/v1/books") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun updateBook(bookId: Long, request: BookRequest) {
        httpClient.put("/api/v1/books/$bookId") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }
    }

    suspend fun deleteBook(bookId: Long) {
        httpClient.delete("/api/v1/books/$bookId")
    }

    suspend fun uploadFile(bookId: Long, kind: String, bytes: ByteArray, fileName: String, contentType: String) {
        httpClient.submitFormWithBinaryData(
            url = "/api/v1/books/$bookId/$kind",
            formData = formData {
                append(
                    key = "file",
                    value = bytes,
                    headers = Headers.build {
                        append(HttpHeaders.ContentType, contentType)
                        append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                    },
                )
            },
        ) {
            method = HttpMethod.Put
        }
    }

    suspend fun removeFile(bookId: Long, kind: String) {
        httpClient.delete("/api/v1/books/$bookId/$kind")
    }

    suspend fun searchAuthors(query: String, limit: Int): List<NamedItemResponse> {
        return httpClient.get("/api/v1/authors") {
            parameter("q", query)
            parameter("limit", limit)
        }.body()
    }
}
