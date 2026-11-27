package com.example.kotlinkeep.feature.gameplay

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import com.example.kotlinkeep.core.ui.EnchantedGold
import com.example.kotlinkeep.core.ui.NameplateDark
import com.example.kotlinkeep.core.ui.SketchBorderDark
import com.example.kotlinkeep.core.ui.TextMuted

private val RelicSlotSize = 52.dp

/**
 * The relics taken into this run, shown as 3 small slots above the dungeon row.
 * Empty slots are drawn as faint frames so the row never changes size. Tapping a relic shows
 * its name (and what it does, once it has an effect); tapping anywhere else closes that.
 *
 * @param slots one entry per slot; null means no relic was picked for that slot
 */
@Composable
internal fun RelicBar(slots: List<RelicSlotUi?>, modifier: Modifier = Modifier) {
    var openSlot by remember { mutableStateOf<Int?>(null) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
    ) {
        slots.forEachIndexed { index, relic ->
            Box {
                RelicSlotView(
                    relic = relic,
                    onClick = { openSlot = if (relic != null && openSlot != index) index else null }
                )
                if (relic != null && openSlot == index) {
                    RelicInfo(relic = relic, onDismiss = { openSlot = null })
                }
            }
        }
    }
}

/** One relic slot: the relic's artwork, or a faint empty frame. */
@Composable
private fun RelicSlotView(relic: RelicSlotUi?, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .size(RelicSlotSize)
            .clip(shape)
            .background(NameplateDark.copy(alpha = if (relic != null) 0.9f else 0.4f))
            .border(
                width = if (relic != null) 2.dp else 1.dp,
                color = if (relic != null) EnchantedGold else SketchBorderDark,
                shape = shape
            )
            .clickable(enabled = relic != null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (relic != null) {
            Image(
                painter = painterResource(relic.imageRes),
                contentDescription = relic.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(RelicSlotSize - 8.dp)
                    .clip(RoundedCornerShape(6.dp))
            )
        }
    }
}

/** Small bubble under a relic slot with its name and description. */
@Composable
private fun RelicInfo(relic: RelicSlotUi, onDismiss: () -> Unit) {
    val below = with(LocalDensity.current) { (RelicSlotSize + 6.dp).roundToPx() }
    Popup(
        alignment = Alignment.TopCenter,
        offset = IntOffset(0, below),
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 220.dp)
                .background(Color(0xF014202E), RoundedCornerShape(10.dp))
                .border(1.dp, EnchantedGold, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(relic.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(
                relic.description ?: "No effect yet",
                color = TextMuted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
