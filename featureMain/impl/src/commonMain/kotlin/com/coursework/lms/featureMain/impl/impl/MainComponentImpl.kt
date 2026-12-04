package com.coursework.lms.featureMain.impl.impl

import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.bringToFront
import com.arkivanov.essenty.backhandler.BackCallback
import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.decompose.appChildStack
import com.coursework.lms.core.utils.stateInWhileSubscribed
import com.arkivanov.essenty.lifecycle.doOnResume
import com.coursework.lms.domain.auth.usecase.LogoutUseCase
import com.coursework.lms.domain.notifications.usecase.GetUnreadNotificationCountUseCase
import com.coursework.lms.domain.user.model.UserType
import com.coursework.lms.domain.user.usecase.GetUserTypeUseCase
import com.coursework.lms.featureFavorites.api.FavouritesComponent
import com.coursework.lms.featureMain.api.BottomBarItemViewState
import com.coursework.lms.featureMain.api.BottomBarType
import com.coursework.lms.featureMain.api.MainComponent
import com.coursework.lms.featureMain.api.MainScreenConfig
import com.coursework.lms.featureMain.api.MainUiCallbacks
import com.coursework.lms.featureMain.api.MainViewState
import com.coursework.lms.featureMyAddedBooks.api.MyAddedBooksComponent
import com.coursework.lms.featureReservations.api.ReservationsComponent
import com.coursework.lms.featureSearchBooks.api.SearchBooksRootComponent
import com.coursework.lms.root.api.RootScreenConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class MainComponentImpl(
    appComponentContext: AppComponentContext,
    private val getUserTypeUseCase: GetUserTypeUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val getUnreadNotificationCountUseCase: GetUnreadNotificationCountUseCase,
    searchBooksRootComponentFactory: SearchBooksRootComponent.Factory,
    favouritesComponentFactory: FavouritesComponent.Factory,
    myAddedBooksComponentFactory: MyAddedBooksComponent.Factory,
    reservationsComponentFactory: ReservationsComponent.Factory,
) : MainComponent,
    MainUiCallbacks,
    AppComponentContext by appComponentContext {

    private val bottomBarType = MutableStateFlow<BottomBarType>(BottomBarType.Student)
    private val selectedItem = MutableStateFlow(BottomBarItemViewState.Search)
    private val unreadNotificationCount = MutableStateFlow(0L)

    override val uiState = combine(
        bottomBarType,
        selectedItem,
        unreadNotificationCount,
    ) { bottomBarType, selectedItem, unreadNotificationCount ->

        MainViewState(
            bottomBarType = bottomBarType,
            selectedItem = selectedItem,
            unreadNotificationCount = unreadNotificationCount,
        )
    }.stateInWhileSubscribed(componentScope, MainViewState())

    override val uiCallbacks = this

    private val stackNavigation = StackNavigation<MainScreenConfig>()

    override val childStack = appChildStack(
        source = stackNavigation,
        serializer = MainScreenConfig.serializer(),
        initialConfiguration = MainScreenConfig.SearchConfig,
        handleBackButton = false,
        childFactory = { config, childContext ->
            when (config) {
                MainScreenConfig.SearchConfig -> searchBooksRootComponentFactory(
                    appComponentContext = childContext,
                )

                MainScreenConfig.FavouritesConfig -> favouritesComponentFactory(
                    appComponentContext = childContext,
                )

                MainScreenConfig.ReservationsConfig -> reservationsComponentFactory(
                    appComponentContext = childContext,
                )

                MainScreenConfig.MyAddedBooksConfig -> myAddedBooksComponentFactory(
                    appComponentContext = childContext,
                )
            }
        },
        onNavigate = { config, onComplete ->
            stackNavigation.bringToFront(config) {
                onComplete(true)
            }
        },
    )

    private val backToSearchCallback = BackCallback(isEnabled = false) {
        stackNavigation.bringToFront(MainScreenConfig.SearchConfig)
    }

    init {
        backHandler.register(backToSearchCallback)
        getUserType()
        observeChildStack()
        lifecycle.doOnResume { loadUnreadNotificationCount() }
    }

    private fun loadUnreadNotificationCount() {
        componentScope.launch {
            getUnreadNotificationCountUseCase().onSuccess { count ->
                unreadNotificationCount.update { count }
            }
        }
    }

    override fun onNotificationsClick() {
        appRouter.navigate(RootScreenConfig.NotificationsConfig)
    }

    private fun observeChildStack() {
        childStack.observeWithLifecycle { stack ->
            val activeConfig = stack.active.configuration
            backToSearchCallback.isEnabled = activeConfig != MainScreenConfig.SearchConfig
            selectedItem.update { activeConfig.toItem() }
        }
    }

    private fun getUserType() {
        componentScope.launch {
            when(getUserTypeUseCase()) {
                UserType.Student -> {
                    bottomBarType.update {
                        BottomBarType.Student
                    }
                }
                UserType.Teacher -> {
                    bottomBarType.update {
                        BottomBarType.Teacher
                    }
                }
            }
        }
    }

    private fun BottomBarItemViewState.toConfig(): MainScreenConfig {
        return when (this) {
            BottomBarItemViewState.Search -> MainScreenConfig.SearchConfig
            BottomBarItemViewState.Favourites -> MainScreenConfig.FavouritesConfig
            BottomBarItemViewState.Reservations -> MainScreenConfig.ReservationsConfig
            BottomBarItemViewState.MyBooks -> MainScreenConfig.MyAddedBooksConfig
        }
    }

    private fun MainScreenConfig.toItem(): BottomBarItemViewState {
        return when (this) {
            MainScreenConfig.SearchConfig -> BottomBarItemViewState.Search
            MainScreenConfig.FavouritesConfig -> BottomBarItemViewState.Favourites
            MainScreenConfig.ReservationsConfig -> BottomBarItemViewState.Reservations
            MainScreenConfig.MyAddedBooksConfig -> BottomBarItemViewState.MyBooks
        }
    }

    override fun onBottomTabSelected(item: BottomBarItemViewState) {
        stackNavigation.bringToFront(item.toConfig())
    }

    override fun onLogoutClick() {
        componentScope.launch {
            logoutUseCase()
            appRouter.navigate(RootScreenConfig.LoginConfig())
        }
    }
}
