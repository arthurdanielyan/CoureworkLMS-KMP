package com.coursework.lms.domain.books.repository

import com.coursework.lms.domain.books.model.BookDraft
import com.coursework.lms.domain.books.model.UploadFile

interface ManageBooksRepository {

    suspend fun createBook(draft: BookDraft): Result<Long>

    suspend fun updateBook(bookId: Long, draft: BookDraft): Result<Unit>

    suspend fun deleteBook(bookId: Long): Result<Unit>

    suspend fun uploadCover(bookId: Long, file: UploadFile): Result<Unit>

    suspend fun removeCover(bookId: Long): Result<Unit>

    suspend fun uploadPdf(bookId: Long, file: UploadFile): Result<Unit>

    suspend fun removePdf(bookId: Long): Result<Unit>

    suspend fun searchAuthors(query: String, limit: Int): Result<List<String>>
}
