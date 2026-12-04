@file:OptIn(ExperimentalTime::class)

package com.coursework.lms.core.presentation.viewState

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

class DateFormatTest {

    @Test
    fun dateIsDayMonthYear() {
        assertEquals("10 Dec 2026", formatDate(LocalDate(2026, 12, 10)))
    }

    @Test
    fun dateTimeIsShownInTheGivenZone() {
        val instant = Instant.parse("2026-12-06T14:05:21.813490Z")
        assertEquals("6 Dec 2026, 18:05", formatDateTime(instant, TimeZone.of("Asia/Yerevan")))
    }
}
