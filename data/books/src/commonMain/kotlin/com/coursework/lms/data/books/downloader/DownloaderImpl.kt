package com.coursework.lms.data.books.downloader

expect class DownloaderImpl : Downloader {
    override suspend fun downloadFile(
        url: String,
        mimeType: String,
        title: String
    ): String

    override fun openFile(location: String, mimeType: String)
}
