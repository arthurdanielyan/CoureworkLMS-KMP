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

    override fun onRefresh() {
        notificationsPager.refresh()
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
