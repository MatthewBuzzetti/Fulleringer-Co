package com.example.kotlinkeep.feature.gameplay

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kotlinkeep.core.ui.HeartRed
import com.example.kotlinkeep.core.ui.NameplateDark
import kotlinx.coroutines.launch

/** Colour of a health gain. */
internal val HealGreen = Color(0xFF66D96B)

// how long a "-4" / "+3" takes to float up and fade out
private const val POPUP_MILLIS = 900

// how long the hero card's red / green flash takes to fade
private const val FLASH_MILLIS = 450

// how strong the flash starts
private const val FLASH_ALPHA = 0.45f

/** One floating "-4" or "+3" above the hero's health. */
internal data class HpPopup(val id: Int, val change: Int) {
    /** What is written: the change with its sign. */
    val text: String get() = if (change > 0) "+$change" else "$change"

    /** Green for a heal, red for damage. */
    val color: Color get() = if (change > 0) HealGreen else HeartRed
}

/**
 * Remembers the hero's health and reacts every time it changes, whatever changed it (a monster,
 * a potion, a relic, the mulligan): it adds a floating number and starts the card's flash.
 */
@Stable
internal class HpFeedbackState(initialHp: Int) {
    private var lastHp by mutableIntStateOf(initialHp)
    private var nextId = 0

    /** The numbers currently floating up; each one removes itself when its animation ends. */
    val popups = mutableStateListOf<HpPopup>()

    /** Colour of the current flash over the hero card. */
    var flashColor by mutableStateOf(Color.Transparent)
        private set

    /** Strength of the flash, from [FLASH_ALPHA] down to 0. */
    val flash = Animatable(0f)

    /**
     * Records the new health. Returns the change since the last value (0 if it didn't change).
     */
    fun onHpChanged(hp: Int): Int {
        val change = hp - lastHp
        lastHp = hp
        if (change != 0) {
            popups += HpPopup(nextId++, change)
            flashColor = if (change > 0) HealGreen else HeartRed
        }
        return change
    }

    fun remove(popup: HpPopup) {
        popups.remove(popup)
    }
}

/** Keeps an [HpFeedbackState] in step with [hp] and runs the flash when it changes. */
@Composable
internal fun rememberHpFeedback(hp: Int): HpFeedbackState {
    val state = remember { HpFeedbackState(hp) }
    LaunchedEffect(hp) {
        if (state.onHpChanged(hp) != 0) {
            state.flash.snapTo(FLASH_ALPHA)
            state.flash.animateTo(0f, tween(FLASH_MILLIS, easing = LinearEasing))
        }
    }
    return state
}

/** A "-4" / "+3" that rises and fades, then calls [onFinished]. */
@Composable
internal fun FloatingHpNumber(popup: HpPopup, onFinished: () -> Unit, modifier: Modifier = Modifier) {
    val rise = remember { Animatable(0f) }
    val fade = remember { Animatable(1f) }
    LaunchedEffect(popup.id) {
        launch { rise.animateTo(1f, tween(POPUP_MILLIS, easing = FastOutSlowInEasing)) }
        // stays fully visible for the first third, then fades
        fade.animateTo(1f, tween(POPUP_MILLIS / 3))
        fade.animateTo(0f, tween(POPUP_MILLIS * 2 / 3))
        onFinished()
    }

    // on a small dark pill, so it reads on the orange hero card and during the red flash
    Text(
        popup.text,
        style = TextStyle(
            color = popup.color,
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            shadow = Shadow(Color.Black, Offset(0f, 2f), blurRadius = 4f)
        ),
        modifier = modifier
            .graphicsLayer {
                translationY = -RISE.toPx() * rise.value
                alpha = fade.value
                // pops in slightly bigger, then settles
                val pop = 1f + 0.25f * (1f - rise.value)
                scaleX = pop
                scaleY = pop
            }
            .background(NameplateDark.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
            .border(1.dp, popup.color, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp)
    )
}

// how far a floating number rises
private val RISE = 56.dp
