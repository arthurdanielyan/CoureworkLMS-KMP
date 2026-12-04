package com.coursework.lms.domain.user.usecase

import com.coursework.lms.domain.user.model.Account
import com.coursework.lms.domain.user.repository.UserRepository

class GetAccountUseCase(
    private val repository: UserRepository,
) {

    suspend operator fun invoke(): Result<Account> = repository.getAccount()
}

class ChangeNameUseCase(
    private val repository: UserRepository,
) {

    suspend operator fun invoke(fullName: String): Result<Account> = repository.changeName(fullName.trim())
}

class ChangePasswordUseCase(
    private val repository: UserRepository,
) {

    suspend operator fun invoke(currentPassword: String, newPassword: String): Result<Unit> =
        repository.changePassword(currentPassword, newPassword)
}
