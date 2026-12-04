package com.coursework.lms.domain.books.usecase

import com.coursework.lms.core.utils.runSuspendCatching
import com.coursework.lms.domain.books.model.BookDraft
import com.coursework.lms.domain.books.model.FileChange
import com.coursework.lms.domain.books.repository.ManageBooksRepository

class SaveBookUseCase(
    private val repository: ManageBooksRepository,
) {

    suspend operator fun invoke(
        bookId: Long?,
        draft: BookDraft,
        cover: FileChange,
        pdf: FileChange,
    ): Result<Long> = runSuspendCatching {
        val id = if (bookId == null) {
            repository.createBook(draft).getOrThrow()
        } else {
            repository.updateBook(bookId, draft).getOrThrow()
            bookId
        }
        when (cover) {
            FileChange.Keep -> Unit
            FileChange.Remove -> repository.removeCover(id).getOrThrow()
            is FileChange.Upload -> repository.uploadCover(id, cover.file).getOrThrow()
        }
        when (pdf) {
            FileChange.Keep -> Unit
            FileChange.Remove -> repository.removePdf(id).getOrThrow()
            is FileChange.Upload -> repository.uploadPdf(id, pdf.file).getOrThrow()
        }
        id
    }
}

class SearchAuthorsUseCase(
    private val repository: ManageBooksRepository,
) {

    private companion object {
        const val Limit = 8
    }

    suspend operator fun invoke(query: String): Result<List<String>> {
        val text = query.trim()
        if (text.isEmpty()) return Result.success(emptyList())
        return repository.searchAuthors(text, Limit)
    }
}

class DeleteBookUseCase(
    private val repository: ManageBooksRepository,
) {

    suspend operator fun invoke(bookId: Long): Result<Unit> {
        return repository.deleteBook(bookId)
    }
}
