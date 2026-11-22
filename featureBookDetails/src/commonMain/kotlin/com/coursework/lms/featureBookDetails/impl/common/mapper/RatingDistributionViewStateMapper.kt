package com.coursework.lms.featureBookDetails.impl.common.mapper

import com.coursework.lms.domain.bookDetails.model.reviews.BookRatingDistribution
import com.coursework.lms.featureBookDetails.impl.common.viewState.RatingDistributionViewState
import com.coursework.lms.core.utils.Mapper

internal class RatingDistributionViewStateMapper :
    Mapper<BookRatingDistribution, RatingDistributionViewState> {

    override fun map(from: BookRatingDistribution): RatingDistributionViewState {
        return RatingDistributionViewState(
            oneStar = from.oneStar,
            twoStars = from.twoStars,
            threeStars = from.threeStars,
            fourStars = from.fourStars,
            fiveStars = from.fiveStars,
        )
    }
}