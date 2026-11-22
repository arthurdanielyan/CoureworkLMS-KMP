package com.coursework.lms.domain.bookDetails.usecase

import com.coursework.lms.core.paging.PagingResult
import com.coursework.lms.domain.bookDetails.model.reviews.BookReview
import com.coursework.lms.domain.bookDetails.repository.BookDetailsRepository

class GetBookReviewsUseCase(
    val repository: BookDetailsRepository
) {

    data class Params(
        val bookId: Long,
        val stars: List<Int> = emptyList(),
        val page: Int,
        val size: Int,
    )

    suspend operator fun invoke(params: Params): Result<PagingResult<BookReview>> {
        return repository.getReviews(
            bookId = params.bookId,
            stars = params.stars,
            page = params.page,
            size = params.size,
        )
    }
}
