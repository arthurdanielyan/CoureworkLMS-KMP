package com.coursework.lms.core.paging

import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import com.coursework.lms.core.utils.runSuspendCatching
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.yield

@Stable
class Pager<S, V>(
    val size: Int,
    private val scope: CoroutineScope,
    private val idOf: (S) -> Any,
    private val viewStateMapper: (items: List<S>, isEndReached: Boolean) -> List<V>,
    private val cacheSource: () -> CacheSource<S>? = { null },
    private val initialLoadMode: () -> InitialLoadMode = { InitialLoadMode.NetworkThenCache },
    val initialPagesCount: Int = DEFAULT_INITIAL_PAGES_COUNT,
    val prefetchedPagesCount: Int = DEFAULT_PREFETCHED_PAGES_COUNT,
    val prefetchDistance: Int = size,
    private val load: suspend (page: Int, size: Int) -> PagingResult<S>,
) {

    private val _items = mutableStateListOf<S>()

    val items: List<S> get() = _items

    val itemCount: Int get() = _items.size

    val viewStates: List<V> by derivedStateOf { viewStateMapper(_items, isEndReached) }

    var initialLoadState: PagingLoadState by mutableStateOf(PagingLoadState.Loading)
        private set

    var appendLoadState: PagingLoadState by mutableStateOf(PagingLoadState.Success)
        private set

    var refreshState: PagingLoadState by mutableStateOf(PagingLoadState.Success)
        private set

    var isEndReached: Boolean by mutableStateOf(false)
        private set

    var fromCacheReason: Throwable? by mutableStateOf(null)
        private set

    private val mutex = Mutex()

    private var nextPage = FIRST_PAGE

    private var loadJob: Job? = null

    private var refreshJob: Job? = null

    private var initialLoadJob: Job? = null

    private var isServingFromCache = false

    private var isLoadMorePending = false

    init {
        scope.launch {
            yield()
            startInitialLoad()
        }
    }

    private fun startInitialLoad() {
        val cache = cacheSource()
        if (cache == null) {
            loadMore()
            return
        }

        when (initialLoadMode()) {
            InitialLoadMode.NetworkThenCache -> loadMore()
            InitialLoadMode.CacheThenNetwork -> loadCacheThenNetwork(cache)
            InitialLoadMode.CacheOnly -> loadCacheOnly(cache)
        }
    }

    private fun loadCacheThenNetwork(cache: CacheSource<S>) {
        initialLoadJob = scope.launch {
            val seeded = mutex.withLock { seedFromCache(cache) }

            if (!seeded) {
                handOverToSource()
                return@launch
            }

            runSuspendCatching {
                mutex.withLock { reloadFromStart() }
            }
            initialLoadJob = null
            replayPendingLoadMore()
        }
    }

    private fun loadCacheOnly(cache: CacheSource<S>) {
        initialLoadJob = scope.launch {
            val committed = mutex.withLock { commitCachedWindow(cache) }

            if (!committed) {
                handOverToSource()
                return@launch
            }
            initialLoadJob = null
            replayPendingLoadMore()
        }
    }

    private fun handOverToSource() {
        initialLoadJob = null
        loadMore()
    }

    private suspend fun seedFromCache(cache: CacheSource<S>): Boolean {
        val window = readCachedWindow(cache) ?: return false
        if (window.items.isEmpty()) return false

        val seenIds = mutableSetOf<Any>()
        _items.addAll(window.items.filter { seenIds.add(idOf(it)) })
        initialLoadState = PagingLoadState.Success

        return true
    }

    private suspend fun commitCachedWindow(cache: CacheSource<S>): Boolean {
        val window = readCachedWindow(cache) ?: return false

        val seenIds = mutableSetOf<Any>()
        val cached = window.items.filter { seenIds.add(idOf(it)) }
        if (cached.isEmpty()) return false

        _items.addAll(cached)
        nextPage = cached.size / size
        isEndReached = false
        isServingFromCache = !window.isEndReached
        fromCacheReason = null
        initialLoadState = PagingLoadState.Success

        return true
    }

    private suspend fun readCachedWindow(cache: CacheSource<S>): OpeningWindow<S>? {
        return try {
            fetchOpeningWindow(cache.load)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Throwable) {
            null
        }
    }

    fun retry() {
        if (isEndReached) {
            refresh()
        } else {
            loadMore()
        }
    }

    fun refresh() {
        startRefresh(pagesToFetch = initialPagesCount)
    }

    fun refreshLoadedPages() {
        startRefresh(pagesToFetch = nextPage.coerceAtLeast(1))
    }

    suspend fun refreshAndAwait(): PagingLoadState {
        refreshJob?.join()
        refresh()
        refreshJob?.join()
        return refreshState
    }

    private fun startRefresh(pagesToFetch: Int) {
        if (refreshJob?.isActive == true) return

        loadJob?.cancel()
        initialLoadJob?.cancel()
        appendLoadState = if (isLoadMorePending && _items.isNotEmpty()) {
            PagingLoadState.Loading
        } else {
            PagingLoadState.Success
        }

        refreshJob = scope.launch {
            refreshState = PagingLoadState.Loading

            runSuspendCatching {
                mutex.withLock { reloadFromStart(pagesToFetch) }
            }.onSuccess { cacheReason ->
                refreshState = if (cacheReason == null) {
                    PagingLoadState.Success
                } else {
                    PagingLoadState.Error(cacheReason)
                }
            }.onFailure { throwable ->
                refreshState = PagingLoadState.Error(throwable)
            }
            refreshJob = null
            replayPendingLoadMore()
        }
    }

    suspend fun upsertNewest(newItems: List<S>) {
        if (newItems.isEmpty()) return

        mutex.withLock {
            val indexById = _items.withIndex().associate { (index, item) -> idOf(item) to index }
            val unseen = mutableListOf<S>()
            var isAnyReplaced = false

            Snapshot.withMutableSnapshot {
                newItems.forEach { item ->
                    val index = indexById[idOf(item)]
                    when {
                        index == null -> unseen += item
                        _items[index] != item -> {
                            _items[index] = item
                            isAnyReplaced = true
                        }
                    }
                }
                _items.addAll(0, unseen)
            }
            if (unseen.isEmpty() && !isAnyReplaced) return@withLock

            cacheSource()?.upsert(newItems)
        }
    }

    suspend fun insert(item: S, position: (items: List<S>) -> Int) {
        mutex.withLock {
            val id = idOf(item)
            val existingIndex = _items.indexOfFirst { idOf(it) == id }
            val others = if (existingIndex < 0) {
                _items
            } else {
                _items.filterIndexed { index, _ -> index != existingIndex }
            }
            val targetIndex = position(others)

            when {
                targetIndex < 0 -> if (existingIndex >= 0) _items.removeAt(existingIndex)
                existingIndex == targetIndex -> _items[existingIndex] = item
                existingIndex < 0 -> _items.add(targetIndex, item)
                else -> Snapshot.withMutableSnapshot {
                    _items.removeAt(existingIndex)
                    _items.add(targetIndex, item)
                }
            }
        }
    }

    suspend fun replace(item: S) {
        mutex.withLock {
            val id = idOf(item)
            val index = _items.indexOfFirst { idOf(it) == id }
            if (index < 0) return@withLock

            _items[index] = item
        }
    }

    suspend fun remove(id: Any) {
        mutex.withLock {
            val index = _items.indexOfFirst { idOf(it) == id }
            if (index < 0) return@withLock

            _items.removeAt(index)
        }
    }

    fun invalidate() {
        loadJob?.cancel()
        loadJob = null
        refreshJob?.cancel()
        refreshJob = null
        initialLoadJob?.cancel()
        initialLoadJob = null
        nextPage = FIRST_PAGE
        _items.clear()
        isEndReached = false
        initialLoadState = PagingLoadState.Loading
        appendLoadState = PagingLoadState.Success
        refreshState = PagingLoadState.Success
        isServingFromCache = false
        fromCacheReason = null
        isLoadMorePending = false
        startInitialLoad()
    }

    internal fun loadMore() {
        if (loadJob?.isActive == true || isEndReached) return
        if (refreshJob?.isActive == true || initialLoadJob?.isActive == true) {
            isLoadMorePending = true
            if (_items.isNotEmpty()) appendLoadState = PagingLoadState.Loading
            return
        }
        isLoadMorePending = false

        val isInitialLoad = initialLoadState != PagingLoadState.Success
        val pagesToLoad = if (isInitialLoad) initialPagesCount else 1 + prefetchedPagesCount

        loadJob = scope.launch {
            if (isInitialLoad) {
                initialLoadState = PagingLoadState.Loading
            }

            runSuspendCatching {
                mutex.withLock { fillWindow(pagesToLoad) }
            }.onSuccess {
                appendLoadState = PagingLoadState.Success
            }.onFailure { throwable ->
                if (initialLoadState != PagingLoadState.Success) {
                    initialLoadState = PagingLoadState.Error(throwable)
                    appendLoadState = PagingLoadState.Success
                } else {
                    appendLoadState = PagingLoadState.Error(throwable)
                }
            }
        }
    }

    private fun replayPendingLoadMore() {
        if (!isLoadMorePending) return
        isLoadMorePending = false

        if (isEndReached) {
            appendLoadState = PagingLoadState.Success
            return
        }
        if (_items.isNotEmpty()) appendLoadState = PagingLoadState.Loading
        loadMore()
    }

    private suspend fun fillWindow(pagesToLoad: Int) {
        val knownIds = _items.mapTo(mutableSetOf(), idOf)
        val targetItemCount = _items.size + pagesToLoad * size
        val pageBudget = pagesToLoad + MAX_EXTRA_PAGES_PER_LOAD
        var pagesFetched = 0

        while (!isEndReached && _items.size < targetItemCount && pagesFetched < pageBudget) {
            if (_items.isNotEmpty()) {
                appendLoadState = PagingLoadState.Loading
            }

            val result = loadPage()
            pagesFetched++
            nextPage++
            isEndReached = result.isEndReached

            val unseen = result.data.filterNot { idOf(it) in knownIds }
            unseen.mapTo(knownIds, idOf)
            _items.addAll(unseen)

            initialLoadState = PagingLoadState.Success
        }
    }

    private suspend fun loadPage(): PagingResult<S> {
        val cache = cacheSource()
        if (isServingFromCache && cache != null) {
            val cached = cache.load(nextPage, size)
            if (!cached.isEndReached) return cached

            isServingFromCache = false
            nextPage--

            return cached.copy(isEndReached = false)
        }

        return try {
            val result = load(nextPage, size)
            if (nextPage == FIRST_PAGE) {
                cache?.clear()
                fromCacheReason = null
            }
            cache?.upsert(result.data)
            result
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (throwable: Throwable) {
            val nothingHasLoadedYet = initialLoadState != PagingLoadState.Success
            if (nothingHasLoadedYet && cache != null) {
                val cached = cache.load(nextPage, size)
                if (cached.data.isEmpty()) throw throwable

                isServingFromCache = true
                fromCacheReason = throwable
                cached
            } else {
                throw throwable
            }
        }
    }

    private suspend fun reloadFromStart(pagesToFetch: Int = initialPagesCount): Throwable? {
        val cache = cacheSource()

        var failure: Throwable? = null
        val window = try {
            fetchOpeningWindow(load, pagesToFetch)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (throwable: Throwable) {
            if (cache == null) throw throwable

            val cached = fetchOpeningWindow(cache.load, pagesToFetch)
            if (cached.items.isEmpty()) throw throwable

            failure = throwable
            cached
        }

        if (failure == null) {
            cache?.clear()
            cache?.upsert(window.items)
        }

        val seenIds = mutableSetOf<Any>()
        val deduped = window.items.filter { seenIds.add(idOf(it)) }

        _items.clear()
        _items.addAll(deduped)
        nextPage = if (failure == null) window.nextPage else deduped.size / size
        isEndReached = window.isEndReached && failure == null
        isServingFromCache = failure != null
        fromCacheReason = failure
        initialLoadState = PagingLoadState.Success
        appendLoadState = PagingLoadState.Success

        return failure
    }

    private suspend fun fetchOpeningWindow(
        fetch: suspend (page: Int, size: Int) -> PagingResult<S>,
        pagesToFetch: Int = initialPagesCount,
    ): OpeningWindow<S> {
        val fetched = mutableListOf<S>()
        val targetItemCount = pagesToFetch * size
        val pageBudget = pagesToFetch + MAX_EXTRA_PAGES_PER_LOAD
        var page = FIRST_PAGE
        var endReached = false

        while (!endReached && fetched.size < targetItemCount && page < pageBudget) {
            val result = fetch(page, size)
            fetched += result.data
            endReached = result.isEndReached
            page++
        }

        return OpeningWindow(
            items = fetched,
            nextPage = page,
            isEndReached = endReached,
        )
    }

    private companion object {
        const val FIRST_PAGE = 0
        const val DEFAULT_INITIAL_PAGES_COUNT = 1
        const val DEFAULT_PREFETCHED_PAGES_COUNT = 0
        const val MAX_EXTRA_PAGES_PER_LOAD = 5
    }
}

private class OpeningWindow<T>(
    val items: List<T>,
    val nextPage: Int,
    val isEndReached: Boolean,
)
