package com.coursework.lms.featureSignup.api

import com.coursework.lms.core.decompose.ScreenConfig
import kotlinx.serialization.Serializable

@Serializable
sealed interface SignupScreenConfig : ScreenConfig {

    @Serializable
    data object CreateAccountConfig : SignupScreenConfig

    @Serializable
    data class VerifyEmailConfig(
        val email: String,
    ) : SignupScreenConfig
}
