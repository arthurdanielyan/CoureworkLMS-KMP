package com.coursework.lms.data.bookDetails

import com.coursework.lms.core.paging.PagingResult
import com.coursework.lms.core.utils.mapList
import com.coursework.lms.core.utils.runSuspendCatching
import com.coursework.lms.data.bookDetails.mapper.BookDetailsMapper
import com.coursework.lms.data.bookDetails.mapper.BookReviewMapper
import com.coursework.lms.data.bookDetails.mapper.ReviewSummaryMapper
import com.coursework.lms.data.bookDetails.request.ReviewRequest
import com.coursework.lms.data.common.mapper.NamedItemMapper
import com.coursework.lms.data.common.response.toPagingResult
import com.coursework.lms.domain.bookDetails.model.BookDetails
import com.coursework.lms.domain.bookDetails.model.reviews.BookReview
import com.coursework.lms.domain.bookDetails.model.reviews.BookReviewSummary
import com.coursework.lms.domain.bookDetails.repository.BookDetailsRepository
import com.coursework.lms.domain.common.model.NamedItem

internal class BookDetailsRepositoryImpl(
    private val bookDetailsApi: BookDetailsApi,
    private val namedItemMapper: NamedItemMapper,
    private val bookDetailsMapper: BookDetailsMapper,
    private val bookReviewMapper: BookReviewMapper,
    private val reviewSummaryMapper: ReviewSummaryMapper,
) : BookDetailsRepository {

    override suspend fun getCategories(): Result<List<NamedItem>> {
        return runSuspendCatching {
            namedItemMapper.mapList(bookDetailsApi.getCategories())
        }
    }

    override suspend fun getLanguages(): Result<List<NamedItem>> {
        return runSuspendCatching {
            namedItemMapper.mapList(bookDetailsApi.getLanguages())
        }
    }

    override suspend fun getOwners(): Result<List<NamedItem>> {
        return runSuspendCatching {
            namedItemMapper.mapList(bookDetailsApi.getOwners())
        }
    }

    override suspend fun getBookDetails(bookId: Long): Result<BookDetails> {
        return runSuspendCatching {
            bookDetailsMapper.map(bookDetailsApi.getBookDetails(bookId))
        }
    }

    override suspend fun getReviews(
        bookId: Long,
        stars: List<Int>,
        page: Int,
        size: Int,
    ): Result<PagingResult<BookReview>> {
        return runSuspendCatching {
            bookDetailsApi.getReviews(bookId, stars, page, size).toPagingResult(bookReviewMapper)
        }
    }

    override suspend fun getReviewSummary(bookId: Long): Result<BookReviewSummary> {
        return runSuspendCatching {
            reviewSummaryMapper.map(bookDetailsApi.getReviewSummary(bookId))
        }
    }

    override suspend fun saveMyReview(bookId: Long, stars: Int, text: String?): Result<BookReview> {
        return runSuspendCatching {
            val response = bookDetailsApi.saveMyReview(
                bookId = bookId,
                request = ReviewRequest(stars = stars, text = text?.takeIf { it.isNotBlank() }),
            )
            bookReviewMapper.map(response)
        }
    }

    override suspend fun deleteMyReview(bookId: Long): Result<Unit> {
        return runSuspendCatching {
            bookDetailsApi.deleteMyReview(bookId)
        }
    }

    override suspend fun deleteReview(reviewId: Long): Result<Unit> {
        return runSuspendCatching {
            bookDetailsApi.deleteReview(reviewId)
        }
    }
}
