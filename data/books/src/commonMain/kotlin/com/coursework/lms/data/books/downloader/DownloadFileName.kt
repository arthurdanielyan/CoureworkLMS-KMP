package com.coursework.lms.data.books.downloader

private const val MaxBaseNameLength = 100
private val ForbiddenCharacters = Regex("[\\\\/:*?\"<>|]")

internal fun downloadFileName(title: String, extension: String): String {
    val suffix = ".$extension"
    val baseName = title.trim()
        .removeSuffix(suffix)
        .replace(ForbiddenCharacters, "-")
        .take(MaxBaseNameLength)
        .ifBlank { "book" }
    return baseName + suffix
}
