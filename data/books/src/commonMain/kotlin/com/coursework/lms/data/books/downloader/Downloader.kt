package com.coursework.lms.data.books.downloader

interface Downloader {

    fun downloadFile(
        url: String,
        mimeType: String,
        title: String
    ): Long
}