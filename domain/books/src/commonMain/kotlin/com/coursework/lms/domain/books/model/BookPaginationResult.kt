package com.coursework.lms.domain.books.model

data class BookPaginationResult(
    val books: List<Book>,
    val isEndReached: Boolean,
)
