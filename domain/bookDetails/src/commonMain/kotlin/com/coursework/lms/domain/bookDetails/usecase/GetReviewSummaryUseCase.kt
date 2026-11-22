package com.coursework.lms.domain.bookDetails.usecase

import com.coursework.lms.domain.bookDetails.model.reviews.BookReviewSummary
import com.coursework.lms.domain.bookDetails.repository.BookDetailsRepository

class GetReviewSummaryUseCase(
    private val repository: BookDetailsRepository,
) {

    suspend operator fun invoke(bookId: Long): Result<BookReviewSummary> {
        return repository.getReviewSummary(bookId)
    }
}
