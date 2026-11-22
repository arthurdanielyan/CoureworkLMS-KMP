package com.coursework.lms.domain.books.repository

import com.coursework.lms.domain.bookDetails.model.BookDetails
import com.coursework.lms.domain.common.model.PagingLimit
import com.coursework.lms.domain.books.model.SearchFilters
import com.coursework.lms.domain.books.model.BookPaginationResult

interface BooksRepository {

    suspend fun getBooks(
        query: String,
        filters: SearchFilters,
        pagingLimit: PagingLimit,
    ): Result<BookPaginationResult>

    fun downloadPdf(book: BookDetails): Result<Unit>

    suspend fun getMyAddedBooks(pagingLimit: PagingLimit): Result<BookPaginationResult>
}