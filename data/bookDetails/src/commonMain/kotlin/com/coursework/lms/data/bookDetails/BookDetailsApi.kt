package com.coursework.lms.data.bookDetails

import com.coursework.lms.data.bookDetails.request.ReviewRequest
import com.coursework.lms.data.bookDetails.response.BookDetailsResponse
import com.coursework.lms.data.bookDetails.response.ReviewResponse
import com.coursework.lms.data.bookDetails.response.ReviewSummaryResponse
import com.coursework.lms.data.common.response.NamedItemResponse
import com.coursework.lms.data.common.response.PageResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

internal class BookDetailsApi(
    private val httpClient: HttpClient,
) {

    suspend fun getBookDetails(bookId: Long): BookDetailsResponse {
        return httpClient.get("/api/v1/books/$bookId").body()
    }

    suspend fun getCategories(): List<NamedItemResponse> {
        return httpClient.get("/api/v1/categories").body()
    }

    suspend fun getLanguages(): List<NamedItemResponse> {
        return httpClient.get("/api/v1/languages").body()
    }

    suspend fun getOwners(): List<NamedItemResponse> {
        return httpClient.get("/api/v1/books/owners").body()
    }

    suspend fun getReviews(
        bookId: Long,
        stars: List<Int>,
        page: Int,
        size: Int,
    ): PageResponse<ReviewResponse> {
        return httpClient.get("/api/v1/books/$bookId/reviews") {
            stars.forEach { parameter("stars", it) }
            parameter("page", page)
            parameter("size", size)
        }.body()
    }

    suspend fun getReviewSummary(bookId: Long): ReviewSummaryResponse {
        return httpClient.get("/api/v1/books/$bookId/reviews/summary").body()
    }

    suspend fun saveMyReview(bookId: Long, request: ReviewRequest): ReviewResponse {
        return httpClient.put("/api/v1/books/$bookId/reviews/mine") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun deleteMyReview(bookId: Long) {
        httpClient.delete("/api/v1/books/$bookId/reviews/mine")
    }

    suspend fun deleteReview(reviewId: Long) {
        httpClient.delete("/api/v1/reviews/$reviewId")
    }
}
