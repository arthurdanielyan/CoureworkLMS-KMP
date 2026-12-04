package com.coursework.lms.featureEditBook

import com.coursework.lms.featureEditBook.impl.withAuthor
import com.coursework.lms.featureEditBook.impl.withoutAdded
import kotlin.test.Test
import kotlin.test.assertEquals

class AuthorChipsTest {

    @Test
    fun nameIsTrimmedAndAdded() {
        assertEquals(listOf("Kent Beck", "Robert C. Martin"), listOf("Kent Beck").withAuthor("  Robert C. Martin "))
    }

    @Test
    fun trailingCommaIsDropped() {
        assertEquals(listOf("Kent Beck"), emptyList<String>().withAuthor("Kent Beck,"))
    }

    @Test
    fun blankIsIgnored() {
        assertEquals(listOf("Kent Beck"), listOf("Kent Beck").withAuthor("   "))
    }

    @Test
    fun duplicateIgnoresCase() {
        assertEquals(listOf("Kent Beck"), listOf("Kent Beck").withAuthor("kent beck"))
    }

    @Test
    fun suggestionsSkipAddedAuthors() {
        assertEquals(listOf("Martin Fowler"), listOf("Kent Beck", "Martin Fowler").withoutAdded(listOf("kent beck")))
    }
}
