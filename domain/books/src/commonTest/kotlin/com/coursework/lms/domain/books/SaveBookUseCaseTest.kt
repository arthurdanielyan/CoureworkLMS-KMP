package com.coursework.lms.domain.books

import com.coursework.lms.domain.books.model.BookDraft
import com.coursework.lms.domain.books.model.FileChange
import com.coursework.lms.domain.books.model.UploadFile
import com.coursework.lms.domain.books.repository.ManageBooksRepository
import com.coursework.lms.domain.books.usecase.SaveBookUseCase
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SaveBookUseCaseTest {

    private class FakeRepository(private val createdId: Long = 42) : ManageBooksRepository {
        val calls = mutableListOf<String>()
        var failOn: String? = null

        private fun record(call: String): Result<Unit> {
            calls += call
            return if (call == failOn) Result.failure(IllegalStateException(call)) else Result.success(Unit)
        }

        override suspend fun createBook(draft: BookDraft): Result<Long> = record("create").map { createdId }
        override suspend fun updateBook(bookId: Long, draft: BookDraft) = record("update $bookId")
        override suspend fun deleteBook(bookId: Long) = record("delete $bookId")
        override suspend fun uploadCover(bookId: Long, file: UploadFile) = record("cover $bookId ${file.fileName}")
        override suspend fun removeCover(bookId: Long) = record("removeCover $bookId")
        override suspend fun uploadPdf(bookId: Long, file: UploadFile) = record("pdf $bookId ${file.fileName}")
        override suspend fun removePdf(bookId: Long) = record("removePdf $bookId")
        override suspend fun searchAuthors(query: String, limit: Int): Result<List<String>> = Result.success(emptyList())
    }

    private val draft = BookDraft(
        title = "Clean Code",
        subtitle = null,
        description = "Advice",
        authors = listOf("Robert C. Martin"),
        publisher = "Pearson",
        publicationYear = 2008,
        edition = null,
        categoryIds = listOf(2),
        languageId = 1,
    )

    private val cover = UploadFile(bytes = byteArrayOf(1), fileName = "cover.png")
    private val pdf = UploadFile(bytes = byteArrayOf(2), fileName = "book.pdf")

    @Test
    fun newBookUploadsFilesToTheCreatedBook() = runTest {
        val repository = FakeRepository(createdId = 42)
        val result = SaveBookUseCase(repository)(
            bookId = null,
            draft = draft,
            cover = FileChange.Upload(cover),
            pdf = FileChange.Upload(pdf),
        )
        assertEquals(42L, result.getOrThrow())
        assertEquals(listOf("create", "cover 42 cover.png", "pdf 42 book.pdf"), repository.calls)
    }

    @Test
    fun existingBookKeepsUntouchedFiles() = runTest {
        val repository = FakeRepository()
        SaveBookUseCase(repository)(bookId = 7, draft = draft, cover = FileChange.Keep, pdf = FileChange.Keep)
        assertEquals(listOf("update 7"), repository.calls)
    }

    @Test
    fun removedFilesAreDeleted() = runTest {
        val repository = FakeRepository()
        SaveBookUseCase(repository)(bookId = 7, draft = draft, cover = FileChange.Remove, pdf = FileChange.Remove)
        assertEquals(listOf("update 7", "removeCover 7", "removePdf 7"), repository.calls)
    }

    @Test
    fun failedSaveStopsBeforeFiles() = runTest {
        val repository = FakeRepository().apply { failOn = "update 7" }
        val result = SaveBookUseCase(repository)(bookId = 7, draft = draft, cover = FileChange.Upload(cover), pdf = FileChange.Keep)
        assertTrue(result.isFailure)
        assertEquals(listOf("update 7"), repository.calls)
    }
}
