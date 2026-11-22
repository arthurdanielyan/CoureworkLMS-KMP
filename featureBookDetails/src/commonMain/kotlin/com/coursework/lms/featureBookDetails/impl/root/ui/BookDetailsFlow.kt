package com.coursework.lms.featureBookDetails.impl.root.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.coursework.lms.core.decompose.rememberAppStackAnimation
import com.coursework.lms.featureBookDetails.api.BookDetailsRootComponent
import com.coursework.lms.featureBookDetails.impl.details.api.BookDetailsComponent
import com.coursework.lms.featureBookDetails.impl.details.ui.BookDetailsScreen
import com.coursework.lms.featureBookDetails.impl.reviews.api.BookReviewsComponent
import com.coursework.lms.featureBookDetails.impl.reviews.ui.BookReviewsScreen

@Composable
fun BookDetailsFlow(
    component: BookDetailsRootComponent,
) {
    val stack by component.childStack.subscribeAsState()

    Children(
        modifier = Modifier.fillMaxSize(),
        stack = stack,
        animation = rememberAppStackAnimation(
            stack = stack,
            backHandler = component.backHandler,
            onBack = component::onBackClicked,
        ),
    ) {
        when (val child = it.instance) {
            is BookDetailsComponent -> BookDetailsScreen(child)
            is BookReviewsComponent -> BookReviewsScreen(child)
        }
    }
}
