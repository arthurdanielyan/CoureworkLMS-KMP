package com.coursework.lms.domain.bookDetails.usecase

import com.coursework.lms.domain.bookDetails.repository.BookDetailsRepository
import com.coursework.lms.domain.bookDetails.model.BookDetails

class GetBookDetailsUseCase(
    private val repository: BookDetailsRepository
) {

    suspend operator fun invoke(bookId: Long): Result<BookDetails> {
        return repository.getBookDetails(bookId)
    }
}