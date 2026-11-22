package com.coursework.featureSearchBooks.booksList

import com.coursework.lms.core.presentation.books.paging.BooksPagingSource
import com.coursework.lms.domain.common.model.PagingLimit
import com.coursework.lms.domain.books.model.SearchFilters
import com.coursework.lms.domain.books.usecase.GetBooksUseCase

class SearchBooksPagingSourceFactory(
    private val getBooksUseCase: GetBooksUseCase,
) {

    operator fun invoke(
        query: String,
        filters: SearchFilters
    ): BooksPagingSource {
        return BooksPagingSource(
            getBooks = { offset, limit ->
                getBooksUseCase(
                    GetBooksUseCase.Params(
                        query = query,
                        filters = filters,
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
