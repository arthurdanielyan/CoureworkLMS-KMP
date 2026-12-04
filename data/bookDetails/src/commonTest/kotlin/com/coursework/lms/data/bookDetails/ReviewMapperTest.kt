package com.coursework.lms.data.bookDetails

import com.coursework.lms.data.bookDetails.mapper.BookReviewMapper
import com.coursework.lms.data.bookDetails.mapper.ReviewSummaryMapper
import com.coursework.lms.data.bookDetails.response.ReviewResponse
import com.coursework.lms.data.bookDetails.response.ReviewSummaryResponse
import com.coursework.lms.data.common.response.NamedItemResponse
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ReviewMapperTest {

    private val reviewMapper = BookReviewMapper()
    private val summaryMapper = ReviewSummaryMapper(reviewMapper)

    private fun ReviewResponse.toBookReview() = reviewMapper.map(this)
    private fun ReviewSummaryResponse.toSummary() = summaryMapper.map(this)

    private fun review(author: NamedItemResponse? = NamedItemResponse(2, "Anna"), text: String? = "Good") =
        ReviewResponse(id = 12, author = author, stars = 5, text = text, mine = false, createdAt = "2026-04-09")

    @Test
    fun deletedAuthorHasNoName() {
        assertNull(review(author = null).toBookReview().authorName)
    }

    @Test
    fun starsOnlyReviewHasNoText() {
        assertNull(review(text = null).toBookReview().text)
    }

    @Test
    fun authorNameIsKept() {
        assertEquals("Anna", review().toBookReview().authorName)
    }

    @Test
    fun summaryWithoutReviews() {
        val summary = ReviewSummaryResponse(
            average = null,
            total = 0,
            oneStar = 0,
            twoStars = 0,
            threeStars = 0,
            fourStars = 0,
            fiveStars = 0,
            myReview = null,
        ).toSummary()
        assertNull(summary.average)
        assertEquals(0, summary.total)
        assertNull(summary.myReview)
    }
}
