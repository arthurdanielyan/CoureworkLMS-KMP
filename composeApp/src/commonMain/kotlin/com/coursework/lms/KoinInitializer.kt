package com.coursework.lms

import com.coursework.lms.core.presentation.books.di.coreBooksModule
import com.coursework.lms.core.presentation.externalActivityLauncher.di.externalActivityLauncherModule
import com.coursework.lms.data.auth.di.authDataModule
import com.coursework.lms.data.bookDetails.di.bookDetailsDataModule
import com.coursework.lms.data.admin.di.adminDataModule
import com.coursework.lms.data.books.di.booksDataModule
import com.coursework.lms.domain.admin.di.adminDomainModule
import com.coursework.lms.featureCirculation.di.circulationModule
import com.coursework.lms.featureManage.di.manageModule
import com.coursework.lms.featureProfile.di.profileModule
import com.coursework.lms.data.common.di.dataCommonModule
import com.coursework.lms.data.notifications.di.notificationsDataModule
import com.coursework.lms.data.reservations.di.reservationsDataModule
import com.coursework.lms.domain.notifications.di.notificationsDomainModule
import com.coursework.lms.featureNotifications.di.notificationsModule
import com.coursework.lms.domain.reservations.di.reservationsDomainModule
import com.coursework.lms.featureReservations.di.reservationsModule
import com.coursework.lms.data.tokenStore.impl.di.tokenStoreModule
import com.coursework.lms.data.user.di.userDataModule
import com.coursework.lms.domain.auth.di.authDomainModule
import com.coursework.lms.domain.bookDetails.di.bookDetailsDomainModule
import com.coursework.lms.domain.books.di.booksDomainModule
import com.coursework.lms.domain.user.di.userDomainModule
import com.coursework.lms.featureBookDetails.di.bookDetailsModule
import com.coursework.lms.featureEditBook.di.editBookModule
import com.coursework.lms.featureFavorites.di.favouritesModule
import com.coursework.lms.featureLogin.di.loginModule
import com.coursework.lms.featureMain.impl.di.mainModule
import com.coursework.lms.featureMyAddedBooks.di.myAddedBooksModule
import com.coursework.lms.featureRecoverPassword.di.recoverPasswordModule
import com.coursework.lms.featureSearchBooks.di.searchBooksModule
import com.coursework.lms.featureSignup.di.signupModule
import com.coursework.lms.network.httpClientModule
import com.coursework.lms.root.impl.di.rootModule
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(
            externalActivityLauncherModule,
            httpClientModule,
            dataCommonModule,
            tokenStoreModule,
            authDataModule,
            userDataModule,
            booksDataModule,
            bookDetailsDataModule,
            authDomainModule,
            userDomainModule,
            booksDomainModule,
            bookDetailsDomainModule,
            reservationsDataModule,
            reservationsDomainModule,
            reservationsModule,
            notificationsDataModule,
            notificationsDomainModule,
            notificationsModule,
            adminDataModule,
            adminDomainModule,
            circulationModule,
            manageModule,
            profileModule,
            coreBooksModule,
            rootModule,
            mainModule,
            loginModule,
            signupModule,
            recoverPasswordModule,
            searchBooksModule,
            favouritesModule,
            myAddedBooksModule,
            bookDetailsModule,
            editBookModule,
        )
    }
}
