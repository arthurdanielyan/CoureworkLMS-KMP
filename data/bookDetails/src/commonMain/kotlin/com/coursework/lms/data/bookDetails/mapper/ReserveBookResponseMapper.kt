package com.coursework.lms.data.bookDetails.mapper

import com.coursework.lms.data.bookDetails.response.ReserveBookResponse
import com.coursework.lms.domain.bookDetails.model.ReserveBook
import com.coursework.lms.core.utils.Mapper

class ReserveBookResponseMapper : Mapper<ReserveBookResponse, ReserveBook> {

    override fun map(from: ReserveBookResponse): ReserveBook {
        return ReserveBook(
            bookId = from.bookId ?: -1,
            isSuccess = from.isSuccess ?: false,
            displayMessage = from.displayMessage.orEmpty(),
        )
    }
}