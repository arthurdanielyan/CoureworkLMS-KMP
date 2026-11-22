package com.coursework.lms.core.presentation.books.mapper

import com.coursework.lms.core.presentation.books.BookViewState
import com.coursework.lms.core.presentation.viewState.toComposeList
import com.coursework.lms.domain.books.model.Book
import com.coursework.lms.core.utils.Mapper

class BookViewStateMapper : Mapper<Book, BookViewState> {

    override fun map(from: Book): BookViewState {
        return BookViewState(
            id = from.id,
            title = from.title,
            subtitle = from.subtitle,
            authors = from.authors.toComposeList(),
            publisher = from.publisher,
            hasPdfVersion = from.hasPdfVersion,
            rating = from.rating,
            coverImageUrl = from.coverImageUrl,
        )
    }
}