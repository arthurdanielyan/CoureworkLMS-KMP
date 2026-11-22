package com.coursework.lms.featureBookDetails.impl.common.mapper

import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.utils.Mapper
import com.coursework.lms.domain.bookDetails.model.reviews.BookReview
import com.coursework.lms.featureBookDetails.impl.common.viewState.BookReviewViewState
import lms.featurebookdetails.generated.resources.deleted_user
import lms.featurebookdetails.generated.resources.Res.string as Strings

internal class BookReviewViewStateMapper : Mapper<BookReview, BookReviewViewState> {

    override fun map(from: BookReview): BookReviewViewState {
        return BookReviewViewState(
            id = from.id,
            authorName = from.authorName?.let { StringValue.RawString(it) }
                ?: StringValue.StringResource(Strings.deleted_user),
            stars = from.stars,
            text = from.text,
            isMine = from.isMine,
        )
    }
}
