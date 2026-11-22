package com.coursework.featureSearchBooks.shared

import androidx.lifecycle.ViewModel
import com.coursework.lms.domain.books.model.SearchFilters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.uuid.ExperimentalUuidApi

@OptIn(ExperimentalUuidApi::class)
class SearchBooksSharedViewModel : ViewModel() {

    private val _searchFilters = MutableStateFlow(SearchFilters())
    val searchFilters = _searchFilters.asStateFlow()

    fun setResult(filters: SearchFilters) {
        _searchFilters.update { filters }
    }

}