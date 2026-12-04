package com.coursework.lms.featureManage.di

import com.coursework.lms.featureManage.api.ManageComponent
import com.coursework.lms.featureManage.impl.ManageComponentImpl
import com.coursework.lms.featureManage.impl.mapper.TeacherEmailItemViewStateMapper
import com.coursework.lms.featureManage.impl.mapper.UserItemViewStateMapper
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val manageModule = module {
    factory<ManageComponent.Factory> {
        ManageComponent.Factory { appComponentContext ->
            ManageComponentImpl(
                appComponentContext = appComponentContext,
                getUsersUseCase = get(),
                changeUserRoleUseCase = get(),
                deleteUserUseCase = get(),
                getTeacherEmailsUseCase = get(),
                addTeacherEmailUseCase = get(),
                removeTeacherEmailUseCase = get(),
                getCategories = get(),
                getLanguages = get(),
                addCatalogItemUseCase = get(),
                renameCatalogItemUseCase = get(),
                deleteCatalogItemUseCase = get(),
                userItemViewStateMapper = get(),
                teacherEmailItemViewStateMapper = get(),
                getAccountUseCase = get(),
                snackbarMessageSender = get(),
            )
        }
    }

    factoryOf(::UserItemViewStateMapper)
    factoryOf(::TeacherEmailItemViewStateMapper)
}
