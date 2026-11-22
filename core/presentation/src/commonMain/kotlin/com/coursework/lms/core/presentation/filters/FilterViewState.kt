package com.coursework.lms.core.presentation.filters

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.presentation.viewState.StringValue
import org.jetbrains.compose.resources.DrawableResource

@Immutable
data class FilterViewState(
    val id: Int,
    val displayName: StringValue,
    val isSelected: Boolean,
    val leadingIconResId: DrawableResource? = null,
)
