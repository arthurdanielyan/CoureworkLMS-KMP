package com.coursework.lms.domain.bookDetails.usecase

import com.coursework.lms.domain.bookDetails.repository.BookDetailsRepository
import kotlinx.datetime.LocalDate

class GetMaxReservationDate(
    private val repository: BookDetailsRepository
) {

    suspend operator fun invoke(bookId: Long): Result<LocalDate> {
        return repository.getMaxReservationDate(bookId)
    }
}