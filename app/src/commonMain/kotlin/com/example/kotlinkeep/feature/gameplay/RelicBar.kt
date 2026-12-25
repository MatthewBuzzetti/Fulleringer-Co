package com.example.kotlinkeep.feature.gameplay

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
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
import org.jetbrains.compose.resources.painterResource

private val RelicSlotSize = 52.dp

// how much bigger a slot gets at the peak of its glow
private const val GLOW_GROWTH = 0.18f

/**
 * The relics taken into this run, shown as 3 small slots above the dungeon row.
 * Empty slots are drawn as faint frames so the row never changes size. Tapping a relic shows
 * its name (and what it does, once it has an effect); tapping anywhere else closes that.
 *
 * @param slots one entry per slot; null means no relic was picked for that slot
 * @param flash the slots whose relic just did something; each of them glows once
 */
@Composable
internal fun RelicBar(slots: List<RelicSlotUi?>, modifier: Modifier = Modifier, flash: RelicFlash = RelicFlash()) {
    var openSlot by remember { mutableStateOf<Int?>(null) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
    ) {
        slots.forEachIndexed { index, relic ->
            Box {
                RelicSlotView(
                    relic = relic,
                    glow = rememberRelicGlow(flash, index),
                    onClick = { openSlot = if (relic != null && openSlot != index) index else null }
                )
                if (relic != null && openSlot == index) {
                    RelicInfo(relic = relic, onDismiss = { openSlot = null })
                }
            }
        }
    }
}

/**
 * How bright slot [index]'s glow is right now (0 = none): it flares up and fades out once every
 * time [flash] names this slot.
 */
@Composable
private fun rememberRelicGlow(flash: RelicFlash, index: Int): Float {
    val glow = remember { Animatable(0f) }
    LaunchedEffect(flash.id) {
        if (index !in flash.slots) return@LaunchedEffect
        glow.snapTo(0f)
        glow.animateTo(1f, tween(GLOW_IN_MILLIS))
        glow.animateTo(0f, tween(GLOW_OUT_MILLIS))
    }
    return glow.value
}

private const val GLOW_IN_MILLIS = 140
private const val GLOW_OUT_MILLIS = 700

/**
 * One relic slot: the relic's artwork, or a faint empty frame. While [glow] is above 0 the
 * slot grows a little and shines gold, showing its relic just did something.
 */
@Composable
private fun RelicSlotView(relic: RelicSlotUi?, glow: Float, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .graphicsLayer {
                val scale = 1f + GLOW_GROWTH * glow
                scaleX = scale
                scaleY = scale
            }
            // gold light spilling out around the slot
            .drawBehind {
                if (glow > 0f) {
                    val spread = 14.dp.toPx() * glow
                    drawRoundRect(
                        brush = Brush.radialGradient(
                            listOf(EnchantedGold.copy(alpha = 0.7f * glow), Color.Transparent),
                            center = center,
                            radius = size.maxDimension / 2f + spread
                        ),
                        topLeft = Offset(-spread, -spread),
                        size = Size(size.width + spread * 2, size.height + spread * 2),
                        cornerRadius = CornerRadius(16.dp.toPx())
                    )
                }
            }
            .size(RelicSlotSize)
            .clip(shape)
            .background(NameplateDark.copy(alpha = if (relic != null) 0.9f else 0.4f))
            .border(
                width = if (relic != null) 2.dp + 1.dp * glow else 1.dp,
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
