package com.coursework.lms.featureEditBook.impl.mapper

import com.coursework.lms.core.utils.Mapper
import com.coursework.lms.domain.books.model.BookDraft
import com.coursework.lms.featureEditBook.api.EditBookDetailsViewState
import com.coursework.lms.featureEditBook.impl.withAuthor

internal class BookDraftMapper : Mapper<EditBookDetailsViewState, BookDraft> {

    override fun map(from: EditBookDetailsViewState): BookDraft {
        return BookDraft(
            title = from.titleInput,
            subtitle = from.subtitleInput,
            description = from.descriptionInput,
            authors = from.authors.withAuthor(from.authorInput),
            publisher = from.publisherInput,
            publicationYear = from.publicationYearInput.toIntOrNull(),
            edition = from.editionInput,
            categoryIds = from.categories.filter { it.isSelected }.map { it.id },
            languageId = checkNotNull(from.languages.firstOrNull { it.isSelected }?.id),
            totalCopies = if (from.showCopiesInput) from.totalCopiesInput.toIntOrNull() else null,
            maxLoanDays = if (from.showCopiesInput) from.maxLoanDaysInput.toIntOrNull() else null,
        )
    }
}
