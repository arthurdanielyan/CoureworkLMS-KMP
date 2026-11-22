package com.coursework.lms.data.tokenStore.impl.di

import com.coursework.lms.data.tokenStore.api.TokenRefresher
import com.coursework.lms.data.tokenStore.api.TokenStore
import com.coursework.lms.data.tokenStore.impl.store.TokenStoreImpl
import com.coursework.lms.data.tokenStore.impl.store.tokenDataStoreModule
import com.coursework.lms.data.tokenStore.impl.tokenRefresher.TokenRefresherImpl
import com.coursework.lms.network.NO_AUTH_CLIENT
import org.koin.core.qualifier.named
import org.koin.dsl.module

val tokenStoreModule = module {
    includes(tokenDataStoreModule)

    single<TokenStore> {
        TokenStoreImpl(
            dataStore = get(),
        )
    }

    factory<TokenRefresher> {
        TokenRefresherImpl(
            httpClient = get(named(NO_AUTH_CLIENT)),
            tokenStore = get(),
            authEventBus = get(),
        )
    }
}
