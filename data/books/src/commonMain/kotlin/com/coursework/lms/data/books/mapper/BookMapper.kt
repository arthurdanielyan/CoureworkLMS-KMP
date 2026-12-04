package com.coursework.lms.data.books.mapper

import com.coursework.lms.core.utils.Mapper
import com.coursework.lms.data.books.response.BookSummaryResponse
import com.coursework.lms.domain.books.model.Book
import com.coursework.lms.network.absoluteUrl

internal class BookMapper(
    private val resolveUrl: (String) -> String = { absoluteUrl(it) },
) : Mapper<BookSummaryResponse, Book> {

    override fun map(from: BookSummaryResponse): Book {
        return Book(
            id = from.id,
            title = from.title,
            subtitle = from.subtitle,
            authors = from.authors,
            publisher = from.publisher,
            hasPdfVersion = from.hasPdf,
            rating = from.rating?.toFloat(),
            coverImageUrl = from.coverImageUrl?.let(resolveUrl),
            isAvailable = from.available,
            isFavourite = from.favourite,
        )
    }
}
