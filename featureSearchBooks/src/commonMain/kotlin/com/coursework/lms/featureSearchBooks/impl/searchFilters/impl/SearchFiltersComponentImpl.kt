package com.coursework.lms.featureSearchBooks.impl.searchFilters.impl

import com.arkivanov.essenty.lifecycle.doOnDestroy
import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.presentation.books.mapper.FilterViewStateMapper
import com.coursework.lms.core.presentation.filters.FilterViewState
import com.coursework.lms.core.presentation.viewState.DataLoadingState
import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.toComposeList
import com.coursework.lms.core.presentation.viewState.toDataLoadingState
import com.coursework.lms.core.utils.combine
import com.coursework.lms.core.utils.mapList
import com.coursework.lms.core.utils.stateInWhileSubscribed
import com.coursework.lms.domain.bookDetails.usecase.GetCategories
import com.coursework.lms.domain.bookDetails.usecase.GetLanguages
import com.coursework.lms.domain.bookDetails.usecase.GetOwners
import com.coursework.lms.domain.books.model.SearchFilters
import com.coursework.lms.domain.common.model.NamedItem
import com.coursework.lms.featureSearchBooks.impl.searchFilters.api.SearchFiltersComponent
import com.coursework.lms.featureSearchBooks.impl.searchFilters.api.SearchFiltersUiCallbacks
import com.coursework.lms.featureSearchBooks.impl.searchFilters.api.SearchFiltersViewState
import com.coursework.lms.featureSearchBooks.impl.searchFilters.impl.mapper.SearchFilterIds
import com.coursework.lms.featureSearchBooks.impl.searchFilters.impl.mapper.SearchFiltersResultMapper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import lms.featuresearchbooks.generated.resources.available
import lms.featuresearchbooks.generated.resources.unavailable
import lms.featuresearchbooks.generated.resources.university
import lms.featuresearchbooks.generated.resources.Res.string as Strings

internal class SearchFiltersComponentImpl(
    appComponentContext: AppComponentContext,
    private val params: SearchFiltersComponent.Params,
    private val onApply: (SearchFilters) -> Unit,
    private val getCategories: GetCategories,
    private val getLanguages: GetLanguages,
    private val getOwners: GetOwners,
    private val filterViewStateMapper: FilterViewStateMapper,
    private val searchFiltersResultMapper: SearchFiltersResultMapper,
) : SearchFiltersComponent,
    SearchFiltersUiCallbacks,
    AppComponentContext by appComponentContext {

    private val authorInput = MutableStateFlow("")
    private val publicationYearInput = MutableStateFlow("")
    private val topCategories = MutableStateFlow<List<FilterViewState>>(emptyList())
    private val topLanguages = MutableStateFlow<List<FilterViewState>>(emptyList())
    private val availabilities = MutableStateFlow(getAvailabilityFilters(params.initialFilters))
    private val topOwners = MutableStateFlow<List<FilterViewState>>(emptyList())
    private val dataLoadingState = MutableStateFlow(DataLoadingState.Loading)

    override val uiState = combine(
        authorInput,
        publicationYearInput,
        topCategories,
        topLanguages,
        availabilities,
        topOwners,
        dataLoadingState,
    ) { authorInput,
        publicationYearInput,
        topCategories,
        topLanguages,
        availabilities,
        topOwners,
        dataLoadingState ->

        SearchFiltersViewState(
            authorInput = authorInput,
            publicationYearInput = publicationYearInput,
            topCategories = topCategories.toComposeList(),
            topLanguages = topLanguages.toComposeList(),
            availabilities = availabilities.toComposeList(),
            topOwners = topOwners.toComposeList(),
            dataLoadingState = dataLoadingState,
        )
    }.stateInWhileSubscribed(componentScope, SearchFiltersViewState())

    override val uiCallbacks = this

    init {
        getFilters()
        lifecycle.doOnDestroy {
            onApply(searchFiltersResultMapper.map(currentState()))
        }
    }

    private fun currentState(): SearchFiltersViewState {
        return SearchFiltersViewState(
            authorInput = authorInput.value,
            publicationYearInput = publicationYearInput.value,
            topCategories = topCategories.value.toComposeList(),
            topLanguages = topLanguages.value.toComposeList(),
            availabilities = availabilities.value.toComposeList(),
            topOwners = topOwners.value.toComposeList(),
        )
    }

    private fun getFilters() {
        componentScope.launch {
            val selectedFilters = params.initialFilters
            authorInput.update { selectedFilters.author.orEmpty() }
            publicationYearInput.update { selectedFilters.publicationYear?.toString().orEmpty() }
            runCatching {
                topCategories.update {
                    mapFilters(getCategories().getOrThrow(), selectedFilters.selectedCategoryIds)
                }
                topLanguages.update {
                    mapFilters(getLanguages().getOrThrow(), selectedFilters.selectedLanguageIds)
                }
                topOwners.update {
                    val university = FilterViewState(
                        id = SearchFilterIds.UNIVERSITY_OWNER,
                        displayName = StringValue.StringResource(Strings.university),
                        isSelected = selectedFilters.includeUniversityBooks,
                    )
                    listOf(university) + mapFilters(getOwners().getOrThrow(), selectedFilters.selectedOwnerIds)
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

    private fun mapFilters(items: List<NamedItem>, selectedIds: List<Int>): List<FilterViewState> {
        return filterViewStateMapper.mapList(
            list = items,
            params = { namedItem ->
                FilterViewStateMapper.Params(isSelected = namedItem.id in selectedIds)
            }
        )
    }

    private fun getAvailabilityFilters(selectedFilters: SearchFilters): List<FilterViewState> {
        return listOf(
            FilterViewState(
                id = SearchFilterIds.AVAILABLE,
                displayName = StringValue.StringResource(Strings.available),
                isSelected = selectedFilters.isAvailable == true,
            ),
            FilterViewState(
                id = SearchFilterIds.UNAVAILABLE,
                displayName = StringValue.StringResource(Strings.unavailable),
                isSelected = selectedFilters.isAvailable == false,
            ),
        )
    }

    override fun onBackClick() {
        appRouter.pop()
    }

    override fun onAuthorType(value: String) {
        authorInput.update { value }
    }

    override fun onPublicationYearType(value: String) {
        publicationYearInput.update { value }
    }

    override fun onSelectCategory(categoryFilter: FilterViewState) {
        topCategories.update { it.toggle(categoryFilter) }
    }

    override fun onShowAllCategoriesClick() {
        // TODO: Not yet implemented
    }

    override fun onSelectLanguage(languageFilter: FilterViewState) {
        topLanguages.update { it.toggle(languageFilter) }
    }

    override fun onShowAllLanguagesClick() {
        // TODO: Not yet implemented
    }

    override fun onSelectAvailability(availabilityFilter: FilterViewState) {
        availabilities.update { it.toggle(availabilityFilter) }
    }

    override fun onSelectOwner(ownerFilter: FilterViewState) {
        topOwners.update { it.toggle(ownerFilter) }
    }

    override fun onShowAllOwnersClick() {
        // TODO: Not yet implemented
    }

    private fun List<FilterViewState>.toggle(selected: FilterViewState): List<FilterViewState> {
        return map { filter ->
            if (filter.id == selected.id) filter.copy(isSelected = !filter.isSelected) else filter
        }
    }
}
