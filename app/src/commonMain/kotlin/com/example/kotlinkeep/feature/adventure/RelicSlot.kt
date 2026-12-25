package com.example.kotlinkeep.feature.adventure

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kotlinkeep.core.model.ShopItem
import com.example.kotlinkeep.core.ui.DarkSurface
import com.example.kotlinkeep.core.ui.EnchantedGold
import com.example.kotlinkeep.core.ui.SketchBorderDark
import com.example.kotlinkeep.core.ui.TextMuted
import com.example.kotlinkeep.core.ui.TextWhite
import org.jetbrains.compose.resources.painterResource

/**
 * One of the three relic slots on the adventure screen.
 *
 * Shows the equipped relic's artwork and name, or an empty prompt when nothing is picked yet.
 *
 * @param relic The relic equipped in this slot, or null when the slot is empty.
 * @param slotNumber Position of the slot, shown while it is empty.
 * @param onClick Callback triggered when the player taps the slot to choose a relic.
 * @param modifier Layout modifier applied to the slot container.
 */
@Composable
fun RelicSlot(
    relic: ShopItem?,
    slotNumber: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(124.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(DarkSurface)
            .border(
                width = if (relic != null) 2.dp else 1.dp,
                color = if (relic != null) EnchantedGold else SketchBorderDark,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (relic != null) {
            Image(
                painter = painterResource(relic.imageRes),
                contentDescription = relic.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(62.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = relic.name,
                color = TextWhite,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        } else {
            Text(text = "+", color = TextMuted, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "Slot $slotNumber", color = TextMuted, fontSize = 12.sp)
            Text(text = "Tap to pick", color = TextMuted, fontSize = 10.sp)
        }
    }
}
