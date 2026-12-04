package com.coursework.lms.domain.bookDetails.usecase

import com.coursework.lms.domain.bookDetails.repository.BookDetailsRepository

class DeleteReviewUseCase(
    private val repository: BookDetailsRepository,
) {

    suspend operator fun invoke(reviewId: Long): Result<Unit> {
        return repository.deleteReview(reviewId)
    }
}
