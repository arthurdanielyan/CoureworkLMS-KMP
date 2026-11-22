package com.coursework.lms.featureBookDetails

import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.domain.bookDetails.model.reviews.BookReview
import com.coursework.lms.featureBookDetails.impl.common.mapper.BookReviewViewStateMapper
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class BookReviewViewStateMapperTest {

    private val mapper = BookReviewViewStateMapper()

    private fun review(authorName: String?) = BookReview(
        id = 1,
        authorName = authorName,
        stars = 4,
        text = null,
        isMine = false,
        createdAt = "2026-04-09",
    )

    @Test
    fun deletedAuthorGetsAPlaceholderName() {
        assertIs<StringValue.StringResource>(mapper.map(review(authorName = null)).authorName)
    }

    @Test
    fun authorNameIsShownAsIs() {
        assertEquals(StringValue.RawString("Anna"), mapper.map(review(authorName = "Anna")).authorName)
    }
}
