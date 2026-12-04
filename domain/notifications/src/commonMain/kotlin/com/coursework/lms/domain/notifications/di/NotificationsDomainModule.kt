package com.coursework.lms.domain.notifications.di

import com.coursework.lms.domain.notifications.usecase.GetNotificationsUseCase
import com.coursework.lms.domain.notifications.usecase.GetUnreadNotificationCountUseCase
import com.coursework.lms.domain.notifications.usecase.MarkAllNotificationsReadUseCase
import com.coursework.lms.domain.notifications.usecase.MarkNotificationReadUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val notificationsDomainModule = module {
    factoryOf(::GetNotificationsUseCase)
    factoryOf(::GetUnreadNotificationCountUseCase)
    factoryOf(::MarkNotificationReadUseCase)
    factoryOf(::MarkAllNotificationsReadUseCase)
}
