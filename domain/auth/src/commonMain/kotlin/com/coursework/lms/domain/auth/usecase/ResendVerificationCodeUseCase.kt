package com.coursework.lms.domain.auth.usecase

import com.coursework.lms.domain.auth.repository.AuthRepository

class ResendVerificationCodeUseCase(
    private val authRepository: AuthRepository,
) {

    suspend operator fun invoke(email: String): Result<Unit> {
        return authRepository.resendVerificationCode(email)
    }
}
