package com.coursework.lms.core.decompose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import com.arkivanov.decompose.Child
import com.arkivanov.decompose.extensions.compose.stack.animation.Direction
import com.arkivanov.decompose.extensions.compose.stack.animation.StackAnimation
import com.arkivanov.decompose.extensions.compose.stack.animation.StackAnimator
import com.arkivanov.decompose.extensions.compose.stack.animation.isExit
import com.arkivanov.decompose.extensions.compose.stack.animation.slide
import com.arkivanov.decompose.extensions.compose.stack.animation.stackAnimation
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.essenty.backhandler.BackHandler

@Composable
fun <C : Any, T : Any> rememberStackAnimation(
    stack: ChildStack<C, T>,
    selector: (
        child: Child.Created<C, T>,
        otherChild: Child.Created<C, T>?,
        direction: Direction,
    ) -> StackAnimator,
): StackAnimation<C, T> {
    val tracker = remember { ActiveChildTracker(current = stack.active) }
    tracker.update(stack.active)
    val currentSelector by rememberUpdatedState(selector)

    return remember(tracker) {
        stackAnimation { child ->
            DirectionalStackAnimator(
                child = child,
                tracker = tracker,
                selector = { animatedChild, otherChild, direction ->
                    currentSelector(animatedChild, otherChild, direction)
                },
            )
        }
    }
}

@Composable
fun <C : Any, T : Any> rememberAppStackAnimation(
    stack: ChildStack<C, T>,
    backHandler: BackHandler,
    onBack: () -> Unit,
    selector: (
        child: Child.Created<C, T>,
        otherChild: Child.Created<C, T>?,
        direction: Direction,
    ) -> StackAnimator = { _, _, _ -> slide() },
): StackAnimation<C, T> {
    val fallbackAnimation = rememberStackAnimation(stack, selector)
    val currentOnBack by rememberUpdatedState(onBack)

    return remember(backHandler, fallbackAnimation) {
        platformBackAnimation(
            backHandler = backHandler,
            fallbackAnimation = fallbackAnimation,
            onBack = { currentOnBack() },
        )
    }
}

internal expect fun <C : Any, T : Any> platformBackAnimation(
    backHandler: BackHandler,
    fallbackAnimation: StackAnimation<C, T>,
    onBack: () -> Unit,
): StackAnimation<C, T>

private class ActiveChildTracker<C : Any, T : Any>(
    var current: Child.Created<C, T>,
) {

    var previous: Child.Created<C, T>? = null

    fun update(active: Child.Created<C, T>) {
        if (active.key != current.key) {
            previous = current
            current = active
        }
    }
}

private class DirectionalStackAnimator<C : Any, T : Any>(
    private val child: Child.Created<C, T>,
    private val tracker: ActiveChildTracker<C, T>,
    private val selector: (
        child: Child.Created<C, T>,
        otherChild: Child.Created<C, T>?,
        direction: Direction,
    ) -> StackAnimator,
) : StackAnimator {

    @Composable
    override fun invoke(
        direction: Direction,
        isInitial: Boolean,
        onFinished: () -> Unit,
        content: @Composable (Modifier) -> Unit,
    ) {
        val animator = remember(direction, isInitial) {
            selector(
                child,
                if (direction.isExit) tracker.current else tracker.previous,
                direction,
            )
        }

        animator(
            direction = direction,
            isInitial = isInitial,
            onFinished = onFinished,
            content = content,
        )
    }
}
