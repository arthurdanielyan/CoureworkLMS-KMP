package com.coursework.lms.domain.auth.usecase

import com.coursework.lms.domain.auth.repository.AuthRepository

class IsAuthenticatedUseCase(
    private val authRepository: AuthRepository,
) {

    suspend operator fun invoke(): Boolean {
        return authRepository.isAuthenticated()
    }
}
