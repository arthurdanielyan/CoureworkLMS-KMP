package com.coursework.lms.data.bookDetails.mapper

import com.coursework.lms.data.bookDetails.response.ReviewResponse
import com.coursework.lms.data.bookDetails.response.ReviewSummaryResponse
import com.coursework.lms.domain.bookDetails.model.reviews.BookReview
import com.coursework.lms.domain.bookDetails.model.reviews.BookReviewSummary

internal fun ReviewResponse.toBookReview(): BookReview {
    return BookReview(
        id = id,
        authorName = author?.name,
        stars = stars,
        text = text,
        isMine = mine,
        createdAt = createdAt,
    )
}

internal fun ReviewSummaryResponse.toSummary(): BookReviewSummary {
    return BookReviewSummary(
        average = average?.toFloat(),
        total = total,
        oneStar = oneStar,
        twoStars = twoStars,
        threeStars = threeStars,
        fourStars = fourStars,
        fiveStars = fiveStars,
        myReview = myReview?.toBookReview(),
    )
}
