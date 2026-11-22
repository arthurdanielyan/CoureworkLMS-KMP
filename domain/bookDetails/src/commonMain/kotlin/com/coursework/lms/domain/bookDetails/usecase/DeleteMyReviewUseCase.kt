package com.coursework.lms.domain.bookDetails.usecase

import com.coursework.lms.domain.bookDetails.repository.BookDetailsRepository

class DeleteMyReviewUseCase(
    private val repository: BookDetailsRepository,
) {

    suspend operator fun invoke(bookId: Long): Result<Unit> {
        return repository.deleteMyReview(bookId)
    }
}
