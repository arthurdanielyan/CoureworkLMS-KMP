package com.coursework.lms.featureEditBook.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import com.coursework.lms.core.presentation.LoadingStatePresenter
import com.coursework.lms.core.ui.PrimaryButton
import com.coursework.lms.core.ui.SecondaryButton
import com.coursework.lms.core.ui.SpacerWidth
import com.coursework.lms.core.ui.TextField
import com.coursework.lms.core.presentation.filters.FilterSection
import com.coursework.lms.core.ui.topBar.TopBarWithBackButton
import com.coursework.lms.core.ui.extensions.isKeyboardVisible
import com.coursework.lms.featureEditBook.api.EditBookComponent
import com.coursework.lms.featureEditBook.api.EditBookUiCallbacks
import com.coursework.lms.featureEditBook.api.EditBookViewState
import com.coursework.lms.featureEditBook.ui.components.CoverImagePicker
import com.coursework.lms.featureEditBook.ui.components.PdfPicker
import com.coursework.lms.core.presentation.resources.cancel
import com.coursework.lms.core.presentation.resources.categories
import com.coursework.lms.core.presentation.resources.language
import com.coursework.lms.core.presentation.resources.publication_year
import lms.featureeditbook.generated.resources.authors_label
import lms.featureeditbook.generated.resources.authors_placeholder
import lms.featureeditbook.generated.resources.description_label
import com.coursework.lms.featureEditBook.ui.components.AuthorsInput
import lms.featureeditbook.generated.resources.max_loan_days_label
import lms.featureeditbook.generated.resources.edition_label
import lms.featureeditbook.generated.resources.language_label
import lms.featureeditbook.generated.resources.publish
import lms.featureeditbook.generated.resources.publisher_label
import lms.featureeditbook.generated.resources.required_fields_annotation
import lms.featureeditbook.generated.resources.subtitle_label
import lms.featureeditbook.generated.resources.title_label
import lms.featureeditbook.generated.resources.title_placeholder
import lms.featureeditbook.generated.resources.total_copies_label
import lms.featureeditbook.generated.resources.total_copies_placeholder
import org.jetbrains.compose.resources.stringResource
import com.coursework.lms.core.presentation.resources.Res.string as CoreStrings
import lms.featureeditbook.generated.resources.Res.string as Strings

@Composable
fun EditBookScreen(
    component: EditBookComponent,
) {
    val state by component.uiState.collectAsState()

    EditBookScreen(
        state = state,
        callbacks = component.uiCallbacks
    )
}

@Composable
private fun EditBookScreen(
    state: EditBookViewState,
    callbacks: EditBookUiCallbacks
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
    ) {
        TopBarWithBackButton(
            modifier = Modifier.fillMaxWidth(),
            title = state.topBarTitle.get(),
            onBackClick = callbacks::onBackClick
        )
        LoadingStatePresenter(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            dataLoadingState = state.dataLoadingState,
            onRefresh = callbacks::onRefresh,
        ) {
            EditBookScreenContent(
                state = state,
                callbacks = callbacks,
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun EditBookScreenContent(
    state: EditBookViewState,
    callbacks: EditBookUiCallbacks
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val isKeyboardVisible by isKeyboardVisible()

    BackHandler {
        if (isKeyboardVisible) {
            keyboardController?.hide()
        } else {
            focusManager.clearFocus(force = true)
            callbacks.onBackClick()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .imePadding()
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(Strings.required_fields_annotation),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.secondary,
        )
        TextField(
            value = state.details.titleInput,
            onValueChange = callbacks::onTitleType,
            modifier = Modifier.fillMaxWidth(),
            label = stringResource(Strings.title_label),
            placeholder = stringResource(Strings.title_placeholder),
            isError = state.details.titleInput.isBlank(),
            errorMessageEnabled = true,
        )
        TextField(
            value = state.details.subtitleInput,
            onValueChange = callbacks::onSubtitleType,
            modifier = Modifier.fillMaxWidth(),
            label = stringResource(Strings.subtitle_label),
        )
        TextField(
            value = state.details.descriptionInput,
            onValueChange = callbacks::onDescriptionType,
            modifier = Modifier.fillMaxWidth(),
            label = stringResource(Strings.description_label),
            isError = state.details.descriptionInput.isBlank(),
            errorMessageEnabled = true,
        )
        AuthorsInput(
            modifier = Modifier.fillMaxWidth(),
            title = stringResource(Strings.authors_label),
            inputLabel = stringResource(Strings.authors_placeholder),
            authors = state.details.authors,
            input = state.details.authorInput,
            suggestions = state.details.authorSuggestions,
            isError = state.details.authors.isEmpty() && state.details.authorInput.isBlank(),
            onInputChange = callbacks::onAuthorInputType,
            onAddClick = callbacks::onAddAuthorClick,
            onSuggestionClick = callbacks::onAuthorSuggestionClick,
            onRemoveClick = callbacks::onRemoveAuthorClick,
        )
        TextField(
            value = state.details.publisherInput,
            onValueChange = callbacks::onPublisherType,
            modifier = Modifier.fillMaxWidth(),
            label = stringResource(Strings.publisher_label),
            isError = state.details.publisherInput.isBlank(),
            errorMessageEnabled = true,
        )
        TextField(
            value = state.details.publicationYearInput,
            onValueChange = callbacks::onPublicationYearType,
            keyboardType = KeyboardType.Number,
            modifier = Modifier.fillMaxWidth(),
            label = stringResource(CoreStrings.publication_year),
            isError = state.details.isPublicationYearInputValid.not(),
            errorMessageEnabled = true,
        )
        TextField(
            value = state.details.editionInput,
            onValueChange = callbacks::onEditionType,
            modifier = Modifier.fillMaxWidth(),
            label = stringResource(Strings.edition_label),
        )
        if (state.details.showCopiesInput) {
            TextField(
                value = state.details.totalCopiesInput,
                onValueChange = callbacks::onTotalCopiesType,
                keyboardType = KeyboardType.Number,
                modifier = Modifier.fillMaxWidth(),
                label = stringResource(Strings.total_copies_label),
                placeholder = stringResource(Strings.total_copies_placeholder),
                isError = state.details.isTotalCopiesInputValid.not(),
                errorMessageEnabled = true,
            )
            TextField(
                value = state.details.maxLoanDaysInput,
                onValueChange = callbacks::onMaxLoanDaysType,
                keyboardType = KeyboardType.Number,
                modifier = Modifier.fillMaxWidth(),
                label = stringResource(Strings.max_loan_days_label),
                isError = state.details.isMaxLoanDaysInputValid.not(),
                errorMessageEnabled = true,
            )
        }
        FilterSection(
            modifier = Modifier
                .padding(vertical = 8.dp),
            title = stringResource(CoreStrings.categories),
            filters = state.details.categories,
            onFilterSelect = callbacks::onCategorySelected,
        )
        FilterSection(
            modifier = Modifier
                .padding(vertical = 8.dp),
            title = stringResource(Strings.language_label),
            filters = state.details.languages,
            onFilterSelect = callbacks::onLanguageSelected,
        )
        PdfPicker(
            bookPdf = state.details.bookPdf,
            onPickFileClick = callbacks::onPickPdfClick,
            onOpenFileClick = callbacks::onOpenPdf,
            onRemoveClick = callbacks::onRemovePdf,
        )
        CoverImagePicker(
            coverImage = state.details.coverImage,
            onPickImageClick = callbacks::onPickCoverImageClick,
            onRemoveClick = callbacks::onRemoveImageClick,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth(),
        ) {
            SecondaryButton(
                modifier = Modifier.weight(1f),
                text = stringResource(CoreStrings.cancel),
                onClick = callbacks::onCancelClick
            )
            SpacerWidth(16.dp)
            PrimaryButton(
                modifier = Modifier.weight(1f),
                text = stringResource(Strings.publish),
                onClick = callbacks::onPublishClick,
                enabled = state.details.canPublish,
                isLoading = state.isSaving,
            )
        }
    }
}
