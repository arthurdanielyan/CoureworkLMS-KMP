package com.coursework.lms.data.bookDetails.mapper

import com.coursework.lms.data.bookDetails.response.BookDetailsResponse
import com.coursework.lms.data.common.response.toNamedItem
import com.coursework.lms.domain.bookDetails.model.BookDetails
import com.coursework.lms.network.absoluteUrl

internal fun BookDetailsResponse.toBookDetails(
    resolveUrl: (String) -> String = { absoluteUrl(it) },
): BookDetails {
    return BookDetails(
        id = id,
        title = title,
        subtitle = subtitle,
        description = description,
        authors = authors.map { it.name },
        publisher = publisher?.name,
        publicationYear = publicationYear,
        edition = edition,
        categories = categories.map { it.toNamedItem() },
        language = language?.name,
        owner = owner?.toNamedItem(),
        pdfUrl = pdfUrl?.let(resolveUrl),
        coverImageUrl = coverImageUrl?.let(resolveUrl),
        totalCopies = totalCopies,
        copiesAvailable = copiesAvailable,
        isAvailable = available,
        maxLoanDays = maxLoanDays,
        isFavourite = favourite,
        rating = rating?.toFloat(),
    )
}
