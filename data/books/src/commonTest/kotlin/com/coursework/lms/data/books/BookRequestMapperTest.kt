package com.coursework.lms.data.books

import com.coursework.lms.data.books.mapper.BookRequestMapper
import com.coursework.lms.domain.books.model.BookDraft
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BookRequestMapperTest {

    private val mapper = BookRequestMapper()

    private val draft = BookDraft(
        title = "  Clean Code ",
        subtitle = " ",
        description = "Advice",
        authors = listOf(" Robert C. Martin ", "", "Kent Beck"),
        publisher = "Pearson",
        publicationYear = 2008,
        edition = "",
        categoryIds = listOf(2),
        languageId = 1,
    )

    @Test
    fun textIsTrimmed() {
        assertEquals("Clean Code", mapper.map(draft).title)
    }

    @Test
    fun blankOptionalTextIsLeftOut() {
        val request = mapper.map(draft)
        assertNull(request.subtitle)
        assertNull(request.edition)
    }

    @Test
    fun blankAuthorsAreDropped() {
        assertEquals(listOf("Robert C. Martin", "Kent Beck"), mapper.map(draft).authors)
    }

    @Test
    fun adminOnlyFieldsAreLeftOutForTeachers() {
        val request = mapper.map(draft)
        assertNull(request.totalCopies)
        assertNull(request.maxLoanDays)
    }
}
