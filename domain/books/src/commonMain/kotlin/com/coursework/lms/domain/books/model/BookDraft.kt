package com.coursework.lms.domain.books.model

data class BookDraft(
    val title: String,
    val subtitle: String?,
    val description: String,
    val authors: List<String>,
    val publisher: String,
    val publicationYear: Int?,
    val edition: String?,
    val categoryIds: List<Int>,
    val languageId: Int?,
    val totalCopies: Int? = null,
    val maxLoanDays: Int? = null,
)

class UploadFile(
    val bytes: ByteArray,
    val fileName: String,
)

sealed interface FileChange {
    data object Keep : FileChange
    data object Remove : FileChange
    class Upload(val file: UploadFile) : FileChange
}
