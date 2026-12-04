package com.coursework.lms.featureEditBook.impl

internal fun List<String>.withAuthor(input: String): List<String> {
    val name = input.trim().trimEnd(',').trim()
    if (name.isEmpty() || any { it.equals(name, ignoreCase = true) }) return toList()
    return toList() + name
}

internal fun List<String>.withoutAdded(added: List<String>): List<String> {
    return filterNot { suggestion -> added.any { it.equals(suggestion, ignoreCase = true) } }
}
