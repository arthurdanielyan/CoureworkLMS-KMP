package com.coursework.lms.featureManage.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.core.paging.PagingLoadState
import com.coursework.lms.core.paging.pagedItems
import com.coursework.lms.core.presentation.LoadingStatePresenter
import com.coursework.lms.core.presentation.filters.FilterChipRow
import com.coursework.lms.core.presentation.filters.FilterViewState
import com.coursework.lms.core.presentation.paging.pagingAppendSlot
import com.coursework.lms.core.presentation.paging.toDataLoadingState
import com.coursework.lms.core.presentation.viewState.StringValue
import com.coursework.lms.core.presentation.viewState.toComposeList
import com.coursework.lms.core.ui.PrimaryButton
import com.coursework.lms.core.ui.PullToRefresh
import com.coursework.lms.core.ui.SpacerHeight
import com.coursework.lms.core.ui.SpacerWidth
import com.coursework.lms.core.ui.TextButton
import com.coursework.lms.core.ui.TextField
import com.coursework.lms.domain.admin.model.CatalogList
import com.coursework.lms.domain.user.model.UserType
import com.coursework.lms.featureManage.api.ManageComponent
import com.coursework.lms.featureManage.api.ManageDialog
import com.coursework.lms.featureManage.api.ManageSection
import com.coursework.lms.featureManage.api.ManageUiCallbacks
import com.coursework.lms.featureManage.api.ManageViewState
import com.coursework.lms.featureManage.api.TeacherEmailItemViewState
import com.coursework.lms.featureManage.api.UserItemViewState
import lms.featuremanage.generated.resources.add
import lms.featuremanage.generated.resources.admin
import lms.featuremanage.generated.resources.cancel
import lms.featuremanage.generated.resources.catalog
import lms.featuremanage.generated.resources.categories
import lms.featuremanage.generated.resources.change
import lms.featuremanage.generated.resources.change_role_question
import lms.featuremanage.generated.resources.delete
import lms.featuremanage.generated.resources.delete_item_question
import lms.featuremanage.generated.resources.delete_teacher_question
import lms.featuremanage.generated.resources.delete_user_question
import lms.featuremanage.generated.resources.keep
import lms.featuremanage.generated.resources.languages
import lms.featuremanage.generated.resources.new_item_name
import lms.featuremanage.generated.resources.new_teacher_email
import lms.featuremanage.generated.resources.nothing_here
import lms.featuremanage.generated.resources.remove
import lms.featuremanage.generated.resources.remove_email_question
import lms.featuremanage.generated.resources.rename
import lms.featuremanage.generated.resources.save
import lms.featuremanage.generated.resources.search_users
import lms.featuremanage.generated.resources.student
import lms.featuremanage.generated.resources.teacher
import lms.featuremanage.generated.resources.teacher_emails
import lms.featuremanage.generated.resources.this_is_you
import lms.featuremanage.generated.resources.users
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import lms.featuremanage.generated.resources.Res.string as Strings

@Composable
fun ManageScreen(
    component: ManageComponent,
) {
    val state by component.uiState.collectAsState()
    val callbacks = component.uiCallbacks

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        PrimaryTabRow(selectedTabIndex = state.section.ordinal) {
            ManageSection.entries.forEach { section ->
                Tab(
                    selected = state.section == section,
                    onClick = { callbacks.onSectionSelect(section) },
                    text = {
                        Text(
                            text = stringResource(
                                when (section) {
                                    ManageSection.Users -> Strings.users
                                    ManageSection.TeacherEmails -> Strings.teacher_emails
                                    ManageSection.Catalog -> Strings.catalog
                                }
                            )
                        )
                    },
                )
            }
        }
        when (state.section) {
            ManageSection.Users -> UsersSection(state, component.usersPager, callbacks)
            ManageSection.TeacherEmails -> TeacherEmailsSection(state, component.teacherEmailsPager, callbacks)
            ManageSection.Catalog -> CatalogSection(state, callbacks)
        }
    }

    state.dialog?.let { ManageDialogContent(it, callbacks) }
}

@Composable
private fun UsersSection(
    state: ManageViewState,
    pager: Pager<*, UserItemViewState>,
    callbacks: ManageUiCallbacks,
) {
    TextField(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        value = state.userQuery,
        onValueChange = callbacks::onUserQueryType,
        label = stringResource(Strings.search_users),
        singleLine = true,
    )
    PagedList(pager = pager, key = { it.id }, state = state, callbacks = callbacks) { user ->
        UserItem(user = user, callbacks = callbacks)
    }
}

@Composable
private fun UserItem(
    user: UserItemViewState,
    callbacks: ManageUiCallbacks,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(
            text = user.name,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = user.email,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SpacerHeight(8.dp)
        if (user.isSelf) {
            Text(
                text = stringResource(Strings.this_is_you, stringResource(user.role.title())),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            return@Column
        }
        val roles = UserType.entries.map { role ->
            FilterViewState(
                id = role.ordinal,
                displayName = StringValue.StringResource(role.title()),
                isSelected = role == user.role,
            )
        }.toComposeList()
        FilterChipRow(
            filters = roles,
            onFilterSelect = { callbacks.onRoleSelect(user, UserType.entries[it.id]) },
        )
        TextButton(
            text = stringResource(Strings.delete),
            onClick = { callbacks.onDeleteUserClick(user) },
        )
    }
}

@Composable
private fun TeacherEmailsSection(
    state: ManageViewState,
    pager: Pager<*, TeacherEmailItemViewState>,
    callbacks: ManageUiCallbacks,
) {
    AddRow(
        value = state.newTeacherEmail,
        label = Strings.new_teacher_email,
        onValueChange = callbacks::onNewTeacherEmailType,
        onAddClick = callbacks::onAddTeacherEmailClick,
    )
    PagedList(pager = pager, key = { it.id }, state = state, callbacks = callbacks) { item ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.email,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = item.account.get(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(
                text = stringResource(Strings.remove),
                onClick = { callbacks.onRemoveTeacherEmailClick(item) },
            )
        }
    }
}

@Composable
private fun CatalogSection(
    state: ManageViewState,
    callbacks: ManageUiCallbacks,
) {
    val lists = CatalogList.entries.map { list ->
        FilterViewState(
            id = list.ordinal,
            displayName = StringValue.StringResource(
                when (list) {
                    CatalogList.Categories -> Strings.categories
                    CatalogList.Languages -> Strings.languages
                }
            ),
            isSelected = list == state.catalogList,
        )
    }.toComposeList()
    FilterChipRow(
        filters = lists,
        onFilterSelect = { callbacks.onCatalogListSelect(CatalogList.entries[it.id]) },
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    )
    AddRow(
        value = state.newCatalogItem,
        label = Strings.new_item_name,
        onValueChange = callbacks::onNewCatalogItemType,
        onAddClick = callbacks::onAddCatalogItemClick,
    )
    LoadingStatePresenter(
        modifier = Modifier.fillMaxSize(),
        dataLoadingState = state.catalogLoadingState,
        onRefresh = callbacks::onRefresh,
    ) {
        PullToRefresh(
            modifier = Modifier.fillMaxSize(),
            isRefreshing = state.isRefreshing,
            onRefresh = callbacks::onPullToRefresh,
        ) {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(items = state.catalogItems, key = { it.id }) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            modifier = Modifier.weight(1f),
                            text = item.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        TextButton(
                            text = stringResource(Strings.rename),
                            onClick = { callbacks.onRenameCatalogItemClick(item) },
                        )
                        TextButton(
                            text = stringResource(Strings.delete),
                            onClick = { callbacks.onDeleteCatalogItemClick(item) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddRow(
    value: String,
    label: StringResource,
    onValueChange: (String) -> Unit,
    onAddClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextField(
            modifier = Modifier.weight(1f),
            value = value,
            onValueChange = onValueChange,
            label = stringResource(label),
            singleLine = true,
        )
        SpacerWidth(8.dp)
        PrimaryButton(
            text = stringResource(Strings.add),
            onClick = onAddClick,
            enabled = value.isNotBlank(),
        )
    }
}

@Composable
private fun <V : Any> PagedList(
    pager: Pager<*, V>,
    key: (V) -> Any,
    state: ManageViewState,
    callbacks: ManageUiCallbacks,
    itemContent: @Composable (V) -> Unit,
) {
    LoadingStatePresenter(
        modifier = Modifier.fillMaxSize(),
        dataLoadingState = pager.initialLoadState.toDataLoadingState(),
        onRefresh = callbacks::onRefresh,
    ) {
        PullToRefresh(
            modifier = Modifier.fillMaxSize(),
            isRefreshing = state.isRefreshing,
            onRefresh = callbacks::onPullToRefresh,
        ) {
            if (pager.initialLoadState == PagingLoadState.Success && pager.viewStates.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                ) {
                    Text(
                        text = stringResource(Strings.nothing_here),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    pagedItems(pager = pager, key = key) { itemContent(it) }
                    pagingAppendSlot(pager)
                }
            }
        }
    }
}

@Composable
private fun ManageDialogContent(
    dialog: ManageDialog,
    callbacks: ManageUiCallbacks,
) {
    if (dialog is ManageDialog.RenameCatalogItem) {
        AlertDialog(
            onDismissRequest = callbacks::onDismissDialog,
            text = {
                TextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = dialog.name,
                    onValueChange = callbacks::onRenameTextType,
                    label = stringResource(Strings.new_item_name),
                    singleLine = true,
                )
            },
            confirmButton = {
                TextButton(
                    text = stringResource(Strings.save),
                    onClick = callbacks::onConfirmDialog,
                    enabled = dialog.name.isNotBlank(),
                )
            },
            dismissButton = {
                TextButton(text = stringResource(Strings.cancel), onClick = callbacks::onDismissDialog)
            },
        )
        return
    }
    val question = when (dialog) {
        is ManageDialog.ChangeRole -> stringResource(Strings.change_role_question, dialog.name, stringResource(dialog.role.title()))
        is ManageDialog.DeleteUser -> if (dialog.canOwnBooks) {
            stringResource(Strings.delete_teacher_question, dialog.name)
        } else {
            stringResource(Strings.delete_user_question, dialog.name)
        }
        is ManageDialog.RemoveTeacherEmail -> stringResource(Strings.remove_email_question, dialog.email)
        is ManageDialog.DeleteCatalogItem -> stringResource(Strings.delete_item_question, dialog.name)
        is ManageDialog.RenameCatalogItem -> ""
    }
    val action = when (dialog) {
        is ManageDialog.ChangeRole -> Strings.change
        is ManageDialog.RemoveTeacherEmail -> Strings.remove
        else -> Strings.delete
    }
    AlertDialog(
        onDismissRequest = callbacks::onDismissDialog,
        text = { Text(text = question) },
        confirmButton = {
            TextButton(text = stringResource(action), onClick = callbacks::onConfirmDialog)
        },
        dismissButton = {
            TextButton(text = stringResource(Strings.keep), onClick = callbacks::onDismissDialog)
        },
    )
}

private fun UserType.title(): StringResource {
    return when (this) {
        UserType.Student -> Strings.student
        UserType.Teacher -> Strings.teacher
        UserType.Admin -> Strings.admin
    }
}
