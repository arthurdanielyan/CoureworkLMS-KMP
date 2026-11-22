package com.coursework.lms.featureSearchBooks.impl.searchFilters.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import com.coursework.lms.core.ui.SpacerHeight
import com.coursework.lms.core.ui.TextField
import com.coursework.lms.core.presentation.filters.FilterSection
import com.coursework.lms.core.ui.topBar.TopBarWithBackButton
import com.coursework.lms.featureSearchBooks.impl.searchFilters.api.SearchFiltersComponent
import com.coursework.lms.featureSearchBooks.impl.searchFilters.api.SearchFiltersUiCallbacks
import com.coursework.lms.featureSearchBooks.impl.searchFilters.api.SearchFiltersViewState
import com.coursework.lms.core.presentation.resources.author
import com.coursework.lms.core.presentation.resources.categories
import com.coursework.lms.core.presentation.resources.language
import com.coursework.lms.core.presentation.resources.publication_year
import lms.featuresearchbooks.generated.resources.added_by
import lms.featuresearchbooks.generated.resources.availability
import lms.featuresearchbooks.generated.resources.filters
import org.jetbrains.compose.resources.stringResource
import com.coursework.lms.core.presentation.resources.Res.string as CoreStrings
import lms.featuresearchbooks.generated.resources.Res.string as Strings

@Composable
internal fun SearchFiltersScreen(
    component: SearchFiltersComponent,
) {
    val state by component.uiState.collectAsState()

    SearchFiltersScreen(
        state = state,
        callbacks = component.uiCallbacks
    )
}

@Composable
private fun SearchFiltersScreen(
    state: SearchFiltersViewState,
    callbacks: SearchFiltersUiCallbacks
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        TopBarWithBackButton(
            title = stringResource(Strings.filters),
            modifier = Modifier.fillMaxWidth(),
            onBackClick = callbacks::onBackClick
        )
        SearchFiltersContent(
            state = state,
            callbacks = callbacks
        )
    }
}

@Composable
private fun SearchFiltersContent(
    state: SearchFiltersViewState,
    callbacks: SearchFiltersUiCallbacks
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(
                top = 16.dp,
                start = 16.dp,
                end = 16.dp,
                bottom = 32.dp,
            )
    ) {
        TextField(
            value = state.authorInput,
            onValueChange = callbacks::onAuthorType,
            modifier = Modifier.fillMaxWidth(),
            label = stringResource(CoreStrings.author),
        )
        SpacerHeight(16.dp)
        TextField(
            value = state.publicationYearInput,
            onValueChange = callbacks::onPublicationYearType,
            modifier = Modifier.fillMaxWidth(),
            label = stringResource(CoreStrings.publication_year),
            keyboardType = KeyboardType.Number,
        )
        SpacerHeight(32.dp)
        FilterSection(
            title = stringResource(CoreStrings.categories),
            filters = state.topCategories,
            onFilterSelect = callbacks::onSelectCategory,
            onShowAllClick = callbacks::onShowAllCategoriesClick,
            showShowAllButton = true,
        )
        SpacerHeight(32.dp)
        FilterSection(
            title = stringResource(CoreStrings.language),
            filters = state.topLanguages,
            onFilterSelect = callbacks::onSelectLanguage,
            onShowAllClick = callbacks::onShowAllLanguagesClick,
        )
        SpacerHeight(32.dp)
        FilterSection(
            title = stringResource(Strings.availability),
            filters = state.availabilities,
            onFilterSelect = callbacks::onSelectAvailability,
        )
        SpacerHeight(32.dp)
        FilterSection(
            title = stringResource(Strings.added_by),
            filters = state.topTeachers,
            onFilterSelect = callbacks::onSelectTeacher,
            onShowAllClick = callbacks::onShowAllTeachersClick,
            showShowAllButton = true,
        )
    }
}
