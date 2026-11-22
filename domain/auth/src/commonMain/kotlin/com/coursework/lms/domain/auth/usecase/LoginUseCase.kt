package com.coursework.lms.domain.auth.usecase

import com.coursework.lms.domain.auth.repository.AuthRepository
import com.coursework.lms.domain.user.repository.UserRepository
import com.coursework.lms.domain.user.usecase.rememberUserType

class LoginUseCase(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
) {

    suspend operator fun invoke(
        email: String,
        password: String,
    ): Result<Unit> {
        return authRepository.login(email, password).fold(
            onSuccess = { userRepository.rememberUserType() },
            onFailure = { Result.failure(it) },
        )
    }
}
