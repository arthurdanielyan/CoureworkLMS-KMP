package com.coursework.lms.core.paging

data class PagingResult<T>(
    val data: List<T>,
    val isEndReached: Boolean,
)
