package com.coursework.lms.featureEditBook

import com.coursework.lms.domain.bookDetails.model.BookDetails
import com.coursework.lms.featureEditBook.impl.mapper.EditBookViewStateMapper
import kotlin.test.Test
import kotlin.test.assertEquals

class EditBookViewStateMapperTest {

    private val mapper = EditBookViewStateMapper()

    private fun book(pdfUrl: String?) = BookDetails(
        id = 202,
        title = "Overnight Test Book",
        subtitle = null,
        description = "Created by a test",
        authors = listOf("Martin Fowler"),
        publisher = "Pearson",
        publicationYear = 2024,
        edition = null,
        categories = emptyList(),
        language = "English",
        owner = null,
        pdfUrl = pdfUrl,
        coverImageUrl = null,
        totalCopies = 0,
        copiesAvailable = 0,
        isAvailable = false,
        maxLoanDays = 14,
        isFavourite = false,
        rating = null,
    )

    private val params = EditBookViewStateMapper.Params(
        allCategories = emptyList(),
        allLanguages = emptyList(),
        languageNames = emptyMap(),
        showCopiesInput = false,
    )

    @Test
    fun uploadedPdfIsNamedAfterTheBook() {
        val state = mapper.map(book(pdfUrl = "http://10.0.2.2:8080/api/v1/files/f22c6c21-a1fa"), params)
        assertEquals("Overnight Test Book.pdf", state.bookPdf.displayName)
    }

    @Test
    fun noPdfHasNoName() {
        assertEquals("", mapper.map(book(pdfUrl = null), params).bookPdf.displayName)
    }
}
