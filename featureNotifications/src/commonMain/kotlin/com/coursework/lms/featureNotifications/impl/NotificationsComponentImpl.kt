@file:OptIn(ExperimentalTime::class)

package com.coursework.lms.featureNotifications.impl

import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.core.presentation.snackbar.SnackbarMessageSender
import com.coursework.lms.core.presentation.viewState.toErrorMessage
import com.coursework.lms.domain.notifications.model.Notification
import com.coursework.lms.domain.notifications.usecase.GetNotificationsUseCase
import com.coursework.lms.domain.notifications.usecase.MarkAllNotificationsReadUseCase
import com.coursework.lms.domain.notifications.usecase.MarkNotificationReadUseCase
import com.coursework.lms.featureNotifications.api.NotificationItemViewState
import com.coursework.lms.featureNotifications.api.NotificationsComponent
import com.coursework.lms.featureNotifications.api.NotificationsUiCallbacks
import com.coursework.lms.core.utils.mapList
import com.coursework.lms.featureNotifications.impl.mapper.NotificationViewStateMapper
import com.coursework.lms.root.api.RootScreenConfig
import com.coursework.lms.core.paging.PagingLoadState
import com.coursework.lms.featureNotifications.api.NotificationsViewState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.ExperimentalTime

internal class NotificationsComponentImpl(
    appComponentContext: AppComponentContext,
    private val getNotificationsUseCase: GetNotificationsUseCase,
    private val markNotificationReadUseCase: MarkNotificationReadUseCase,
    private val markAllNotificationsReadUseCase: MarkAllNotificationsReadUseCase,
    private val snackbarMessageSender: SnackbarMessageSender,
    private val notificationViewStateMapper: NotificationViewStateMapper,
) : NotificationsComponent,
    NotificationsUiCallbacks,
    AppComponentContext by appComponentContext {

    private companion object {
        const val PageSize = 20
    }

    private val loaded = mutableMapOf<Long, Notification>()
    private val refreshEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    private val _uiState = MutableStateFlow(NotificationsViewState())
    override val uiState = _uiState.asStateFlow()

    override val uiCallbacks = this

    override val notificationsPager = Pager<Notification, NotificationItemViewState>(
        size = PageSize,
        scope = componentScope,
        idOf = { it.id },
        viewStateMapper = { items, _ -> notificationViewStateMapper.mapList(items) },
    ) { page, size ->
        getNotificationsUseCase(page = page, size = size).getOrThrow().also { result ->
            result.data.forEach { loaded[it.id] = it }
        }
    }

    override fun onBackClick() {
        appRouter.pop()
    }

    init {
        observeRefresh()
    }

    private fun observeRefresh() {
        componentScope.launch {
            refreshEvent.collectLatest {
                val result = notificationsPager.refreshAndAwait()
                if (result is PagingLoadState.Error) {
                    snackbarMessageSender.sendSnackbarMessage(result.throwable.toErrorMessage())
                }
                _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }

    override fun onRefresh() {
        notificationsPager.refresh()
    }

    override fun onPullToRefresh() {
        _uiState.update { it.copy(isRefreshing = true) }
        refreshEvent.tryEmit(Unit)
    }

    override fun onNotificationClick(notification: NotificationItemViewState) {
        if (notification.isUnread) {
            componentScope.launch {
                markNotificationReadUseCase(notification.id).onSuccess {
                    loaded[notification.id]?.let { notificationsPager.replace(it.copy(isRead = true)) }
                }
            }
        }
        val bookId = notification.bookId ?: return
        appRouter.navigate(
            RootScreenConfig.BookDetailsConfig(
                bookId = bookId,
                bookTitle = notification.bookTitle.orEmpty(),
            )
        )
    }

    override fun onMarkAllReadClick() {
        componentScope.launch {
            markAllNotificationsReadUseCase()
                .onSuccess { notificationsPager.refreshLoadedPages() }
                .onFailure { throwable ->
                    snackbarMessageSender.sendSnackbarMessage(throwable.toErrorMessage())
                }
        }
    }
}
