package com.coursework.lms.featureMain.api

import androidx.compose.runtime.Immutable

@Immutable
interface MainUiCallbacks {

    fun onBottomTabSelected(item: BottomBarItemViewState)
    fun onLogoutClick()
    fun onNotificationsClick()
}
