package com.coursework.lms.domain.bookDetails.model.reviews

data class BookReviewSummary(
    val average: Float?,
    val total: Int,
    val oneStar: Int,
    val twoStars: Int,
    val threeStars: Int,
    val fourStars: Int,
    val fiveStars: Int,
    val myReview: BookReview?,
)
