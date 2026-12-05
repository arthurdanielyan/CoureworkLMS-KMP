package com.coursework.lms.featureManage.api

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.core.presentation.viewState.ComposeList
import com.coursework.lms.core.presentation.viewState.DataLoadingState
import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.emptyComposeList
import com.coursework.lms.domain.admin.model.CatalogList
import com.coursework.lms.domain.common.model.NamedItem
import com.coursework.lms.domain.user.model.UserType
import kotlinx.coroutines.flow.StateFlow

interface ManageComponent {

    val uiState: StateFlow<ManageViewState>
    val uiCallbacks: ManageUiCallbacks
    val usersPager: Pager<*, UserItemViewState>
    val teacherEmailsPager: Pager<*, TeacherEmailItemViewState>

    fun interface Factory {
        operator fun invoke(
            appComponentContext: AppComponentContext
        ): ManageComponent
    }
}

enum class ManageSection { Users, TeacherEmails, Catalog }

@Immutable
data class ManageViewState(
    val section: ManageSection = ManageSection.Users,
    val userQuery: String = "",
    val newTeacherEmail: String = "",
    val catalogList: CatalogList = CatalogList.Categories,
    val catalogItems: ComposeList<NamedItem> = emptyComposeList(),
    val catalogLoadingState: DataLoadingState = DataLoadingState.Loading,
    val newCatalogItem: String = "",
    val dialog: ManageDialog? = null,
    val isRefreshing: Boolean = false,
)

@Immutable
sealed interface ManageDialog {
    data class ChangeRole(val userId: Long, val name: String, val role: UserType) : ManageDialog
    data class DeleteUser(val userId: Long, val name: String, val canOwnBooks: Boolean) : ManageDialog
    data class RemoveTeacherEmail(val id: Long, val email: String) : ManageDialog
    data class RenameCatalogItem(val id: Int, val name: String) : ManageDialog
    data class DeleteCatalogItem(val id: Int, val name: String) : ManageDialog
}

@Immutable
data class UserItemViewState(
    val id: Long,
    val name: String,
    val email: String,
    val role: UserType,
    val isSelf: Boolean,
    val canOwnBooks: Boolean,
)

@Immutable
data class TeacherEmailItemViewState(
    val id: Long,
    val email: String,
    val account: StringValue,
)

@Immutable
interface ManageUiCallbacks {

    fun onSectionSelect(section: ManageSection)
    fun onRefresh()
    fun onPullToRefresh()
    fun onUserQueryType(query: String)
    fun onRoleSelect(user: UserItemViewState, role: UserType)
    fun onDeleteUserClick(user: UserItemViewState)
    fun onNewTeacherEmailType(email: String)
    fun onAddTeacherEmailClick()
    fun onRemoveTeacherEmailClick(item: TeacherEmailItemViewState)
    fun onCatalogListSelect(list: CatalogList)
    fun onNewCatalogItemType(name: String)
    fun onAddCatalogItemClick()
    fun onRenameCatalogItemClick(item: NamedItem)
    fun onRenameTextType(name: String)
    fun onDeleteCatalogItemClick(item: NamedItem)
    fun onConfirmDialog()
    fun onDismissDialog()
}
