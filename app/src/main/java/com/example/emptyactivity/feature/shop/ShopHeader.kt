package com.example.emptyactivity.feature.shop

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.emptyactivity.core.ui.ArcanePurpleLight
import com.example.emptyactivity.core.ui.DarkSurface
import com.example.emptyactivity.core.ui.EnchantedGold
import com.example.emptyactivity.core.ui.PriceOrange
import com.example.emptyactivity.core.ui.TextMuted
import com.example.emptyactivity.core.ui.TextWhite

/**
 * Header row combining styled gradient title typography and a search input text field.
 *
 * @param searchQuery Current search text query.
 * @param onSearchChange Callback triggered when search text changes.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalTextApi::class)
@Composable
fun ShopHeader(
    searchQuery: String,
    onSearchChange: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "✨SHOP✨",
            style = TextStyle(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        ArcanePurpleLight,
                        EnchantedGold,
                        PriceOrange
                    )
                ),
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Serif,
                letterSpacing = 2.sp,
                shadow = Shadow(
                    color = ArcanePurpleLight.copy(alpha = 0.6f),
                    offset = Offset(2f, 3f),
                    blurRadius = 8f
                )
            )
        )
        Spacer(modifier = Modifier.width(12.dp))
        TextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Search...", color = TextMuted) },
            singleLine = true,
            colors = TextFieldDefaults.textFieldColors(
                textColor = TextWhite,
                containerColor = DarkSurface,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            modifier = Modifier
                .weight(1f)
                .height(50.dp)
        )
    }
}
