package com.coursework.lms.domain.auth.usecase

import com.coursework.lms.domain.auth.repository.AuthRepository
import com.coursework.lms.domain.user.repository.UserRepository
import com.coursework.lms.domain.user.usecase.rememberUserType

class VerifyEmailUseCase(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
) {

    suspend operator fun invoke(
        email: String,
        code: String,
    ): Result<Unit> {
        return authRepository.verifyEmail(email, code).fold(
            onSuccess = { userRepository.rememberUserType() },
            onFailure = { Result.failure(it) },
        )
    }
}
