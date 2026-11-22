package com.coursework.lms.domain.books.usecase

import com.coursework.lms.core.paging.PagingResult
import com.coursework.lms.domain.books.model.Book
import com.coursework.lms.domain.books.repository.BooksRepository

class GetMyAddedBooks(
    private var repository: BooksRepository
) {

    data class Params(
        val page: Int,
        val size: Int,
    )

    suspend operator fun invoke(params: Params): Result<PagingResult<Book>> {
        return repository.getMyAddedBooks(page = params.page, size = params.size)
    }
}
