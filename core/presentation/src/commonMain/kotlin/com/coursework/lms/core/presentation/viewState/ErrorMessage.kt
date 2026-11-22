package com.coursework.lms.core.presentation.viewState

import com.coursework.lms.domain.common.error.ApiException
import com.coursework.lms.domain.common.error.NetworkException
import com.coursework.lms.core.presentation.resources.network_error_message
import com.coursework.lms.core.presentation.resources.unknown_error_message
import com.coursework.lms.core.presentation.resources.Res.string as CoreStrings

fun Throwable.toErrorMessage(): StringValue {
    return when (this) {
        is NetworkException -> StringValue.StringResource(CoreStrings.network_error_message)
        is ApiException -> {
            val fieldError = fieldErrors.entries.firstOrNull()?.let { (field, message) -> "$field: $message" }
            (fieldError ?: detail)?.let(StringValue::RawString)
                ?: StringValue.StringResource(CoreStrings.unknown_error_message)
        }
        else -> StringValue.StringResource(CoreStrings.unknown_error_message)
    }
}
