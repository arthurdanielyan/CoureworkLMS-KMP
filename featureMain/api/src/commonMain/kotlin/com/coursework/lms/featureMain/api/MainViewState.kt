package com.coursework.lms.featureMain.api

import androidx.compose.runtime.Immutable

@Immutable
data class MainViewState(
    val bottomBarType: BottomBarType = BottomBarType.Student,
    val selectedItem: BottomBarItemViewState = BottomBarItemViewState.Search,
    val unreadNotificationCount: Long = 0,
)
