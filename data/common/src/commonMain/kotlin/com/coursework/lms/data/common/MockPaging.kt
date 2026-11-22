package com.coursework.lms.data.common

import com.coursework.lms.core.paging.PagingResult

fun <T> List<T>.page(page: Int, size: Int): PagingResult<T> {
    val offset = (page * size).coerceAtMost(this.size)
    val end = (offset + size).coerceAtMost(this.size)
    return PagingResult(
        data = subList(offset, end),
        isEndReached = end >= this.size,
    )
}
