package com.coursework.lms.data.bookDetails

import com.coursework.lms.data.bookDetails.mapper.BookDetailsMapper
import com.coursework.lms.data.common.mapper.NamedItemMapper
import com.coursework.lms.data.bookDetails.response.BookDetailsResponse
import com.coursework.lms.data.common.response.NamedItemResponse
import com.coursework.lms.network.absoluteUrl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BookDetailsMapperTest {

    private fun details(owner: NamedItemResponse? = null, pdfUrl: String? = null) = BookDetailsResponse(
        id = 1,
        title = "Clean Code",
        subtitle = null,
        description = "Practical advice",
        authors = listOf(NamedItemResponse(1, "Robert C. Martin")),
        publisher = NamedItemResponse(1, "Pearson"),
        publicationYear = 2008,
        edition = null,
        categories = listOf(NamedItemResponse(2, "Software Engineering")),
        language = NamedItemResponse(1, "English"),
        owner = owner,
        pdfUrl = pdfUrl,
        coverImageUrl = null,
        totalCopies = 3,
        copiesAvailable = 2,
        available = true,
        maxLoanDays = 14,
        favourite = true,
        rating = null,
    )

    private val resolve: (String) -> String = { absoluteUrl(it, "http://h:8080") }

    private fun BookDetailsResponse.toBookDetails(resolveUrl: (String) -> String) =
        BookDetailsMapper(NamedItemMapper(), resolveUrl).map(this)

    @Test
    fun universityBookHasNoOwner() {
        assertNull(details(owner = null).toBookDetails(resolve).owner)
    }

    @Test
    fun pdfLinkIsAbsolute() {
        assertEquals(
            "http://h:8080/api/v1/files/9",
            details(pdfUrl = "/api/v1/files/9").toBookDetails(resolve).pdfUrl,
        )
    }

    @Test
    fun authorsAndPublisherAreNames() {
        val book = details().toBookDetails(resolve)
        assertEquals(listOf("Robert C. Martin"), book.authors)
        assertEquals("Pearson", book.publisher)
    }
}
