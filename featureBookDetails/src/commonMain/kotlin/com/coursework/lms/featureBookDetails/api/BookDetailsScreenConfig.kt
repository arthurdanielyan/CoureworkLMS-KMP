package com.coursework.lms.featureBookDetails.api

import com.coursework.lms.core.decompose.ScreenConfig
import kotlinx.serialization.Serializable

@Serializable
sealed interface BookDetailsScreenConfig : ScreenConfig {

    @Serializable
    data object DetailsConfig : BookDetailsScreenConfig

    @Serializable
    data object ReviewsConfig : BookDetailsScreenConfig
}
