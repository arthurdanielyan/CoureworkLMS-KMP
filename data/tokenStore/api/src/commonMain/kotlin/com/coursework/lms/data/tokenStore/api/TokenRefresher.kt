package com.coursework.lms.data.tokenStore.api

interface TokenRefresher {

    suspend fun refresh(): TokenPair?
}
