package com.coursework.lms.data.common.response

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PageResponseTest {

    private fun page(number: Int, totalPages: Int) = PageResponse(
        content = listOf(1, 2),
        page = PageMetadata(number = number, size = 2, totalElements = 4, totalPages = totalPages),
    )

    @Test
    fun lastPageReachesTheEnd() {
        assertTrue(page(number = 0, totalPages = 1).toPagingResult { it }.isEndReached)
    }

    @Test
    fun earlierPageDoesNotReachTheEnd() {
        assertFalse(page(number = 0, totalPages = 3).toPagingResult { it }.isEndReached)
    }

    @Test
    fun emptyResultReachesTheEnd() {
        assertTrue(page(number = 0, totalPages = 0).toPagingResult { it }.isEndReached)
    }

    @Test
    fun contentIsMapped() {
        assertEquals(listOf("1", "2"), page(number = 0, totalPages = 1).toPagingResult { it.toString() }.data)
    }
}
