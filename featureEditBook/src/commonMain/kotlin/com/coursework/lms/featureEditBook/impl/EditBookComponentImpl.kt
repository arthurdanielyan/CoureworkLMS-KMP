package com.coursework.lms.featureEditBook.impl

import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.presentation.books.mapper.FilterViewStateMapper
import com.coursework.lms.core.presentation.externalActivityLauncher.api.ExternalActivityLauncher
import com.coursework.lms.core.presentation.filters.FilterViewState
import com.coursework.lms.core.presentation.resources.unknown_error_occurred
import com.coursework.lms.core.presentation.snackbar.SnackbarMessageSender
import com.coursework.lms.core.presentation.viewState.DataLoadingState
import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.toComposeList
import com.coursework.lms.core.presentation.viewState.toDataLoadingState
import com.coursework.lms.core.presentation.viewState.toErrorMessage
import com.coursework.lms.core.utils.mapList
import com.coursework.lms.core.utils.runSuspendCatching
import com.coursework.lms.core.utils.stateInWhileSubscribed
import com.coursework.lms.domain.bookDetails.usecase.GetBookDetailsUseCase
import com.coursework.lms.domain.bookDetails.usecase.GetCategories
import com.coursework.lms.domain.bookDetails.usecase.GetLanguages
import com.coursework.lms.domain.books.model.FileChange
import com.coursework.lms.domain.books.model.UploadFile
import com.coursework.lms.core.presentation.viewState.emptyComposeList
import com.coursework.lms.domain.books.usecase.SaveBookUseCase
import com.coursework.lms.domain.books.usecase.SearchAuthorsUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import com.coursework.lms.domain.user.model.UserType
import com.coursework.lms.domain.user.usecase.GetUserTypeUseCase
import com.coursework.lms.featureEditBook.api.BookPdfViewState
import com.coursework.lms.featureEditBook.api.CoverImageViewState
import com.coursework.lms.featureEditBook.api.EditBookComponent
import com.coursework.lms.featureEditBook.api.EditBookDetailsViewState
import com.coursework.lms.featureEditBook.api.EditBookUiCallbacks
import com.coursework.lms.featureEditBook.api.EditBookViewState
import com.coursework.lms.featureEditBook.impl.mapper.BookDraftMapper
import com.coursework.lms.featureEditBook.impl.mapper.EditBookViewStateMapper
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.openFilePicker
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.path
import io.github.vinceglb.filekit.readBytes
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import lms.featureeditbook.generated.resources.add_book
import lms.featureeditbook.generated.resources.book_saved
import lms.featureeditbook.generated.resources.no_pdf_viewer
import com.coursework.lms.core.presentation.resources.Res.string as CoreStrings
import lms.featureeditbook.generated.resources.Res.string as Strings

internal class EditBookComponentImpl(
    appComponentContext: AppComponentContext,
    private val params: EditBookComponent.Params,
    private val getBookDetailsUseCase: GetBookDetailsUseCase,
    private val getCategories: GetCategories,
    private val getLanguages: GetLanguages,
    private val saveBookUseCase: SaveBookUseCase,
    private val getUserTypeUseCase: GetUserTypeUseCase,
    private val searchAuthorsUseCase: SearchAuthorsUseCase,
    private val filterViewStateMapper: FilterViewStateMapper,
    private val editBookViewStateMapper: EditBookViewStateMapper,
    private val bookDraftMapper: BookDraftMapper,
    private val externalActivityLauncher: ExternalActivityLauncher,
    private val snackbarMessageSender: SnackbarMessageSender,
) : EditBookComponent,
    EditBookUiCallbacks,
    AppComponentContext by appComponentContext {

    private companion object {
        const val PDF_FILE_EXTENSION = "pdf"
        const val DEFAULT_COPIES = "1"
        const val DEFAULT_LOAN_DAYS = "14"
        const val AUTHOR_SEARCH_DEBOUNCE_MILLIS = 300L
    }

    private val details = MutableStateFlow(EditBookDetailsViewState())
    private val topBarTitle = MutableStateFlow<StringValue>(StringValue.RawString(params.bookTitle.orEmpty()))
    private val dataLoadingState = MutableStateFlow(DataLoadingState.Loading)
    private val isSaving = MutableStateFlow(false)

    override val uiState = combine(
        topBarTitle,
        details,
        dataLoadingState,
        isSaving,
    ) { topBarTitle, details, dataLoadingState, isSaving ->

        EditBookViewState(
            topBarTitle = topBarTitle,
            details = details,
            dataLoadingState = dataLoadingState,
            isSaving = isSaving,
        )
    }.stateInWhileSubscribed(componentScope, EditBookViewState())

    override val uiCallbacks = this

    private var coverChange: FileChange = FileChange.Keep
    private var pdfChange: FileChange = FileChange.Keep
    private var pdfFilePath: String? = null

    init {
        if (params.isNewBook) {
            topBarTitle.update { StringValue.StringResource(Strings.add_book) }
        }
        load()
        observeAuthorInput()
    }

    private fun load() {
        componentScope.launch {
            dataLoadingState.update { DataLoadingState.Loading }
            runSuspendCatching {
                coroutineScope {
                    val categoriesRequest = async { getCategories().getOrThrow() }
                    val languagesRequest = async { getLanguages().getOrThrow() }
                    val bookId = params.bookId
                    val bookRequest = if (params.isNewBook || bookId == null) null else async {
                        getBookDetailsUseCase(bookId).getOrThrow()
                    }
                    val categories = categoriesRequest.await()
                    val languages = languagesRequest.await()
                    val allCategories = filterViewStateMapper.mapList(categories) { FilterViewStateMapper.Params(isSelected = false) }
                    val allLanguages = filterViewStateMapper.mapList(languages) { FilterViewStateMapper.Params(isSelected = false) }
                    val book = bookRequest?.await()
                    val isAdmin = getUserTypeUseCase() == UserType.Admin
                    if (book == null) {
                        details.update {
                            it.copy(
                                categories = allCategories.toComposeList(),
                                languages = allLanguages.toComposeList(),
                                showCopiesInput = isAdmin,
                                totalCopiesInput = if (isAdmin) DEFAULT_COPIES else "",
                                maxLoanDaysInput = if (isAdmin) DEFAULT_LOAN_DAYS else "",
                            )
                        }
                    } else {
                        details.update {
                            editBookViewStateMapper.map(
                                from = book,
                                params = EditBookViewStateMapper.Params(
                                    allCategories = allCategories,
                                    allLanguages = allLanguages,
                                    languageNames = languages.associate { language -> language.id to language.displayName },
                                    showCopiesInput = isAdmin,
                                ),
                            )
                        }
                        topBarTitle.update { StringValue.RawString(book.title) }
                    }
                }
            }.onSuccess {
                dataLoadingState.update { DataLoadingState.Success }
            }.onFailure { throwable ->
                dataLoadingState.update { throwable.toDataLoadingState() }
            }
        }
    }

    override fun onBackClick() {
        appRouter.pop()
    }

    override fun onTitleType(newValue: String) {
        details.update { it.copy(titleInput = newValue) }
    }

    override fun onSubtitleType(newValue: String) {
        details.update { it.copy(subtitleInput = newValue) }
    }

    override fun onDescriptionType(newValue: String) {
        details.update { it.copy(descriptionInput = newValue) }
    }

    override fun onAuthorInputType(newValue: String) {
        if (newValue.endsWith(',')) {
            addAuthor(newValue)
            return
        }
        details.update { it.copy(authorInput = newValue) }
    }

    override fun onAddAuthorClick() {
        addAuthor(details.value.authorInput)
    }

    override fun onAuthorSuggestionClick(name: String) {
        addAuthor(name)
    }

    override fun onRemoveAuthorClick(name: String) {
        details.update { form -> form.copy(authors = form.authors.filterNot { it == name }.toComposeList()) }
    }

    private fun addAuthor(input: String) {
        details.update { form ->
            form.copy(
                authors = form.authors.withAuthor(input).toComposeList(),
                authorInput = "",
                authorSuggestions = emptyComposeList(),
            )
        }
    }

    private fun observeAuthorInput() {
        componentScope.launch {
            details.map { it.authorInput }
                .distinctUntilChanged()
                .collectLatest { query ->
                    if (query.isBlank()) {
                        details.update { it.copy(authorSuggestions = emptyComposeList()) }
                        return@collectLatest
                    }
                    delay(AUTHOR_SEARCH_DEBOUNCE_MILLIS)
                    searchAuthorsUseCase(query).onSuccess { found ->
                        details.update { form ->
                            form.copy(authorSuggestions = found.withoutAdded(form.authors).toComposeList())
                        }
                    }
                }
        }
    }

    override fun onPublisherType(newValue: String) {
        details.update { it.copy(publisherInput = newValue) }
    }

    override fun onPublicationYearType(newValue: String) {
        details.update { it.copy(publicationYearInput = newValue) }
    }

    override fun onEditionType(newValue: String) {
        details.update { it.copy(editionInput = newValue) }
    }

    override fun onCategorySelected(categoryFilter: FilterViewState) {
        details.update {
            it.copy(
                categories = it.categories.map { filter ->
                    if (filter.id == categoryFilter.id) filter.copy(isSelected = !filter.isSelected) else filter
                }.toComposeList()
            )
        }
    }

    override fun onLanguageSelected(languageFilter: FilterViewState) {
        details.update {
            it.copy(
                languages = it.languages.map { filter ->
                    filter.copy(isSelected = filter.id == languageFilter.id)
                }.toComposeList()
            )
        }
    }

    override fun onTotalCopiesType(newValue: String) {
        details.update { it.copy(totalCopiesInput = newValue) }
    }

    override fun onMaxLoanDaysType(newValue: String) {
        details.update { it.copy(maxLoanDaysInput = newValue) }
    }

    override fun onPickCoverImageClick() {
        componentScope.launch {
            val coverImageFile = FileKit.openFilePicker(
                mode = FileKitMode.Single,
                type = FileKitType.Image
            ) ?: return@launch
            coverChange = FileChange.Upload(UploadFile(coverImageFile.readBytes(), coverImageFile.name))
            details.update {
                it.copy(coverImage = CoverImageViewState(url = null, localUri = coverImageFile.path))
            }
        }
    }

    override fun onPickPdfClick() {
        componentScope.launch {
            val pdfFile = FileKit.openFilePicker(
                mode = FileKitMode.Single,
                type = FileKitType.File(setOf(PDF_FILE_EXTENSION))
            ) ?: return@launch
            pdfChange = FileChange.Upload(UploadFile(pdfFile.readBytes(), pdfFile.name))
            pdfFilePath = pdfFile.path
            details.update {
                it.copy(
                    bookPdf = BookPdfViewState(
                        pdfUrl = null,
                        localFileSelected = true,
                        displayName = pdfFile.name,
                    )
                )
            }
        }
    }

    override fun onRemovePdf() {
        pdfChange = if (params.isNewBook) FileChange.Keep else FileChange.Remove
        pdfFilePath = null
        details.update { it.copy(bookPdf = BookPdfViewState()) }
    }

    override fun onOpenPdf() {
        val pdfPath = pdfFilePath
        if (pdfPath != null) {
            when (externalActivityLauncher.openLocalPdf(pdfPath)) {
                ExternalActivityLauncher.ResultCodes.UnknownError -> {
                    snackbarMessageSender.sendSnackbarMessage(
                        StringValue.StringResource(CoreStrings.unknown_error_occurred)
                    )
                }

                ExternalActivityLauncher.ResultCodes.NoActivityFound -> {
                    snackbarMessageSender.sendSnackbarMessage(
                        StringValue.StringResource(Strings.no_pdf_viewer)
                    )
                }
            }
        } else {
            uiState.value.details.bookPdf.pdfUrl?.let {
                externalActivityLauncher.openUrl(it)
            }
        }
    }

    override fun onRemoveImageClick() {
        coverChange = if (params.isNewBook) FileChange.Keep else FileChange.Remove
        details.update { it.copy(coverImage = CoverImageViewState()) }
    }

    override fun onCancelClick() {
        appRouter.pop()
    }

    override fun onPublishClick() {
        val form = details.value
        if (!form.canPublish || isSaving.value) return
        componentScope.launch {
            isSaving.update { true }
            saveBookUseCase(
                bookId = if (params.isNewBook) null else params.bookId,
                draft = bookDraftMapper.map(form),
                cover = coverChange,
                pdf = pdfChange,
            ).onSuccess {
                snackbarMessageSender.sendSnackbarMessage(StringValue.StringResource(Strings.book_saved))
                appRouter.pop()
            }.onFailure { throwable ->
                snackbarMessageSender.sendSnackbarMessage(throwable.toErrorMessage())
            }
            isSaving.update { false }
        }
    }

    override fun onRefresh() {
        load()
    }
}
