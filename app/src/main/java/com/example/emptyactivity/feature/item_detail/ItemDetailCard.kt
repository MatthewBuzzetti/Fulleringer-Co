package com.example.emptyactivity.feature.item_detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.emptyactivity.core.ui.DarkBackground
import com.example.emptyactivity.core.ui.DarkSurface
import com.example.emptyactivity.core.ui.PriceOrange
import com.example.emptyactivity.core.ui.SketchBorderDark
import com.example.emptyactivity.core.ui.TextWhite

/**
 * Stateless card composable rendering full details and high-res image of a selected artifact.
 *
 * @param name Display title of the item.
 * @param price Display price of the item.
 * @param imageUrl Web URL pointing to the item's image.
 */
@Composable
fun ItemDetailCard(
    name: String,
    price: String,
    imageUrl: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, SketchBorderDark, RoundedCornerShape(24.dp))
            .background(DarkSurface, RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, SketchBorderDark, RoundedCornerShape(16.dp))
                    .background(DarkBackground),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = name,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = TextWhite
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = price,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PriceOrange
            )
        }
    }
}
