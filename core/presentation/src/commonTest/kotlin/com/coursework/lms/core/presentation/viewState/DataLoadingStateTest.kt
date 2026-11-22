package com.coursework.lms.core.presentation.viewState

import com.coursework.lms.domain.common.error.NetworkException
import kotlin.test.Test
import kotlin.test.assertEquals

class DataLoadingStateTest {

    @Test
    fun unreachableServerIsANetworkError() {
        assertEquals(DataLoadingState.NetworkError, NetworkException().toDataLoadingState())
    }

    @Test
    fun otherFailuresAreGenericErrors() {
        assertEquals(DataLoadingState.Error, IllegalStateException().toDataLoadingState())
    }
}
