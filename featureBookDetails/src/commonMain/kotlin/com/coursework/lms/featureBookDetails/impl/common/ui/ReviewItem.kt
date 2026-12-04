package com.coursework.lms.featureBookDetails.impl.common.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.coursework.lms.core.ui.FiveStarsRating
import com.coursework.lms.core.ui.SpacerHeight
import com.coursework.lms.core.ui.TextButton
import com.coursework.lms.featureBookDetails.impl.common.viewState.BookReviewViewState
import lms.featurebookdetails.generated.resources.delete
import org.jetbrains.compose.resources.stringResource
import lms.featurebookdetails.generated.resources.Res.string as Strings

@Composable
internal fun ReviewItem(
    review: BookReviewViewState,
    modifier: Modifier = Modifier,
    onDeleteClick: ((Long) -> Unit)? = null,
) {
    Column(
        modifier = modifier,
    ) {
        Text(
            text = review.authorName.get(),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleMedium,
        )
        SpacerHeight(2.dp)
        FiveStarsRating(
            rating = review.stars.toFloat(),
        )
        review.text?.let { text ->
            SpacerHeight(8.dp)
            Text(
                text = text,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        onDeleteClick?.let { onDelete ->
            TextButton(
                text = stringResource(Strings.delete),
                onClick = { onDelete(review.id) },
            )
        }
    }
}
