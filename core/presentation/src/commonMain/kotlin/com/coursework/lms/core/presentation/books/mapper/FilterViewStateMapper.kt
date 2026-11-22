package com.coursework.lms.core.presentation.books.mapper

import com.coursework.lms.core.presentation.filters.FilterViewState
import com.coursework.lms.core.presentation.books.mapper.FilterViewStateMapper.Params
import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.domain.bookDetails.model.NamedItem
import com.coursework.lms.core.utils.ParameterizedMapper

class FilterViewStateMapper : ParameterizedMapper<NamedItem, Params, FilterViewState> {

    data class Params(
        val isSelected: Boolean,
    )

    override fun map(from: NamedItem, params: Params): FilterViewState {
        return FilterViewState(
            id = from.id,
            displayName = StringValue.RawString(from.displayName),
            isSelected = params.isSelected
        )
    }
}