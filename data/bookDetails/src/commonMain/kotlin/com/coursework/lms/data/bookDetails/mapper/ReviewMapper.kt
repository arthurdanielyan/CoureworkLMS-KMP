package com.coursework.lms.data.bookDetails.mapper

import com.coursework.lms.core.utils.Mapper
import com.coursework.lms.data.bookDetails.response.ReviewResponse
import com.coursework.lms.data.bookDetails.response.ReviewSummaryResponse
import com.coursework.lms.domain.bookDetails.model.reviews.BookReview
import com.coursework.lms.domain.bookDetails.model.reviews.BookReviewSummary

internal class BookReviewMapper : Mapper<ReviewResponse, BookReview> {

    override fun map(from: ReviewResponse): BookReview {
        return BookReview(
            id = from.id,
            authorName = from.author?.name,
            stars = from.stars,
            text = from.text,
            isMine = from.mine,
            createdAt = from.createdAt,
        )
    }
}

internal class ReviewSummaryMapper(
    private val bookReviewMapper: BookReviewMapper,
) : Mapper<ReviewSummaryResponse, BookReviewSummary> {

    override fun map(from: ReviewSummaryResponse): BookReviewSummary {
        return BookReviewSummary(
            average = from.average?.toFloat(),
            total = from.total,
            oneStar = from.oneStar,
            twoStars = from.twoStars,
            threeStars = from.threeStars,
            fourStars = from.fourStars,
            fiveStars = from.fiveStars,
            myReview = from.myReview?.let(bookReviewMapper::map),
        )
    }
}
