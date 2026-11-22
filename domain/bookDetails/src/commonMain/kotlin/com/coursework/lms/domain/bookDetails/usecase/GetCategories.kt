package com.coursework.lms.domain.bookDetails.usecase

import com.coursework.lms.domain.bookDetails.repository.BookDetailsRepository
import com.coursework.lms.domain.common.model.NamedItem

class GetCategories(
    private val repository: BookDetailsRepository,
) {

    suspend operator fun invoke(): Result<List<NamedItem>> {
        return repository.getCategories()
    }
}