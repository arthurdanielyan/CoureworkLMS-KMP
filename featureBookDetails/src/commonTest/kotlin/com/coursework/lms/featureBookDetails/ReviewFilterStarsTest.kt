package com.coursework.lms.featureBookDetails

import com.coursework.lms.featureBookDetails.impl.reviews.impl.ReviewFilterStarsMapper
import kotlin.test.Test
import kotlin.test.assertEquals

class ReviewFilterStarsTest {

    private val mapper = ReviewFilterStarsMapper()

    private fun reviewFilterStars(filterId: Int) = mapper.map(filterId)

    @Test
    fun allSendsNoStars() {
        assertEquals(emptyList(), reviewFilterStars(1))
    }

    @Test
    fun positiveIsFourAndFive() {
        assertEquals(listOf(4, 5), reviewFilterStars(2))
    }

    @Test
    fun criticalIsOneAndTwo() {
        assertEquals(listOf(1, 2), reviewFilterStars(3))
    }

    @Test
    fun singleStarFilters() {
        assertEquals(listOf(5), reviewFilterStars(4))
        assertEquals(listOf(4), reviewFilterStars(5))
        assertEquals(listOf(3), reviewFilterStars(6))
        assertEquals(listOf(2), reviewFilterStars(7))
        assertEquals(listOf(1), reviewFilterStars(8))
    }
}
