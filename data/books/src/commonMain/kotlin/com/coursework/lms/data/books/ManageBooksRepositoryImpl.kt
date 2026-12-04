package com.coursework.lms.data.books

import com.coursework.lms.core.utils.mapList
import com.coursework.lms.core.utils.runSuspendCatching
import com.coursework.lms.data.common.mapper.NamedItemMapper
import com.coursework.lms.data.books.mapper.BookRequestMapper
import com.coursework.lms.data.books.mapper.ImageContentTypeMapper
import com.coursework.lms.domain.books.model.BookDraft
import com.coursework.lms.domain.books.model.UploadFile
import com.coursework.lms.domain.books.repository.ManageBooksRepository

internal class ManageBooksRepositoryImpl(
    private val manageBooksApi: ManageBooksApi,
    private val bookRequestMapper: BookRequestMapper,
    private val imageContentTypeMapper: ImageContentTypeMapper,
    private val namedItemMapper: NamedItemMapper,
) : ManageBooksRepository {

    private companion object {
        const val COVER = "cover"
        const val PDF = "pdf"
    }

    override suspend fun createBook(draft: BookDraft): Result<Long> {
        return runSuspendCatching {
            manageBooksApi.createBook(bookRequestMapper.map(draft)).id
        }
    }

    override suspend fun updateBook(bookId: Long, draft: BookDraft): Result<Unit> {
        return runSuspendCatching {
            manageBooksApi.updateBook(bookId, bookRequestMapper.map(draft))
        }
    }

    override suspend fun deleteBook(bookId: Long): Result<Unit> {
        return runSuspendCatching { manageBooksApi.deleteBook(bookId) }
    }

    override suspend fun uploadCover(bookId: Long, file: UploadFile): Result<Unit> {
        return runSuspendCatching {
            manageBooksApi.uploadFile(bookId, COVER, file.bytes, file.fileName, imageContentTypeMapper.map(file.fileName))
        }
    }

    override suspend fun removeCover(bookId: Long): Result<Unit> {
        return runSuspendCatching { manageBooksApi.removeFile(bookId, COVER) }
    }

    override suspend fun uploadPdf(bookId: Long, file: UploadFile): Result<Unit> {
        return runSuspendCatching {
            manageBooksApi.uploadFile(bookId, PDF, file.bytes, file.fileName, "application/pdf")
        }
    }

    override suspend fun removePdf(bookId: Long): Result<Unit> {
        return runSuspendCatching { manageBooksApi.removeFile(bookId, PDF) }
    }

    override suspend fun searchAuthors(query: String, limit: Int): Result<List<String>> {
        return runSuspendCatching {
            namedItemMapper.mapList(manageBooksApi.searchAuthors(query, limit)).map { it.displayName }
        }
    }
}
