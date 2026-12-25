package com.example.kotlinkeep.feature.shop

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kotlinkeep.core.ui.GameScreenTitle
import com.example.kotlinkeep.core.ui.GameTextField

/**
 * Header combining the gradient shop title and a search input. The player's gold balance is shown
 * in the shared top bar above every home page, so it is not repeated here.
 *
 * @param searchQuery Current search text query.
 * @param onSearchChange Callback triggered when search text changes.
 */
@Composable
fun ShopHeader(
    searchQuery: String,
    onSearchChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        GameScreenTitle(text = "✨SHOP✨")

        Spacer(modifier = Modifier.height(8.dp))

        GameTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = "Search...",
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        )
    }
}
