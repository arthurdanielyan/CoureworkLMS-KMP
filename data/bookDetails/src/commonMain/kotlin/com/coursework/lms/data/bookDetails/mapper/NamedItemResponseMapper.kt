package com.coursework.lms.data.bookDetails.mapper

import com.coursework.lms.data.common.response.NamedItemResponse
import com.coursework.lms.domain.common.model.NamedItem
import com.coursework.lms.core.utils.Mapper

class NamedItemResponseMapper : Mapper<NamedItemResponse, NamedItem> {

    override fun map(from: NamedItemResponse): NamedItem {
        return NamedItem(
            id = from.id,
            displayName = from.displayName,
        )
    }
}