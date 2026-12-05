package com.coursework.lms.data.books.downloader

interface Downloader {

    /** Downloads the file and saves it where the user can open it; returns once it is saved. */
    suspend fun downloadFile(
        url: String,
        mimeType: String,
        title: String
    )
}
