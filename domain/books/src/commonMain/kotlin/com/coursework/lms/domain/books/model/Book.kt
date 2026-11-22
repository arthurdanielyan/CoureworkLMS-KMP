package com.coursework.lms.domain.books.model

data class Book(
    val id: Long,
    val title: String,
    val subtitle: String?,
    val authors: List<String>,
    val publisher: String?,
    val hasPdfVersion: Boolean,
    val rating: Float,
)