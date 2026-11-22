package com.coursework.lms.domain.bookDetails.repository

import com.coursework.lms.core.paging.PagingResult
import com.coursework.lms.domain.bookDetails.model.BookDetails
import com.coursework.lms.domain.bookDetails.model.ReserveBook
import com.coursework.lms.domain.bookDetails.model.reviews.BookReview
import com.coursework.lms.domain.bookDetails.model.reviews.BookReviewSummary
import com.coursework.lms.domain.common.model.NamedItem
import kotlinx.datetime.LocalDate

interface BookDetailsRepository {

    suspend fun getCategories(): Result<List<NamedItem>>

    suspend fun getLanguages(): Result<List<NamedItem>>

    suspend fun getOwners(): Result<List<NamedItem>>

    suspend fun getBookDetails(bookId: Long): Result<BookDetails>

    suspend fun getReviews(
        bookId: Long,
        stars: List<Int>,
        page: Int,
        size: Int,
    ): Result<PagingResult<BookReview>>

    suspend fun getReviewSummary(bookId: Long): Result<BookReviewSummary>

    suspend fun saveMyReview(bookId: Long, stars: Int, text: String?): Result<BookReview>

    suspend fun deleteMyReview(bookId: Long): Result<Unit>

    suspend fun getMaxReservationDate(bookId: Long): Result<LocalDate>

    suspend fun reserveBook(bookId: Long, returnDate: LocalDate): Result<ReserveBook>
}
