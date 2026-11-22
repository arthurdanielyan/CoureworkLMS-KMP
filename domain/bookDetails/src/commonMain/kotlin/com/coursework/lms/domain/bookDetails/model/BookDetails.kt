package com.coursework.lms.domain.bookDetails.model

import com.coursework.lms.domain.common.model.NamedItem

data class BookDetails(
    val id: Long,
    val title: String,
    val subtitle: String?,
    val description: String,
    val authors: List<String>,
    val publisher: String?,
    val publicationYear: Int?,
    val edition: String?,
    val categories: List<NamedItem>,
    val language: String?,
    val owner: NamedItem?,
    val pdfUrl: String?,
    val coverImageUrl: String?,
    val totalCopies: Int,
    val copiesAvailable: Int,
    val isAvailable: Boolean,
    val maxLoanDays: Int,
    val isFavourite: Boolean,
    val rating: Float?,
) {
    val hasPdfVersion: Boolean
        get() = pdfUrl != null
}
