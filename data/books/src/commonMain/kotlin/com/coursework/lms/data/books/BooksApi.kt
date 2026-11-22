package com.coursework.lms.data.books

import com.coursework.lms.data.books.response.BookSummaryResponse
import com.coursework.lms.data.common.response.PageResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.put

internal class BooksApi(
    private val httpClient: HttpClient,
) {

    suspend fun getBooks(parameters: List<Pair<String, String>>): PageResponse<BookSummaryResponse> {
        return httpClient.get("/api/v1/books") {
            parameters.forEach { (name, value) -> parameter(name, value) }
        }.body()
    }

    suspend fun getMyBooks(page: Int, size: Int): PageResponse<BookSummaryResponse> {
        return httpClient.get("/api/v1/books/mine") {
            parameter("page", page)
            parameter("size", size)
        }.body()
    }

    suspend fun getFavourites(page: Int, size: Int): PageResponse<BookSummaryResponse> {
        return httpClient.get("/api/v1/favourites") {
            parameter("page", page)
            parameter("size", size)
        }.body()
    }

    suspend fun addFavourite(bookId: Long) {
        httpClient.put("/api/v1/favourites/$bookId")
    }

    suspend fun removeFavourite(bookId: Long) {
        httpClient.delete("/api/v1/favourites/$bookId")
    }
}
