package com.coursework.lms.core.decompose

import com.arkivanov.decompose.Cancellation
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.ObserveLifecycleMode
import com.arkivanov.decompose.value.Value
import com.arkivanov.decompose.value.subscribe
import com.arkivanov.essenty.lifecycle.doOnDestroy
import com.arkivanov.essenty.lifecycle.subscribe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

class DefaultAppComponentContext(
    componentContext: ComponentContext,
) : AppComponentContext, ComponentContext by componentContext {

    override val appRouter: AppRouter = AppRouterImpl()

    override val componentScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    init {
        doOnDestroy {
            componentScope.cancel()
        }
    }

    override fun <T : Any> Value<T>.observeWithLifecycle(observer: (T) -> Unit) {
        this.subscribe(
            lifecycle = lifecycle,
            mode = ObserveLifecycleMode.CREATE_DESTROY,
            observer = observer
        )
    }

    override fun <CONFIG : Any, COMPONENT : Any> Value<ChildStack<CONFIG, COMPONENT>>.observeActiveConfig(
        observer: (CONFIG) -> Unit,
    ) {
        var cancellation: Cancellation? = null

        lifecycle.subscribe(
            onResume = {
                var lastConfig: CONFIG? = null
                cancellation = this.subscribe { childStack ->
                    val activeConfig = childStack.active.configuration
                    if (activeConfig != lastConfig) {
                        observer(activeConfig)
                    }
                    lastConfig = activeConfig
                }
            },
            onPause = { cancellation?.cancel() },
        )
    }
}
