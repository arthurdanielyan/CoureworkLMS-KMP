package com.coursework.lms.featureBookDetails.impl.details.impl.mapper

import com.coursework.lms.core.presentation.viewState.toComposeList
import com.coursework.lms.core.utils.Mapper
import com.coursework.lms.domain.bookDetails.model.BookDetails
import com.coursework.lms.featureBookDetails.impl.details.api.BookDetailsViewState

internal class BookDetailsViewStateMapper : Mapper<BookDetails, BookDetailsViewState> {

    override fun map(from: BookDetails): BookDetailsViewState {
        return BookDetailsViewState(
            id = from.id,
            title = from.title,
            subtitle = from.subtitle,
            description = from.description,
            authors = from.authors.toComposeList(),
            publisher = from.publisher,
            publicationYear = from.publicationYear,
            edition = from.edition,
            categories = from.categories.map { it.displayName }.toComposeList(),
            hasPdfVersion = from.hasPdfVersion,
            pdfUrl = from.pdfUrl,
            coverImageUrl = from.coverImageUrl,
            totalCopies = from.totalCopies,
            copiesAvailable = from.copiesAvailable,
            language = from.language,
            owner = from.owner?.displayName,
            isFavourite = from.isFavourite,
            isAvailable = from.isAvailable,
            maxLoanDays = from.maxLoanDays,
            rating = from.rating,
        )
    }
}
