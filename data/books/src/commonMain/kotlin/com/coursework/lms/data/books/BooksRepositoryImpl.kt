package com.coursework.lms.data.books

import com.coursework.lms.core.paging.PagingResult
import com.coursework.lms.core.utils.runSuspendCatching
import com.coursework.lms.data.books.downloader.Downloader
import com.coursework.lms.data.books.mapper.BookMapper
import com.coursework.lms.data.books.mapper.BooksQueryMapper
import com.coursework.lms.data.common.response.toPagingResult
import com.coursework.lms.domain.bookDetails.model.BookDetails
import com.coursework.lms.domain.books.model.Book
import com.coursework.lms.domain.books.model.SearchFilters
import com.coursework.lms.domain.books.repository.BooksRepository

internal class BooksRepositoryImpl(
    private val booksApi: BooksApi,
    private val downloader: Downloader,
    private val bookMapper: BookMapper,
    private val booksQueryMapper: BooksQueryMapper,
) : BooksRepository {

    override suspend fun getBooks(
        query: String,
        filters: SearchFilters,
        page: Int,
        size: Int,
    ): Result<PagingResult<Book>> {
        return runSuspendCatching {
            val parameters = booksQueryMapper.map(filters, BooksQueryMapper.Params(query = query, page = page, size = size))
            booksApi.getBooks(parameters).toPagingResult(bookMapper)
        }
    }

    override suspend fun getMyBooks(page: Int, size: Int): Result<PagingResult<Book>> {
        return runSuspendCatching {
            booksApi.getMyBooks(page, size).toPagingResult(bookMapper)
        }
    }

    override suspend fun getFavourites(page: Int, size: Int): Result<PagingResult<Book>> {
        return runSuspendCatching {
            booksApi.getFavourites(page, size).toPagingResult(bookMapper)
        }
    }

    override suspend fun setFavourite(bookId: Long, isFavourite: Boolean): Result<Unit> {
        return runSuspendCatching {
            if (isFavourite) {
                booksApi.addFavourite(bookId)
            } else {
                booksApi.removeFavourite(bookId)
            }
        }
    }

    override suspend fun downloadPdf(book: BookDetails): Result<Unit> {
        return runSuspendCatching {
            val pdfUrl = book.pdfUrl ?: throw IllegalArgumentException("Book has no pdf url")
            downloader.downloadFile(
                url = pdfUrl,
                mimeType = "application/pdf",
                title = book.title,
            )
        }
    }
}
