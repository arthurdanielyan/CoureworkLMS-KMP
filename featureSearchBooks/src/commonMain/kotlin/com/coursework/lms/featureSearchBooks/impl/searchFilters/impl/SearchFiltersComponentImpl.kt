package com.coursework.lms.featureSearchBooks.impl.searchFilters.impl

import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.presentation.books.mapper.FilterViewStateMapper
import com.coursework.lms.core.presentation.filters.FilterViewState
import com.coursework.lms.featureSearchBooks.impl.searchFilters.api.SearchFiltersComponent
import com.coursework.lms.featureSearchBooks.impl.searchFilters.api.SearchFiltersUiCallbacks
import com.coursework.lms.core.presentation.viewState.DataLoadingState
import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.toComposeList
import com.coursework.lms.core.presentation.viewState.toDataLoadingState
import com.coursework.lms.domain.bookDetails.usecase.GetCategories
import com.coursework.lms.domain.bookDetails.usecase.GetLanguages
import com.coursework.lms.domain.bookDetails.usecase.GetTeachers
import com.coursework.lms.domain.books.model.SearchFilters
import com.coursework.lms.featureSearchBooks.impl.searchFilters.impl.mapper.SearchFiltersResultMapper
import com.coursework.lms.featureSearchBooks.impl.searchFilters.api.SearchFiltersViewState
import com.coursework.lms.core.utils.combine
import com.coursework.lms.core.utils.mapList
import com.coursework.lms.core.utils.stateInWhileSubscribed
import com.coursework.lms.core.presentation.resources.reference_only
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import lms.featuresearchbooks.generated.resources.available
import lms.featuresearchbooks.generated.resources.unavailable
import com.coursework.lms.core.presentation.resources.Res.string as CoreStrings
import lms.featuresearchbooks.generated.resources.Res.string as Strings

internal class SearchFiltersComponentImpl(
    appComponentContext: AppComponentContext,
    private val params: SearchFiltersComponent.Params,
    private val onApply: (SearchFilters) -> Unit,
    private val getCategories: GetCategories,
    private val getLanguages: GetLanguages,
    private val getTeachers: GetTeachers,
    private val filterViewStateMapper: FilterViewStateMapper,
    private val searchFiltersResultMapper: SearchFiltersResultMapper,
) : SearchFiltersComponent,
    SearchFiltersUiCallbacks,
    AppComponentContext by appComponentContext {

    private companion object {
        const val AVAILABLE_FILTER_ID = 1
        const val UNAVAILABLE_FILTER_ID = 2
        const val REFERENCE_ONLY_FILTER_ID = 3
    }

    private val authorInput = MutableStateFlow("")
    private val publicationYearInput = MutableStateFlow("")
    private val topCategories = MutableStateFlow<List<FilterViewState>>(emptyList())
    private val topLanguages = MutableStateFlow<List<FilterViewState>>(emptyList())
    private val availabilities = MutableStateFlow(getAvailabilityFilters())
    private val topTeachers = MutableStateFlow<List<FilterViewState>>(emptyList())
    private val dataLoadingState = MutableStateFlow(DataLoadingState.Loading)

    override val uiState = combine(
        authorInput,
        publicationYearInput,
        topCategories,
        topLanguages,
        availabilities,
        topTeachers,
        dataLoadingState,
    ) { authorInput,
        publicationYearInput,
        topCategories,
        topLanguages,
        availabilities,
        topTeachers,
        dataLoadingState ->

        SearchFiltersViewState(
            authorInput = authorInput,
            publicationYearInput = publicationYearInput,
            topCategories = topCategories.toComposeList(),
            topLanguages = topLanguages.toComposeList(),
            availabilities = availabilities.toComposeList(),
            topTeachers = topTeachers.toComposeList(),
            dataLoadingState = dataLoadingState,
        )
    }.stateInWhileSubscribed(componentScope, SearchFiltersViewState())

    override val uiCallbacks = this

    init {
        getFilters()
    }

    private fun getFilters() {
        componentScope.launch {
            val selectedFilters = params.initialFilters
            authorInput.update { selectedFilters.author.orEmpty() }
            publicationYearInput.update { selectedFilters.publicationYear?.toString().orEmpty() }
            runCatching {
                topCategories.update {
                    filterViewStateMapper.mapList(
                        list = getCategories().getOrThrow(),
                        params = { namedItem ->
                            FilterViewStateMapper.Params(
                                isSelected = selectedFilters
                                    ?.selectedCategoryIds
                                    ?.contains(namedItem.id) == true
                            )
                        }
                    )
                }
                topLanguages.update {
                    filterViewStateMapper.mapList(
                        list = getLanguages().getOrThrow(),
                        params = { namedItem ->
                            FilterViewStateMapper.Params(
                                isSelected = selectedFilters
                                    ?.selectedLanguageIds
                                    ?.contains(namedItem.id) == true
                            )
                        }
                    )
                }
                topTeachers.update {
                    filterViewStateMapper.mapList(
                        list = getTeachers().getOrThrow(),
                        params = { namedItem ->
                            FilterViewStateMapper.Params(
                                isSelected = selectedFilters
                                    ?.selectedTeacherIds
                                    ?.contains(namedItem.id) == true
                            )
                        }
                    )
                }
            }.onSuccess {
                dataLoadingState.update {
                    DataLoadingState.Success
                }
            }.onFailure { throwable ->
                dataLoadingState.update { throwable.toDataLoadingState() }
            }
        }
    }

    private fun getAvailabilityFilters(): List<FilterViewState> {
        return listOf(
            FilterViewState(
                id = AVAILABLE_FILTER_ID,
                displayName = StringValue.StringResource(Strings.available),
                isSelected = false,
            ),
            FilterViewState(
                id = UNAVAILABLE_FILTER_ID,
                displayName = StringValue.StringResource(Strings.unavailable),
                isSelected = false,
            ),
            FilterViewState(
                id = REFERENCE_ONLY_FILTER_ID,
                displayName = StringValue.StringResource(CoreStrings.reference_only),
                isSelected = false,
            )
        )
    }

    override fun onBackClick() {
        onApply(searchFiltersResultMapper.map(uiState.value))
        appRouter.pop()
    }

    override fun onAuthorType(value: String) {
        authorInput.update { value }
    }

    override fun onPublicationYearType(value: String) {
        publicationYearInput.update { value }
    }

    override fun onSelectCategory(categoryFilter: FilterViewState) {
        topCategories.update {
            it.map { filter ->
                if (filter.id == categoryFilter.id) {
                    filter.copy(isSelected = filter.isSelected.not())
                } else {
                    filter
                }
            }
        }
    }

    override fun onShowAllCategoriesClick() {
        // TODO: Not yet implemented
    }

    override fun onSelectLanguage(languageFilter: FilterViewState) {
        topLanguages.update {
            it.map { filter ->
                if (filter.id == languageFilter.id) {
                    filter.copy(isSelected = filter.isSelected.not())
                } else {
                    filter
                }
            }
        }
    }

    override fun onShowAllLanguagesClick() {
        // TODO: Not yet implemented
    }

    override fun onSelectAvailability(availabilityFilter: FilterViewState) {
        availabilities.update {
            it.map { filter ->
                if (filter.id == availabilityFilter.id) {
                    filter.copy(isSelected = filter.isSelected.not())
                } else {
                    filter
                }
            }
        }
    }

    override fun onSelectTeacher(availabilityFilter: FilterViewState) {
        topTeachers.update {
            it.map { filter ->
                if (filter.id == availabilityFilter.id) {
                    filter.copy(isSelected = filter.isSelected.not())
                } else {
                    filter
                }
            }
        }
    }

    override fun onShowAllTeachersClick() {
        // TODO: Not yet implemented
    }
}