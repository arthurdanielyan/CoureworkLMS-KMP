package com.coursework.lms.domain.bookDetails.usecase

import com.coursework.lms.domain.bookDetails.repository.BookDetailsRepository
import com.coursework.lms.domain.bookDetails.model.BookReviewPaginationResult
import com.coursework.lms.domain.common.model.PagingLimit

class GetBookReviewsUseCase(
    val repository: BookDetailsRepository
) {

    data class Params(
        val bookId: Long,
        val filterId: Int? = null,
        val pagingLimit: PagingLimit,
    )

    suspend operator fun invoke(params: Params): Result<BookReviewPaginationResult> {
        return repository.getReviews(
            bookId = params.bookId,
            pagingLimit = params.pagingLimit,
        )
    }
}
