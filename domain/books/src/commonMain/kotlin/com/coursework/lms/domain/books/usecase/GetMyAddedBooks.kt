package com.coursework.lms.domain.books.usecase

import com.coursework.lms.domain.books.repository.BooksRepository
import com.coursework.lms.domain.common.model.PagingLimit
import com.coursework.lms.domain.books.model.BookPaginationResult

class GetMyAddedBooks(
    private var repository: BooksRepository
) {

    data class Params(
        val pagingLimit: PagingLimit,
    )

    suspend operator fun invoke(params: Params): Result<BookPaginationResult> {
        return repository.getMyAddedBooks(pagingLimit = params.pagingLimit)
    }
}