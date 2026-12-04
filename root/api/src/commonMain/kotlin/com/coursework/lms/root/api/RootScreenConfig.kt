package com.coursework.lms.root.api

import com.coursework.lms.core.decompose.ScreenConfig
import kotlinx.serialization.Serializable

@Serializable
sealed interface RootScreenConfig : ScreenConfig {

    @Serializable
    data class LoginConfig(
        val isSessionExpired: Boolean = false,
    ) : RootScreenConfig

    @Serializable
    data object SignupConfig : RootScreenConfig

    @Serializable
    data class RecoverPasswordConfig(
        val email: String,
    ) : RootScreenConfig

    @Serializable
    data object MainConfig : RootScreenConfig

    @Serializable
    data class BookDetailsConfig(
        val bookId: Long,
        val bookTitle: String,
    ) : RootScreenConfig

    @Serializable
    data object NotificationsConfig : RootScreenConfig

    @Serializable
    data class EditBookConfig(
        val bookId: Long? = null,
        val bookTitle: String? = null,
        val isNewBook: Boolean = false,
    ) : RootScreenConfig
}
