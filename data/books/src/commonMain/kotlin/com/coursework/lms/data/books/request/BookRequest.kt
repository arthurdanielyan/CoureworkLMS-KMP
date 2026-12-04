package com.coursework.lms.data.books.request

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class BookRequest(
    @SerialName("title") val title: String,
    @SerialName("subtitle") val subtitle: String?,
    @SerialName("description") val description: String,
    @SerialName("authors") val authors: List<String>,
    @SerialName("publisher") val publisher: String,
    @SerialName("publication_year") val publicationYear: Int?,
    @SerialName("edition") val edition: String?,
    @SerialName("category_ids") val categoryIds: List<Int>,
    @SerialName("language_id") val languageId: Int?,
    @SerialName("total_copies") val totalCopies: Int?,
    @SerialName("max_loan_days") val maxLoanDays: Int?,
)

@Serializable
internal data class BookIdResponse(
    @SerialName("id") val id: Long,
)
