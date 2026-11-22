package com.coursework.lms.core.presentation.externalActivityLauncher.impl

import com.coursework.lms.core.presentation.externalActivityLauncher.api.ExternalActivityLauncher

expect class ExternalActivityLauncherImpl : ExternalActivityLauncher {
    override fun openLocalPdf(filePath: String): Int
    override fun openUrl(url: String, onCompletion: (Int) -> Unit)
}