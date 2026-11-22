package com.coursework.lms.featureBookDetails

import com.coursework.lms.domain.bookDetails.model.reviews.BookReviewSummary
import com.coursework.lms.featureBookDetails.impl.common.mapper.RatingDistributionViewStateMapper
import kotlin.test.Test
import kotlin.test.assertEquals

class RatingDistributionViewStateMapperTest {

    private val mapper = RatingDistributionViewStateMapper()

    private fun summary(one: Int, two: Int, three: Int, four: Int, five: Int) = BookReviewSummary(
        average = null,
        total = one + two + three + four + five,
        oneStar = one,
        twoStars = two,
        threeStars = three,
        fourStars = four,
        fiveStars = five,
        myReview = null,
    )

    @Test
    fun countsBecomeShares() {
        val state = mapper.map(summary(one = 1, two = 0, three = 0, four = 1, five = 2))
        assertEquals(0.25f, state.oneStar)
        assertEquals(0f, state.twoStars)
        assertEquals(0.25f, state.fourStars)
        assertEquals(0.5f, state.fiveStars)
    }

    @Test
    fun noReviewsGiveEmptyBars() {
        val state = mapper.map(summary(0, 0, 0, 0, 0))
        assertEquals(0f, state.oneStar)
        assertEquals(0f, state.fiveStars)
    }
}
