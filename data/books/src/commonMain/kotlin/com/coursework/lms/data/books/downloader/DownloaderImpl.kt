package com.coursework.lms.data.books.downloader

expect class DownloaderImpl : Downloader {
    override suspend fun downloadFile(
        url: String,
        mimeType: String,
        title: String
    )
}
