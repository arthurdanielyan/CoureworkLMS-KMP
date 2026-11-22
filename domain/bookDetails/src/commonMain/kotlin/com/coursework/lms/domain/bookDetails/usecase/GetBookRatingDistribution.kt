package com.coursework.lms.domain.bookDetails.usecase

import com.coursework.lms.domain.bookDetails.repository.BookDetailsRepository
import com.coursework.lms.domain.bookDetails.model.reviews.BookRatingDistribution

class GetBookRatingDistribution(
    private val repository: BookDetailsRepository,
) {

    suspend operator fun invoke(bookId: Long): Result<BookRatingDistribution> {
        return repository.getBookRatingDistribution(bookId)
    }
}