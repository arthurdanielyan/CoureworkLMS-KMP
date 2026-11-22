package com.coursework.lms.domain.bookDetails.repository

import com.coursework.lms.core.paging.PagingResult
import com.coursework.lms.domain.bookDetails.model.BookDetails
import com.coursework.lms.domain.bookDetails.model.ReserveBook
import com.coursework.lms.domain.bookDetails.model.reviews.BookRatingDistribution
import com.coursework.lms.domain.bookDetails.model.reviews.BookReview
import com.coursework.lms.domain.common.model.NamedItem
import kotlinx.datetime.LocalDate

interface BookDetailsRepository {

    suspend fun getCategories(): Result<List<NamedItem>>

    suspend fun getLanguages(): Result<List<NamedItem>>

    suspend fun getTeachers(): Result<List<NamedItem>>

    suspend fun getMaxReservationDate(bookId: Long): Result<LocalDate>

    suspend fun reserveBook(bookId: Long, returnDate: LocalDate): Result<ReserveBook>

    suspend fun getBookDetails(bookId: Long): Result<BookDetails>

    suspend fun getReviews(bookId: Long, page: Int, size: Int): Result<PagingResult<BookReview>>

    suspend fun getBookRatingDistribution(bookId: Long): Result<BookRatingDistribution>
}