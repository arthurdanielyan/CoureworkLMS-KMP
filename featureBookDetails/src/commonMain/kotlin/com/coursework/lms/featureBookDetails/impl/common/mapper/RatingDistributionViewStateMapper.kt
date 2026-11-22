package com.coursework.lms.featureBookDetails.impl.common.mapper

import com.coursework.lms.core.utils.Mapper
import com.coursework.lms.domain.bookDetails.model.reviews.BookReviewSummary
import com.coursework.lms.featureBookDetails.impl.common.viewState.RatingDistributionViewState

internal class RatingDistributionViewStateMapper :
    Mapper<BookReviewSummary, RatingDistributionViewState> {

    override fun map(from: BookReviewSummary): RatingDistributionViewState {
        fun share(count: Int) = if (from.total == 0) 0f else count.toFloat() / from.total
        return RatingDistributionViewState(
            oneStar = share(from.oneStar),
            twoStars = share(from.twoStars),
            threeStars = share(from.threeStars),
            fourStars = share(from.fourStars),
            fiveStars = share(from.fiveStars),
        )
    }
}
