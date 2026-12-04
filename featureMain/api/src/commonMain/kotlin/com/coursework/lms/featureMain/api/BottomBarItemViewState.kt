package com.coursework.lms.featureMain.api

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.ui.resources.ic_favourites
import com.coursework.lms.featureMain.api.resources.favourites
import com.coursework.lms.featureMain.api.resources.ic_books
import com.coursework.lms.featureMain.api.resources.ic_search
import com.coursework.lms.featureMain.api.resources.ic_reservations
import com.coursework.lms.featureMain.api.resources.my_books
import com.coursework.lms.featureMain.api.resources.reservations
import com.coursework.lms.featureMain.api.resources.search
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import com.coursework.lms.core.ui.resources.Res.drawable as CoreDrawables
import com.coursework.lms.featureMain.api.resources.Res.drawable as Drawables
import com.coursework.lms.featureMain.api.resources.Res.string as Strings

@Immutable
sealed interface BottomBarType {

    val items: List<BottomBarItemViewState>

    data object Student : BottomBarType {
        override val items = listOf(
            BottomBarItemViewState.Search,
            BottomBarItemViewState.Favourites,
            BottomBarItemViewState.Reservations,
        )
    }

    data object Teacher : BottomBarType {
        override val items = listOf(
            BottomBarItemViewState.Search,
            BottomBarItemViewState.Favourites,
            BottomBarItemViewState.Reservations,
            BottomBarItemViewState.MyBooks,
        )
    }
}

enum class BottomBarItemViewState(
    val titleKey: StringResource,
    val icon: DrawableResource,
) {

    Search(
        titleKey = Strings.search,
        icon = Drawables.ic_search,
    ),

    Favourites(
        titleKey = Strings.favourites,
        icon = CoreDrawables.ic_favourites,
    ),

    Reservations(
        titleKey = Strings.reservations,
        icon = Drawables.ic_reservations,
    ),

    MyBooks(
        titleKey = Strings.my_books,
        icon = Drawables.ic_books,
    ),
}