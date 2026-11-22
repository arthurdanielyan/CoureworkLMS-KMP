package com.coursework.lms.network

import kotlin.test.Test
import kotlin.test.assertEquals

class AbsoluteUrlTest {

    @Test
    fun relativeFileLinkIsResolvedAgainstTheServer() {
        assertEquals(
            "http://h:8080/api/v1/files/3",
            absoluteUrl("/api/v1/files/3", "http://h:8080"),
        )
    }

    @Test
    fun absoluteCoverUrlIsKept() {
        assertEquals(
            "https://covers.openlibrary.org/x.jpg",
            absoluteUrl("https://covers.openlibrary.org/x.jpg", "http://h:8080"),
        )
    }
}
