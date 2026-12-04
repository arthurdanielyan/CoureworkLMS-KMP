package com.coursework.lms.data.books.mapper

import com.coursework.lms.core.utils.Mapper
import com.coursework.lms.data.books.request.BookRequest
import com.coursework.lms.domain.books.model.BookDraft

internal class BookRequestMapper : Mapper<BookDraft, BookRequest> {

    override fun map(from: BookDraft): BookRequest {
        return BookRequest(
            title = from.title.trim(),
            subtitle = from.subtitle?.trim()?.takeIf { it.isNotEmpty() },
            description = from.description.trim(),
            authors = from.authors.map { it.trim() }.filter { it.isNotEmpty() },
            publisher = from.publisher.trim(),
            publicationYear = from.publicationYear,
            edition = from.edition?.trim()?.takeIf { it.isNotEmpty() },
            categoryIds = from.categoryIds,
            languageId = from.languageId,
            totalCopies = from.totalCopies,
            maxLoanDays = from.maxLoanDays,
        )
    }
}
