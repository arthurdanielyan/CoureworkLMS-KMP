package com.coursework.lms.data.common.di

import com.coursework.lms.data.common.mapper.BookRefMapper
import com.coursework.lms.data.common.mapper.NamedItemMapper
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val dataCommonModule = module {
    factoryOf(::NamedItemMapper)
    factory { BookRefMapper() }
}
