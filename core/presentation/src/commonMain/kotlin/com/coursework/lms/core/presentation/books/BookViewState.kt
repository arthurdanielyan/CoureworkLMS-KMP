package com.coursework.lms.core.presentation.books

import androidx.compose.runtime.Immutable
import com.coursework.lms.core.presentation.viewState.ComposeList

@Immutable
data class BookViewState(
    val id: Long,
    val title: String,
    val subtitle: String?,
    val authors: ComposeList<String>,
    val publisher: String?,
    val hasPdfVersion: Boolean,
    val rating: Float?,
    val coverImageUrl: String?,
)