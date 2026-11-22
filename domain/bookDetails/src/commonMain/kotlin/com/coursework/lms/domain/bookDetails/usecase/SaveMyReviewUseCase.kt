package com.coursework.lms.domain.bookDetails.usecase

import com.coursework.lms.domain.bookDetails.model.reviews.BookReview
import com.coursework.lms.domain.bookDetails.repository.BookDetailsRepository

class SaveMyReviewUseCase(
    private val repository: BookDetailsRepository,
) {

    suspend operator fun invoke(bookId: Long, stars: Int, text: String?): Result<BookReview> {
        return repository.saveMyReview(bookId = bookId, stars = stars, text = text)
    }
}
