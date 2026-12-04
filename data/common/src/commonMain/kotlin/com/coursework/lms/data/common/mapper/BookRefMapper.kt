package com.coursework.lms.data.common.mapper

import com.coursework.lms.core.utils.Mapper
import com.coursework.lms.data.common.response.BookRefResponse
import com.coursework.lms.domain.common.model.BookRef
import com.coursework.lms.network.absoluteUrl

class BookRefMapper(
    private val resolveUrl: (String) -> String = { absoluteUrl(it) },
) : Mapper<BookRefResponse, BookRef> {

    override fun map(from: BookRefResponse): BookRef {
        return BookRef(
            id = from.id,
            title = from.title,
            coverImageUrl = from.coverImageUrl?.let(resolveUrl),
        )
    }
}
