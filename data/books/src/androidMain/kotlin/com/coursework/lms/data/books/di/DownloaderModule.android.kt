package com.coursework.lms.data.books.di

import com.coursework.lms.data.books.downloader.Downloader
import com.coursework.lms.data.books.downloader.DownloaderImpl
import org.koin.dsl.module

internal actual val downloaderModule = module {
    factory<Downloader> {
        DownloaderImpl(
            context = get(),
            httpClient = get(),
        )
    }
}