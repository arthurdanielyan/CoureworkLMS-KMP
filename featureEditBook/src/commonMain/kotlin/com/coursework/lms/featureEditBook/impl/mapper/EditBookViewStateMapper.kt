package com.coursework.lms.featureEditBook.impl.mapper

import com.coursework.lms.core.presentation.filters.FilterViewState
import com.coursework.lms.core.presentation.viewState.toComposeList
import com.coursework.lms.core.utils.ParameterizedMapper
import com.coursework.lms.domain.bookDetails.model.BookDetails
import com.coursework.lms.featureEditBook.api.BookPdfViewState
import com.coursework.lms.featureEditBook.api.CoverImageViewState
import com.coursework.lms.featureEditBook.api.EditBookDetailsViewState

internal class EditBookViewStateMapper
    : ParameterizedMapper<BookDetails, EditBookViewStateMapper.Params, EditBookDetailsViewState> {

    data class Params(
        val allCategories: List<FilterViewState>,
        val allLanguages: List<FilterViewState>,
        val languageNames: Map<Int, String>,
        val showCopiesInput: Boolean,
    )

    override fun map(from: BookDetails, params: Params): EditBookDetailsViewState {
        val bookCategories = from.categories.map { it.id }
        return EditBookDetailsViewState(
            titleInput = from.title,
            subtitleInput = from.subtitle.orEmpty(),
            descriptionInput = from.description,
            authors = from.authors.toComposeList(),
            publisherInput = from.publisher.orEmpty(),
            publicationYearInput = from.publicationYear?.toString().orEmpty(),
            editionInput = from.edition.orEmpty(),
            categories = params.allCategories.map { category ->
                category.copy(isSelected = bookCategories.contains(category.id))
            }.toComposeList(),
            languages = params.allLanguages.map { language ->
                language.copy(isSelected = params.languageNames[language.id] == from.language)
            }.toComposeList(),
            bookPdf = BookPdfViewState(
                pdfUrl = from.pdfUrl,
                displayName = if (from.pdfUrl != null) "${from.title}.pdf" else "",
            ),
            coverImage = CoverImageViewState(
                url = from.coverImageUrl,
            ),
            showCopiesInput = params.showCopiesInput,
            totalCopiesInput = from.totalCopies.toString(),
            maxLoanDaysInput = from.maxLoanDays.toString(),
        )
    }
}
