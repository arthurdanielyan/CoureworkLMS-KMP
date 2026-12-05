package com.coursework.lms.featureCirculation.api

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.paging.Pager
import com.coursework.lms.core.presentation.viewState.StringValue
import kotlinx.coroutines.flow.StateFlow

interface CirculationComponent {

    val uiState: StateFlow<CirculationViewState>
    val uiCallbacks: CirculationUiCallbacks
    val reservationsPager: Pager<*, CirculationItemViewState>

    fun interface Factory {
        operator fun invoke(
            appComponentContext: AppComponentContext
        ): CirculationComponent
    }
}

enum class CirculationFilter { All, Reserved, Borrowed, Overdue }

@Immutable
data class CirculationViewState(
    val selectedFilter: CirculationFilter = CirculationFilter.Reserved,
    val busyReservationId: Long? = null,
    val isRefreshing: Boolean = false,
)

@Immutable
enum class CirculationItemAction { HandOver, Return }

@Immutable
data class CirculationItemViewState(
    val id: Long,
    val bookId: Long,
    val title: String,
    val coverImageUrl: String?,
    val borrower: String?,
    val status: StringValue,
    val detail: StringValue?,
    val isWarning: Boolean,
    val action: CirculationItemAction?,
)

@Immutable
interface CirculationUiCallbacks {

    fun onFilterSelect(filter: CirculationFilter)
    fun onRefresh()
    fun onPullToRefresh()
    fun onBookClick(item: CirculationItemViewState)
    fun onActionClick(item: CirculationItemViewState)
}
