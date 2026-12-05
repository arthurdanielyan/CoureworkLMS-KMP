package com.coursework.lms.core.paging

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class PagerRefreshTest {

    private fun pager(
        scope: kotlinx.coroutines.CoroutineScope,
        load: () -> List<String>,
    ): Pager<String, String> {
        return Pager(
            size = 20,
            scope = scope,
            idOf = { it },
            viewStateMapper = { items, _ -> items },
        ) { _, _ ->
            PagingResult(data = load(), isEndReached = true)
        }
    }

    @Test
    fun refreshAndAwaitReturnsOnceTheNewItemsAreLoaded() = runTest {
        var books = listOf("Clean Code")
        val pager = pager(this) { books }
        advanceUntilIdle()

        books = listOf("Clean Code", "Design Patterns")
        val state = pager.refreshAndAwait()

        assertEquals(PagingLoadState.Success, state)
        assertEquals(listOf("Clean Code", "Design Patterns"), pager.items.toList())
    }

    @Test
    fun refreshAndAwaitIncludesChangesMadeWhileAnotherRefreshWasRunning() = runTest {
        var books = listOf("Clean Code")
        val gate = CompletableDeferred<Unit>()
        var holdNextLoad = false
        val pager = Pager<String, String>(
            size = 20,
            scope = this,
            idOf = { it },
            viewStateMapper = { items, _ -> items },
        ) { _, _ ->
            val snapshot = books
            if (holdNextLoad) {
                holdNextLoad = false
                gate.await()
            }
            PagingResult(data = snapshot, isEndReached = true)
        }
        advanceUntilIdle()

        holdNextLoad = true
        pager.refresh()
        runCurrent()
        books = listOf("Clean Code", "Design Patterns")
        val pull = async { pager.refreshAndAwait() }
        runCurrent()
        gate.complete(Unit)
        pull.await()

        assertEquals(listOf("Clean Code", "Design Patterns"), pager.items.toList())
    }

    @Test
    fun refreshAndAwaitReportsAFailureAndKeepsTheOldItems() = runTest {
        var fail = false
        val pager = pager(this) {
            if (fail) error("offline")
            listOf("Clean Code")
        }
        advanceUntilIdle()
        assertEquals(PagingLoadState.Success, pager.initialLoadState)
        assertEquals(listOf("Clean Code"), pager.items.toList())

        fail = true
        val state = pager.refreshAndAwait()

        assertIs<PagingLoadState.Error>(state)
        assertEquals(listOf("Clean Code"), pager.items.toList())
    }
}
