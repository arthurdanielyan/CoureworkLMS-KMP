package com.coursework.lms.data.admin.di

import com.coursework.lms.data.admin.AdminApi
import com.coursework.lms.data.admin.AdminRepositoryImpl
import com.coursework.lms.data.admin.mapper.CatalogPathMapper
import com.coursework.lms.data.admin.mapper.RoleQueryMapper
import com.coursework.lms.data.admin.mapper.TeacherEmailMapper
import com.coursework.lms.data.admin.mapper.UserSummaryMapper
import com.coursework.lms.domain.admin.repository.AdminRepository
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val adminDataModule = module {
    factory {
        AdminApi(
            httpClient = get(),
        )
    }

    factoryOf(::RoleQueryMapper)
    factoryOf(::UserSummaryMapper)
    factoryOf(::TeacherEmailMapper)
    factoryOf(::CatalogPathMapper)

    single<AdminRepository> {
        AdminRepositoryImpl(
            adminApi = get(),
            userSummaryMapper = get(),
            teacherEmailMapper = get(),
            roleQueryMapper = get(),
            catalogPathMapper = get(),
            namedItemMapper = get(),
        )
    }
}
