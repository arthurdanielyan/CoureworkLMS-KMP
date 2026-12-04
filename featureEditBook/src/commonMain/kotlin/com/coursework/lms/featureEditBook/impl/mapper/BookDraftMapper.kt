package com.coursework.lms.featureEditBook.impl.mapper

import com.coursework.lms.core.utils.Mapper
import com.coursework.lms.domain.books.model.BookDraft
import com.coursework.lms.featureEditBook.api.EditBookDetailsViewState

internal class BookDraftMapper : Mapper<EditBookDetailsViewState, BookDraft> {

    override fun map(from: EditBookDetailsViewState): BookDraft {
        return BookDraft(
            title = from.titleInput,
            subtitle = from.subtitleInput,
            description = from.descriptionInput,
            authors = from.authorsInput.split(',').map { it.trim() }.filter { it.isNotEmpty() },
            publisher = from.publisherInput,
            publicationYear = from.publicationYearInput.toIntOrNull(),
            edition = from.editionInput,
            categoryIds = from.categories.filter { it.isSelected }.map { it.id },
            languageId = from.languages.firstOrNull { it.isSelected }?.id,
            totalCopies = if (from.showCopiesInput) from.totalCopiesInput.toIntOrNull() else null,
            maxLoanDays = if (from.showCopiesInput) from.maxLoanDaysInput.toIntOrNull() else null,
        )
    }
}
