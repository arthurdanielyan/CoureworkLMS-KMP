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
import platform.UIKit.UIApplication
import platform.UIKit.UIDocumentInteractionController
import platform.UIKit.UIDocumentInteractionControllerDelegateProtocol
import platform.UIKit.UIViewController
import platform.darwin.NSObject
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

actual class DownloaderImpl : Downloader {

    // Kept so the preview's controller and delegate live while the preview is on screen.
    private var documentController: UIDocumentInteractionController? = null
    private val previewDelegate = PreviewDelegate()

    @OptIn(ExperimentalForeignApi::class)
    actual override suspend fun downloadFile(url: String, mimeType: String, title: String): String {
        val nsUrl = NSURL.URLWithString(url) ?: error("Invalid URL: $url")

        return suspendCancellableCoroutine { continuation ->
            val downloadTask = NSURLSession.sharedSession.downloadTaskWithURL(nsUrl) { location, _, error ->
                runCatching { saveDownload(location, error, mimeType, title) }
                    .onSuccess { saved -> continuation.resume(saved) }
                    .onFailure { continuation.resumeWithException(it) }
            }
            continuation.invokeOnCancellation { downloadTask.cancel() }
            downloadTask.resume()
        }
    }

    actual override fun openFile(location: String, mimeType: String) {
        val file = NSURL.URLWithString(location) ?: error("Invalid file location: $location")
        val controller = UIDocumentInteractionController.interactionControllerWithURL(file)
        controller.delegate = previewDelegate
        documentController = controller
        if (!controller.presentPreviewAnimated(true)) {
            error("Couldn't open ${file.lastPathComponent}")
        }
    }

    private class PreviewDelegate : NSObject(), UIDocumentInteractionControllerDelegateProtocol {

        override fun documentInteractionControllerViewControllerForPreview(
            controller: UIDocumentInteractionController,
        ): UIViewController {
            var top = UIApplication.sharedApplication.keyWindow?.rootViewController ?: error("No window to show the preview in")
            while (true) {
                top = top.presentedViewController ?: break
            }
            return top
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun saveDownload(location: NSURL?, error: NSError?, mimeType: String, title: String): String {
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
        return destination.absoluteString ?: error("Couldn't build a link to $fileName")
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
