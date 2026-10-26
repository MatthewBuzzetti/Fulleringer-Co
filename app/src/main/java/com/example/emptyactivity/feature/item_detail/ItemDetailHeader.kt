package com.example.emptyactivity.feature.item_detail

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import com.example.emptyactivity.core.ui.ArcanePurpleLight
import com.example.emptyactivity.core.ui.DarkBackground
import com.example.emptyactivity.core.ui.TextWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailHeader(onBackClick: () -> Unit) {
    TopAppBar(
        title = { Text("✨ ARTIFACT DETAILS ✨", fontWeight = FontWeight.Bold, color = ArcanePurpleLight) },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextWhite)
            }
        },
        colors = TopAppBarDefaults.smallTopAppBarColors(containerColor = DarkBackground)
    )
}
