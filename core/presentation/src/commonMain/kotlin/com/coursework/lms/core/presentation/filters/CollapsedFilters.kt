package com.coursework.lms.core.presentation.filters

internal fun List<FilterViewState>.shownFilters(maxShown: Int): List<FilterViewState> {
    return filterIndexed { index, filter -> index < maxShown || filter.isSelected }
}

internal fun List<FilterViewState>.moreFilters(maxShown: Int): List<FilterViewState> {
    return filterIndexed { index, filter -> index >= maxShown && !filter.isSelected }
}
