package com.coursework.lms.root.impl.snackbar

import com.coursework.lms.core.presentation.snackbar.SnackbarAction
import com.coursework.lms.core.presentation.viewState.StringValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SnackbarMessageHandlerTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun test(block: suspend TestScope.() -> Unit) = runTest(dispatcher) { block() }

    @Test
    fun messageWithAnActionCarriesItsLabelAndCallback() = test {
        val handler = SnackbarMessageHandler()
        var opened = false

        handler.sendSnackbarMessage(
            message = StringValue.RawString("“Clean Code” downloaded"),
            action = SnackbarAction(label = StringValue.RawString("Open")) { opened = true },
        )
        advanceTimeBy(100)

        val message = assertNotNull(handler.currentMessage.value)
        assertEquals("“Clean Code” downloaded", message.text)
        assertEquals("Open", message.actionLabel)
        assertNotNull(message.onAction).invoke()
        assertTrue(opened)
    }

    @Test
    fun plainMessageHasNoAction() = test {
        val handler = SnackbarMessageHandler()

        handler.sendSnackbarMessage(StringValue.RawString("Saved"))
        advanceTimeBy(100)

        val message = assertNotNull(handler.currentMessage.value)
        assertNull(message.actionLabel)
        assertNull(message.onAction)
    }

    @Test
    fun messageWithAnActionStaysLongEnoughToTap() = test {
        val handler = SnackbarMessageHandler()

        handler.sendSnackbarMessage(StringValue.RawString("Plain"))
        advanceTimeBy(3_500)
        assertNull(handler.currentMessage.value)

        handler.sendSnackbarMessage(
            message = StringValue.RawString("Downloaded"),
            action = SnackbarAction(label = StringValue.RawString("Open")) {},
        )
        advanceTimeBy(3_500)
        assertNotNull(handler.currentMessage.value)
        advanceTimeBy(3_000)
        assertNull(handler.currentMessage.value)
    }
}
