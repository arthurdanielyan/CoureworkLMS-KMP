package com.coursework.lms.core.decompose

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.CoroutineScope

interface AppComponentContext : ComponentContext {

    val appRouter: AppRouter

    val componentScope: CoroutineScope

    fun <T : Any> Value<T>.observeWithLifecycle(observer: (T) -> Unit)

    fun <CONFIG : Any, COMPONENT : Any> Value<ChildStack<CONFIG, COMPONENT>>.observeActiveConfig(
        observer: (CONFIG) -> Unit,
    )
}
