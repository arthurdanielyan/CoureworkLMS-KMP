package com.coursework.lms.domain.books.usecase

import com.coursework.lms.domain.books.repository.BooksRepository

class SetFavouriteUseCase(
    private val repository: BooksRepository
) {

    suspend operator fun invoke(bookId: Long, isFavourite: Boolean): Result<Unit> {
        return repository.setFavourite(bookId = bookId, isFavourite = isFavourite)
    }
}
