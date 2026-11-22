package com.coursework.lms.core.ui

import androidx.compose.runtime.Composable

@Composable
expect fun EdgeToEdgePopup(
    onDismissRequest: () -> Unit,
    content: @Composable () -> Unit
)
