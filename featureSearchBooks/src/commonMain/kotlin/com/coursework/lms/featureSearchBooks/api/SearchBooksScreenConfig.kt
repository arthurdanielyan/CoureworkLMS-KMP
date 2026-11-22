package com.coursework.lms.featureSearchBooks.api

import com.coursework.lms.core.decompose.ScreenConfig
import kotlinx.serialization.Serializable

@Serializable
sealed interface SearchBooksScreenConfig : ScreenConfig {

    @Serializable
    data object BooksListConfig : SearchBooksScreenConfig

    @Serializable
    data object SearchFiltersConfig : SearchBooksScreenConfig
}
