package com.coursework.lms.featureEditBook.di

import com.coursework.lms.featureEditBook.api.EditBookComponent
import com.coursework.lms.featureEditBook.impl.EditBookComponentImpl
import com.coursework.lms.featureEditBook.impl.mapper.EditBookViewStateMapper
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val editBookModule = module {
    factory<EditBookComponent.Factory> {
        EditBookComponent.Factory { appComponentContext, params ->
            EditBookComponentImpl(
                appComponentContext = appComponentContext,
                params = params,
                getBookDetailsUseCase = get(),
                getCategories = get(),
                getLanguages = get(),
                filterViewStateMapper = get(),
                editBookViewStateMapper = get(),
                externalActivityLauncher = get(),
                snackbarMessageSender = get(),
            )
        }
    }

    factoryOf(::EditBookViewStateMapper)
}
