package com.coursework.lms.core.presentation.password

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.coursework.lms.core.presentation.resources.password_rule_1
import com.coursework.lms.core.presentation.resources.password_rule_2
import com.coursework.lms.core.presentation.resources.password_rule_3
import com.coursework.lms.core.presentation.resources.password_rule_4
import org.jetbrains.compose.resources.stringResource
import com.coursework.lms.core.presentation.resources.Res.string as CoreStrings

@Composable
fun PasswordRulesBlock(
    modifier: Modifier = Modifier,
    state: PasswordRulesState,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = stringResource(CoreStrings.password_rule_1),
            style = MaterialTheme.typography.bodySmall,
            color = if (state.isRule1Error) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onBackground
            },
        )
        Text(
            text = stringResource(CoreStrings.password_rule_2),
            style = MaterialTheme.typography.bodySmall,
            color = if (state.isRule2Error) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onBackground
            },
        )
        Text(
            text = stringResource(CoreStrings.password_rule_3),
            style = MaterialTheme.typography.bodySmall,
            color = if (state.isRule3Error) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onBackground
            },
        )
        Text(
            text = stringResource(CoreStrings.password_rule_4),
            style = MaterialTheme.typography.bodySmall,
            color = if (state.isRule4Error) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onBackground
            },
        )
    }
}

