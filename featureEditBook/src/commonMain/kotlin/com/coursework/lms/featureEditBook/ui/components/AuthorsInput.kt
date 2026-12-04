package com.coursework.lms.featureEditBook.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.coursework.lms.core.presentation.viewState.ComposeList
import com.coursework.lms.core.ui.IconButton
import com.coursework.lms.core.ui.SpacerHeight
import com.coursework.lms.core.ui.TextField
import com.coursework.lms.core.ui.contrastClickable
import com.coursework.lms.core.ui.resources.ic_add
import com.coursework.lms.core.ui.resources.ic_close
import org.jetbrains.compose.resources.vectorResource
import com.coursework.lms.core.ui.resources.Res.drawable as CoreDrawables

@Composable
internal fun AuthorsInput(
    title: String,
    inputLabel: String,
    authors: ComposeList<String>,
    input: String,
    suggestions: ComposeList<String>,
    isError: Boolean,
    onInputChange: (String) -> Unit,
    onAddClick: () -> Unit,
    onSuggestionClick: (String) -> Unit,
    onRemoveClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground,
        )
        if (authors.isNotEmpty()) {
            SpacerHeight(8.dp)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                authors.forEach { author ->
                    InputChip(
                        selected = false,
                        onClick = { onRemoveClick(author) },
                        label = { Text(text = author) },
                        trailingIcon = {
                            Icon(
                                modifier = Modifier.size(16.dp),
                                imageVector = vectorResource(CoreDrawables.ic_close),
                                contentDescription = "Remove $author",
                            )
                        },
                        shape = CircleShape,
                    )
                }
            }
        }
        SpacerHeight(8.dp)
        TextField(
            modifier = Modifier.fillMaxWidth(),
            value = input,
            onValueChange = onInputChange,
            label = inputLabel,
            singleLine = true,
            imeAction = ImeAction.Done,
            keyboardActions = KeyboardActions(onDone = { onAddClick() }),
            trailingIcon = if (input.isNotBlank()) {
                {
                    IconButton(
                        imageVector = vectorResource(CoreDrawables.ic_add),
                        contentDescription = "Add author",
                        onClick = onAddClick,
                    )
                }
            } else {
                null
            },
        )
        if (suggestions.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            ) {
                suggestions.forEach { suggestion ->
                    Text(
                        modifier = Modifier
                            .fillMaxWidth()
                            .contrastClickable(onClick = { onSuggestionClick(suggestion) })
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        text = suggestion,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}
