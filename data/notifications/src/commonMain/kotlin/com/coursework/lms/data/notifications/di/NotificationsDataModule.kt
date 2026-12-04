package com.coursework.lms.data.notifications.di

import com.coursework.lms.data.notifications.NotificationsApi
import com.coursework.lms.data.notifications.NotificationsRepositoryImpl
import com.coursework.lms.data.notifications.mapper.NotificationMapper
import com.coursework.lms.domain.notifications.repository.NotificationsRepository
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val notificationsDataModule = module {
    factory {
        NotificationsApi(
            httpClient = get(),
        )
    }

    factoryOf(::NotificationMapper)

    single<NotificationsRepository> {
        NotificationsRepositoryImpl(
            notificationsApi = get(),
            notificationMapper = get(),
        )
    }
}
