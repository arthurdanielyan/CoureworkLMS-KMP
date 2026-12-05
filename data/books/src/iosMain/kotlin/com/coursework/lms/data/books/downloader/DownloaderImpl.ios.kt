package com.coursework.lms.data.books.downloader

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSBundle
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSError
import platform.Foundation.NSFileManager
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.NSURLSession
import platform.Foundation.NSUserDomainMask
import platform.Foundation.downloadTaskWithURL
import platform.Foundation.stringWithFormat
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

actual class DownloaderImpl : Downloader {

    @OptIn(ExperimentalForeignApi::class)
    actual override suspend fun downloadFile(url: String, mimeType: String, title: String) {
        val nsUrl = NSURL.URLWithString(url) ?: error("Invalid URL: $url")

        suspendCancellableCoroutine { continuation ->
            val downloadTask = NSURLSession.sharedSession.downloadTaskWithURL(nsUrl) { location, _, error ->
                runCatching { saveDownload(location, error, mimeType, title) }
                    .onSuccess { continuation.resume(Unit) }
                    .onFailure { continuation.resumeWithException(it) }
            }
            continuation.invokeOnCancellation { downloadTask.cancel() }
            downloadTask.resume()
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun saveDownload(location: NSURL?, error: NSError?, mimeType: String, title: String) {
        if (error != null) error("Download failed: ${error.localizedDescription}")
        if (location == null) error("Download location is null")

        val fileManager = NSFileManager.defaultManager
        val documentsDir = fileManager.URLsForDirectory(
            directory = NSDocumentDirectory,
            inDomains = NSUserDomainMask
        ).firstOrNull() as? NSURL ?: error("Documents directory not found")

        val ext = mimeType.substringAfterLast('/', "")
        val fileName = downloadFileName(title, ext.ifEmpty { "pdf" })
        val destination = documentsDir.URLByAppendingPathComponent(fileName)
            ?: error("Couldn't build a path for $fileName")

        if (fileManager.fileExistsAtPath(destination.path!!)) {
            fileManager.removeItemAtURL(destination, null)
        }
        if (!fileManager.moveItemAtURL(location, destination, null)) {
            error("Couldn't save $fileName")
        }

        // Schedule notification on the main thread
        dispatch_async(dispatch_get_main_queue()) {
            val titleText = getLocalizedString("download_complete_title")
            val bodyText = getLocalizedString("download_complete_body", destination.lastPathComponent.orEmpty())

            val content = UNMutableNotificationContent().apply {
                setTitle(titleText)
                setBody(bodyText)
                setSound(UNNotificationSound.defaultSound)
            }

            val request = UNNotificationRequest.requestWithIdentifier(
                "downloadComplete-${destination.lastPathComponent}",
                content,
                null
            )

            UNUserNotificationCenter.currentNotificationCenter().addNotificationRequest(request) { notifError ->
                if (notifError != null) {
                    println("Notification error: ${notifError.localizedDescription}")
                }
            }
        }
    }

    private fun getLocalizedString(key: String, arg: Any? = null): String {
        val stringTemplate = NSBundle.mainBundle.localizedStringForKey(
            key = key,
            value = key,
            table = "Localizable"
        )
        println("DEBUG: stringTemplate for key=$key -> '$stringTemplate'")
        return if (arg == null) {
            stringTemplate
        } else {
            NSString.stringWithFormat(stringTemplate, arg)
        }
    }
}
