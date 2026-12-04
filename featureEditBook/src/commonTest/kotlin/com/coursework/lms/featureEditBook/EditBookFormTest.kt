package com.coursework.lms.featureEditBook

import com.coursework.lms.core.presentation.filters.FilterViewState
import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.toComposeList
import com.coursework.lms.featureEditBook.api.EditBookDetailsViewState
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class EditBookFormTest {

    private fun language(isSelected: Boolean) =
        FilterViewState(id = 1, displayName = StringValue.RawString("English"), isSelected = isSelected)

    private val form = EditBookDetailsViewState(
        titleInput = "Clean Code",
        descriptionInput = "Advice",
        authors = listOf("Robert C. Martin").toComposeList(),
        publisherInput = "Pearson",
        languages = listOf(language(isSelected = true)).toComposeList(),
    )

    @Test
    fun completeFormCanBePublished() {
        assertTrue(form.canPublish)
    }

    @Test
    fun languageIsRequired() {
        assertFalse(form.copy(languages = listOf(language(isSelected = false)).toComposeList()).canPublish)
    }
}
