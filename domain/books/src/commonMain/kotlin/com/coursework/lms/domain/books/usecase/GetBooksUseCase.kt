package com.coursework.lms.domain.books.usecase

import com.coursework.lms.domain.books.repository.BooksRepository
import com.coursework.lms.domain.common.model.PagingLimit
import com.coursework.lms.domain.books.model.SearchFilters
import com.coursework.lms.domain.books.model.BookPaginationResult

class GetBooksUseCase(
    private val repository: BooksRepository
) {

    data class Params(
        val query: String,
        val filters: SearchFilters,
        val pagingLimit: PagingLimit,
    )

    suspend operator fun invoke(params: Params): Result<BookPaginationResult> {
        return repository.getBooks(
            query = params.query,
            filters = params.filters,
            pagingLimit = params.pagingLimit,
        )
    }
}