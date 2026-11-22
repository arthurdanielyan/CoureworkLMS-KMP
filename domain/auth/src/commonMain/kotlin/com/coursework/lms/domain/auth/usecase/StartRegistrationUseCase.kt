package com.coursework.lms.domain.auth.usecase

import com.coursework.lms.domain.auth.repository.AuthRepository

class StartRegistrationUseCase(
    private val authRepository: AuthRepository,
) {

    suspend operator fun invoke(
        email: String,
        fullName: String,
        password: String,
    ): Result<Unit> {
        return authRepository.startRegistration(
            email = email,
            fullName = fullName,
            password = password,
        )
    }
}
