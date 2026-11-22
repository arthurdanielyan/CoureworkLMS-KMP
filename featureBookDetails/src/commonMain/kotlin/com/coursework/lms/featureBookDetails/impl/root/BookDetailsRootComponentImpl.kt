package com.coursework.lms.featureBookDetails.impl.root

import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.pushNew
import com.coursework.lms.core.decompose.AppComponentContext
import com.coursework.lms.core.decompose.appChildStack
import com.coursework.lms.featureBookDetails.api.BookDetailsRootComponent
import com.coursework.lms.featureBookDetails.api.BookDetailsScreenConfig
import com.coursework.lms.featureBookDetails.impl.details.api.BookDetailsComponent
import com.coursework.lms.featureBookDetails.impl.reviews.api.BookReviewsComponent

internal class BookDetailsRootComponentImpl(
    appComponentContext: AppComponentContext,
    params: BookDetailsRootComponent.Params,
    bookDetailsComponentFactory: BookDetailsComponent.Factory,
    bookReviewsComponentFactory: BookReviewsComponent.Factory,
) : BookDetailsRootComponent, AppComponentContext by appComponentContext {

    private val stackNavigation = StackNavigation<BookDetailsScreenConfig>()

    override val childStack = appChildStack(
        source = stackNavigation,
        serializer = BookDetailsScreenConfig.serializer(),
        initialConfiguration = BookDetailsScreenConfig.DetailsConfig,
        childFactory = { config, childContext ->
            when (config) {
                BookDetailsScreenConfig.DetailsConfig -> bookDetailsComponentFactory(
                    appComponentContext = childContext,
                    params = BookDetailsComponent.Params(
                        bookId = params.bookId,
                        bookTitle = params.bookTitle,
                    ),
                )

                BookDetailsScreenConfig.ReviewsConfig -> bookReviewsComponentFactory(
                    appComponentContext = childContext,
                    params = BookReviewsComponent.Params(
                        bookId = params.bookId,
                    ),
                )
            }
        },
        onNavigate = { config, onComplete ->
            stackNavigation.pushNew(config, onComplete)
        },
        onPop = { onComplete ->
            stackNavigation.pop(onComplete)
        },
    )

    override fun onBackClicked() {
        stackNavigation.pop()
    }
}
