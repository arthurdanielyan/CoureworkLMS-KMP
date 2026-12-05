package com.coursework.lms.domain.books.usecase

import com.coursework.lms.domain.bookDetails.model.BookDetails
import com.coursework.lms.domain.books.repository.BooksRepository

class DownloadPdfUseCase(
    val repository: BooksRepository
) {

    suspend operator fun invoke(book: BookDetails): Result<Unit> {
        return repository.downloadPdf(book)
    }
}