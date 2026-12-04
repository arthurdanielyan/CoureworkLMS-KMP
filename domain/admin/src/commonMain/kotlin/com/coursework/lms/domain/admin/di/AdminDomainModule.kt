package com.coursework.lms.domain.admin.di

import com.coursework.lms.domain.admin.usecase.AddCatalogItemUseCase
import com.coursework.lms.domain.admin.usecase.AddTeacherEmailUseCase
import com.coursework.lms.domain.admin.usecase.ChangeUserRoleUseCase
import com.coursework.lms.domain.admin.usecase.DeleteCatalogItemUseCase
import com.coursework.lms.domain.admin.usecase.DeleteUserUseCase
import com.coursework.lms.domain.admin.usecase.GetTeacherEmailsUseCase
import com.coursework.lms.domain.admin.usecase.GetUsersUseCase
import com.coursework.lms.domain.admin.usecase.RemoveTeacherEmailUseCase
import com.coursework.lms.domain.admin.usecase.RenameCatalogItemUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val adminDomainModule = module {
    factoryOf(::GetUsersUseCase)
    factoryOf(::ChangeUserRoleUseCase)
    factoryOf(::DeleteUserUseCase)
    factoryOf(::GetTeacherEmailsUseCase)
    factoryOf(::AddTeacherEmailUseCase)
    factoryOf(::RemoveTeacherEmailUseCase)
    factoryOf(::AddCatalogItemUseCase)
    factoryOf(::RenameCatalogItemUseCase)
    factoryOf(::DeleteCatalogItemUseCase)
}
