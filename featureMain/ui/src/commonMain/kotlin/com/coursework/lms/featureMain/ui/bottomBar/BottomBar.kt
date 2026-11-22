package com.coursework.lms.featureMain.ui.bottomBar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.coursework.lms.featureMain.api.BottomBarItemViewState
import com.coursework.lms.featureMain.api.BottomBarType

@Composable
internal fun BottomBar(
    modifier: Modifier = Modifier,
    bottomBarType: BottomBarType,
    selectedItem: BottomBarItemViewState,
    onTabSelected: (BottomBarItemViewState) -> Unit
) {
    NavigationBar(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.inversePrimary)
            .navigationBarsPadding(),
        containerColor = MaterialTheme.colorScheme.inversePrimary
    ) {
        bottomBarType.items.forEach { item ->
            BottomBarItem(
                modifier = Modifier.weight(1f),
                item = item,
                isSelected = selectedItem == item,
                onClick = {
                    onTabSelected(item)
                }
            )
        }
    }
}


