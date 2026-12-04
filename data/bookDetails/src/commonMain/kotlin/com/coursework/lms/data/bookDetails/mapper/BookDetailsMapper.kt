package com.coursework.lms.data.bookDetails.mapper

import com.coursework.lms.core.utils.Mapper
import com.coursework.lms.core.utils.mapList
import com.coursework.lms.data.bookDetails.response.BookDetailsResponse
import com.coursework.lms.data.common.mapper.NamedItemMapper
import com.coursework.lms.domain.bookDetails.model.BookDetails
import com.coursework.lms.network.absoluteUrl

internal class BookDetailsMapper(
    private val namedItemMapper: NamedItemMapper,
    private val resolveUrl: (String) -> String = { absoluteUrl(it) },
) : Mapper<BookDetailsResponse, BookDetails> {

    override fun map(from: BookDetailsResponse): BookDetails {
        return BookDetails(
            id = from.id,
            title = from.title,
            subtitle = from.subtitle,
            description = from.description,
            authors = from.authors.map { it.name },
            publisher = from.publisher?.name,
            publicationYear = from.publicationYear,
            edition = from.edition,
            categories = namedItemMapper.mapList(from.categories),
            language = from.language?.name,
            owner = from.owner?.let(namedItemMapper::map),
            pdfUrl = from.pdfUrl?.let(resolveUrl),
            coverImageUrl = from.coverImageUrl?.let(resolveUrl),
            totalCopies = from.totalCopies,
            copiesAvailable = from.copiesAvailable,
            isAvailable = from.available,
            maxLoanDays = from.maxLoanDays,
            isFavourite = from.favourite,
            rating = from.rating?.toFloat(),
        )
    }
}
