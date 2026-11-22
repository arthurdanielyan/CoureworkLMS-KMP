package com.coursework.lms.featureRecoverPassword.api

import com.coursework.lms.core.decompose.ScreenConfig
import kotlinx.serialization.Serializable

@Serializable
sealed interface RecoverPasswordScreenConfig : ScreenConfig {

    @Serializable
    data class VerifyPasswordRecoveryConfig(
        val email: String,
    ) : RecoverPasswordScreenConfig

    @Serializable
    data object VerifyCodeConfig : RecoverPasswordScreenConfig

    @Serializable
    data object CreateNewPasswordConfig : RecoverPasswordScreenConfig
}
