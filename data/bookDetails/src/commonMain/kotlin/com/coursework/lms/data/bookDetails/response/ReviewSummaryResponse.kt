package com.coursework.lms.data.bookDetails.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ReviewSummaryResponse(
    @SerialName("average") val average: Double? = null,
    @SerialName("total") val total: Int = 0,
    @SerialName("one_star") val oneStar: Int = 0,
    @SerialName("two_stars") val twoStars: Int = 0,
    @SerialName("three_stars") val threeStars: Int = 0,
    @SerialName("four_stars") val fourStars: Int = 0,
    @SerialName("five_stars") val fiveStars: Int = 0,
    @SerialName("my_review") val myReview: ReviewResponse? = null,
)
