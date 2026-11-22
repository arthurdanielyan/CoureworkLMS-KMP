package com.coursework.lms.data.bookDetails

import com.coursework.lms.data.common.MockData
import com.coursework.lms.data.bookDetails.mapper.NamedItemResponseMapper
import com.coursework.lms.data.bookDetails.mapper.ReserveBookResponseMapper
import com.coursework.lms.data.bookDetails.response.ReserveBookResponse
import com.coursework.lms.domain.bookDetails.repository.BookDetailsRepository
import com.coursework.lms.domain.bookDetails.model.BookDetails
import com.coursework.lms.domain.bookDetails.model.BookReviewPaginationResult
import com.coursework.lms.domain.common.model.NamedItem
import com.coursework.lms.domain.bookDetails.model.ReserveBook
import com.coursework.lms.domain.bookDetails.model.reviews.BookRatingDistribution
import com.coursework.lms.domain.common.model.PagingLimit
import com.coursework.lms.core.utils.mapList
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDate

class DummyBookDetailsRepository(
    private val namedItemResponseMapper: NamedItemResponseMapper,
    private val reserveBookResponseMapper: ReserveBookResponseMapper,
) : BookDetailsRepository {

    override suspend fun getCategories(): Result<List<NamedItem>> {
        return runCatching {
            namedItemResponseMapper.mapList(MockData.Categories)
        }
    }

    override suspend fun getLanguages(): Result<List<NamedItem>> {
        return runCatching {
            namedItemResponseMapper.mapList(MockData.Languages)
        }
    }

    override suspend fun getTeachers(): Result<List<NamedItem>> {
        return runCatching {
            namedItemResponseMapper.mapList(MockData.Teachers)
        }
    }

    override suspend fun getMaxReservationDate(bookId: Long): Result<LocalDate> {
        return runCatching { // Mock implementation
            LocalDate(2026, 2, 15)
        }
    }

    override suspend fun reserveBook(bookId: Long, returnDate: LocalDate): Result<ReserveBook> {
        return runCatching { // Mock implementation
            reserveBookResponseMapper(
                ReserveBookResponse(
                    bookId = 1,
                    isSuccess = true,
                    displayMessage = "Your reservation has been placed. You have 24 hours to take the book. Return the book by 15 Feb 2026"
                )
            )
        }
    }

    override suspend fun getBookDetails(bookId: Long): Result<BookDetails> {
        return runCatching {
            MockData.bookDetails.first { it.id == bookId }
        }
    }

    override suspend fun getReviews(
        bookId: Long,
        pagingLimit: PagingLimit
    ): Result<BookReviewPaginationResult> {
        return runCatching {
            delay(500) // Simulate loading
            BookReviewPaginationResult(
                reviews = MockData.BookReviews.subList(
                    fromIndex = pagingLimit.offset,
                    toIndex = (pagingLimit.offset + pagingLimit.limit).coerceAtMost(MockData.BookReviews.size)
                ),
                isEndReached = pagingLimit.offset + pagingLimit.limit >= MockData.BookReviews.size,
            )
        }
    }

    override suspend fun getBookRatingDistribution(bookId: Long): Result<BookRatingDistribution> {
        return runCatching {
            MockData.BookRatingDistribution
        }
    }
}