package com.coursework.lms.data.books

import com.coursework.lms.data.common.MockData
import com.coursework.lms.data.books.downloader.Downloader
import com.coursework.lms.domain.bookDetails.model.BookDetails
import com.coursework.lms.domain.books.repository.BooksRepository
import com.coursework.lms.domain.common.model.PagingLimit
import com.coursework.lms.domain.books.model.SearchFilters
import com.coursework.lms.domain.books.model.BookPaginationResult
import kotlinx.coroutines.delay

class DummyBooksRepository(
    val downloader: Downloader,
) : BooksRepository {

    override suspend fun getBooks(
        query: String,
        filters: SearchFilters,
        pagingLimit: PagingLimit,
    ): Result<BookPaginationResult> {
        return runCatching {
            delay(1000)
            val filtered =
                MockData.books.filter { it.title.lowercase().contains(query.lowercase()) }
            BookPaginationResult(
                books = filtered
                    .subList(
                        fromIndex = pagingLimit.offset,
                        toIndex = (pagingLimit.offset + pagingLimit.limit).coerceAtMost(filtered.size)
                    ),
                isEndReached = pagingLimit.offset + pagingLimit.limit >= filtered.size,
            )
        }
    }

    override fun downloadPdf(book: BookDetails): Result<Unit> {
        return runCatching {
            val pdfUrl = book.pdfUrl ?: throw IllegalArgumentException("Book has no pdf url")
            downloader.downloadFile(
                url = pdfUrl,
                mimeType = "application/pdf",
                title = book.title,
            )
        }
    }

    override suspend fun getMyAddedBooks(pagingLimit: PagingLimit): Result<BookPaginationResult> {
        return runCatching {
            delay(1000)
            val books = MockData.books.filterIndexed { index, _ ->
                index % 3 == 0
            }
            BookPaginationResult(
                books = books.subList(
                    fromIndex = pagingLimit.offset,
                    toIndex = (pagingLimit.offset + pagingLimit.limit).coerceAtMost(books.size)
                ),
                isEndReached = pagingLimit.offset + pagingLimit.limit >= books.size,
            )
        }
    }
}