package com.coursework.lms.domain.auth.usecase

import com.coursework.lms.domain.auth.repository.AuthRepository

class LogoutUseCase(
    private val authRepository: AuthRepository,
) {

    suspend operator fun invoke() {
        authRepository.logout()
    }
}
