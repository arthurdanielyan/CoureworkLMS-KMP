package com.coursework.lms.core.presentation.books.di

import com.coursework.lms.core.presentation.books.mapper.BookViewStateMapper
import com.coursework.lms.core.presentation.books.mapper.FilterViewStateMapper
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val coreBooksModule = module {
    factoryOf(::BookViewStateMapper)
    factoryOf(::FilterViewStateMapper)
}