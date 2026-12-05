package com.coursework.lms.domain.books.usecase

import com.coursework.lms.domain.books.model.DownloadedFile
import com.coursework.lms.domain.books.repository.BooksRepository

class OpenDownloadedFileUseCase(
    private val repository: BooksRepository,
) {

    operator fun invoke(file: DownloadedFile): Result<Unit> {
        return repository.openDownloadedFile(file)
    }
}
