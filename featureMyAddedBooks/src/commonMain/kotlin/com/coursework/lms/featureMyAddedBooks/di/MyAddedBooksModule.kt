package com.coursework.lms.featureMyAddedBooks.di

import com.coursework.lms.featureMyAddedBooks.api.MyAddedBooksComponent
import com.coursework.lms.featureMyAddedBooks.impl.MyAddedBooksComponentImpl
import org.koin.dsl.module

val myAddedBooksModule = module {
    factory<MyAddedBooksComponent.Factory> {
        MyAddedBooksComponent.Factory { appComponentContext ->
            MyAddedBooksComponentImpl(
                appComponentContext = appComponentContext,
                getMyBooks = get(),
                getBooksUseCase = get(),
                getUserTypeUseCase = get(),
                deleteBookUseCase = get(),
                bookViewStateMapper = get(),
                snackbarMessageSender = get(),
            )
        }
    }
}
