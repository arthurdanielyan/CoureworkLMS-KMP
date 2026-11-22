package com.coursework.lms.featureBookDetails.impl.details.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.coursework.lms.core.ui.SpacerHeight
import com.coursework.lms.core.ui.SpacerWidth
import com.coursework.lms.core.ui.TextButton
import com.coursework.lms.featureBookDetails.impl.common.ui.ReviewItem
import com.coursework.lms.featureBookDetails.impl.common.viewState.BookReviewViewState
import lms.featurebookdetails.generated.resources.delete
import lms.featurebookdetails.generated.resources.edit
import lms.featurebookdetails.generated.resources.rate_this_book
import lms.featurebookdetails.generated.resources.your_review
import org.jetbrains.compose.resources.stringResource
import lms.featurebookdetails.generated.resources.Res.string as Strings

internal fun LazyListScope.myReviewPart(
    myReview: BookReviewViewState?,
    onRateClick: (Int) -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    item("my_review") {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Text(
                text = stringResource(if (myReview == null) Strings.rate_this_book else Strings.your_review),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleLarge,
            )
            SpacerHeight(8.dp)
            if (myReview == null) {
                StarPicker(
                    stars = 0,
                    onStarsChange = onRateClick,
                )
            } else {
                ReviewItem(review = myReview)
                SpacerHeight(4.dp)
                Row {
                    TextButton(
                        text = stringResource(Strings.edit),
                        onClick = onEditClick,
                    )
                    SpacerWidth(8.dp)
                    TextButton(
                        text = stringResource(Strings.delete),
                        onClick = onDeleteClick,
                    )
                }
            }
        }
    }
}
