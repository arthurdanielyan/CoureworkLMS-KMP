package com.coursework.lms.core.presentation.books.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.coursework.lms.core.ui.AsyncImage
import com.coursework.lms.core.ui.IconButton
import com.coursework.lms.core.ui.SingleStarRating
import com.coursework.lms.core.ui.SpacerWidth
import com.coursework.lms.core.ui.contrastClickable
import com.coursework.lms.core.presentation.books.BookViewState
import com.coursework.lms.core.presentation.resources.by_authors
import com.coursework.lms.core.ui.resources.ic_modify
import com.coursework.lms.core.ui.resources.ic_more
import com.coursework.lms.core.ui.resources.ic_pdf
import com.coursework.lms.core.ui.resources.ic_trash
import com.coursework.lms.core.presentation.resources.modify_book
import com.coursework.lms.core.presentation.resources.pdf_available
import com.coursework.lms.core.presentation.resources.publisher
import com.coursework.lms.core.presentation.resources.remove
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import com.coursework.lms.core.ui.resources.Res.drawable as Drawables
import com.coursework.lms.core.presentation.resources.Res.string as Strings

@Immutable
class BookItemActions(
    val onModifyClick: () -> Unit,
    val onRemoveClick: () -> Unit,
)

@Composable
internal fun BookItem(
    book: BookViewState,
    onClick: () -> Unit,
    bookModifyActions: BookItemActions? = null,
) {
    Row(
        modifier = Modifier
            .clip(MaterialTheme.shapes.medium)
            .contrastClickable(onClick = onClick)
            .padding(
                top = 16.dp,
                bottom = 16.dp,
                start = 16.dp,
            ),
    ) {
        BookCover(url = book.coverImageUrl)
        SpacerWidth(12.dp)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = book.title,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                book.rating?.let { rating ->
                    RatingBlock(rating = rating)
                }
            }

            book.subtitle?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (book.authors.isNotEmpty()) {
                val authors = remember(book.authors) {
                    book.authors.joinToString(", ")
                }
                Text(
                    text = stringResource(Strings.by_authors, authors),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                book.publisher?.let { publisher ->
                    Text(
                        text = stringResource(Strings.publisher, publisher),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                if (book.hasPdfVersion) {
                    PdfAvailable()
                }
            }
        }
        if (bookModifyActions != null) {
            SpacerWidth(8.dp)
            BookDetailActions(
                onRemoveClick = bookModifyActions.onRemoveClick,
                onModifyClick = bookModifyActions.onModifyClick,
            )
            SpacerWidth(8.dp)
        } else {
            SpacerWidth(16.dp)
        }
    }
}

@Composable
private fun BookDetailActions(
    onRemoveClick: () -> Unit,
    onModifyClick: () -> Unit,
) {
    var isActionsExpanded by rememberSaveable {
        mutableStateOf(false)
    }
    Box {
        IconButton(
            imageVector = vectorResource(Drawables.ic_more),
            contentDescription = "Book item additional action",
            onClick = {
                isActionsExpanded = true
            },
            tint = MaterialTheme.colorScheme.onSurface,
            iconSize = 18.dp,
        )
        DropdownMenu(
            expanded = isActionsExpanded,
            onDismissRequest = {
                isActionsExpanded = false
            },
        ) {
            DropdownMenuItem(
                leadingIcon = {
                    Icon(
                        modifier = Modifier.size(22.dp),
                        imageVector = vectorResource(Drawables.ic_modify),
                        contentDescription = "Edit book"
                    )
                },
                text = {
                    Text(
                        text = stringResource(Strings.modify_book),
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                },
                onClick = {
                    isActionsExpanded = false
                    onModifyClick()
                }
            )
            DropdownMenuItem(
                leadingIcon = {
                    Icon(
                        modifier = Modifier.size(22.dp),
                        imageVector = vectorResource(Drawables.ic_trash),
                        contentDescription = "Edit book",
                    )
                },
                text = {
                    Text(
                        text = stringResource(Strings.remove),
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                },
                onClick = {
                    isActionsExpanded = false
                    onRemoveClick()
                }
            )
        }
    }
}

@Composable
private fun BookCover(url: String?) {
    val shape = MaterialTheme.shapes.small
    Box(
        modifier = Modifier
            .size(width = 56.dp, height = 80.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant, shape),
    ) {
        if (url != null) {
            AsyncImage(
                model = url,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
    }
}

@Composable
private fun PdfAvailable() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = vectorResource(Drawables.ic_pdf),
            contentDescription = "PDF Available",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = stringResource(Strings.pdf_available),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
private fun RatingBlock(
    rating: Float,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = formatFloat(rating),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.bodyMedium,
        )
        SingleStarRating(
            percentage = 1f,
            modifier = Modifier.size(16.dp)
        )
    }
}

private fun formatFloat(value: Float): String {
    val rounded = (value * 10).toInt()
    val integerPart = rounded / 10
    val decimalPart = rounded % 10
    return if (decimalPart == 0) "$integerPart" else "$integerPart.$decimalPart"
}

