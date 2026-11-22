package com.coursework.lms.data.books.request

import com.coursework.lms.domain.books.model.SearchFilters

internal fun booksQueryParameters(
    query: String,
    filters: SearchFilters,
    page: Int,
    size: Int,
): List<Pair<String, String>> = buildList {
    query.trim().takeIf { it.isNotEmpty() }?.let { add("q" to it) }
    filters.author?.trim()?.takeIf { it.isNotEmpty() }?.let { add("author" to it) }
    filters.publicationYear?.let { add("publication_year" to it.toString()) }
    filters.selectedCategoryIds.forEach { add("category_id" to it.toString()) }
    filters.selectedLanguageIds.forEach { add("language_id" to it.toString()) }
    filters.isAvailable?.let { add("available" to it.toString()) }
    filters.selectedOwnerIds.forEach { add("owner_id" to it.toString()) }
    if (filters.includeUniversityBooks) add("university" to "true")
    add("page" to page.toString())
    add("size" to size.toString())
}
