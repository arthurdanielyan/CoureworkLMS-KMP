package com.coursework.lms.core.presentation.filters

import com.coursework.lms.core.presentation.viewState.StringValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CollapsedFiltersTest {

    private fun filters(count: Int, selectedIds: Set<Int> = emptySet()): List<FilterViewState> {
        return (1..count).map { id ->
            FilterViewState(
                id = id,
                displayName = StringValue.RawString("Filter $id"),
                isSelected = id in selectedIds,
            )
        }
    }

    @Test
    fun shortListShowsEverything() {
        val filters = filters(count = 5)
        assertEquals(filters, filters.shownFilters(maxShown = 5))
        assertTrue(filters.moreFilters(maxShown = 5).isEmpty())
    }

    @Test
    fun longListShowsTheFirstFiveAndKeepsTheRestForTheSheet() {
        val filters = filters(count = 8)
        assertEquals(listOf(1, 2, 3, 4, 5), filters.shownFilters(maxShown = 5).map { it.id })
        assertEquals(listOf(6, 7, 8), filters.moreFilters(maxShown = 5).map { it.id })
    }

    @Test
    fun selectedFilterFromTheSheetMovesToTheMainScreen() {
        val filters = filters(count = 8, selectedIds = setOf(7))
        assertEquals(listOf(1, 2, 3, 4, 5, 7), filters.shownFilters(maxShown = 5).map { it.id })
        assertEquals(listOf(6, 8), filters.moreFilters(maxShown = 5).map { it.id })
    }
}
