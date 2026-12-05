package com.coursework.lms.data.books.downloader

interface Downloader {

    /** Downloads the file and saves it where the user can open it; returns where it was saved, for [openFile]. */
    suspend fun downloadFile(
        url: String,
        mimeType: String,
        title: String
    ): String

    /** Opens a file returned by [downloadFile] in an app that can show it. */
    fun openFile(location: String, mimeType: String)
}
