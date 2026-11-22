package com.coursework.lms.domain.books.model

data class SearchFilters(
    val author: String? = null,
    val publicationYear: Int? = null,
    val selectedCategoryIds: List<Int> = emptyList(),
    val selectedLanguageIds: List<Int> = emptyList(),
    val isAvailable: Boolean? = null,
    val selectedOwnerIds: List<Int> = emptyList(),
    val includeUniversityBooks: Boolean = false,
)
