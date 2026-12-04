package com.coursework.lms.featureMain.ui

import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.stack.animation.fade
import com.arkivanov.decompose.extensions.compose.stack.animation.stackAnimation
import com.coursework.lms.featureFavorites.api.FavouritesComponent
import com.coursework.lms.featureFavorites.ui.FavouritesScreen
import com.coursework.lms.featureMain.api.MainComponent
import com.coursework.lms.featureMain.ui.bottomBar.BottomBar
import com.coursework.lms.featureMyAddedBooks.api.MyAddedBooksComponent
import com.coursework.lms.featureMyAddedBooks.ui.MyAddedBooksScreen
import com.coursework.lms.featureCirculation.api.CirculationComponent
import com.coursework.lms.featureCirculation.ui.CirculationScreen
import com.coursework.lms.featureManage.api.ManageComponent
import com.coursework.lms.featureManage.ui.ManageScreen
import com.coursework.lms.featureProfile.api.ProfileComponent
import com.coursework.lms.featureProfile.ui.ProfileScreen
import com.coursework.lms.featureReservations.api.ReservationsComponent
import com.coursework.lms.featureReservations.ui.ReservationsScreen
import com.coursework.lms.featureSearchBooks.api.SearchBooksRootComponent
import com.coursework.lms.featureSearchBooks.impl.root.ui.SearchBooksFlow

@Composable
fun MainScreen(
    component: MainComponent,
) {
    val state by component.uiState.collectAsState()
    val callbacks = component.uiCallbacks

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Children(
            modifier = Modifier.weight(1f),
            stack = component.childStack,
            animation = stackAnimation(fade(tween(TabAnimationDuration))),
        ) {
            val topBar: @Composable () -> Unit = {
                MainTopBar(
                    unreadNotificationCount = state.unreadNotificationCount,
                    onNotificationsClick = callbacks::onNotificationsClick,
                )
            }
            when (val child = it.instance) {
                is SearchBooksRootComponent -> SearchBooksFlow(
                    component = child,
                    header = topBar,
                )

                is FavouritesComponent -> TabWithTopBar(topBar = topBar) {
                    FavouritesScreen(child)
                }

                is ReservationsComponent -> TabWithTopBar(topBar = topBar) {
                    ReservationsScreen(child)
                }

                is CirculationComponent -> TabWithTopBar(topBar = topBar) {
                    CirculationScreen(child)
                }

                is ManageComponent -> TabWithTopBar(topBar = topBar) {
                    ManageScreen(child)
                }

                is ProfileComponent -> TabWithTopBar(topBar = topBar) {
                    ProfileScreen(child)
                }

                is MyAddedBooksComponent -> TabWithTopBar(topBar = topBar) {
                    MyAddedBooksScreen(child)
                }
            }
        }
        BottomBar(
            bottomBarType = state.bottomBarType,
            selectedItem = state.selectedItem,
            onTabSelected = callbacks::onBottomTabSelected
        )
    }
}

@Composable
private fun TabWithTopBar(
    topBar: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        topBar()
        Box(modifier = Modifier.weight(1f)) {
            content()
        }
    }
}

private const val TabAnimationDuration = 500
