package com.coursework.lms.data.common.mapper

import com.coursework.lms.core.utils.Mapper
import com.coursework.lms.data.common.response.NamedItemResponse
import com.coursework.lms.domain.common.model.NamedItem

class NamedItemMapper : Mapper<NamedItemResponse, NamedItem> {

    override fun map(from: NamedItemResponse): NamedItem {
        return NamedItem(
            id = from.id,
            displayName = from.name,
        )
    }
}
