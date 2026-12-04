package com.coursework.lms.featureEditBook.api

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.presentation.filters.FilterViewState
import com.coursework.lms.core.presentation.viewState.ComposeList
import com.coursework.lms.core.presentation.viewState.DataLoadingState
import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.emptyComposeList

@Immutable
data class EditBookViewState(
    val topBarTitle: StringValue = StringValue.RawString(""),
    val details: EditBookDetailsViewState = EditBookDetailsViewState(),
    val dataLoadingState: DataLoadingState = DataLoadingState.Loading,
    val isSaving: Boolean = false,
)

@Immutable
data class EditBookDetailsViewState(
    val titleInput: String = "",
    val subtitleInput: String = "",
    val descriptionInput: String = "",
    val authors: ComposeList<String> = emptyComposeList(),
    val authorInput: String = "",
    val authorSuggestions: ComposeList<String> = emptyComposeList(),
    val publisherInput: String = "",
    val publicationYearInput: String = "",
    val editionInput: String = "",
    val categories: ComposeList<FilterViewState> = emptyComposeList(),
    val languages: ComposeList<FilterViewState> = emptyComposeList(),
    val bookPdf: BookPdfViewState = BookPdfViewState(),
    val coverImage: CoverImageViewState = CoverImageViewState(),
    val showCopiesInput: Boolean = false,
    val totalCopiesInput: String = "",
    val maxLoanDaysInput: String = "",
) {

    val isTotalCopiesInputValid = !showCopiesInput || (totalCopiesInput.isNotBlank() && totalCopiesInput.all { it.isDigit() })

    val isMaxLoanDaysInputValid = !showCopiesInput || maxLoanDaysInput.all { it.isDigit() }

    val isPublicationYearInputValid = publicationYearInput.all { it.isDigit() }

    val canPublish = titleInput.isNotBlank() &&
        descriptionInput.isNotBlank() &&
        (authors.isNotEmpty() || authorInput.isNotBlank()) &&
        publisherInput.isNotBlank() &&
        languages.any { it.isSelected } &&
        isPublicationYearInputValid &&
        isTotalCopiesInputValid &&
        isMaxLoanDaysInputValid
}

@Immutable
data class BookPdfViewState(
    val pdfUrl: String? = null,
    val localFileSelected: Boolean = false,
    val displayName: String = "",
) {
    val isUploaded = pdfUrl != null || localFileSelected
}

@Immutable
data class CoverImageViewState(
    val url: String? = null,
    val localUri: String? = null,
) {

    val isUploaded = url != null || localUri != null
}
