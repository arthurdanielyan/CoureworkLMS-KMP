package com.coursework.lms.domain.books.usecase

import com.coursework.lms.domain.bookDetails.model.BookDetails
import com.coursework.lms.domain.books.repository.BooksRepository

class DownloadPdfUseCase(
    val repository: BooksRepository
) {

    operator fun invoke(book: BookDetails) {
        repository.downloadPdf(book)
    }
}