package com.coursework.lms.domain.bookDetails.model.reviews

data class BookReview(
    val id: Long,
    val authorName: String?,
    val stars: Int,
    val text: String?,
    val isMine: Boolean,
    val createdAt: String,
)
