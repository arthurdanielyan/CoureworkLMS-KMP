package com.coursework.lms.data.books

import com.coursework.lms.data.books.mapper.BooksQueryMapper
import com.coursework.lms.domain.books.model.SearchFilters
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BooksQueryTest {

    private val mapper = BooksQueryMapper()

    private fun booksQueryParameters(query: String, filters: SearchFilters, page: Int, size: Int) =
        mapper.map(filters, BooksQueryMapper.Params(query = query, page = page, size = size))

    @Test
    fun emptyFiltersSendOnlyPaging() {
        assertEquals(
            listOf("page" to "2", "size" to "20"),
            booksQueryParameters(query = "", filters = SearchFilters(), page = 2, size = 20),
        )
    }

    @Test
    fun blankTextFiltersAreLeftOut() {
        val params = booksQueryParameters(query = "  ", filters = SearchFilters(author = " "), page = 0, size = 20)
        assertEquals(listOf("page" to "0", "size" to "20"), params)
    }

    @Test
    fun everyFilterIsSent() {
        val params = booksQueryParameters(
            query = "kotlin",
            filters = SearchFilters(
                author = "Martin",
                publicationYear = 2008,
                selectedCategoryIds = listOf(1, 2),
                selectedLanguageIds = listOf(3),
                isAvailable = false,
                selectedOwnerIds = listOf(4),
                includeUniversityBooks = true,
            ),
            page = 0,
            size = 20,
        )
        val expected = listOf(
            "q" to "kotlin",
            "author" to "Martin",
            "publication_year" to "2008",
            "category_id" to "1",
            "category_id" to "2",
            "language_id" to "3",
            "available" to "false",
            "owner_id" to "4",
            "university" to "true",
        )
        assertTrue(params.containsAll(expected), "missing ${expected - params.toSet()}")
    }
}
