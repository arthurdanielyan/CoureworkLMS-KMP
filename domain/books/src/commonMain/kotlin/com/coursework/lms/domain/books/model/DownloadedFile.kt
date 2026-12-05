package com.coursework.lms.domain.books.model

/** A file saved on the device; [location] is only meaningful to the platform that saved it. */
data class DownloadedFile(
    val location: String,
    val mimeType: String,
)
