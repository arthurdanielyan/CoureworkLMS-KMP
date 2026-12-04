package com.coursework.lms.featureNotifications.di

import com.coursework.lms.featureNotifications.api.NotificationsComponent
import com.coursework.lms.featureNotifications.impl.NotificationsComponentImpl
import com.coursework.lms.featureNotifications.impl.mapper.NotificationViewStateMapper
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val notificationsModule = module {
    factory<NotificationsComponent.Factory> {
        NotificationsComponent.Factory { appComponentContext ->
            NotificationsComponentImpl(
                appComponentContext = appComponentContext,
                getNotificationsUseCase = get(),
                markNotificationReadUseCase = get(),
                markAllNotificationsReadUseCase = get(),
                snackbarMessageSender = get(),
                notificationViewStateMapper = get(),
            )
        }
    }

    factoryOf(::NotificationViewStateMapper)
}
