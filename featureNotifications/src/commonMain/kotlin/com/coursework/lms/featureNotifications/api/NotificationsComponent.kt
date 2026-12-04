package com.coursework.lms.featureNotifications.api

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.paging.Pager

interface NotificationsComponent {

    val uiCallbacks: NotificationsUiCallbacks
    val notificationsPager: Pager<*, NotificationItemViewState>

    fun interface Factory {
        operator fun invoke(
            appComponentContext: AppComponentContext
        ): NotificationsComponent
    }
}

@Immutable
interface NotificationsUiCallbacks {

    fun onBackClick()
    fun onRefresh()
    fun onNotificationClick(notification: NotificationItemViewState)
    fun onMarkAllReadClick()
}

@Immutable
data class NotificationItemViewState(
    val id: Long,
    val title: String,
    val message: String,
    val time: String,
    val isUnread: Boolean,
    val bookId: Long?,
    val bookTitle: String?,
)
