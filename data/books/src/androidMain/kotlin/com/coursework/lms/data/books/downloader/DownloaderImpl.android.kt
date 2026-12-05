package com.coursework.lms.data.books.downloader

import android.app.DownloadManager
import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.webkit.MimeTypeMap
import androidx.annotation.RequiresApi
import androidx.core.net.toUri
import io.ktor.client.HttpClient
import io.ktor.client.plugins.timeout
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsChannel
import io.ktor.utils.io.jvm.javaio.copyTo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

actual class DownloaderImpl(
    private val context: Context,
    private val httpClient: HttpClient,
) : Downloader {

    private companion object {
        const val DownloadTimeoutMillis = 10 * 60 * 1000L
        const val StatusPollMillis = 500L
    }

    actual override suspend fun downloadFile(
        url: String,
        mimeType: String,
        title: String
    ) {
        val extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType) ?: "pdf"
        val fileName = downloadFileName(title, extension)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            saveToDownloads(url, mimeType, fileName)
        } else {
            downloadWithSystemDownloader(url, mimeType, title, fileName)
        }
    }

    // The app fetches the file itself: from Android 17 the system downloader may not reach
    // local-network servers (like a backend on the developer's machine), but the app can.
    @RequiresApi(Build.VERSION_CODES.Q)
    private suspend fun saveToDownloads(url: String, mimeType: String, fileName: String) {
        withContext(Dispatchers.IO) {
            val resolver = context.contentResolver
            val pending = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, mimeType)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val item = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, pending)
                ?: error("Couldn't create $fileName in Downloads")
            try {
                httpClient.prepareGet(url) {
                    timeout { requestTimeoutMillis = DownloadTimeoutMillis }
                }.execute { response ->
                    val output = resolver.openOutputStream(item) ?: error("Couldn't write $fileName")
                    output.use { response.bodyAsChannel().copyTo(it) }
                }
                val done = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
                resolver.update(item, done, null, null)
            } catch (throwable: Throwable) {
                resolver.delete(item, null, null)
                throw throwable
            }
        }
    }

    // Android 9 and older have no MediaStore Downloads collection, and no local-network restriction either.
    private suspend fun downloadWithSystemDownloader(
        url: String,
        mimeType: String,
        title: String,
        fileName: String,
    ) {
        val downloadManager = context.getSystemService(DownloadManager::class.java)
        val request = DownloadManager.Request(url.toUri())
            .setMimeType(mimeType)
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setTitle(title)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
        val id = downloadManager.enqueue(request)
        while (true) {
            val status = downloadManager.query(DownloadManager.Query().setFilterById(id)).use { cursor ->
                if (cursor.moveToFirst()) {
                    cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                } else {
                    DownloadManager.STATUS_FAILED
                }
            }
            when (status) {
                DownloadManager.STATUS_SUCCESSFUL -> return
                DownloadManager.STATUS_FAILED -> error("Download of $fileName failed")
            }
            delay(StatusPollMillis)
        }
    }
}
