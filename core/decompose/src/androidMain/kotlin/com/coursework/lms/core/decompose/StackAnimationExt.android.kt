package com.coursework.lms.core.decompose

import com.arkivanov.decompose.extensions.compose.stack.animation.StackAnimation
import com.arkivanov.essenty.backhandler.BackHandler

internal actual fun <C : Any, T : Any> platformBackAnimation(
    backHandler: BackHandler,
    fallbackAnimation: StackAnimation<C, T>,
    onBack: () -> Unit,
): StackAnimation<C, T> = fallbackAnimation
