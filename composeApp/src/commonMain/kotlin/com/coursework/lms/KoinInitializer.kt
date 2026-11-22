package com.coursework.lms

import com.coursework.featureBookDetails.di.featureBookDetailsModule
import com.coursework.featureEditBook.di.featureEditBookModule
import com.coursework.featureFavorites.di.favouritesModule
import com.coursework.featureHome.di.featureHomeModule
import com.coursework.featureLogin.di.featureLoginModule
import com.coursework.featureMyAddedBooks.di.featureMyAddedBooksModule
import com.coursework.featureSearchBooks.di.featureSearchBooksModule
import com.coursework.featureSignup.di.signupModule
import com.coursework.lms.appRouter.di.appRouterModule
import com.coursework.lms.core.presentation.books.di.coreBooksModule
import com.coursework.lms.core.presentation.externalActivityLauncher.di.externalActivityLauncherModule
import com.coursework.lms.data.auth.di.authDataModule
import com.coursework.lms.data.bookDetails.di.bookDetailsDataModule
import com.coursework.lms.data.books.di.booksDataModule
import com.coursework.lms.data.tokenStore.impl.di.tokenStoreModule
import com.coursework.lms.data.user.di.userDataModule
import com.coursework.lms.domain.auth.di.authDomainModule
import com.coursework.lms.domain.bookDetails.di.bookDetailsDomainModule
import com.coursework.lms.domain.books.di.booksDomainModule
import com.coursework.lms.domain.user.di.userDomainModule
import com.coursework.lms.featureRecoverPassword.di.passwordRecoveryModule
import com.coursework.lms.network.httpClientModule
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(
            appRouterModule,
            externalActivityLauncherModule,
            httpClientModule,
            tokenStoreModule,
            authDataModule,
            userDataModule,
            booksDataModule,
            bookDetailsDataModule,
            authDomainModule,
            userDomainModule,
            booksDomainModule,
            bookDetailsDomainModule,
            coreBooksModule,
            featureLoginModule,
            featureHomeModule,
            *featureSearchBooksModule.toTypedArray(),
            featureBookDetailsModule,
            featureEditBookModule,
            featureMyAddedBooksModule,
            favouritesModule,
            signupModule,
            passwordRecoveryModule,
        )
    }
}