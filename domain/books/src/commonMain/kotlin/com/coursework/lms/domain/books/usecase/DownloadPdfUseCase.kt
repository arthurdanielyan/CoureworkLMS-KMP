package com.coursework.lms.domain.books.usecase

import com.coursework.lms.domain.bookDetails.model.BookDetails
import com.coursework.lms.domain.books.model.DownloadedFile
import com.coursework.lms.domain.books.repository.BooksRepository

class DownloadPdfUseCase(
    val repository: BooksRepository
) {

    suspend operator fun invoke(book: BookDetails): Result<DownloadedFile> {
        return repository.downloadPdf(book)
    }
}
