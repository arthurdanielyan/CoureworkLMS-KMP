package com.coursework.lms.domain.admin.usecase

import com.coursework.lms.core.paging.PagingResult
import com.coursework.lms.domain.admin.model.CatalogList
import com.coursework.lms.domain.admin.model.TeacherEmail
import com.coursework.lms.domain.admin.model.UserSummary
import com.coursework.lms.domain.admin.repository.AdminRepository
import com.coursework.lms.domain.common.model.NamedItem
import com.coursework.lms.domain.user.model.UserType

class GetUsersUseCase(private val repository: AdminRepository) {
    suspend operator fun invoke(query: String, page: Int, size: Int): Result<PagingResult<UserSummary>> =
        repository.getUsers(query, page, size)
}

class ChangeUserRoleUseCase(private val repository: AdminRepository) {
    suspend operator fun invoke(userId: Long, role: UserType): Result<UserSummary> =
        repository.changeRole(userId, role)
}

class DeleteUserUseCase(private val repository: AdminRepository) {
    suspend operator fun invoke(userId: Long): Result<Unit> = repository.deleteUser(userId)
}

class GetTeacherEmailsUseCase(private val repository: AdminRepository) {
    suspend operator fun invoke(page: Int, size: Int): Result<PagingResult<TeacherEmail>> =
        repository.getTeacherEmails(page, size)
}

class AddTeacherEmailUseCase(private val repository: AdminRepository) {
    suspend operator fun invoke(email: String): Result<TeacherEmail> = repository.addTeacherEmail(email.trim())
}

class RemoveTeacherEmailUseCase(private val repository: AdminRepository) {
    suspend operator fun invoke(id: Long): Result<Unit> = repository.removeTeacherEmail(id)
}

class AddCatalogItemUseCase(private val repository: AdminRepository) {
    suspend operator fun invoke(list: CatalogList, name: String): Result<NamedItem> =
        repository.addCatalogItem(list, name.trim())
}

class RenameCatalogItemUseCase(private val repository: AdminRepository) {
    suspend operator fun invoke(list: CatalogList, id: Int, name: String): Result<NamedItem> =
        repository.renameCatalogItem(list, id, name.trim())
}

class DeleteCatalogItemUseCase(private val repository: AdminRepository) {
    suspend operator fun invoke(list: CatalogList, id: Int): Result<Unit> = repository.deleteCatalogItem(list, id)
}
