package com.coursework.lms.domain.books.usecase

import com.coursework.lms.core.paging.PagingResult
import com.coursework.lms.domain.books.model.Book
import com.coursework.lms.domain.books.model.SearchFilters
import com.coursework.lms.domain.books.repository.BooksRepository

class GetBooksUseCase(
    private val repository: BooksRepository
) {

    data class Params(
        val query: String,
        val filters: SearchFilters,
        val page: Int,
        val size: Int,
    )

    suspend operator fun invoke(params: Params): Result<PagingResult<Book>> {
        return repository.getBooks(
            query = params.query,
            filters = params.filters,
            page = params.page,
            size = params.size,
        )
    }
}
