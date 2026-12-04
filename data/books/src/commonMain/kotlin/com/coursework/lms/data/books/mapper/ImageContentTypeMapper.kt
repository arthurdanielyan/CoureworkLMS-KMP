package com.coursework.lms.data.books.mapper

import com.coursework.lms.core.utils.Mapper

internal class ImageContentTypeMapper : Mapper<String, String> {

    override fun map(from: String): String {
        return when (from.substringAfterLast('.', "").lowercase()) {
            "png" -> "image/png"
            "webp" -> "image/webp"
            else -> "image/jpeg"
        }
    }
}
