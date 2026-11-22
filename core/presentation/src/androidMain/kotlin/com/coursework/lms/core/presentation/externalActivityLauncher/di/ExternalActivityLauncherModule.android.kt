package com.coursework.lms.core.presentation.externalActivityLauncher.di

import com.coursework.lms.core.presentation.externalActivityLauncher.api.ExternalActivityLauncher
import com.coursework.lms.core.presentation.externalActivityLauncher.impl.ExternalActivityLauncherImpl
import org.koin.dsl.module

actual val externalActivityLauncherModule = module {
    factory<ExternalActivityLauncher> {
        ExternalActivityLauncherImpl(
            context = get()
        )
    }
}