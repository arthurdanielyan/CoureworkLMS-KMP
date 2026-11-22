package com.coursework.featureMyAddedBooks.presentation

import com.coursework.lms.core.presentation.books.paging.BooksPagingSource
import com.coursework.lms.domain.common.model.PagingLimit
import com.coursework.lms.domain.books.usecase.GetMyAddedBooks

class MyAddedBooksPagingSourceFactory(
    private val getMyAddedBooks: GetMyAddedBooks,
) {

    operator fun invoke(): BooksPagingSource {
        return BooksPagingSource(
            getBooks = { offset, limit ->
                getMyAddedBooks(
                    GetMyAddedBooks.Params(
                        pagingLimit = PagingLimit(
                            offset = offset,
                            limit = limit,
                        )
                    )
                )
            }
        )
    }
}