package com.coursework.lms.featureEditBook.api

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.presentation.filters.FilterViewState

@Immutable
interface EditBookUiCallbacks {

    fun onBackClick()
    fun onTitleType(newValue: String)
    fun onSubtitleType(newValue: String)
    fun onDescriptionType(newValue: String)
    fun onAuthorInputType(newValue: String)
    fun onAddAuthorClick()
    fun onAuthorSuggestionClick(name: String)
    fun onRemoveAuthorClick(name: String)
    fun onPublisherType(newValue: String)
    fun onPublicationYearType(newValue: String)
    fun onEditionType(newValue: String)
    fun onCategorySelected(categoryFilter: FilterViewState)
    fun onLanguageSelected(languageFilter: FilterViewState)
    fun onTotalCopiesType(newValue: String)
    fun onMaxLoanDaysType(newValue: String)
    fun onPickCoverImageClick()
    fun onPickPdfClick()
    fun onRemovePdf()
    fun onOpenPdf()
    fun onRemoveImageClick()
    fun onCancelClick()
    fun onPublishClick()
    fun onRefresh()
}
