package com.coursework.featureEditBook.presentation

import com.coursework.lms.core.presentation.viewState.StringValue


internal sealed interface EditBookUiEffect {

    class ShowMessage(
        val message: StringValue,
    ) : EditBookUiEffect
}