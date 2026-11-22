package com.coursework.lms.core.decompose

interface AppRouter {

    fun navigate(dest: ScreenConfig)

    fun pop()
}
