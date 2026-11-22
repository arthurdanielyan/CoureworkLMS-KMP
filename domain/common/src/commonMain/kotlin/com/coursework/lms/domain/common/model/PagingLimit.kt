package com.coursework.lms.domain.common.model

data class PagingLimit(
    val limit: Int = 20,
    val offset: Int = 0,
)
