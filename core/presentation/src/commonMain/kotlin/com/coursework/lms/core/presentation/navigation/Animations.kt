package com.coursework.lms.core.presentation.navigation

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally

val SlideInFromRight = slideInHorizontally { it }
val SlideOutToLeft = slideOutHorizontally { -it }
val SlideInFromLeft = slideInHorizontally { -it }
val SlideOutToRight = slideOutHorizontally { it }
