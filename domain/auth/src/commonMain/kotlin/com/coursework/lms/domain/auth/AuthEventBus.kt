package com.coursework.lms.domain.auth

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

class AuthEventBus {

    private val _sessionExpirationEvent = Channel<Unit>(
        capacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val sessionExpirationEvent = _sessionExpirationEvent.receiveAsFlow()

    fun triggerSessionExpiration() {
        _sessionExpirationEvent.trySend(Unit)
    }
}
