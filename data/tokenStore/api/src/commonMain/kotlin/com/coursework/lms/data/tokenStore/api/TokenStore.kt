package com.coursework.lms.data.tokenStore.api

interface TokenStore {

    suspend fun getTokens(): TokenPair?

    suspend fun save(tokens: TokenPair)

    suspend fun replace(
        expectedRefreshToken: String,
        newTokens: TokenPair,
    ): Boolean

    suspend fun clear()
}
