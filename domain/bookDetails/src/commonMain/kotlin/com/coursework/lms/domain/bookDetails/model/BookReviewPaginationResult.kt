package com.coursework.lms.domain.bookDetails.model

import com.coursework.lms.domain.bookDetails.model.reviews.BookReview

data class BookReviewPaginationResult(
    val reviews: List<BookReview>,
    val isEndReached: Boolean
)