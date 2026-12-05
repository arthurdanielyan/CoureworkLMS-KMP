package com.coursework.lms.domain.books.repository

import com.coursework.lms.core.paging.PagingResult
import com.coursework.lms.domain.bookDetails.model.BookDetails
import com.coursework.lms.domain.books.model.Book
import com.coursework.lms.domain.books.model.DownloadedFile
import com.coursework.lms.domain.books.model.SearchFilters

interface BooksRepository {

    suspend fun getBooks(
        query: String,
        filters: SearchFilters,
        page: Int,
        size: Int,
    ): Result<PagingResult<Book>>

    suspend fun getMyBooks(page: Int, size: Int): Result<PagingResult<Book>>

    suspend fun getFavourites(page: Int, size: Int): Result<PagingResult<Book>>

    suspend fun setFavourite(bookId: Long, isFavourite: Boolean): Result<Unit>

    suspend fun downloadPdf(book: BookDetails): Result<DownloadedFile>

    fun openDownloadedFile(file: DownloadedFile): Result<Unit>
}
