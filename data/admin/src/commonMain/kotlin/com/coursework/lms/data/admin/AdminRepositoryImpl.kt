package com.coursework.lms.data.admin

import com.coursework.lms.core.paging.PagingResult
import com.coursework.lms.core.utils.runSuspendCatching
import com.coursework.lms.data.admin.mapper.CatalogPathMapper
import com.coursework.lms.data.admin.mapper.RoleQueryMapper
import com.coursework.lms.data.admin.mapper.TeacherEmailMapper
import com.coursework.lms.data.admin.mapper.UserSummaryMapper
import com.coursework.lms.data.admin.response.AddTeacherEmailRequest
import com.coursework.lms.data.admin.response.CatalogItemRequest
import com.coursework.lms.data.admin.response.ChangeRoleRequest
import com.coursework.lms.data.common.mapper.NamedItemMapper
import com.coursework.lms.data.common.response.toPagingResult
import com.coursework.lms.domain.admin.model.CatalogList
import com.coursework.lms.domain.admin.model.TeacherEmail
import com.coursework.lms.domain.admin.model.UserSummary
import com.coursework.lms.domain.admin.repository.AdminRepository
import com.coursework.lms.domain.common.model.NamedItem
import com.coursework.lms.domain.user.model.UserType

internal class AdminRepositoryImpl(
    private val adminApi: AdminApi,
    private val userSummaryMapper: UserSummaryMapper,
    private val teacherEmailMapper: TeacherEmailMapper,
    private val roleQueryMapper: RoleQueryMapper,
    private val catalogPathMapper: CatalogPathMapper,
    private val namedItemMapper: NamedItemMapper,
) : AdminRepository {

    override suspend fun getUsers(query: String, page: Int, size: Int): Result<PagingResult<UserSummary>> {
        return runSuspendCatching { adminApi.getUsers(query, page, size).toPagingResult(userSummaryMapper) }
    }

    override suspend fun changeRole(userId: Long, role: UserType): Result<UserSummary> {
        return runSuspendCatching {
            userSummaryMapper.map(adminApi.changeRole(userId, ChangeRoleRequest(roleQueryMapper.map(role))))
        }
    }

    override suspend fun deleteUser(userId: Long): Result<Unit> {
        return runSuspendCatching { adminApi.deleteUser(userId) }
    }

    override suspend fun getTeacherEmails(page: Int, size: Int): Result<PagingResult<TeacherEmail>> {
        return runSuspendCatching { adminApi.getTeacherEmails(page, size).toPagingResult(teacherEmailMapper) }
    }

    override suspend fun addTeacherEmail(email: String): Result<TeacherEmail> {
        return runSuspendCatching { teacherEmailMapper.map(adminApi.addTeacherEmail(AddTeacherEmailRequest(email))) }
    }

    override suspend fun removeTeacherEmail(id: Long): Result<Unit> {
        return runSuspendCatching { adminApi.removeTeacherEmail(id) }
    }

    override suspend fun addCatalogItem(list: CatalogList, name: String): Result<NamedItem> {
        return runSuspendCatching {
            namedItemMapper.map(adminApi.addCatalogItem(catalogPathMapper.map(list), CatalogItemRequest(name)))
        }
    }

    override suspend fun renameCatalogItem(list: CatalogList, id: Int, name: String): Result<NamedItem> {
        return runSuspendCatching {
            namedItemMapper.map(adminApi.renameCatalogItem(catalogPathMapper.map(list), id, CatalogItemRequest(name)))
        }
    }

    override suspend fun deleteCatalogItem(list: CatalogList, id: Int): Result<Unit> {
        return runSuspendCatching { adminApi.deleteCatalogItem(catalogPathMapper.map(list), id) }
    }
}
