package com.coursework.lms.domain.bookDetails.usecase

import com.coursework.lms.domain.bookDetails.repository.BookDetailsRepository
import com.coursework.lms.domain.bookDetails.model.ReserveBook
import kotlinx.datetime.LocalDate

class ReserveBookUseCase(
    val repository: BookDetailsRepository,
) {

    suspend operator fun invoke(bookId: Long, returnDate: LocalDate): Result<ReserveBook> {
        return repository.reserveBook(bookId, returnDate)
    }
}