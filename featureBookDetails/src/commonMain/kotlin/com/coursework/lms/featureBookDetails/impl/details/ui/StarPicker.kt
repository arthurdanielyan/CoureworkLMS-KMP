package com.coursework.lms.featureBookDetails.impl.details.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.coursework.lms.core.ui.SingleStarRating
import com.coursework.lms.core.ui.contrastClickable

@Composable
internal fun StarPicker(
    stars: Int,
    onStarsChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        (1..5).forEach { star ->
            SingleStarRating(
                percentage = if (star <= stars) 1f else 0f,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .contrastClickable(onClick = { onStarsChange(star) }),
            )
        }
    }
}
