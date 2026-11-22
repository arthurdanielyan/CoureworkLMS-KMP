package com.coursework.lms.core.presentation.viewState

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import kotlin.jvm.JvmInline

@Immutable
sealed interface StringValue {

    data class StringResource(
        val resId: org.jetbrains.compose.resources.StringResource,
        val args: List<Any> = emptyList(),
    ) : StringValue {

        @Composable
        override fun get(): String {
            if (args.isEmpty()) {
                return stringResource(resId)
            }
            return stringResource(resId, *args.toTypedArray())
        }
    }

    @JvmInline
    value class RawString(
        val value: String,
    ) : StringValue {

        @Composable
        override fun get(): String {
            return value
        }
    }

    @Composable
    fun get(): String
}

suspend fun StringValue.resolve(): String {
    return when (this) {
        is StringValue.RawString -> value
        is StringValue.StringResource -> if (args.isEmpty()) {
            getString(resId)
        } else {
            getString(resId, *args.toTypedArray())
        }
    }
}