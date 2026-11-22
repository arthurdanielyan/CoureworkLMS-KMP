package com.coursework.lms.data.bookDetails.response

import com.coursework.lms.data.common.response.NamedItemResponse
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class BookDetailsResponse(
    @SerialName("id") val id: Long,
    @SerialName("title") val title: String,
    @SerialName("subtitle") val subtitle: String? = null,
    @SerialName("description") val description: String = "",
    @SerialName("authors") val authors: List<NamedItemResponse> = emptyList(),
    @SerialName("publisher") val publisher: NamedItemResponse? = null,
    @SerialName("publication_year") val publicationYear: Int? = null,
    @SerialName("edition") val edition: String? = null,
    @SerialName("categories") val categories: List<NamedItemResponse> = emptyList(),
    @SerialName("language") val language: NamedItemResponse? = null,
    @SerialName("owner") val owner: NamedItemResponse? = null,
    @SerialName("pdf_url") val pdfUrl: String? = null,
    @SerialName("cover_image_url") val coverImageUrl: String? = null,
    @SerialName("total_copies") val totalCopies: Int = 0,
    @SerialName("copies_available") val copiesAvailable: Int = 0,
    @SerialName("available") val available: Boolean = false,
    @SerialName("max_loan_days") val maxLoanDays: Int = 0,
    @SerialName("favourite") val favourite: Boolean = false,
    @SerialName("rating") val rating: Double? = null,
)
