package com.coursework.lms.featureManage.impl

import com.arkivanov.essenty.lifecycle.doOnResume
import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.core.presentation.snackbar.SnackbarMessageSender
import com.coursework.lms.core.presentation.viewState.DataLoadingState
import com.coursework.lms.core.presentation.viewState.toComposeList
import com.coursework.lms.core.presentation.viewState.toDataLoadingState
import com.coursework.lms.core.presentation.viewState.toErrorMessage
import com.coursework.lms.core.utils.mapList
import com.coursework.lms.domain.admin.model.CatalogList
import com.coursework.lms.domain.admin.model.TeacherEmail
import com.coursework.lms.domain.admin.model.UserSummary
import com.coursework.lms.domain.admin.usecase.AddCatalogItemUseCase
import com.coursework.lms.domain.admin.usecase.AddTeacherEmailUseCase
import com.coursework.lms.domain.admin.usecase.ChangeUserRoleUseCase
import com.coursework.lms.domain.admin.usecase.DeleteCatalogItemUseCase
import com.coursework.lms.domain.admin.usecase.DeleteUserUseCase
import com.coursework.lms.domain.admin.usecase.GetTeacherEmailsUseCase
import com.coursework.lms.domain.admin.usecase.GetUsersUseCase
import com.coursework.lms.domain.admin.usecase.RemoveTeacherEmailUseCase
import com.coursework.lms.domain.admin.usecase.RenameCatalogItemUseCase
import com.coursework.lms.domain.bookDetails.usecase.GetCategories
import com.coursework.lms.domain.bookDetails.usecase.GetLanguages
import com.coursework.lms.domain.common.model.NamedItem
import com.coursework.lms.domain.user.model.UserType
import com.coursework.lms.domain.user.usecase.GetAccountUseCase
import com.coursework.lms.featureManage.api.ManageComponent
import com.coursework.lms.featureManage.api.ManageDialog
import com.coursework.lms.featureManage.api.ManageSection
import com.coursework.lms.featureManage.api.ManageUiCallbacks
import com.coursework.lms.featureManage.api.ManageViewState
import com.coursework.lms.featureManage.api.TeacherEmailItemViewState
import com.coursework.lms.featureManage.api.UserItemViewState
import com.coursework.lms.featureManage.impl.mapper.TeacherEmailItemViewStateMapper
import com.coursework.lms.featureManage.impl.mapper.UserItemViewStateMapper
import com.coursework.lms.core.paging.PagingLoadState
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
internal class ManageComponentImpl(
    appComponentContext: AppComponentContext,
    private val getUsersUseCase: GetUsersUseCase,
    private val changeUserRoleUseCase: ChangeUserRoleUseCase,
    private val deleteUserUseCase: DeleteUserUseCase,
    private val getTeacherEmailsUseCase: GetTeacherEmailsUseCase,
    private val addTeacherEmailUseCase: AddTeacherEmailUseCase,
    private val removeTeacherEmailUseCase: RemoveTeacherEmailUseCase,
    private val getCategories: GetCategories,
    private val getLanguages: GetLanguages,
    private val addCatalogItemUseCase: AddCatalogItemUseCase,
    private val renameCatalogItemUseCase: RenameCatalogItemUseCase,
    private val deleteCatalogItemUseCase: DeleteCatalogItemUseCase,
    private val userItemViewStateMapper: UserItemViewStateMapper,
    private val teacherEmailItemViewStateMapper: TeacherEmailItemViewStateMapper,
    private val getAccountUseCase: GetAccountUseCase,
    private val snackbarMessageSender: SnackbarMessageSender,
) : ManageComponent,
    ManageUiCallbacks,
    AppComponentContext by appComponentContext {

    private companion object {
        const val PageSize = 30
        const val SearchDebounceMillis = 400L
    }

    private val _uiState = MutableStateFlow(ManageViewState())
    override val uiState = _uiState.asStateFlow()

    override val uiCallbacks = this

    override val usersPager = Pager<UserSummary, UserItemViewState>(
        size = PageSize,
        scope = componentScope,
        idOf = { it.id },
        viewStateMapper = { items, _ ->
            userItemViewStateMapper.mapList(items) { UserItemViewStateMapper.Params(currentUserId = currentUserId) }
        },
    ) { page, size ->
        if (currentUserId == null) {
            currentUserId = getAccountUseCase().getOrNull()?.id
        }
        getUsersUseCase(query = _uiState.value.userQuery, page = page, size = size).getOrThrow()
    }

    private var currentUserId: Long? = null

    override val teacherEmailsPager = Pager<TeacherEmail, TeacherEmailItemViewState>(
        size = PageSize,
        scope = componentScope,
        idOf = { it.id },
        viewStateMapper = { items, _ -> teacherEmailItemViewStateMapper.mapList(items) },
    ) { page, size ->
        getTeacherEmailsUseCase(page = page, size = size).getOrThrow()
    }

    private val refreshEvent = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    init {
        loadCatalog()
        observeRefresh()
        _uiState.map { it.userQuery }
            .distinctUntilChanged()
            .drop(1)
            .debounce(SearchDebounceMillis)
            .onEach { usersPager.invalidate() }
            .launchIn(componentScope)
        var isFirstResume = true
        lifecycle.doOnResume {
            if (isFirstResume) {
                isFirstResume = false
            } else {
                usersPager.refreshLoadedPages()
                teacherEmailsPager.refreshLoadedPages()
            }
        }
    }

    private fun loadCatalog() {
        componentScope.launch {
            _uiState.update { it.copy(catalogLoadingState = DataLoadingState.Loading) }
            fetchCatalog().onFailure { throwable ->
                _uiState.update { it.copy(catalogLoadingState = throwable.toDataLoadingState()) }
            }
        }
    }

    private suspend fun fetchCatalog(): Result<List<NamedItem>> {
        val result = when (_uiState.value.catalogList) {
            CatalogList.Categories -> getCategories()
            CatalogList.Languages -> getLanguages()
        }
        return result.onSuccess { items ->
            _uiState.update {
                it.copy(catalogItems = items.toComposeList(), catalogLoadingState = DataLoadingState.Success)
            }
        }
    }

    private fun observeRefresh() {
        componentScope.launch {
            refreshEvent.collectLatest {
                val failure = when (_uiState.value.section) {
                    ManageSection.Users -> (usersPager.refreshAndAwait() as? PagingLoadState.Error)?.throwable
                    ManageSection.TeacherEmails -> (teacherEmailsPager.refreshAndAwait() as? PagingLoadState.Error)?.throwable
                    ManageSection.Catalog -> fetchCatalog().exceptionOrNull()
                }
                failure?.let { snackbarMessageSender.sendSnackbarMessage(it.toErrorMessage()) }
                _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }

    override fun onPullToRefresh() {
        _uiState.update { it.copy(isRefreshing = true) }
        refreshEvent.tryEmit(Unit)
    }

    override fun onSectionSelect(section: ManageSection) {
        _uiState.update { it.copy(section = section) }
    }

    override fun onRefresh() {
        when (_uiState.value.section) {
            ManageSection.Users -> usersPager.refresh()
            ManageSection.TeacherEmails -> teacherEmailsPager.refresh()
            ManageSection.Catalog -> loadCatalog()
        }
    }

    override fun onUserQueryType(query: String) {
        _uiState.update { it.copy(userQuery = query) }
    }

    override fun onRoleSelect(user: UserItemViewState, role: UserType) {
        if (user.role == role) return
        _uiState.update { it.copy(dialog = ManageDialog.ChangeRole(user.id, user.name, role)) }
    }

    override fun onDeleteUserClick(user: UserItemViewState) {
        _uiState.update { it.copy(dialog = ManageDialog.DeleteUser(user.id, user.name, user.canOwnBooks)) }
    }

    override fun onNewTeacherEmailType(email: String) {
        _uiState.update { it.copy(newTeacherEmail = email) }
    }

    override fun onAddTeacherEmailClick() {
        val email = _uiState.value.newTeacherEmail
        if (email.isBlank()) return
        componentScope.launch {
            addTeacherEmailUseCase(email)
                .onSuccess {
                    _uiState.update { it.copy(newTeacherEmail = "") }
                    teacherEmailsPager.refreshLoadedPages()
                    usersPager.refreshLoadedPages()
                }
                .onFailure(::showError)
        }
    }

    override fun onRemoveTeacherEmailClick(item: TeacherEmailItemViewState) {
        _uiState.update { it.copy(dialog = ManageDialog.RemoveTeacherEmail(item.id, item.email)) }
    }

    override fun onCatalogListSelect(list: CatalogList) {
        if (_uiState.value.catalogList == list) return
        _uiState.update { it.copy(catalogList = list, newCatalogItem = "") }
        loadCatalog()
    }

    override fun onNewCatalogItemType(name: String) {
        _uiState.update { it.copy(newCatalogItem = name) }
    }

    override fun onAddCatalogItemClick() {
        val state = _uiState.value
        if (state.newCatalogItem.isBlank()) return
        componentScope.launch {
            addCatalogItemUseCase(state.catalogList, state.newCatalogItem)
                .onSuccess {
                    _uiState.update { it.copy(newCatalogItem = "") }
                    loadCatalog()
                }
                .onFailure(::showError)
        }
    }

    override fun onRenameCatalogItemClick(item: NamedItem) {
        _uiState.update { it.copy(dialog = ManageDialog.RenameCatalogItem(item.id, item.displayName)) }
    }

    override fun onRenameTextType(name: String) {
        _uiState.update { state ->
            val dialog = state.dialog as? ManageDialog.RenameCatalogItem ?: return@update state
            state.copy(dialog = dialog.copy(name = name))
        }
    }

    override fun onDeleteCatalogItemClick(item: NamedItem) {
        _uiState.update { it.copy(dialog = ManageDialog.DeleteCatalogItem(item.id, item.displayName)) }
    }

    override fun onDismissDialog() {
        _uiState.update { it.copy(dialog = null) }
    }

    override fun onConfirmDialog() {
        val state = _uiState.value
        val dialog = state.dialog ?: return
        _uiState.update { it.copy(dialog = null) }
        componentScope.launch {
            when (dialog) {
                is ManageDialog.ChangeRole -> changeUserRoleUseCase(dialog.userId, dialog.role)
                    .onSuccess { usersPager.refreshLoadedPages() }

                is ManageDialog.DeleteUser -> deleteUserUseCase(dialog.userId)
                    .onSuccess { usersPager.remove(dialog.userId) }

                is ManageDialog.RemoveTeacherEmail -> removeTeacherEmailUseCase(dialog.id)
                    .onSuccess {
                        teacherEmailsPager.remove(dialog.id)
                        usersPager.refreshLoadedPages()
                    }

                is ManageDialog.RenameCatalogItem -> renameCatalogItemUseCase(state.catalogList, dialog.id, dialog.name)
                    .onSuccess { loadCatalog() }

                is ManageDialog.DeleteCatalogItem -> deleteCatalogItemUseCase(state.catalogList, dialog.id)
                    .onSuccess { loadCatalog() }
            }.onFailure(::showError)
        }
    }

    private fun showError(throwable: Throwable) {
        snackbarMessageSender.sendSnackbarMessage(throwable.toErrorMessage())
    }
}
