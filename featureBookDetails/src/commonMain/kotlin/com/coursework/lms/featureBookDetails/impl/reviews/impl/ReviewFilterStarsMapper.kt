package com.coursework.lms.featureBookDetails.impl.reviews.impl

import com.coursework.lms.core.utils.Mapper

internal object ReviewFilterIds {
    const val ALL = 1
    const val POSITIVE = 2
    const val CRITICAL = 3
    const val FIVE = 4
    const val FOUR = 5
    const val THREE = 6
    const val TWO = 7
    const val ONE = 8

    fun forStars(stars: Int): Int = FIVE + (5 - stars)
}

internal class ReviewFilterStarsMapper : Mapper<Int, List<Int>> {

    override fun map(from: Int): List<Int> {
        return when (from) {
            ReviewFilterIds.POSITIVE -> listOf(4, 5)
            ReviewFilterIds.CRITICAL -> listOf(1, 2)
            in ReviewFilterIds.FIVE..ReviewFilterIds.ONE -> listOf(5 - (from - ReviewFilterIds.FIVE))
            else -> emptyList()
        }
    }
}
