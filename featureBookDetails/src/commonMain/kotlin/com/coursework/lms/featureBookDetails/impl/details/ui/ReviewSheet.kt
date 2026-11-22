package com.coursework.lms.featureBookDetails.impl.details.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.coursework.lms.core.ui.PrimaryButton
import com.coursework.lms.core.ui.SpacerHeight
import com.coursework.lms.core.ui.TextField
import com.coursework.lms.featureBookDetails.impl.details.api.BookDetailsDialogState
import lms.featurebookdetails.generated.resources.rate_this_book
import lms.featurebookdetails.generated.resources.review_text_hint
import lms.featurebookdetails.generated.resources.save
import org.jetbrains.compose.resources.stringResource
import lms.featurebookdetails.generated.resources.Res.string as Strings

private const val MaxReviewLength = 2000

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ReviewSheet(
    state: BookDetailsDialogState.ReviewSheet,
    onStarsChange: (Int) -> Unit,
    onTextChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
        ) {
            Text(
                text = stringResource(Strings.rate_this_book),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleLarge,
            )
            SpacerHeight(12.dp)
            StarPicker(
                stars = state.stars,
                onStarsChange = onStarsChange,
            )
            SpacerHeight(16.dp)
            TextField(
                modifier = Modifier.fillMaxWidth(),
                value = state.text,
                onValueChange = { onTextChange(it.take(MaxReviewLength)) },
                placeholder = stringResource(Strings.review_text_hint),
            )
            SpacerHeight(16.dp)
            PrimaryButton(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(Strings.save),
                onClick = onSaveClick,
                enabled = state.stars in 1..5,
                isLoading = state.isSaving,
            )
        }
    }
}
