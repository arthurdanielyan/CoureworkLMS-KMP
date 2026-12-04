package com.coursework.lms.featureEditBook

import com.coursework.lms.core.presentation.filters.FilterViewState
import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.toComposeList
import com.coursework.lms.featureEditBook.api.EditBookDetailsViewState
import com.coursework.lms.featureEditBook.impl.mapper.BookDraftMapper
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class BookDraftMapperTest {

    private val mapper = BookDraftMapper()

    private fun chip(id: Int, isSelected: Boolean) =
        FilterViewState(id = id, displayName = StringValue.RawString("$id"), isSelected = isSelected)

    private val form = EditBookDetailsViewState(
        titleInput = "Clean Code",
        descriptionInput = "Advice",
        authors = listOf("Robert C. Martin", "Kent Beck").toComposeList(),
        publisherInput = "Pearson",
        publicationYearInput = "2008",
        categories = listOf(chip(1, false), chip(2, true), chip(3, true)).toComposeList(),
        languages = listOf(chip(1, false), chip(2, true)).toComposeList(),
    )

    @Test
    fun authorChipsAreSent() {
        assertEquals(listOf("Robert C. Martin", "Kent Beck"), mapper.map(form).authors)
    }

    @Test
    fun uncommittedAuthorIsNotLost() {
        assertEquals(
            listOf("Robert C. Martin", "Kent Beck", "Martin Fowler"),
            mapper.map(form.copy(authorInput = " Martin Fowler ")).authors,
        )
    }

    @Test
    fun selectedCategoriesAndLanguage() {
        val draft = mapper.map(form)
        assertEquals(listOf(2, 3), draft.categoryIds)
        assertEquals(2, draft.languageId)
    }

    @Test
    fun yearIsParsed() {
        assertEquals(2008, mapper.map(form).publicationYear)
        assertNull(mapper.map(form.copy(publicationYearInput = "")).publicationYear)
    }

    @Test
    fun adminSendsCopiesAndLoanLength() {
        val draft = mapper.map(form.copy(showCopiesInput = true, totalCopiesInput = "6", maxLoanDaysInput = "14"))
        assertEquals(6, draft.totalCopies)
        assertEquals(14, draft.maxLoanDays)
    }

    @Test
    fun teacherNeverSendsCopiesOrLoanLength() {
        val draft = mapper.map(form.copy(showCopiesInput = false, totalCopiesInput = "6", maxLoanDaysInput = "14"))
        assertNull(draft.totalCopies)
        assertNull(draft.maxLoanDays)
    }

    @Test
    fun noLanguageSelectedIsRejected() {
        assertFailsWith<IllegalStateException> {
            mapper.map(form.copy(languages = emptyList<FilterViewState>().toComposeList()))
        }
    }
}
