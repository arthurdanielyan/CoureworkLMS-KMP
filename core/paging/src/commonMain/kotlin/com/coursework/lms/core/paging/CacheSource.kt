package com.coursework.lms.core.paging

class CacheSource<T>(
    val upsert: suspend (List<T>) -> Unit,
    val load: suspend (page: Int, size: Int) -> PagingResult<T>,
    val clear: suspend () -> Unit,
)
