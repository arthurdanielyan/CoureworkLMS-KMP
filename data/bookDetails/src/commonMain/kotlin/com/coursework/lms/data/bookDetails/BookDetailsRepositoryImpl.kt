package com.coursework.lms.data.bookDetails

import com.coursework.lms.core.paging.PagingResult
import com.coursework.lms.core.utils.runSuspendCatching
import com.coursework.lms.data.bookDetails.mapper.toBookDetails
import com.coursework.lms.data.bookDetails.mapper.toBookReview
import com.coursework.lms.data.bookDetails.mapper.toSummary
import com.coursework.lms.data.bookDetails.request.ReviewRequest
import com.coursework.lms.data.common.response.toNamedItem
import com.coursework.lms.data.common.response.toPagingResult
import com.coursework.lms.domain.bookDetails.model.BookDetails
import com.coursework.lms.domain.bookDetails.model.ReserveBook
import com.coursework.lms.domain.bookDetails.model.reviews.BookReview
import com.coursework.lms.domain.bookDetails.model.reviews.BookReviewSummary
import com.coursework.lms.domain.bookDetails.repository.BookDetailsRepository
import com.coursework.lms.domain.common.model.NamedItem
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

internal class BookDetailsRepositoryImpl(
    private val bookDetailsApi: BookDetailsApi,
) : BookDetailsRepository {

    override suspend fun getCategories(): Result<List<NamedItem>> {
        return runSuspendCatching {
            bookDetailsApi.getCategories().map { it.toNamedItem() }
        }
    }

    override suspend fun getLanguages(): Result<List<NamedItem>> {
        return runSuspendCatching {
            bookDetailsApi.getLanguages().map { it.toNamedItem() }
        }
    }

    override suspend fun getOwners(): Result<List<NamedItem>> {
        return runSuspendCatching {
            bookDetailsApi.getOwners().map { it.toNamedItem() }
        }
    }

    override suspend fun getBookDetails(bookId: Long): Result<BookDetails> {
        return runSuspendCatching {
            bookDetailsApi.getBookDetails(bookId).toBookDetails()
        }
    }

    override suspend fun getReviews(
        bookId: Long,
        stars: List<Int>,
        page: Int,
        size: Int,
    ): Result<PagingResult<BookReview>> {
        return runSuspendCatching {
            bookDetailsApi.getReviews(bookId, stars, page, size).toPagingResult { it.toBookReview() }
        }
    }

    override suspend fun getReviewSummary(bookId: Long): Result<BookReviewSummary> {
        return runSuspendCatching {
            bookDetailsApi.getReviewSummary(bookId).toSummary()
        }
    }

    override suspend fun saveMyReview(bookId: Long, stars: Int, text: String?): Result<BookReview> {
        return runSuspendCatching {
            bookDetailsApi.saveMyReview(
                bookId = bookId,
                request = ReviewRequest(stars = stars, text = text?.takeIf { it.isNotBlank() }),
            ).toBookReview()
        }
    }

    override suspend fun deleteMyReview(bookId: Long): Result<Unit> {
        return runSuspendCatching {
            bookDetailsApi.deleteMyReview(bookId)
        }
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun getMaxReservationDate(bookId: Long): Result<LocalDate> {
        return runSuspendCatching {
            val maxLoanDays = bookDetailsApi.getBookDetails(bookId).maxLoanDays
            Clock.System.todayIn(TimeZone.currentSystemDefault()).plus(DatePeriod(days = maxLoanDays))
        }
    }

    override suspend fun reserveBook(bookId: Long, returnDate: LocalDate): Result<ReserveBook> {
        return Result.success(
            ReserveBook(
                bookId = bookId,
                isSuccess = true,
                displayMessage = "Your reservation has been placed. Return the book by $returnDate",
            )
        )
    }
}
