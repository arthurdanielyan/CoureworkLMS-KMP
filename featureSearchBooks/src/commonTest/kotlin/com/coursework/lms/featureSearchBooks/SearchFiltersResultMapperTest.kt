package com.coursework.lms.featureSearchBooks

import com.coursework.lms.core.presentation.filters.FilterViewState
import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.toComposeList
import com.coursework.lms.featureSearchBooks.impl.searchFilters.api.SearchFiltersViewState
import com.coursework.lms.featureSearchBooks.impl.searchFilters.impl.mapper.SearchFilterIds
import com.coursework.lms.featureSearchBooks.impl.searchFilters.impl.mapper.SearchFiltersResultMapper
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SearchFiltersResultMapperTest {

    private val mapper = SearchFiltersResultMapper()

    private fun chip(id: Int, isSelected: Boolean) =
        FilterViewState(id = id, displayName = StringValue.RawString("$id"), isSelected = isSelected)

    private fun state(
        available: Boolean = false,
        unavailable: Boolean = false,
        university: Boolean = false,
        ownerIds: List<Int> = emptyList(),
    ) = SearchFiltersViewState(
        availabilities = listOf(
            chip(SearchFilterIds.AVAILABLE, available),
            chip(SearchFilterIds.UNAVAILABLE, unavailable),
        ).toComposeList(),
        topOwners = (
            listOf(chip(SearchFilterIds.UNIVERSITY_OWNER, university)) +
                listOf(4, 5).map { chip(it, it in ownerIds) }
            ).toComposeList(),
    )

    @Test
    fun availableOnly() {
        assertEquals(true, mapper.map(state(available = true)).isAvailable)
    }

    @Test
    fun unavailableOnly() {
        assertEquals(false, mapper.map(state(unavailable = true)).isAvailable)
    }

    @Test
    fun bothAvailabilitiesMeanNoFilter() {
        assertNull(mapper.map(state(available = true, unavailable = true)).isAvailable)
    }

    @Test
    fun noAvailabilityMeansNoFilter() {
        assertNull(mapper.map(state()).isAvailable)
    }

    @Test
    fun universityChipIsNotAnOwnerId() {
        val filters = mapper.map(state(university = true, ownerIds = listOf(5)))
        assertTrue(filters.includeUniversityBooks)
        assertEquals(listOf(5), filters.selectedOwnerIds)
    }

    @Test
    fun universityIsOffByDefault() {
        assertFalse(mapper.map(state(ownerIds = listOf(4))).includeUniversityBooks)
    }
}
