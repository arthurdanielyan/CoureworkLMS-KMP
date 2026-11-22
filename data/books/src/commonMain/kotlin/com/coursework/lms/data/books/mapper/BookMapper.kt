package com.coursework.lms.data.books.mapper

import com.coursework.lms.data.books.response.BookSummaryResponse
import com.coursework.lms.domain.books.model.Book
import com.coursework.lms.network.absoluteUrl

internal fun BookSummaryResponse.toBook(
    resolveUrl: (String) -> String = { absoluteUrl(it) },
): Book {
    return Book(
        id = id,
        title = title,
        subtitle = subtitle,
        authors = authors,
        publisher = publisher,
        hasPdfVersion = hasPdf,
        rating = rating?.toFloat(),
        coverImageUrl = coverImageUrl?.let(resolveUrl),
        isAvailable = available,
        isFavourite = favourite,
    )
}
