package com.coursework.lms.data.books

import com.coursework.lms.data.books.mapper.BookMapper
import com.coursework.lms.data.books.response.BookSummaryResponse
import com.coursework.lms.network.absoluteUrl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BookMapperTest {

    private fun summary(rating: Double? = 4.7, cover: String? = null) = BookSummaryResponse(
        id = 1,
        title = "Clean Code",
        subtitle = null,
        authors = listOf("Robert C. Martin"),
        publisher = "Pearson",
        hasPdf = true,
        rating = rating,
        coverImageUrl = cover,
        available = true,
        favourite = false,
    )

    private val resolve: (String) -> String = { absoluteUrl(it, "http://h:8080") }

    private fun BookSummaryResponse.toBook(resolveUrl: (String) -> String) = BookMapper(resolveUrl).map(this)

    @Test
    fun bookWithoutReviewsHasNoRating() {
        assertNull(summary(rating = null).toBook(resolve).rating)
    }

    @Test
    fun relativeCoverIsResolved() {
        assertEquals(
            "http://h:8080/api/v1/files/7",
            summary(cover = "/api/v1/files/7").toBook(resolve).coverImageUrl,
        )
    }

    @Test
    fun missingCoverStaysNull() {
        assertNull(summary(cover = null).toBook(resolve).coverImageUrl)
    }
}
