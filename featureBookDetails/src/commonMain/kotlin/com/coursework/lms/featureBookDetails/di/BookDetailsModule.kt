package com.coursework.lms.featureBookDetails.di

import com.coursework.lms.featureBookDetails.api.BookDetailsRootComponent
import com.coursework.lms.featureBookDetails.impl.common.mapper.BookReviewViewStateMapper
import com.coursework.lms.featureBookDetails.impl.common.mapper.RatingDistributionViewStateMapper
import com.coursework.lms.featureBookDetails.impl.details.api.BookDetailsComponent
import com.coursework.lms.featureBookDetails.impl.details.impl.BookDetailsComponentImpl
import com.coursework.lms.featureBookDetails.impl.details.impl.mapper.BookDetailsViewStateMapper
import com.coursework.lms.featureBookDetails.impl.details.impl.mapper.CirculationViewStateMapper
import com.coursework.lms.featureBookDetails.impl.reviews.impl.ReviewFilterStarsMapper
import com.coursework.lms.featureBookDetails.impl.reviews.api.BookReviewsComponent
import com.coursework.lms.featureBookDetails.impl.reviews.impl.BookReviewsComponentImpl
import com.coursework.lms.featureBookDetails.impl.root.BookDetailsRootComponentImpl
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val bookDetailsModule = module {
    factory<BookDetailsRootComponent.Factory> {
        BookDetailsRootComponent.Factory { appComponentContext, params ->
            BookDetailsRootComponentImpl(
                appComponentContext = appComponentContext,
                params = params,
                bookDetailsComponentFactory = get(),
                bookReviewsComponentFactory = get(),
            )
        }
    }

    factory<BookDetailsComponent.Factory> {
        BookDetailsComponent.Factory { appComponentContext, params ->
            BookDetailsComponentImpl(
                appComponentContext = appComponentContext,
                params = params,
                getBookDetailsUseCase = get(),
                downloadPdfUseCase = get(),
                openDownloadedFileUseCase = get(),
                bookDetailsViewStateMapper = get(),
                getReviewSummaryUseCase = get(),
                ratingDistributionViewStateMapper = get(),
                getBookReviewsUseCase = get(),
                bookReviewViewStateMapper = get(),
                setFavouriteUseCase = get(),
                saveMyReviewUseCase = get(),
                deleteMyReviewUseCase = get(),
                getBookCirculationUseCase = get(),
                reserveBookUseCase = get(),
                cancelReservationUseCase = get(),
                joinWaitlistUseCase = get(),
                leaveWaitlistUseCase = get(),
                circulationViewStateMapper = get(),
                deleteReviewUseCase = get(),
                getUserTypeUseCase = get(),
                snackbarMessageSender = get(),
            )
        }
    }

    factory<BookReviewsComponent.Factory> {
        BookReviewsComponent.Factory { appComponentContext, params ->
            BookReviewsComponentImpl(
                appComponentContext = appComponentContext,
                params = params,
                getBookReviewsUseCase = get(),
                bookReviewViewStateMapper = get(),
                getReviewSummaryUseCase = get(),
                ratingDistributionViewStateMapper = get(),
                reviewFilterStarsMapper = get(),
                deleteReviewUseCase = get(),
                getUserTypeUseCase = get(),
                snackbarMessageSender = get(),
            )
        }
    }

    factoryOf(::BookDetailsViewStateMapper)
    factoryOf(::BookReviewViewStateMapper)
    factoryOf(::RatingDistributionViewStateMapper)
    factoryOf(::CirculationViewStateMapper)
    factoryOf(::ReviewFilterStarsMapper)
}
