package com.example.emptyactivity.feature.item_detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.emptyactivity.core.ui.DarkBackground

/**
 * Displays the details of a single item passed via navigation route parameters.
 *
 * @param name The name parameter decoded from the navigation route.
 * @param price The formatted price parameter decoded from the route.
 * @param imageUrl The image web URL parameter decoded from the route.
 * @param onBackClick Navigation callback to pop the current screen off the stack.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailScreen(
    name: String,
    price: String,
    imageUrl: String,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = { ItemDetailHeader(onBackClick = onBackClick) },
        containerColor = DarkBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            ItemDetailCard(
                name = name,
                price = price,
                imageUrl = imageUrl
            )
        }
    }
}
