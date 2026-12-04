package com.coursework.lms.domain.user.model

data class Account(
    val id: Long,
    val email: String,
    val fullName: String,
    val role: UserType,
)
