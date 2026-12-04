package com.coursework.lms.data.books.mapper

import com.coursework.lms.core.utils.ParameterizedMapper
import com.coursework.lms.domain.books.model.SearchFilters

internal class BooksQueryMapper :
    ParameterizedMapper<SearchFilters, BooksQueryMapper.Params, List<Pair<String, String>>> {

    data class Params(
        val query: String,
        val page: Int,
        val size: Int,
    )

    override fun map(from: SearchFilters, params: Params): List<Pair<String, String>> = buildList {
        params.query.trim().takeIf { it.isNotEmpty() }?.let { add("q" to it) }
        from.author?.trim()?.takeIf { it.isNotEmpty() }?.let { add("author" to it) }
        from.publicationYear?.let { add("publication_year" to it.toString()) }
        from.selectedCategoryIds.forEach { add("category_id" to it.toString()) }
        from.selectedLanguageIds.forEach { add("language_id" to it.toString()) }
        from.isAvailable?.let { add("available" to it.toString()) }
        from.selectedOwnerIds.forEach { add("owner_id" to it.toString()) }
        if (from.includeUniversityBooks) add("university" to "true")
        add("page" to params.page.toString())
        add("size" to params.size.toString())
    }
}
