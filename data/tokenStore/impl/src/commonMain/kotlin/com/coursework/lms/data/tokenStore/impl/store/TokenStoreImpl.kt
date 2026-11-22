package com.coursework.lms.data.tokenStore.impl.store

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.coursework.lms.data.tokenStore.api.TokenPair
import com.coursework.lms.data.tokenStore.api.TokenStore
import kotlinx.coroutines.flow.first

internal class TokenStoreImpl(
    private val dataStore: DataStore<Preferences>,
) : TokenStore {

    override suspend fun getTokens(): TokenPair? {
        val preferences = dataStore.data.first()
        val accessToken = preferences[ACCESS_TOKEN] ?: return null
        val refreshToken = preferences[REFRESH_TOKEN] ?: return null
        return TokenPair(accessToken, refreshToken)
    }

    override suspend fun save(tokens: TokenPair) {
        dataStore.edit { preferences ->
            preferences[ACCESS_TOKEN] = tokens.accessToken
            preferences[REFRESH_TOKEN] = tokens.refreshToken
        }
    }

    override suspend fun replace(
        expectedRefreshToken: String,
        newTokens: TokenPair,
    ): Boolean {
        var replaced = false
        // updateData runs one write at a time, so the check and the write can't be split by a login or logout.
        dataStore.updateData { current ->
            if (current[REFRESH_TOKEN] != expectedRefreshToken) {
                return@updateData current
            }
            replaced = true
            current.toMutablePreferences().apply {
                this[ACCESS_TOKEN] = newTokens.accessToken
                this[REFRESH_TOKEN] = newTokens.refreshToken
            }
        }
        return replaced
    }

    override suspend fun clear() {
        dataStore.edit { it.clear() }
    }

    private companion object {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
    }
}
