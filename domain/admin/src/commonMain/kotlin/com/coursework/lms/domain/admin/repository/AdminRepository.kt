package com.coursework.lms.domain.admin.repository

import com.coursework.lms.core.paging.PagingResult
import com.coursework.lms.domain.admin.model.CatalogList
import com.coursework.lms.domain.admin.model.TeacherEmail
import com.coursework.lms.domain.admin.model.UserSummary
import com.coursework.lms.domain.common.model.NamedItem
import com.coursework.lms.domain.user.model.UserType

interface AdminRepository {

    suspend fun getUsers(query: String, page: Int, size: Int): Result<PagingResult<UserSummary>>

    suspend fun changeRole(userId: Long, role: UserType): Result<UserSummary>

    suspend fun deleteUser(userId: Long): Result<Unit>

    suspend fun getTeacherEmails(page: Int, size: Int): Result<PagingResult<TeacherEmail>>

    suspend fun addTeacherEmail(email: String): Result<TeacherEmail>

    suspend fun removeTeacherEmail(id: Long): Result<Unit>

    suspend fun addCatalogItem(list: CatalogList, name: String): Result<NamedItem>

    suspend fun renameCatalogItem(list: CatalogList, id: Int, name: String): Result<NamedItem>

    suspend fun deleteCatalogItem(list: CatalogList, id: Int): Result<Unit>
}
